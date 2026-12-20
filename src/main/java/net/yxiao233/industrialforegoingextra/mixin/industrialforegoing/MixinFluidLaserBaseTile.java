package net.yxiao233.industrialforegoingextra.mixin.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.FluidLaserBaseTile;
import com.buuz135.industrial.block.resourceproduction.tile.ILaserBase;
import com.buuz135.industrial.block.tile.IndustrialMachineTile;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.recipe.LaserDrillFluidRecipe;
import com.buuz135.industrial.recipe.LaserDrillRarity;
import com.buuz135.industrial.recipe.data.EntityData;
import com.buuz135.industrial.utils.FluidUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.fluid.SidedFluidTankComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.hrznstudio.titanium.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.yxiao233.industrialforegoingextra.api.block.ISimulatedMachine;
import net.yxiao233.industrialforegoingextra.api.data.ISimulatedCard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(FluidLaserBaseTile.class)
public abstract class MixinFluidLaserBaseTile  extends IndustrialMachineTile<FluidLaserBaseTile> implements ILaserBase<FluidLaserBaseTile>, ISimulatedMachine<FluidLaserBaseTile> {
    @Shadow private SidedInventoryComponent<FluidLaserBaseTile> catalyst;
    @Shadow private int miningDepth;
    @Shadow private SidedFluidTankComponent<FluidLaserBaseTile> output;
    @Unique
    @Save
    private SidedInventoryComponent<FluidLaserBaseTile> ifs$simulated;

    public MixinFluidLaserBaseTile(BlockWithTile basicTileBlock, BlockPos blockPos, BlockState blockState) {
        super(basicTileBlock, blockPos, blockState);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onTileInit(BlockPos blockPos, BlockState blockState, CallbackInfo ci){
        addInventory(this.ifs$simulated = (SidedInventoryComponent<FluidLaserBaseTile>) simulatedInventory(9,5,  2).create().setComponentHarness(this.getSelf()));
    }

    /**
     * @author Y_Xiao233
     * @reason mixin
     */
    @Overwrite
    @SuppressWarnings("deprecation")
    private void onWork() {
        if(this.level == null){
            return;
        }
        ItemStack catalystStack = catalyst.getStackInSlot(0);
        if (catalystStack.isEmpty()) {
            return;
        }

        VoxelShape box = Shapes.box(-1, 0, -1, 2, 3, 2).move(this.worldPosition.getX(), this.worldPosition.getY() - 1, this.worldPosition.getZ());

        Holder<Biome> biome = this.level.getBiome(this.worldPosition);

        for (LaserDrillFluidRecipe recipe : RecipeUtil.getRecipes(this.level, ModuleCore.LASER_DRILL_FLUID_TYPE.get())) {
            if (!recipe.catalyst.test(catalystStack)) {
                continue;
            }

            if (LaserDrillRarity.getValidRarity(this.level, recipe.rarity, this.level.dimensionType(), biome, this.miningDepth) == null) {
                continue;
            }

            var result = FluidUtils.ingredientStacks(recipe.output)[0];
            if (FluidUtils.insertForced(output, result, true) != result.getAmount()) continue;

            if (recipe.entityData.isPresent()) {
                var entityData = recipe.entityData.get();
//                if(ModList.get().isLoaded("ars_nouveau")){
//                    LivingEntity entityInMobJar = ArsNouveauCompact.getMobJarEntity(this.level,this.worldPosition);
//                    if(entityInMobJar != null){
//                        CompoundTag data = new CompoundTag();
//                        entityInMobJar.saveWithoutId(data);
//                        if(recipe.entityData.get().getEntity().test(entityInMobJar) && NbtUtils.compareNbt(recipe.entityData.get().getData(), data, true)){
//                            FluidUtils.insertForced(output, result, false);
//                            return;
//                        }
//                    }
//                }

                List<LivingEntity> entities = this.level.getEntitiesOfClass(LivingEntity.class, box.bounds(), entity -> entity.getHealth() > 5 && entityData.getEntity().test(entity));

                for (var candidate : entities) {
                    if (!entityData.getData().isEmpty()) {
                        CompoundTag data = EntityData.save(candidate);
                        if (!NbtUtils.compareNbt(recipe.entityData.get().getData(), data, true)) {
                            continue;
                        }
                    }

                    if (FluidUtils.insertForced(output, result, false) == result.getAmount()) {
                        candidate.hurt(candidate.damageSources().generic(), 5);
                    }
                    return;
                }
            } else {
                FluidStack fluidStack = new FluidStack(recipe.output.ingredient().fluids().getFirst().value(),recipe.output.amount());
                FluidUtils.insertForced(output, result, false);

                ItemStack card = this.ifs$simulated.getStackInSlot(0);
                if(!card.isEmpty() && card.getItem() instanceof ISimulatedCard simulatedCard){
                    if(simulatedCard.isDataEmpty(card)){
                        simulatedCard.createFluidData(level,card,fluidStack);
                        this.ifs$simulated.setStackInSlot(0, card);
                    }else if(simulatedCard.is(card,"fluid")){
                        simulatedCard.updateFluidData(level,card,fluidStack,1);
                        this.ifs$simulated.setStackInSlot(0, card);
                    }
                }
                return;
            }
        }
    }

    @Override
    public SidedInventoryComponent<FluidLaserBaseTile> industrialForegoingExtra$getSimulatedInventory() {
        return ifs$simulated;
    }
}
