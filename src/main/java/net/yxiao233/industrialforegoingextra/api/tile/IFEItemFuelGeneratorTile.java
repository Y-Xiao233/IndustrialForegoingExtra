package net.yxiao233.industrialforegoingextra.api.tile;

import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import com.hrznstudio.titanium.module.BlockWithTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;

public abstract class IFEItemFuelGeneratorTile<T extends IFEItemFuelGeneratorTile<T>> extends IFEIndustrialGeneratorTile<T> {
    public int getPowerPerTick;
    public int getExtractionRate;
    public int getMaxProgress;
    public int getMaxStoredPower;
    @Save
    public SidedInventoryComponent<T> input;
    public IFEItemFuelGeneratorTile(BlockWithTile blockWithTile, BlockPos blockPos, BlockState blockState) {
        super(blockWithTile, blockPos, blockState);
        init();
    }

    public abstract SlotElements getSlotElements();
    public abstract Class<?> getGeneratorConfigClass();
    public abstract ItemStack getConsumeFuel();

    public void init(){
        SlotElements elements = getSlotElements();
        this.addInventory(this.input = (SidedInventoryComponent<T>) new SidedInventoryComponent<T>(elements.getId(), elements.getXPos(), elements.getYPos(), elements.getSize(), elements.getPosition())
                .setColor(elements.getColor())
                .setRange(elements.getRange()[0],elements.getRange()[1])
                .setOutputFilter(elements.getOutputFilter())
                .setInputFilter(elements.getInputFilter())
                .setComponentHarness(this.getSelf()));

        int powerPerTick,extractionRate,maxProgress,maxStoredPower;
        try {
            Class<?> clazz = getGeneratorConfigClass();
            Field field1 = clazz.getField("powerPerTick");
            Field field2 = clazz.getField("extractionRate");
            Field field3 = clazz.getField("maxProgress");
            Field field4 = clazz.getField("maxStoredPower");
            powerPerTick = field1.getInt(field1.getName());
            extractionRate = field2.getInt(field2.getName());
            maxProgress = field3.getInt(field3.getName());
            maxStoredPower = field4.getInt(field4.getName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        this.getPowerPerTick = powerPerTick;
        this.getExtractionRate = extractionRate;
        this.getMaxProgress = maxProgress;
        this.getMaxStoredPower = maxStoredPower;
    }

    @Override
    public int consumeFuel() {
        ItemStack stack = getConsumeFuel();
        if(stack == null || stack == ItemStack.EMPTY){
            return 0;
        }
        if(input.getStackInSlot(0).is(stack.getItem()) && input.getStackInSlot(0).getCount() >= stack.getCount()){
            ItemStackUtils.extractForced(input, 0, stack.getCount());
            return this.getMaxProgress;
        }
        return 0;
    }

    @Override
    public boolean canStart() {
        return input.getStackInSlot(0).getCount() >= getConsumeFuel().getCount() && this.getEnergyStorage().getEnergyStored() < this.getEnergyStorage().getMaxEnergyStored();
    }

    @Override
    public int getEnergyProducedEveryTick() {
        int powerPerTick;
        try {
            Class<?> clazz = getGeneratorConfigClass();
            Field field4 = clazz.getField("powerPerTick");
            powerPerTick = field4.getInt(field4.getName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return powerPerTick;
    }

    @Override
    public ProgressBarComponent<T> getProgressBar() {
        return new ProgressBarComponent<T>(30,20,0,15)
                .setComponentHarness(this.getSelf())
                .setBarDirection(ProgressBarComponent.BarDirection.VERTICAL_UP)
                .setColor(DyeColor.CYAN);
    }

    @Override
    public int getEnergyCapacity() {
        int maxStoredPower;
        try {
            Class<?> clazz = getGeneratorConfigClass();
            Field field4 = clazz.getField("maxStoredPower");
            maxStoredPower = field4.getInt(field4.getName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return maxStoredPower;
    }

    @Override
    public int getExtractingEnergy() {
        int extractionRate;
        try {
            Class<?> clazz = getGeneratorConfigClass();
            Field field4 = clazz.getField("extractionRate");
            extractionRate = field4.getInt(field4.getName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return extractionRate;
    }
}
