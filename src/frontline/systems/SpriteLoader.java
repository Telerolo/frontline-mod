package frontline.systems;

import arc.Core;
import arc.Events;
import arc.graphics.g2d.TextureRegion;
import mindustry.content.UnitTypes;
import mindustry.game.EventType;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

public class SpriteLoader {
    private static final String P = "frontline-mod-";

    public static void init() {
        Events.on(EventType.ClientLoadEvent.class, e -> {
            // Пехота (MechUnit: корпус + сапоги + прозрачный таз + покачивание)
            applyInfantry(UnitTypes.dagger, "infantry-rifle", 0.55f, 0.25f);
            applyInfantry(UnitTypes.mace, "infantry-at", 0.50f, 0.25f);
            applyInfantry(UnitTypes.fortress, "infantry-assault", 0.45f, 0.20f);

            // Танки (корпус + отдельная вращающаяся башня)
            applyTank(UnitTypes.crawler, "tank-light-hull", "tank-light-turret", 4.0f, 1.5f);
            applyTank(UnitTypes.atrax, "tank-medium-hull", "tank-medium-turret", 3.0f, 2.0f);
            applyTank(UnitTypes.spiroct, "tank-heavy-hull", "tank-heavy-turret", 2.0f, 2.5f);

            // САУ (цельный корпус, без отдельной башни)
            applySpg(UnitTypes.nova, "spg-76");
            applySpg(UnitTypes.pulsar, "spg-122");
            applySpg(UnitTypes.quasar, "spg-152");
            applySpg(UnitTypes.vela, "spg-203");
        });
    }

    private static void applyInfantry(UnitType u, String spriteName, float sideSway, float frontSway) {
        u.mechSideSway = sideSway;
        u.mechFrontSway = frontSway;
        setBody(u, spriteName);

        if (Core.atlas.has(P + "infantry-leg")) {
            u.legRegion = Core.atlas.find(P + "infantry-leg");
        }
        if (Core.atlas.has(P + "empty")) {
            u.baseRegion = Core.atlas.find(P + "empty");
        }
        hideWeapons(u);
    }

    private static void applyTank(UnitType u, String hullName, String turretName, float rotSpeed, float recoil) {
        u.faceTarget = false;
        setBody(u, hullName);
        hideLegs(u);

        if (u.weapons.size > 0 && Core.atlas.has(P + turretName)) {
            Weapon main = u.weapons.first();
            main.name = P + turretName;
            main.region = Core.atlas.find(P + turretName);
            main.x = 0f;
            main.y = 0f;
            main.mirror = false;
            main.rotate = true;
            main.rotateSpeed = rotSpeed;
            main.top = true;
            main.recoil = recoil;
        }
    }

    private static void applySpg(UnitType u, String spriteName) {
        setBody(u, spriteName);
        hideLegs(u);
        hideWeapons(u);
    }

    private static void hideLegs(UnitType u) {
        if (Core.atlas.has(P + "empty")) {
            TextureRegion empty = Core.atlas.find(P + "empty");
            u.legRegion = empty;
            u.baseRegion = empty;
            u.jointRegion = empty;
            u.baseJointRegion = empty;
            u.footRegion = empty;
            u.legBaseRegion = empty;
        }
    }

    private static void setBody(UnitType u, String spriteName) {
        if (Core.atlas.has(P + spriteName)) {
            TextureRegion r = Core.atlas.find(P + spriteName);
            u.region = r;
            u.fullIcon = r;
            u.uiIcon = r;
            if (Core.atlas.has(P + "empty")) {
                u.outlineRegion = Core.atlas.find(P + "empty");
                u.cellRegion = Core.atlas.find(P + "empty");
            }
        }
    }

    private static void hideWeapons(UnitType u) {
        TextureRegion empty = Core.atlas.has(P + "empty") ? Core.atlas.find(P + "empty") : null;
        for (Weapon w : u.weapons) {
            w.name = "";
            if (empty != null) {
                w.region = empty;
                w.outlineRegion = empty;
            }
        }
    }
}
