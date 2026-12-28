package vice.sol_valheim.platform.forge;

//? forge {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import vice.sol_valheim.FoodHUD;
import vice.sol_valheim.SOLValheim;
//? if >=1.19 {
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
//?} else if >=1.17 {
/^import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
^///?} else {
/^import net.minecraftforge.client.event.RenderGameOverlayEvent;
^///?}

/^* Draws the food slots in place of the hunger bar, and the food tooltips. Client only. ^/
final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    static void register() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.LOW, ForgeClientEvents::tooltip);
        bus.addListener(ForgeClientEvents::hideHunger);
        bus.addListener(ForgeClientEvents::hud);
    }

    private static void tooltip(ItemTooltipEvent event) {
        SOLValheim.addTooltip(event.getItemStack(), event.getFlags(), event.getToolTip());
    }

    //? if >=1.19 {
    private static void hideHunger(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type())
            event.setCanceled(true);
    }

    private static void hud(RenderGuiEvent.Post event) {
        FoodHUD.render(event.getPoseStack());
    }
    //?}

    //? if >=1.17 && <1.19 {
    /^private static void hideHunger(RenderGameOverlayEvent.PreLayer event) {
        if (event.getOverlay() == ForgeIngameGui.FOOD_LEVEL_ELEMENT)
            event.setCanceled(true);
    }
    ^///?}

    //? if <1.17 {
    /^private static void hideHunger(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.FOOD)
            event.setCanceled(true);
    }
    ^///?}

    //? if <1.19 {
    /^private static void hud(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL)
            FoodHUD.render(event.getMatrixStack());
    }
    ^///?}
}
*///?}
