package frontline.systems;

import arc.util.Log;
import frontline.content.ModBlocks;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.BaseTurret;

public class MapSanitizer {

    public static void sanitizeCurrentMap() {
        int disabledCount = 0;

        for (Building build : Groups.build) {
            if (build.block instanceof BaseTurret && build.block != ModBlocks.mannedDuo) {
                build.enabled = false;
                if (build instanceof ItemTurret.ItemTurretBuild itb) {
                    itb.ammo.clear();
                }
                disabledCount++;
            }
        }

        if (disabledCount > 0) {
            Log.info("[Frontline] Отключено ванильных турелей на карте: @", disabledCount);
        }
    }
}
