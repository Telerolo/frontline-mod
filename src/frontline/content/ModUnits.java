package frontline.content;

import arc.graphics.Color;
import frontline.entities.ArtilleryBulletType;
import frontline.entities.ArtilleryWeapon;
import frontline.entities.DeployAbility;
import frontline.entities.DirectBulletType;
import frontline.entities.FrontlineGroundAI;
import frontline.entities.LoSHelper;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.gen.Sounds;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

public class ModUnits {

    public static void load() {
        LoSHelper.initDefaultRoles();

        configureInfantry();
        configureTanks();
        configureArtillery();
    }

    private static void configureInfantry() {
        UnitType rifleman = UnitTypes.dagger;
        rifleman.health = 3f;
        rifleman.armor = 0f;
        rifleman.speed = 0.65f;
        rifleman.hitSize = 4f;
        rifleman.canBoost = false;
        rifleman.range = 40f * 8f;
        rifleman.maxRange = 40f * 8f;
        rifleman.fogRadius = 45f;
        attachLineOfSightAI(rifleman);
        rifleman.weapons.clear();
        rifleman.weapons.add(new Weapon("frontline-rifle") {{
            x = 2.5f;
            y = 1f;
            mirror = false;
            top = false;
            reload = 60f;
            inaccuracy = 2f;
            shootSound = Sounds.shoot;
            bullet = new DirectBulletType(10f, 2f) {{
                width = 4f;
                height = 7f;
                lifetime = 34f;
                buildingDamageMultiplier = 0.5f;
            }};
        }});

        UnitType antiTank = UnitTypes.mace;
        antiTank.health = 3f;
        antiTank.armor = 0f;
        antiTank.speed = 0.55f;
        antiTank.hitSize = 4f;
        antiTank.canBoost = false;
        antiTank.range = 50f * 8f;
        antiTank.maxRange = 50f * 8f;
        antiTank.fogRadius = 55f;
        attachLineOfSightAI(antiTank);
        antiTank.weapons.clear();
        antiTank.weapons.add(new Weapon("frontline-atr") {{
            x = 2.5f;
            y = 1.5f;
            mirror = false;
            top = false;
            reload = 110f;
            inaccuracy = 1f;
            shootSound = Sounds.explosion;
            bullet = new DirectBulletType(14f, 25f) {{
                useSplitDamage = true;
                vehicleDamage = 25f;
                infantryDamage = 10f;
                buildingDamageMultiplier = 0.4f;
                width = 5f;
                height = 11f;
                lifetime = 30f;
                frontColor = Color.valueOf("ffe37a");
                backColor = Color.valueOf("d97b29");
            }};
        }});

        UnitType assault = UnitTypes.fortress;
        assault.health = 3f;
        assault.armor = 1f;
        assault.speed = 0.72f;
        assault.hitSize = 4f;
        assault.canBoost = false;
        assault.range = 40f * 8f;
        assault.maxRange = 40f * 8f;
        assault.fogRadius = 45f;
        attachLineOfSightAI(assault);
        assault.weapons.clear();
        assault.weapons.add(new Weapon("frontline-smg") {{
            x = 2.5f;
            y = 1f;
            mirror = false;
            top = false;
            reload = 12f;
            inaccuracy = 4.5f;
            shootSound = Sounds.shoot;
            bullet = new DirectBulletType(10f, 1f) {{
                width = 3.5f;
                height = 6f;
                lifetime = 34f;
                buildingDamageMultiplier = 0.5f;
            }};
        }});
    }

    private static void attachLineOfSightAI(UnitType u) {
        u.aiController = FrontlineGroundAI::new;
        var prev = u.controller;
        u.controller = unit -> (prev.get(unit) instanceof mindustry.ai.types.CommandAI)
            ? new frontline.entities.FrontlineCommandAI()
            : new FrontlineGroundAI();
    }

    private static void configureTanks() {
        setupTank(UnitTypes.crawler, 50f, 6f, 0.85f, 11f, 45f, 50f, 75f, 8f, 12f, 2.5f);
        setupTank(UnitTypes.atrax, 100f, 9f, 0.65f, 14f, 50f, 55f, 95f, 7.5f, 22f, 2.8f);
        setupTank(UnitTypes.spiroct, 150f, 12f, 0.48f, 18f, 55f, 60f, 120f, 7f, 35f, 3.0f);
    }

    private static void setupTank(
        UnitType unit, float hp, float armor, float speed, float hitSize,
        float rangeTiles, float fogTiles, float reloadTicks,
        float bulletSpeed, float damage, float buildingMult
    ) {
        unit.health = hp;
        unit.armor = armor;
        unit.speed = speed;
        unit.hitSize = hitSize;
        unit.canBoost = false;
        unit.constructor = UnitTypes.crawler.constructor;
        unit.allowLegStep = false;
        unit.hovering = false;
        unit.legCount = 0;
        unit.range = rangeTiles * 8f;
        unit.maxRange = rangeTiles * 8f;
        unit.fogRadius = fogTiles;
        attachLineOfSightAI(unit);
        unit.weapons.clear();
        unit.weapons.add(new Weapon("frontline-tank-cannon") {{
            x = 0f;
            y = 2f;
            mirror = false;
            top = true;
            rotate = true;
            rotateSpeed = 3.5f;
            reload = reloadTicks;
            recoil = 2.5f;
            shootSound = Sounds.explosion;
            bullet = new DirectBulletType(bulletSpeed, damage) {{
                width = 8f;
                height = 13f;
                lifetime = (rangeTiles * 8f + 16f) / bulletSpeed;
                buildingDamageMultiplier = buildingMult;
                hitEffect = Fx.blastExplosion;
            }};
        }});
    }

    private static void configureArtillery() {
        setupArtillery(UnitTypes.nova, 25f, 2f, 0.60f, 10f, 65f, 120f, 150f, 4.5f, 8f, 1, 2.5f);
        setupArtillery(UnitTypes.pulsar, 40f, 4f, 0.52f, 12f, 80f, 150f, 270f, 4.2f, 15f, 2, 3.5f);
        setupArtillery(UnitTypes.quasar, 65f, 6f, 0.42f, 15f, 95f, 180f, 480f, 3.8f, 30f, 3, 5.0f);
        setupArtillery(UnitTypes.vela, 90f, 8f, 0.34f, 19f, 115f, 240f, 840f, 3.5f, 70f, 4, 7.0f);
    }

    private static void setupArtillery(
        UnitType unit, float hp, float armor, float speed, float hitSize,
        float rangeTiles, float deployTicks, float reloadTicks,
        float shellSpeed, float squareDamage, int halfExtent, float dispersionTiles
    ) {
        unit.health = hp;
        unit.armor = armor;
        unit.speed = speed;
        unit.hitSize = hitSize;
        unit.canBoost = false;
        unit.range = rangeTiles * 8f;
        unit.maxRange = rangeTiles * 8f;
        unit.fogRadius = 35f;
        unit.abilities.clear();
        unit.abilities.add(new DeployAbility(deployTicks));
        unit.weapons.clear();
        unit.weapons.add(new ArtilleryWeapon("frontline-artillery-gun") {{
            x = 0f;
            y = 0f;
            mirror = false;
            top = true;
            rotate = true;
            rotateSpeed = 2.2f;
            reload = reloadTicks;
            recoil = 3.5f;
            shootSound = Sounds.explosion;
            bullet = new ArtilleryBulletType(shellSpeed, squareDamage, halfExtent, dispersionTiles) {{
                width = 9f + halfExtent * 1.5f;
                height = 13f + halfExtent * 2f;
                lifetime = (rangeTiles * 8f) / shellSpeed;
                buildingDamageMultiplier = 1.5f;
                hitSound = Sounds.explosion;
            }};
        }});
    }
}
