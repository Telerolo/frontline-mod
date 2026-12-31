package frontline;

import arc.Events;
import arc.util.Log;
import frontline.content.ModBlocks;
import frontline.content.ModStatuses;
import frontline.content.ModTechTree;
import frontline.content.ModUnits;
import frontline.entities.LoSHelper;
import frontline.systems.MapSanitizer;
import frontline.systems.SpriteLoader;
import frontline.systems.VanillaOverride;
import frontline.world.TrenchBlock;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.mod.Mod;

public class FrontlineMod extends Mod {

    public FrontlineMod() {
        Events.on(EventType.WorldLoadEvent.class, e -> {
            LoSHelper.clearCache();
            MapSanitizer.sanitizeCurrentMap();
        });

        Events.run(EventType.Trigger.update, () -> {
            if (!Vars.state.isPlaying()) return;
            TrenchBlock.updateInfantryTrenches();
        });
    }

    @Override
    public void loadContent() {
        Log.info("[Frontline] Загрузка контента...");
        ModStatuses.load();
        ModBlocks.load();
        ModUnits.load();
    }

    @Override
    public void init() {
        Log.info("[Frontline] Применение переопределений ванилы...");
        VanillaOverride.apply();
        SpriteLoader.init();
        ModTechTree.apply();
    }
}
