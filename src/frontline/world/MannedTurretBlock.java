package frontline.world;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import frontline.entities.LoSHelper;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Units;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.type.UnitType;
import mindustry.world.blocks.defense.turrets.ItemTurret;

public class MannedTurretBlock extends ItemTurret {

    public float boardRadius = 18f;
    public float ejectCooldownTime = 120f;

    public MannedTurretBlock(String name) {
        super(name);
        configurable = true;
    }

    public class MannedTurretBuild extends ItemTurretBuild {
        public @Nullable UnitType crewType = null;
        public float crewHealth = 0f;
        private float ejectCooldown = 0f;
        private float scanTimer = 0f;

        public boolean hasCrew() {
            return crewType != null;
        }

        @Override
        public void updateTile() {
            if (ejectCooldown > 0f) {
                ejectCooldown -= Time.delta;
            }

            if (!hasCrew() && ejectCooldown <= 0f) {
                scanTimer += Time.delta;
                if (scanTimer >= 12f) {
                    scanTimer = 0f;
                    tryBoardInfantry();
                }
            }

            super.updateTile();
        }

        private void tryBoardInfantry() {
            Unit candidate = Units.closest(team, x, y, boardRadius,
                u -> LoSHelper.isInfantry(u) && !u.dead && !u.isPlayer());

            if (candidate != null) {
                crewType = candidate.type;
                crewHealth = candidate.health;
                candidate.remove();
                Fx.unitSpawn.at(x, y);
            }
        }

        public void ejectCrew() {
            if (!hasCrew()) return;

            Unit spawned = crewType.spawn(team, x, y - size * Vars.tilesize * 0.7f);
            if (spawned != null && crewHealth > 0f) {
                spawned.health = Math.min(crewHealth, spawned.maxHealth);
            }
            crewType = null;
            crewHealth = 0f;
            ejectCooldown = ejectCooldownTime;
        }

        @Override
        public boolean configTapped() {
            if (hasCrew()) {
                ejectCrew();
            }
            return false;
        }

        @Override
        protected void updateShooting() {
            if (!hasCrew()) return;
            super.updateShooting();
        }

        @Override
        protected void findTarget() {
            if (!hasCrew()) {
                target = null;
                return;
            }
            super.findTarget();
        }

        @Override
        public void onDestroyed() {
            crewType = null;
            super.onDestroyed();
        }

        @Override
        public void draw() {
            super.draw();

            Draw.z(Layer.turret + 1f);
            Draw.color(hasCrew() ? Color.valueOf("73d188") : Color.valueOf("e55454"));
            Fill.circle(x + size * 2.5f, y + size * 2.5f, 1.8f);
            Draw.reset();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.s(crewType == null ? -1 : crewType.id);
            write.f(crewHealth);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            short id = read.s();
            crewType = id == -1 ? null : Vars.content.unit(id);
            crewHealth = read.f();
        }
    }
}
