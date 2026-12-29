package vice.sol_valheim.accessors;

import net.minecraft.world.entity.player.Player;

public interface FoodDataPlayerAccessor
{
    Player sol_valheim$getPlayer();

    void sol_valheim$setPlayer(Player player);

    /** Not FoodData.setSaturation: a real 1.16.5 server doesn't have that method. */
    void sol_valheim$setSaturation(float saturation);
}
