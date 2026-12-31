package frontline.entities;

import frontline.content.ModStatuses;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Unit;
import mindustry.type.Weapon;

public class ArtilleryWeapon extends Weapon {

    public ArtilleryWeapon(String name) {
        super(name);
    }

    @Override
    public void update(Unit unit, WeaponMount mount) {
        if (!unit.hasEffect(ModStatuses.deployed)) {
            mount.shoot = false;
        }
        super.update(unit, mount);
    }
}
