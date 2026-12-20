package net.yxiao233.industrialforegoingextra.common.tile;

import com.buuz135.industrial.utils.ItemStackUtils;
import com.buuz135.industrial.block.tile.IndustrialWorkingTile;
import com.buuz135.industrial.module.ModuleCore;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.api.IFactory;
import com.hrznstudio.titanium.client.screen.addon.ProgressBarScreenAddon;
import com.hrznstudio.titanium.component.bundle.LockableInventoryBundle;
import com.hrznstudio.titanium.component.energy.EnergyStorageComponent;
import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.fluid.SidedFluidTankComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.component.progress.ProgressBarComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.yxiao233.industrialforegoingextra.common.config.machine.FermenterConfig;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import net.yxiao233.industrialforegoingextra.common.registry.IFETags;
import net.yxiao233.industrialforegoingextra.util.MachineTransfer;
import net.yxiao233.industrialforegoingextra.util.StackData;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FermenterTile extends IndustrialWorkingTile<FermenterTile> {
    public static List<TagKey<Item>> VALID = List.of(Tags.Items.CROPS, IFETags.Items.ROTTEN_CROPS);
    public static TagKey<Item> CATALYST = Tags.Items.MUSHROOMS;
    private final int getMaxProgress;
    private final int getPowerPerOperation;
    @Save
    private SidedFluidTankComponent<FermenterTile> sludge;
    @Save
    private SidedFluidTankComponent<FermenterTile> water;
    @Save
    private LockableInventoryBundle<FermenterTile> input;
    @Save
    private SidedInventoryComponent<FermenterTile> catalyst;
    @Save
    private ProgressBarComponent<FermenterTile> bar;

    @SuppressWarnings("unchecked")
    public FermenterTile(BlockPos blockPos, BlockState blockState) {
        super(IFEBlocks.FERMENTER, FermenterConfig.powerPerOperation, blockPos, blockState);

        this.addTank(this.water = (SidedFluidTankComponent<FermenterTile>)(new SidedFluidTankComponent<FermenterTile>("water", FermenterConfig.maxWaterTankStorage, 45, 20, 0) {
            @Override
            public boolean isValid(int index, FluidResource resource) {
                return resource.isEmpty() || resource.getFluid().equals(Fluids.WATER);
            }
        })
                .setColor(DyeColor.CYAN).setComponentHarness(this)
                .setTankAction(FluidTankComponent.Action.FILL)
        );

        this.addInventory(this.catalyst = (SidedInventoryComponent<FermenterTile>) new SidedInventoryComponent<FermenterTile>("catalyst",87,80,1,1).setColor(DyeColor.CYAN).setInputFilter((stack, integer) -> {
            return stack.is(CATALYST);
        }).setOutputFilter((stack, integer) -> {
            return false;
        }).setComponentHarness(this.getSelf()));
        this.addBundle(this.input = new LockableInventoryBundle<>(this, (new SidedInventoryComponent<FermenterTile>("input", 69, 22, 9, 2)).setColor(DyeColor.BLUE).setRange(3,3).setInputFilter((stack, integer) -> {
            return this.canInsert(integer, stack);
        }).setOutputFilter((stack, integer) -> {
            return false;
        }).setComponentHarness(this), 136, 84, false));
        this.addTank(this.sludge = (SidedFluidTankComponent<FermenterTile>)(new SidedFluidTankComponent<FermenterTile>("sludge", FermenterConfig.maxSludgeTankStorage, 128, 20, 3) {
            @Override
            public boolean isValid(int index, FluidResource resource) {
                return resource.isEmpty() || resource.getFluid().isSame(ModuleCore.SLUDGE.getSourceFluid().get());
            }
        }).setColor(DyeColor.PURPLE).setComponentHarness(this).setTankAction(FluidTankComponent.Action.DRAIN));
        this.addProgressBar(this.bar = (new ProgressBarComponent<FermenterTile>(150, 20, FermenterConfig.maxProgress) {

            public @NotNull List<IFactory<?>> getScreenAddons() {
                return Collections.singletonList(() -> {
                    return new ProgressBarScreenAddon<>(FermenterTile.this.bar.getPosX(), FermenterTile.this.bar.getPosY(), this) {
                        public List<Component> getTooltipLines() {
                            Component[] var10000 = new Component[1];
                            String var10003 = String.valueOf(ChatFormatting.GOLD);
                            var10000[0] = Component.literal(var10003 + Component.translatable("text.industrialforegoing.display.efficiency_2").getString() + String.valueOf(ChatFormatting.WHITE) + (int) ((double) FermenterTile.this.getEfficiency() / 9.0 * 100.0) + String.valueOf(ChatFormatting.DARK_AQUA) + "%");
                            return Arrays.asList(var10000);
                        }
                    };
                });
            }
        }).setColor(DyeColor.YELLOW).setCanIncrease((tileEntity) -> {
            return true;
        }).setOnTickWork(() -> {
            this.bar.setProgress((int)((double)this.getEfficiency() / 9.0 * 100.0));
        }).setCanReset((tileEntity) -> {
            return this.getEfficiency() != 9;
        }).setComponentHarness(this));

        this.getMaxProgress = FermenterConfig.maxProgress;
        this.getPowerPerOperation = FermenterConfig.powerPerOperation;
    }

    @Override
    public IndustrialWorkingTile<FermenterTile>.WorkAction work() {
        if (this.hasEnergy(this.getPowerPerOperation)) {
            int efficiency = this.getEfficiency();
            if (efficiency <= 0) {
                return new IndustrialWorkingTile<FermenterTile>.WorkAction(1.0F, 0);
            }
            if(catalyst.getStackInSlot(0).isEmpty()){
                return new WorkAction(1.0F,0);
            }

            int fluidAmount = ((efficiency - 1) * 40 + 93) * efficiency + 2;
            if (this.water.getFluidAmount() >= fluidAmount && this.sludge.getCapacity() - this.sludge.getFluidAmount() >= fluidAmount) {
                MachineTransfer.drain(this.water, fluidAmount, false);
                MachineTransfer.fill(this.sludge, new FluidStack(ModuleCore.SLUDGE.getSourceFluid().get(), fluidAmount), false);

                for(int i = 0; i < this.input.getInventory().getSlots(); ++i) {
                    ItemStackUtils.extractForced(this.input.getInventory(), i, 1);
                }

                return new IndustrialWorkingTile<FermenterTile>.WorkAction(1.0F, this.getPowerPerOperation);
            }
        }

        return new IndustrialWorkingTile<FermenterTile>.WorkAction(1.0F, 0);
    }

    @NotNull
    @Override
    public FermenterTile getSelf() {
        return this;
    }

    private boolean canInsert(int slot, ItemStack stack) {
        int foundSlot = -1;

        for(int i = 0; i < this.input.getInventory().getSlots(); ++i) {
            if (ItemStack.isSameItem(this.input.getInventory().getStackInSlot(i), stack)) {
                foundSlot = i;
            }
        }

        for(TagKey<Item> itemTag : List.copyOf(VALID)) {
            if (stack.is(itemTag) && (foundSlot == -1 || this.input.getInventory().getStackInSlot(foundSlot).getCount() + stack.getCount() <= this.input.getInventory().getStackInSlot(foundSlot).getMaxStackSize() && slot == foundSlot)) {
                return true;
            }
        }
        return false;
    }

    private int getEfficiency() {
        int slots = 0;

        for(int i = 0; i < this.input.getInventory().getSlots(); ++i) {
            if (!this.input.getInventory().getStackInSlot(i).isEmpty()) {
                if(this.input.getInventory().getStackInSlot(i).is(IFETags.Items.ROTTEN_CROPS)){
                    slots += 4;
                }
                ++slots;
            }
        }

        return slots;
    }

    @Override
    protected @NotNull EnergyStorageComponent<FermenterTile> createEnergyStorage() {
        return new EnergyStorageComponent<>(FermenterConfig.maxStoredPower, 10, 20);
    }

    @Override
    public int getMaxProgress() {
        return this.getMaxProgress;
    }

    @Override
    public void loadSettings(Player player, CompoundTag tag) {
        if (tag.contains("FE_locked")) {
            this.input.setLocked(tag.getBooleanOr("FE_locked", false));
        }

        if (tag.contains("FE_filter")) {
            CompoundTag filter = tag.getCompoundOrEmpty("FE_filter");
            ItemStack[] slots = this.input.getFilter();
            for (int i = 0; i < slots.length; i++) {
                slots[i] = StackData.item(this.level.registryAccess(), filter.getCompoundOrEmpty(Integer.toString(i)));
            }
        }

        super.loadSettings(player, tag);
    }

    public void saveSettings(Player player, CompoundTag tag) {
        tag.putBoolean("FE_locked", this.input.isLocked());
        CompoundTag filterTag = new CompoundTag();

        for(int i = 0; i < this.input.getFilter().length; ++i) {
            filterTag.put("" + i, StackData.save(this.input.getFilter()[i], this.level.registryAccess()));
        }

        tag.put("FE_filter", filterTag);
        super.saveSettings(player, tag);
    }
}
