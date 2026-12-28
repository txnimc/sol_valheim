package vice.sol_valheim.playtest;

import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ol1v3.comparator.api.CheckSet;
import ol1v3.comparator.api.Checks.Result;
import vice.sol_valheim.ModConfig;
import vice.sol_valheim.SOLValheim;
import vice.sol_valheim.ValheimFoodData;
import vice.sol_valheim.accessors.PlayerEntityMixinDataAccessor;

import static ol1v3.comparator.api.Checks.registerWithArgument;
import static ol1v3.comparator.api.Checks.result;

/** SOL: Valheim's playtest checks (dev/playtest/client/food.txt). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    private static ServerPlayer server() {
        var minecraft = Minecraft.getInstance();
        return minecraft.getSingleplayerServer().getPlayerList().getPlayer(minecraft.player.getUUID());
    }

    private static ValheimFoodData food(Player player) {
        return ((PlayerEntityMixinDataAccessor) player).sol_valheim$getFoodData();
    }

    /** "bread,cooked_beef+honey_bottle": the foods by name, then the drink. */
    private static String slots(ValheimFoodData data) {
        return data.ItemEntries.stream().map(e -> BuiltInRegistries.ITEM.getKey(e.item).getPath()).sorted().collect(Collectors.joining(","))
            + (data.DrinkSlot == null ? "" : "+" + BuiltInRegistries.ITEM.getKey(data.DrinkSlot.item).getPath());
    }

    /** The bed two blocks east or the cake two blocks north, used with an empty hand as a click would. */
    private static void use(ServerPlayer player, BlockPos pos) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.level.getBlockState(pos).use(player.level, player, InteractionHand.MAIN_HAND, hit);
    }

    private static Result onServer(java.util.function.Function<ServerPlayer, Result> check) {
        return Minecraft.getInstance().getSingleplayerServer().submit(() -> check.apply(server())).join();
    }

    private static void check(String name, java.util.function.Supplier<Result> check) {
        ol1v3.comparator.api.Checks.register(name, check);
    }

    @Override
    public void register() {
        // slots <foods>[+<drink>] or none: on the server, and what the client was told of it (the HUD draws that)
        registerWithArgument("slots", arg -> {
            String expected = arg.trim().equals("none") ? "" : arg.trim();
            String server = slots(food(server())), client = slots(food(Minecraft.getInstance().player));
            return result(server.equals(expected) && client.equals(expected), "server [" + server + "], client [" + client + "]");
        });
        // max_health <points>
        registerWithArgument("max_health", arg -> {
            float server = server().getMaxHealth(), client = Minecraft.getInstance().player.getMaxHealth();
            return result(Math.abs(server - Float.parseFloat(arg.trim())) < 0.01f && server == client, "server " + server + ", client " + client);
        });
        // speed <yes|no>: the bonus for ten hearts and more
        registerWithArgument("speed", arg -> {
            boolean on = server().getAttribute(Attributes.MOVEMENT_SPEED).getModifier(SOLValheim.getSpeedBuffModifier().getId()) != null;
            return result(on == arg.trim().equals("yes"), on ? "speed bonus" : "no speed bonus");
        });
        // ticks <less|more> <item> <ticks>: how long a food still lasts
        registerWithArgument("ticks", arg -> {
            String[] a = arg.trim().split(" ");
            var eaten = food(server()).getEatenFood(BuiltInRegistries.ITEM.get(new ResourceLocation(a[1])));
            int ticks = eaten == null ? -1 : eaten.ticksLeft, limit = Integer.parseInt(a[2]);
            return result(eaten != null && (a[0].equals("less") ? ticks < limit : ticks > limit), a[1] + " lasts " + ticks + " more ticks");
        });
        // set_ticks <item> <ticks>
        registerWithArgument("set_ticks", arg -> {
            String[] a = arg.trim().split(" ");
            return onServer(player -> {
                food(player).getEatenFood(BuiltInRegistries.ITEM.get(new ResourceLocation(a[0]))).ticksLeft = Integer.parseInt(a[1]);
                return result(true, "set");
            });
        });
        // tooltip <item> <part of a line, _ for a space>
        registerWithArgument("tooltip", arg -> {
            String[] a = arg.trim().split(" ");
            var stack = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(a[0])));
            String lines = stack.getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL).stream()
                .map(line -> line.getString()).collect(Collectors.joining(" / "));
            return result(lines.contains(a[1].replace('_', ' ')), lines);
        });
        // grace <seconds>: how long after spawning the player can sprint without food
        registerWithArgument("grace", arg -> {
            SOLValheim.Config.common.respawnGracePeriod = Integer.parseInt(arg.trim());
            return result(true, "set");
        });
        registerWithArgument("large_icons", arg -> {
            SOLValheim.Config.client.useLargeIcons = arg.trim().equals("yes");
            return result(true, "set");
        });
        // sprinting <yes|no>, on the client
        registerWithArgument("sprinting", arg -> {
            var player = Minecraft.getInstance().player;
            boolean on = player.isSprinting();
            return result(on == arg.trim().equals("yes"), (on ? "sprinting" : "walking") + ", x " + player.getX() + ", forward " + player.input.forwardImpulse
                + ", sprint key " + Minecraft.getInstance().options.keySprint.isDown() + ", using an item " + player.isUsingItem()
                + ", against a wall " + player.horizontalCollision + ", foods " + food(player).ItemEntries.size());
        });
        check("no_screen", () -> {
            var screen = Minecraft.getInstance().screen;
            return result(screen == null, "screen " + (screen == null ? "none" : screen.getClass().getName())
                + ", health " + Minecraft.getInstance().player.getHealth());
        });
        check("eat_cake", () -> onServer(player -> {
            use(player, new BlockPos(0, Mth.floor(player.getY()), -2));
            return result(true, "used");
        }));
        check("bed", () -> onServer(player -> {
            use(player, new BlockPos(2, Mth.floor(player.getY()), 0));
            return result(player.isSleeping(), player.isSleeping() ? "asleep" : "could not sleep");
        }));
        check("morning", () -> {
            long time = server().level.getDayTime() % 24000;
            return result(time < 2000, "time of day " + time);
        });
        // starve: hunger does no damage, and running costs no food
        check("no_hunger", () -> onServer(player -> {
            float before = player.getHealth();
            /*? if >=1.17 {*/player.getAbilities()/*?} else {*//*player.abilities*//*?}*/.invulnerable = false;
            player.hurt(net.minecraft.world.damagesource.DamageSource.STARVE, 1);
            player.causeFoodExhaustion(40);
            player.getFoodData().tick(player);
            return result(player.getHealth() == before && player.getFoodData().getFoodLevel() == 20,
                "health " + before + " -> " + player.getHealth() + ", food " + player.getFoodData().getFoodLevel());
        }));
        // saved: what is written to the player's file reads back the same
        check("saved", () -> onServer(player -> {
            CompoundTag tag = new CompoundTag();
            player.addAdditionalSaveData(tag);
            String before = slots(food(player));
            food(player).clear();
            player.readAdditionalSaveData(tag);
            return result(!before.isEmpty() && slots(food(player)).equals(before), before + " -> " + slots(food(player)));
        }));
        // config: the generated file, with the keys of the release
        check("config", () -> {
            var beef = SOLValheim.Config.common.foodConfigs.get(new ResourceLocation("minecraft:cooked_beef"));
            var file = vice.sol_valheim.platform.Platform.get().configDir().resolve("sol_valheim").resolve("common.json5");
            boolean there = java.nio.file.Files.isRegularFile(file);
            String text = "";
            try {
                if (there) text = new String(java.nio.file.Files.readAllBytes(file), java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException e) {
                text = e.toString();
            }
            return result(beef != null && beef.nutrition == 8 && text.contains("minecraft:cooked_beef") && text.contains("respawnGracePeriod"),
                String.format(Locale.ROOT, "%d foods, %s %d characters", SOLValheim.Config.common.foodConfigs.size(), file.getFileName(), text.length()));
        });
    }
}
