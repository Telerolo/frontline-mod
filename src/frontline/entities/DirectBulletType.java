package frontline.entities;

import arc.math.geom.Geometry;
import arc.util.Time;
import mindustry.Vars;
import mindustry.core.World;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import mindustry.gen.Unit;
import mindustry.world.Tile;

public class DirectBulletType extends BasicBulletType {

    public boolean stopOnFriendlyBuildings = true;
    public boolean useSplitDamage = false;
    public float vehicleDamage = 25f;
    public float infantryDamage = 10f;

    public DirectBulletType(float speed, float damage) {
        super(speed, damage);
        collidesGround = true;
        collidesTiles = true;
        collidesAir = false;
        pierce = false;
    }

    @Override
    public void update(Bullet b) {
        float prevX = b.x - b.vel.x * Time.delta;
        float prevY = b.y - b.vel.y * Time.delta;

        super.update(b);
        if (!b.isAdded()) return;

        int x0 = World.toTile(prevX);
        int y0 = World.toTile(prevY);
        int x1 = World.toTile(b.x);
        int y1 = World.toTile(b.y);

        int ownerTx = b.owner instanceof Unit u ? World.toTile(u.x) : Integer.MIN_VALUE;
        int ownerTy = b.owner instanceof Unit u ? World.toTile(u.y) : Integer.MIN_VALUE;

        boolean hitSolid = Geometry.raycast(x0, y0, x1, y1, (tx, ty) -> {
            if (b.time < 1.5f && tx == ownerTx && ty == ownerTy) return false;
            Tile tile = Vars.world.tile(tx, ty);
            if (tile == null) return true;

            if (tile.build != null) {
                if (tile.build.team == b.team && stopOnFriendlyBuildings && tile.build.block.solid) {
                    hitEffect.at(tx * Vars.tilesize, ty * Vars.tilesize, b.rotation());
                    return true;
                }
                return false;
            }

            if (tile.block().solid) {
                hitEffect.at(tx * Vars.tilesize, ty * Vars.tilesize, b.rotation());
                return true;
            }
            return false;
        });

        if (hitSolid) {
            b.remove();
        }
    }

    @Override
    public void hitEntity(Bullet b, Hitboxc entity, float health) {
        float originalDamage = b.damage;
        if (useSplitDamage && entity instanceof Unit u) {
            float scale = damage > 0f ? (b.damage / damage) : 1f;
            b.damage = (LoSHelper.isVehicle(u) ? vehicleDamage : infantryDamage) * scale;
        }

        super.hitEntity(b, entity, health);
        b.damage = originalDamage;
    }
}
