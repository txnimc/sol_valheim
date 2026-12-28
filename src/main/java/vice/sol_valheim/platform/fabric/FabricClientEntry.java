package vice.sol_valheim.platform.fabric;

//? fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import vice.sol_valheim.FoodHUD;
import vice.sol_valheim.SOLValheim;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((poseStack, tickDelta) -> FoodHUD.render(poseStack));
        ItemTooltipCallback.EVENT.register(SOLValheim::addTooltip);
    }
}
//?}
