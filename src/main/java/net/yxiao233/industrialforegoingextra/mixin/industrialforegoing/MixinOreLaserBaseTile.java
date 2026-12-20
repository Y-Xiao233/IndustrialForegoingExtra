package net.yxiao233.industrialforegoingextra.mixin.industrialforegoing;

import com.buuz135.industrial.block.resourceproduction.tile.ILaserBase;
import com.buuz135.industrial.block.resourceproduction.tile.OreLaserBaseTile;
import com.buuz135.industrial.block.tile.IndustrialMachineTile;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.recipe.LaserDrillOreRecipe;
import com.buuz135.industrial.recipe.LaserDrillRarity;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.hrznstudio.titanium.util.RecipeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.yxiao233.industrialforegoingextra.api.block.ISimulatedMachine;
import net.yxiao233.industrialforegoingextra.api.data.ISimulatedCard;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Mixin(OreLaserBaseTile.class)
public abstract class MixinOreLaserBaseTile extends IndustrialMachineTile<OreLaserBaseTile> implements ILaserBase<OreLaserBaseTile>, ISimulatedMachine<OreLaserBaseTile> {
    @Shadow private SidedInventoryComponent<OreLaserBaseTile> output;

    @Shadow private int miningDepth;

    @Shadow public abstract @NotNull OreLaserBaseTile getSelf();

    @Shadow
    protected abstract Weighted<ItemStack> processRecipe(LaserDrillOreRecipe recipe, VoxelShape box);

    @Unique
    @Save
    private SidedInventoryComponent<OreLaserBaseTile> ifs$simulated;

    public MixinOreLaserBaseTile(BlockWithTile basicTileBlock, BlockPos blockPos, BlockState blockState) {
        super(basicTileBlock, blockPos, blockState);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onTileInit(BlockPos blockPos, BlockState blockState, CallbackInfo ci){
        addInventory(this.ifs$simulated = (SidedInventoryComponent<OreLaserBaseTile>) simulatedInventory(9,5,  2).create().setComponentHarness(this.getSelf()));
    }

    /**
     * @author Y_Xiao233
     * @reason mixin
     */
    @Overwrite
    private void onWork() {
        if (!ItemStackUtils.isInventoryFull(this.output)) {
            VoxelShape box = Shapes.box(-1, 0, -1, 2, 3, 2).move(this.worldPosition.getX(), this.worldPosition.getY() - 1, this.worldPosition.getZ());
            List<Weighted<ItemStack>> items = RecipeUtil.getRecipes(this.level,  ModuleCore.LASER_DRILL_TYPE.get()).stream()
                    .filter(laserDrillOreRecipe -> LaserDrillRarity.getValidRarity(this.level, laserDrillOreRecipe.rarity, this.level.dimensionType(), this.level.getBiome(this.worldPosition), this.miningDepth) != null)
                    .map(recipe -> processRecipe(recipe, box))
                    .filter(Objects::nonNull)
                    .toList();
            if (!items.isEmpty()) {
                ItemStack stack = WeightedList.of(items).getRandomOrThrow(this.level.getRandom());

                ItemStack card = this.ifs$simulated.getStackInSlot(0);
                if(!card.isEmpty() && card.getItem() instanceof ISimulatedCard simulatedCard){
                    if (simulatedCard.isDataEmpty(card)) {
                        simulatedCard.createOreData(level,card,stack);
                        this.ifs$simulated.setStackInSlot(0, card);
                    }else if(simulatedCard.is(card,"ore")){
                        simulatedCard.updateOreData(level,card,stack,1);
                        this.ifs$simulated.setStackInSlot(0, card);
                    }
                }

                ItemStackUtils.insertForced(output, stack, false);
            }
        }
    }

    public SidedInventoryComponent<OreLaserBaseTile> industrialForegoingExtra$getSimulatedInventory() {
        return ifs$simulated;
    }
}
