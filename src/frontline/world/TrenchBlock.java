package frontline.world;
import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;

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

    
    public TextureRegion[] trenchRegions = new TextureRegion[6];

    @Override
    public void load() {
        super.load();
        for (int i = 0; i < 6; i++) {
            trenchRegions[i] = Core.atlas.find("frontline-mod-trench-" + i, region);
        }
    }

    public class TrenchBuild extends Building {
        @Override
        public void draw() {
            boolean r = tile.nearby(0) != null && tile.nearby(0).block() instanceof TrenchBlock;
            boolean u = tile.nearby(1) != null && tile.nearby(1).block() instanceof TrenchBlock;
            boolean l = tile.nearby(2) != null && tile.nearby(2).block() instanceof TrenchBlock;
            boolean d = tile.nearby(3) != null && tile.nearby(3).block() instanceof TrenchBlock;

            int count = (u ? 1 : 0) + (r ? 1 : 0) + (d ? 1 : 0) + (l ? 1 : 0);
            int idx = 0;
            float rot = 0f;

            if (count == 0) {
                idx = 0; rot = 0f;
            } else if (count == 1) {
                idx = 1;
                if (u) rot = 0f;
                else if (l) rot = 90f;
                else if (d) rot = 180f;
                else rot = 270f;
            } else if (count == 2) {
                if (u && d) { idx = 2; rot = 0f; }
                else if (l && r) { idx = 2; rot = 90f; }
                else {
                    idx = 3;
                    if (u && r) rot = 0f;
                    else if (u && l) rot = 90f;
                    else if (d && l) rot = 180f;
                    else rot = 270f;
                }
            } else if (count == 3) {
                idx = 4;
                if (!l) rot = 0f;
                else if (!d) rot = 90f;
                else if (!r) rot = 180f;
                else rot = 270f;
            } else {
                idx = 5; rot = 0f;
            }

            Draw.rect(trenchRegions[idx], x, y, rot);
        }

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
