package frontline.content;

import arc.graphics.Color;
import mindustry.type.StatusEffect;

public class ModStatuses {
    public static StatusEffect inTrench;
    public static StatusEffect trenchEntrySlow;
    public static StatusEffect deployed;

    public static void load() {
        inTrench = new StatusEffect("in-trench") {{
            color = Color.valueOf("a68b6b");
            healthMultiplier = 2.0f;
            speedMultiplier = 1.0f;
            show = true;
        }};

        trenchEntrySlow = new StatusEffect("trench-entry-slow") {{
            color = Color.valueOf("7d6852");
            speedMultiplier = 0.45f;
            show = false;
        }};

        deployed = new StatusEffect("artillery-deployed") {{
            color = Color.valueOf("73d188");
            speedMultiplier = 1.0f;
            show = true;
        }};
    }
}
