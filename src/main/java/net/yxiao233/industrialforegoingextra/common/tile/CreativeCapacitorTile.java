package net.yxiao233.industrialforegoingextra.common.tile;

import com.buuz135.industrial.block.tile.IndustrialGeneratorTile;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import org.jetbrains.annotations.NotNull;

public class CreativeCapacitorTile extends IndustrialGeneratorTile<CreativeCapacitorTile> {
    @Save
    private SidedInventoryComponent<CreativeCapacitorTile> chargingSlot;
    private final int MAX_INT_VALUE = Integer.MAX_VALUE;
    public CreativeCapacitorTile(BlockPos blockPos, BlockState blockState) {
        super(IFEBlocks.CREATIVE_CAPACITOR, blockPos, blockState);
        this.addInventory(this.chargingSlot = (SidedInventoryComponent<CreativeCapacitorTile>)(new SidedInventoryComponent<CreativeCapacitorTile>("charging", 80, 40, 1, 0))
                .setColor(DyeColor.BLUE)
                .setSlotLimit(1)
                .setInputFilter((stack, integer) -> {
                    return ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM) != null;
                })
        );
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state, CreativeCapacitorTile blockEntity) {
        super.serverTick(level,pos,state,blockEntity);
        if (!this.chargingSlot.getStackInSlot(0).isEmpty()) {
            var energyStorage = ItemAccess.forHandlerIndex(this.chargingSlot, 0).getCapability(Capabilities.Energy.ITEM);
            if (energyStorage != null) {
                try (var tx = Transaction.openRoot()) {
                    EnergyHandlerUtil.move(getEnergyStorage(), energyStorage, getExtractingEnergy(), tx);
                    tx.commit();
                }
            }
        }
    }

    @Override
    public int consumeFuel() {
        return MAX_INT_VALUE;
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public int getEnergyProducedEveryTick() {
        if(this.getEnergyStorage().getEnergyStored() == MAX_INT_VALUE){
            return MAX_INT_VALUE;
        }else {
            return this.getEnergyStorage().getMaxEnergyStored() - this.getEnergyStorage().getEnergyStored();
        }
    }

    @Override
    public ProgressBarComponent<CreativeCapacitorTile> getProgressBar() {
        return new ProgressBarComponent<CreativeCapacitorTile>(30,20,0,15)
                .setComponentHarness(this)
                .setBarDirection(ProgressBarComponent.BarDirection.VERTICAL_UP)
                .setColor(DyeColor.CYAN);
    }

    @Override
    public int getEnergyCapacity() {
        return MAX_INT_VALUE;
    }

    @Override
    public int getExtractingEnergy() {
        return MAX_INT_VALUE;
    }

    @NotNull
    @Override
    public CreativeCapacitorTile getSelf() {
        return this;
    }
}
