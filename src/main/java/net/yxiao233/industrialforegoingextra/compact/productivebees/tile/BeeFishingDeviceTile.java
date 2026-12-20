package net.yxiao233.industrialforegoingextra.compact.productivebees.tile;

import com.buuz135.industrial.block.tile.IndustrialProcessingTile;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.energy.EnergyStorageComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import org.jetbrains.annotations.NotNull;

public class BeeFishingDeviceTile extends IndustrialProcessingTile<BeeFishingDeviceTile> {
    @Save
    private final SidedInventoryComponent<BeeFishingDeviceTile> input;
    @Save
    private final SidedInventoryComponent<BeeFishingDeviceTile> output;
    public BeeFishingDeviceTile(BlockPos blockPos, BlockState blockState) {
        super(ModuleBeeRegistries.BEE_FISHING_DEVICE, 74, 41, blockPos, blockState);

        super.addInventory(this.input = (SidedInventoryComponent<BeeFishingDeviceTile>) new SidedInventoryComponent<BeeFishingDeviceTile>("input",52,40,1,0).setColor(DyeColor.GREEN)
                .setInputFilter((itemStack, integer) -> canInsert(itemStack))
                .setOutputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );

        super.addInventory(this.output = (SidedInventoryComponent<BeeFishingDeviceTile>) new SidedInventoryComponent<BeeFishingDeviceTile>("output",103,22,9,1).setColor(DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(0, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(1, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(2, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(3, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(4, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(5, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(6, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(7, DyeColor.LIGHT_BLUE)
                .setSlotToColorRender(8, DyeColor.LIGHT_BLUE)
                .setRange(3, 4)
                .setInputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );
    }

    public boolean canInsert(ItemStack stack){
        return stack.is(Items.FISHING_ROD);
    }

    @Override
    public boolean canIncrease() {
        if(!this.input.getStackInSlot(0).is(Items.FISHING_ROD)){
            return false;
        }
        boolean hasEmptySlot = false;
        for (int i = 0; i < this.output.getSlots(); i++) {
            hasEmptySlot = this.output.getStackInSlot(i).isEmpty();
            if(hasEmptySlot){
                break;
            }
        }
        return hasEmptySlot;
    }

    @Override
    public Runnable onFinish() {
        return () ->{
            ItemStack output = ProductiveBeesHelper.getBeeFishingRecipeOutput(level);
            if(output != null){
                ItemStackUtils.insertForced(this.output,output,false);
                ItemStackUtils.extractForced(this.input, 0, 1);
            }
        };
    }

    @Override
    protected int getTickPower() {
        return 10000;
    }

    @Override
    protected @NotNull EnergyStorageComponent<BeeFishingDeviceTile> createEnergyStorage() {
        return new EnergyStorageComponent<>(10000000, 4, 14);
    }

    @Override
    public @NotNull BeeFishingDeviceTile getSelf() {
        return this;
    }
}
