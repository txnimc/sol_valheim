package vice.sol_valheim;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vice.sol_valheim.platform.Platform;

import java.util.List;

public class SOLValheim
{
	public static final String MOD_ID = "sol_valheim";
	public static final String NAME = "SOL: Valheim";
	public static final Logger LOG = LoggerFactory.getLogger(NAME);

	public static ModConfig Config;

	private static AttributeModifier speedBuff;
	public static AttributeModifier getSpeedBuffModifier() {
		if (speedBuff == null)
			speedBuff = new AttributeModifier("sol_valheim_speed_buff", Config.common.speedBoost, AttributeModifier.Operation.MULTIPLY_BASE);

		return speedBuff;
	}


	public static void init(Platform platform) {
		Platform.set(platform);
		EntityDataSerializers.registerSerializer(ValheimFoodData.FOOD_DATA_SERIALIZER);

		AutoConfig.register(ModConfig.class, PartitioningSerializer.wrap(JanksonConfigSerializer::new));
		Config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

		if (Config.common.foodConfigs.isEmpty())
		{
			LOG.info("Generating default food configs, this might take a second.");
			long startTime = System.nanoTime();

			BuiltInRegistries.ITEM.forEach(ModConfig::getFoodConfig);
			AutoConfig.getConfigHolder(ModConfig.class).save();

			long executionTime = (System.nanoTime() - startTime) / 1000000;
			LOG.info("Generating default food configs took {}ms.", executionTime);
		}

		LOG.info("{} loaded on {}", NAME, platform.loader());
	}


	public static void addTooltip(ItemStack item, TooltipFlag flag, List<Component> list)
	{
		var food = item.getItem();
		if (food == Items.ROTTEN_FLESH) {
			list.add(Component.literal("☠ Empties Your Stomach!").withStyle(ChatFormatting.GREEN));
			return;
		}

		var config = ModConfig.getFoodConfig(food);
		if (config == null)
			return;

		var hearts = config.getHearts() % 2 == 0 ? config.getHearts() / 2 : String.format("%.1f", (float) config.getHearts() / 2f);
		list.add(Component.literal("❤ " + hearts + " Heart" + (config.getHearts() / 2f > 1 ? "s" : "")).withStyle(ChatFormatting.RED));
		list.add(Component.literal("☀ " + String.format("%.1f", config.getHealthRegen()) + " Regen").withStyle(ChatFormatting.DARK_RED));

		var minutes = (float) config.getTime() / (20 * 60);

		list.add(Component.literal("⌚ " + String.format("%.0f", minutes)  + " Minute" + (minutes > 1 ? "s" : "")).withStyle(ChatFormatting.GOLD));

		for (var effect : config.extraEffects) {
			var eff = effect.getEffect();
			if (eff == null)
				continue;

			list.add(Component.literal("★ " + eff.getDisplayName().getString() + (effect.amplifier > 1 ? " " + effect.amplifier : "")).withStyle(ChatFormatting.GREEN));
		}

		if (item.getUseAnimation() == UseAnim.DRINK) {
			list.add(Component.literal("❄ Refreshing!").withStyle(ChatFormatting.AQUA));

		}
	}
}
