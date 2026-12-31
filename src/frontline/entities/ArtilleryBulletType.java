package frontline.entities;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.struct.ObjectSet;
import frontline.world.TrenchBlock;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.core.World;
import mindustry.entities.Units;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.graphics.Layer;
import mindustry.world.Tile;

public class ArtilleryBulletType extends BasicBulletType {

    public int blastHalfExtent = 1;
    public float dispersionTiles = 2.5f;
    public float squareDamage = 8f;
    public boolean friendlyFire = false;

    private static final ObjectSet<Building> hitBuildings = new ObjectSet<>();

    public ArtilleryBulletType(float speed, float squareDamage, int blastHalfExtent, float dispersionTiles) {
        super(speed, 0f);
        this.squareDamage = squareDamage;
        this.blastHalfExtent = blastHalfExtent;
        this.dispersionTiles = dispersionTiles;

        collides = false;
        collidesTiles = false;
        collidesGround = false;
        collidesAir = false;
        scaleLife = true;
        splashDamage = 0f;
        drag = 0f;
        hittable = false;
        absorbable = false;
        hitEffect = Fx.massiveExplosion;
        despawnEffect = Fx.none;
    }

    @Override
    public void init(Bullet b) {
        super.init(b);

        float rawX = b.x + b.vel.x * b.lifetime;
        float rawY = b.y + b.vel.y * b.lifetime;

        float offsetDist = Mathf.sqrt(Mathf.random()) * dispersionTiles * Vars.tilesize;
        float offsetAngle = Mathf.random(360f);
        rawX += Mathf.cosDeg(offsetAngle) * offsetDist;
        rawY += Mathf.sinDeg(offsetAngle) * offsetDist;

        int tx = Mathf.clamp(World.toTile(rawX), 0, Vars.world.width() - 1);
        int ty = Mathf.clamp(World.toTile(rawY), 0, Vars.world.height() - 1);

        float impactX = tx * Vars.tilesize;
        float impactY = ty * Vars.tilesize;

        float dist = Mathf.dst(b.x, b.y, impactX, impactY);
        float angle = Mathf.angle(impactX - b.x, impactY - b.y);

        b.vel.trns(angle, speed);
        b.lifetime = Math.max(1f, dist / Math.max(0.01f, speed));
        b.data = new Point2(tx, ty);
    }

    @Override
    public void draw(Bullet b) {
        float fin = b.fin();
        float arcHeight = Mathf.sin(fin * Mathf.pi);
        float scale = 1f + arcHeight * 0.85f;

        Draw.z(Layer.flyingUnitLow);
        Draw.color(Color.black, 0.25f);
        Draw.rect(backRegion, b.x, b.y, width, height, b.rotation() - 90f);

        Draw.z(Layer.bullet + 1f);
        Draw.color(backColor);
        Draw.rect(backRegion, b.x, b.y + arcHeight * 18f, width * scale, height * scale, b.rotation() - 90f);
        Draw.color(frontColor);
        Draw.rect(frontRegion, b.x, b.y + arcHeight * 18f, width * scale * 0.7f, height * scale * 0.7f, b.rotation() - 90f);
        Draw.reset();
    }

    @Override
    public void despawned(Bullet b) {
        Point2 targetTile = b.data instanceof Point2 gp
            ? gp
            : new Point2(World.toTile(b.x), World.toTile(b.y));

        explodeOnGrid(b, targetTile.x, targetTile.y);
    }

    protected void explodeOnGrid(Bullet b, int cx, int cy) {
        float centerX = cx * Vars.tilesize;
        float centerY = cy * Vars.tilesize;

        hitEffect.at(centerX, centerY, b.rotation());
        hitSound.at(centerX, centerY, hitSoundPitch, hitSoundVolume);

        Tile centerTile = Vars.world.tile(cx, cy);
        boolean hitTrenchTemp = false;
        if (centerTile != null && centerTile.build instanceof TrenchBlock.TrenchBuild trench) {
            hitTrenchTemp = true;
            trench.registerDirectHit();
        }

        final boolean directHitOnTrench = hitTrenchTemp;
        float halfPx = (blastHalfExtent + 0.5f) * Vars.tilesize;
        float minX = centerX - halfPx;
        float minY = centerY - halfPx;
        float sizePx = halfPx * 2f;

        Units.nearby(minX, minY, sizePx, sizePx, u -> {
            if (!friendlyFire && u.team == b.team) return;
            if (u.x < minX || u.x > minX + sizePx || u.y < minY || u.y > minY + sizePx) return;

            if (!directHitOnTrench && LoSHelper.isInfantry(u) && TrenchBlock.isUnitInTrench(u)) {
                return;
            }

            if (directHitOnTrench && LoSHelper.isInfantry(u)) {
                u.damagePierce(squareDamage);
            } else {
                u.damage(squareDamage);
            }
        });

        hitBuildings.clear();
        for (int dx = -blastHalfExtent; dx <= blastHalfExtent; dx++) {
            for (int dy = -blastHalfExtent; dy <= blastHalfExtent; dy++) {
                Tile t = Vars.world.tile(cx + dx, cy + dy);
                if (t == null || t.build == null) continue;
                Building build = t.build;
                if (!friendlyFire && build.team == b.team) continue;
                if (build instanceof TrenchBlock.TrenchBuild) continue;

                if (hitBuildings.add(build)) {
                    build.damage(b.team, squareDamage * buildingDamageMultiplier);
                }
            }
        }
        hitBuildings.clear();
    }
}
