package frontline.entities;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import frontline.content.ModStatuses;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;

public class DeployAbility extends Ability {

    public float deployTime = 180f;
    public float moveThreshold = 0.08f;

    private float progress = 0f;
    private boolean deployed = false;

    public DeployAbility(float deployTime) {
        this.deployTime = deployTime;
    }

    @Override
    public void update(Unit unit) {
        boolean moving = unit.vel.len2() > moveThreshold * moveThreshold;

        if (moving) {
            progress = Math.max(0f, progress - Time.delta * 3f);
            deployed = false;
            unit.unapply(ModStatuses.deployed);
        } else {
            if (progress < deployTime) {
                progress = Math.min(deployTime, progress + Time.delta);
            }
            if (progress >= deployTime) {
                deployed = true;
                unit.apply(ModStatuses.deployed, 10f);
            }
        }
    }

    @Override
    public void draw(Unit unit) {
        if (progress <= 0f) return;

        Draw.z(Layer.groundUnit - 0.1f);
        float radius = unit.hitSize + 3f;

        if (!deployed) {
            float frac = Mathf.clamp(progress / deployTime);
            Draw.color(Pal.accent, 0.75f);
            Lines.stroke(1.5f);
            Lines.arc(unit.x, unit.y, radius, frac, 90f);
        } else {
            Draw.color(Color.valueOf("73d188"), 0.85f);
            Lines.stroke(1.5f);
            Lines.poly(unit.x, unit.y, 4, radius, 45f);
        }
        Draw.reset();
    }

    @Override
    public String localized() {
        return "Развёртывание на позиции";
    }
}
