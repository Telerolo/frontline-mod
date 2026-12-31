package frontline.world;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import frontline.content.ModBlocks;
import frontline.entities.LoSHelper;
import mindustry.content.Fx;
import mindustry.entities.Units;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.world.Block;

public class TrenchBlueprintBlock extends Block {

    public float digTime = 180f;
    public float digRadius = 18f;

    public TrenchBlueprintBlock(String name) {
        super(name);
        size = 1;
        solid = false;
        underBullets = true;
        destructible = true;
        targetable = false;
        update = true;
        rebuildable = false;
        canOverdrive = false;
        buildCostMultiplier = 0.05f;
    }

    public class TrenchBlueprintBuild extends Building {
        public float digProgress = 0f;
        private int activeDiggers = 0;

        @Override
        public void updateTile() {
            activeDiggers = 0;
            Units.nearby(team, x, y, digRadius, u -> {
                if (LoSHelper.isInfantry(u) && !u.dead) {
                    activeDiggers++;
                }
            });

            if (activeDiggers > 0) {
                float speedMult = Math.min(activeDiggers, 3);
                digProgress += Time.delta * speedMult;

                if (digProgress >= digTime) {
                    Fx.placeBlock.at(x, y, size);
                    tile.setBlock(ModBlocks.trenchTile, team);
                }
            }
        }

        @Override
        public void draw() {
            Draw.z(Layer.floor + 0.5f);
            float frac = Mathf.clamp(digProgress / digTime);

            Draw.color(activeDiggers > 0 ? Pal.accent : Color.gray, 0.7f);
            Lines.stroke(1f);
            Lines.rect(x - 3.5f, y - 3.5f, 7f, 7f);

            if (frac > 0f) {
                Draw.color(Pal.accent, 0.9f);
                Lines.stroke(1.5f);
                Lines.line(x - 3f, y - 2.5f, x - 3f + 6f * frac, y - 2.5f);
            }
            Draw.reset();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.f(digProgress);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            digProgress = read.f();
        }
    }
}
