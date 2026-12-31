package frontline.world;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.struct.IntMap;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import frontline.content.ModStatuses;
import frontline.entities.LoSHelper;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.core.World;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.world.Block;
import mindustry.world.Tile;

public class TrenchBlock extends Block {

    public static final float GRACE_TICKS = 8f;
    public static final float ENTRY_SLOW_TICKS = 24f;

    public int maxDirectHits = 2;

    private static final IntMap<TrenchUnitState> unitStates = new IntMap<>();
    private static float cleanupTimer = 0f;

    private static class TrenchUnitState {
        boolean inTrench;
        float graceTimer;
    }

    public TrenchBlock(String name) {
        super(name);
        size = 1;
        solid = false;
        underBullets = true;
        destructible = true;
        targetable = false;
        update = false;
        rebuildable = false;
        health = 1000;
    }

    public static boolean isStandingOnTrenchTile(Unit u) {
        if (u == null) return false;
        Tile tile = Vars.world.tile(World.toTile(u.x), World.toTile(u.y));
        return tile != null && tile.build instanceof TrenchBuild;
    }

    public static boolean isUnitInTrench(Unit u) {
        if (u == null || !LoSHelper.isInfantry(u)) return false;
        return u.hasEffect(ModStatuses.inTrench) || isStandingOnTrenchTile(u);
    }

    public static void updateInfantryTrenches() {
        Groups.unit.each(u -> {
            if (!LoSHelper.isInfantry(u) || u.dead) return;

            boolean onTile = isStandingOnTrenchTile(u);
            TrenchUnitState state = unitStates.get(u.id);
            if (state == null) {
                state = new TrenchUnitState();
                unitStates.put(u.id, state);
            }

            if (onTile) {
                if (!state.inTrench && !u.hasEffect(ModStatuses.inTrench)) {
                    u.apply(ModStatuses.trenchEntrySlow, ENTRY_SLOW_TICKS);
                }
                state.inTrench = true;
                state.graceTimer = GRACE_TICKS;
                u.apply(ModStatuses.inTrench, GRACE_TICKS + 4f);
            } else if (state.inTrench) {
                state.graceTimer -= Time.delta;
                if (state.graceTimer <= 0f) {
                    state.inTrench = false;
                    u.unapply(ModStatuses.inTrench);
                }
            }
        });

        cleanupTimer += Time.delta;
        if (cleanupTimer >= 300f) {
            cleanupTimer = 0f;
            unitStates.clear();
        }
    }

    public class TrenchBuild extends Building {
        public int hitsRemaining = maxDirectHits;

        public void registerDirectHit() {
            hitsRemaining--;
            if (hitsRemaining <= 0) {
                Fx.explosion.at(x, y);
                kill();
            } else {
                Fx.hitBulletSmall.at(x, y);
            }
        }

        @Override
        public void damage(float damage) {
        }

        @Override
        public void damage(Team source, float damage) {
        }

        @Override
        public void draw() {
            Draw.z(Layer.floor + 0.6f);

            Draw.color(hitsRemaining < maxDirectHits ? Color.valueOf("4a382b") : Color.valueOf("5c4636"));
            Fill.rect(x, y, 7.6f, 7.6f);

            Draw.color(Color.valueOf("261d17"));
            Fill.rect(x, y, 5.2f, 5.2f);

            if (hitsRemaining < maxDirectHits) {
                Draw.color(Color.valueOf("ff6b4a"), 0.8f);
                Lines.stroke(1f);
                Lines.line(x - 3f, y - 3f, x + 3f, y + 3f);
            }
            Draw.reset();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(hitsRemaining);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            hitsRemaining = read.i();
        }
    }
}
