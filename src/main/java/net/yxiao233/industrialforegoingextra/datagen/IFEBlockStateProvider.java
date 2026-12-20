package net.yxiao233.industrialforegoingextra.datagen;

import com.hrznstudio.titanium.block.RotatableBlock;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;

import java.util.List;

final class IFEBlockStateProvider {
    private IFEBlockStateProvider() {}

    static void generate(BlockModelGenerators models) {
        register(models, IFEBlocks.DEAD_DRAGON_EGG.get());
        register(models, IFEBlocks.ULTIMATE_MACHINE_FRAME.get());
        register(models, IFEBlocks.DRAGON_STAR_BLOCK.get());
        register(models, IFEBlocks.INFUSER.getBlock());
        register(models, IFEBlocks.CREATIVE_CAPACITOR.getBlock());
        register(models, IFEBlocks.ARCANE_DRAGON_EGG_FORGING.getBlock());
        register(models, IFEBlocks.SAUCEPAN.getBlock());
        register(models, IFEBlocks.FERMENTER.getBlock());
        register(models, IFEBlocks.DRAGON_GENERATOR.getBlock());
        register(models, IFEBlocks.FLUID_CRAFTING_TABLE.getBlock());
        register(models, IFEBlocks.SIMULATED_MOB_CRUSHER.getBlock());
        register(models, IFEBlocks.SIMULATED_MOB_DUPLICATOR.getBlock());
        register(models, IFEBlocks.SIMULATED_ORE_LASER_BASE.getBlock());
        register(models, IFEBlocks.SIMULATED_FLUID_LASER_BASE.getBlock());

        Block chamber = IFEBlocks.BIG_DISSOLUTION_CHAMBER.getBlock();
        fourWay(models, chamber);
        models.registerSimpleItemModel(chamber, BuiltInRegistries.BLOCK.getKey(chamber).withPrefix("item/"));

        if (ModuleBeeRegistries.BEE_CONVERTER != null) {
            for (Block block : List.of(ModuleBeeRegistries.BEE_CONVERTER.getBlock(), ModuleBeeRegistries.BEE_FISHING_DEVICE.getBlock(),
                    ModuleBeeRegistries.BEE_SPAWNER.getBlock(), ModuleBeeRegistries.BREEDING_CHAMBER.getBlock())) {
                fourWay(models, block);
                register(models, block);
            }
        }
    }

    private static void register(BlockModelGenerators models, Block block) {
        models.registerSimpleItemModel(block, BuiltInRegistries.BLOCK.getKey(block).withPrefix("block/"));
    }

    private static void fourWay(BlockModelGenerators models, Block block) {
        var variant = BlockModelGenerators.plainVariant(BuiltInRegistries.BLOCK.getKey(block).withPrefix("block/"));
        models.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, variant)
                .with(PropertyDispatch.modify(RotatableBlock.FACING_HORIZONTAL)
                        .select(Direction.NORTH, BlockModelGenerators.NOP)
                        .select(Direction.EAST, BlockModelGenerators.Y_ROT_90)
                        .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180)
                        .select(Direction.WEST, BlockModelGenerators.Y_ROT_270)));
    }
}
