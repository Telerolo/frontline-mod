package frontline.entities;

import mindustry.ai.types.CommandAI;
import mindustry.entities.Units;
import mindustry.gen.Teamc;

public class FrontlineCommandAI extends CommandAI {

    @Override
    public Teamc target(float x, float y, float range, boolean air, boolean ground) {
        return Units.closestTarget(
            unit.team, x, y, range,
            u -> u.type.targetable && (u.isFlying() ? air : ground) && LoSHelper.hasLineOfSight(unit, u),
            t -> ground && LoSHelper.hasLineOfSight(unit, t)
        );
    }

    @Override
    public Teamc findTarget(float x, float y, float range, boolean air, boolean ground) {
        return target(x, y, range, air, ground);
    }

    @Override
    public void updateWeapons() {
        if (target != null && !LoSHelper.hasCachedLoS(unit, target)) {
            target = null;
        }
        super.updateWeapons();
    }

    @Override
    public boolean shouldShoot() {
        return super.shouldShoot() && target != null && LoSHelper.hasCachedLoS(unit, target);
    }
}
