package frontline.entities;

import arc.math.geom.Geometry;
import arc.struct.IntMap;
import arc.struct.ObjectSet;
import arc.util.Nullable;
import arc.util.Time;
import mindustry.Vars;
import mindustry.content.UnitTypes;
import mindustry.core.World;
import mindustry.gen.Building;
import mindustry.gen.Entityc;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.Tile;

public class LoSHelper {

    public static final float CACHE_TICKS = 10f;

    public static final ObjectSet<UnitType> infantryTypes = new ObjectSet<>();
    public static final ObjectSet<UnitType> vehicleTypes = new ObjectSet<>();

    private static final IntMap<CacheEntry> losCache = new IntMap<>();

    private static class CacheEntry {
        int targetId;
        float expireTime;
        boolean visible;
    }

    public static void initDefaultRoles() {
        infantryTypes.clear();
        vehicleTypes.clear();

        infantryTypes.add(UnitTypes.dagger);
        infantryTypes.add(UnitTypes.mace);
        infantryTypes.add(UnitTypes.fortress);

        vehicleTypes.add(UnitTypes.crawler);
        vehicleTypes.add(UnitTypes.atrax);
        vehicleTypes.add(UnitTypes.spiroct);
        vehicleTypes.add(UnitTypes.nova);
        vehicleTypes.add(UnitTypes.pulsar);
        vehicleTypes.add(UnitTypes.quasar);
        vehicleTypes.add(UnitTypes.vela);
    }

    public static boolean isInfantry(@Nullable Unit unit) {
        return unit != null && infantryTypes.contains(unit.type);
    }

    public static boolean isVehicle(@Nullable Unit unit) {
        return unit != null && vehicleTypes.contains(unit.type);
    }

    public static void clearCache() {
        losCache.clear();
    }

    public static boolean isOpaqueTile(@Nullable Tile tile, @Nullable Building ignoreBuilding) {
        if (tile == null) return true;
        if (ignoreBuilding != null && tile.build == ignoreBuilding) return false;
        if (tile.build != null) {
            return tile.build.block.solid;
        }
        return tile.block().solid;
    }

    public static boolean hasLineOfSight(float x1, float y1, float x2, float y2, @Nullable Building ignoreTargetBuilding) {
        int tx1 = World.toTile(x1);
        int ty1 = World.toTile(y1);
        int tx2 = World.toTile(x2);
        int ty2 = World.toTile(y2);

        if (tx1 == tx2 && ty1 == ty2) return true;

        boolean blocked = Geometry.raycast(tx1, ty1, tx2, ty2, (x, y) -> {
            if ((x == tx1 && y == ty1) || (x == tx2 && y == ty2)) return false;
            return isOpaqueTile(Vars.world.tile(x, y), ignoreTargetBuilding);
        });

        return !blocked;
    }

    public static boolean hasLineOfSight(Unit shooter, Teamc target) {
        if (shooter == null || target == null) return false;
        Building targetBuild = target instanceof Building b ? b : null;
        return hasLineOfSight(shooter.x, shooter.y, target.x(), target.y(), targetBuild);
    }

    public static boolean hasCachedLoS(Unit shooter, Teamc target) {
        if (shooter == null || target == null) return false;

        int targetId = target.id();
        CacheEntry entry = losCache.get(shooter.id);

        if (entry != null && entry.targetId == targetId && Time.time < entry.expireTime) {
            return entry.visible;
        }

        boolean visible = hasLineOfSight(shooter, target);
        if (entry == null) {
            entry = new CacheEntry();
            losCache.put(shooter.id, entry);
        }
        entry.targetId = targetId;
        entry.visible = visible;
        entry.expireTime = Time.time + CACHE_TICKS;
        return visible;
    }
}
