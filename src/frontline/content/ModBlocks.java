package frontline.content;

import frontline.world.MannedTurretBlock;
import frontline.world.TrenchBlock;
import frontline.world.TrenchBlueprintBlock;
import mindustry.content.Items;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.gen.Sounds;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

import static mindustry.type.ItemStack.with;

public class ModBlocks {
    public static Block trenchBlueprint;
    public static Block trenchTile;
    public static Block mannedDuo;

    public static void load() {
        trenchBlueprint = new TrenchBlueprintBlock("trench-blueprint") {{
            requirements(Category.defense, with(Items.copper, 2));
            buildVisibility = BuildVisibility.shown;
            digTime = 180f;
        }};

        trenchTile = new TrenchBlock("trench-tile") {{
            buildVisibility = BuildVisibility.hidden;
            maxDirectHits = 2;
        }};

        mannedDuo = new MannedTurretBlock("manned-duo") {{
            requirements(Category.turret, with(Items.copper, 45, Items.lead, 25));
            size = 1;
            health = 90;
            reload = 18f;
            range = 50f * 8f;
            inaccuracy = 3f;
            rotateSpeed = 8f;
            shoot = new ShootAlternate(3.5f);
            shootSound = Sounds.shoot;
            targetAir = false;
            targetGround = true;

            ammo(
                Items.copper, new BasicBulletType(10f, 2f) {{
                    width = 6f;
                    height = 8f;
                    lifetime = 42f;
                    collidesTiles = false;
                    collidesGround = true;
                    collidesAir = false;
                    ammoMultiplier = 2f;
                }},
                Items.graphite, new BasicBulletType(11f, 3f) {{
                    width = 7f;
                    height = 9f;
                    lifetime = 39f;
                    collidesTiles = false;
                    collidesGround = true;
                    collidesAir = false;
                    reloadMultiplier = 0.85f;
                    ammoMultiplier = 3f;
                }}
            );
        }};
    }
}
