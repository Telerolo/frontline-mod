package frontline.content;

import arc.struct.Seq;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.TechTree;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.BaseTurret;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.meta.BuildVisibility;

public class ModTechTree {

    public static void apply() {
        for (Block block : Vars.content.blocks()) {
            if (block instanceof BaseTurret bt && block != ModBlocks.mannedDuo) {
                bt.buildVisibility = BuildVisibility.hidden;
                bt.range = 0f;
                if (bt instanceof Turret turret) {
                    turret.targetGround = false;
                    turret.targetAir = false;
                }
                detachFromTechTree(bt);
            }
        }

        attachNode(Blocks.copperWall, ModBlocks.trenchBlueprint);
        attachNode(Blocks.coreShard, ModBlocks.mannedDuo);
    }

    private static void detachFromTechTree(Block block) {
        Seq<TechTree.TechNode> toRemove = new Seq<>();
        for (TechTree.TechNode node : TechTree.all) {
            if (node.content == block) {
                if (node.parent != null) {
                    node.parent.children.remove(node);
                }
                toRemove.add(node);
            }
        }
        TechTree.all.removeAll(toRemove);
    }

    private static void attachNode(Block parentContent, Block childContent) {
        TechTree.TechNode parent = TechTree.all.find(n -> n.content == parentContent);
        if (parent != null) {
            new TechTree.TechNode(parent, childContent, childContent.researchRequirements());
        }
    }
}
