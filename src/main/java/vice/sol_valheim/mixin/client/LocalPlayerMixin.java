package vice.sol_valheim.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//? if <1.17 {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
import vice.sol_valheim.SOLValheim;
import vice.sol_valheim.accessors.PlayerEntityMixinDataAccessor;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin
{
    // "is there enough food to sprint" is a local variable here (1.20 has hasEnoughFoodToStartSprinting)
    // at's own ordinal: later booleans in the method count as number 4 too, and with those changed a sprint ends at once
    @ModifyVariable(at = @At(value = "STORE", ordinal = 0), method = "aiStep", ordinal = 4)
    private boolean sol_valheim$canStartSprinting(boolean enoughFood)
    {
        var player = (LocalPlayer) (Object) this;
        var mayFly = player./*? if >=1.17 {*/getAbilities()/*?} else {*//*abilities*//*?}*/.mayfly;

        if (mayFly || player.tickCount < SOLValheim.Config.common.respawnGracePeriod * 20)
            return true;

        var foodData = ((PlayerEntityMixinDataAccessor) this).sol_valheim$getFoodData();
        return foodData != null && !foodData.ItemEntries.isEmpty();
    }

    //? if <1.17 {
    /*// 1.16.5 takes the lost health off a second time when the maximum has just dropped below it (an emptied stomach):
    // health below zero, and a death screen for a living player
    @Inject(at = @At("HEAD"), method = "hurtTo")
    private void sol_valheim$maximumFirst(float health, CallbackInfo ci)
    {
        var player = (LocalPlayer) (Object) this;
        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }
    *///?}
}
