package frontline.systems;

import java.util.Arrays;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.UnitTypes;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.units.Reconstructor;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumeItems;

import static mindustry.type.ItemStack.with;

public class VanillaOverride {

    public static void apply() {
        overrideGroundFactory();
        overrideReconstructors();
    }

    private static void overrideGroundFactory() {
        if (!(Blocks.groundFactory instanceof UnitFactory factory)) return;

        factory.plans.clear();

        factory.plans.add(new UnitFactory.UnitPlan(
            UnitTypes.dagger,
            60f * 2f,
            with(Items.copper, 15, Items.lead, 10)
        ));

        factory.plans.add(new UnitFactory.UnitPlan(
            UnitTypes.crawler,
            60f * 8f,
            with(Items.silicon, 45, Items.lead, 40)
        ));

        factory.plans.add(new UnitFactory.UnitPlan(
            UnitTypes.nova,
            60f * 6f,
            with(Items.silicon, 35, Items.lead, 30)
        ));

        factory.init();
    }

    private static void overrideReconstructors() {
        if (Blocks.additiveReconstructor instanceof Reconstructor t2) {
            t2.constructTime = 60f * 8f;
            replaceConsumeItems(t2, with(Items.silicon, 40, Items.graphite, 40));
        }

        if (Blocks.multiplicativeReconstructor instanceof Reconstructor t3) {
            t3.constructTime = 60f * 14f;
            replaceConsumeItems(t3, with(Items.titanium, 70, Items.silicon, 60));
        }

        if (Blocks.exponentialReconstructor instanceof Reconstructor t4) {
            t4.constructTime = 60f * 25f;
            replaceConsumeItems(t4, with(Items.plastanium, 120, Items.silicon, 100));
            for (int i = t4.upgrades.size - 1; i >= 0; i--) {
                UnitType from = t4.upgrades.get(i)[0];
                if (from == UnitTypes.fortress || from == UnitTypes.spiroct) {
                    t4.upgrades.remove(i);
                }
            }
        }

        if (Blocks.tetrativeReconstructor instanceof Reconstructor t5) {
            for (int i = t5.upgrades.size - 1; i >= 0; i--) {
                UnitType from = t5.upgrades.get(i)[0];
                if (from == UnitTypes.scepter || from == UnitTypes.arkyid || from == UnitTypes.vela) {
                    t5.upgrades.remove(i);
                }
            }
        }
    }

    private static void replaceConsumeItems(Block block, ItemStack[] newItems) {
        ConsumeItems replacement = new ConsumeItems(newItems);
        for (int i = 0; i < block.consumers.length; i++) {
            if (block.consumers[i] instanceof ConsumeItems) block.consumers[i] = replacement;
        }
        for (int i = 0; i < block.nonOptionalConsumers.length; i++) {
            if (block.nonOptionalConsumers[i] instanceof ConsumeItems) block.nonOptionalConsumers[i] = replacement;
        }
        for (int i = 0; i < block.updateConsumers.length; i++) {
            if (block.updateConsumers[i] instanceof ConsumeItems) block.updateConsumers[i] = replacement;
        }
        if (block.itemFilter != null) {
            Arrays.fill(block.itemFilter, false);
            for (ItemStack stack : newItems) {
                if (stack.item.id < block.itemFilter.length) {
                    block.itemFilter[stack.item.id] = true;
                }
            }
        }
    }
}
