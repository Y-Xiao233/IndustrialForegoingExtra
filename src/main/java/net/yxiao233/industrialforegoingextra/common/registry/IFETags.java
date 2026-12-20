package net.yxiao233.industrialforegoingextra.common.registry;

import com.hrznstudio.titanium.util.TagUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;

public class IFETags {
    public static class Blocks{
        public static final TagKey<Block> MACHINE_FRAME_ULTIMATE = TagUtil.getBlockTag(Identifier.parse("industrialforegoingextra:machine_frame/ultimate"));
        private static TagKey<Block> createTag(String name){
            return BlockTags.create(Identifier.fromNamespaceAndPath(IndustrialForegoingExtra.MODID,name));
        }
    }
    public static class Items{
        public static final TagKey<Item> GEARS_NETHERITE = TagUtil.getItemTag(Identifier.parse("c:gears/netherite"));
        public static final TagKey<Item> GEARS = TagUtil.getItemTag(Identifier.parse("c:gears"));
        public static final TagKey<Item> GEARS_SCULK = TagUtil.getItemTag(Identifier.parse("c:gears/sculk"));
        public static final TagKey<Item> MACHINE_FRAME_ULTIMATE = TagUtil.getItemTag(Identifier.parse("industrialforegoingextra:machine_frame/ultimate"));
        public static final TagKey<Item> WRENCH = TagUtil.getItemTag(Identifier.parse("c:wrench"));
        public static final TagKey<Item> DIAMOND = TagUtil.getItemTag(Identifier.parse("c:gems/diamond"));
        public static final TagKey<Item> ROTTEN_CROPS = TagUtil.getItemTag(Identifier.parse("c:crops/rotten"));

        private static TagKey<Item> createTag(String name){
            return ItemTags.create(Identifier.fromNamespaceAndPath(IndustrialForegoingExtra.MODID,name));
        }
    }
}
