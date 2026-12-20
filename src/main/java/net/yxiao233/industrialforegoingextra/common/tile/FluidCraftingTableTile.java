package net.yxiao233.industrialforegoingextra.common.tile;

import com.buuz135.industrial.block.tile.IndustrialProcessingTile;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.api.IFactory;
import com.hrznstudio.titanium.api.client.AssetTypes;
import com.hrznstudio.titanium.api.client.IAsset;
import com.hrznstudio.titanium.api.client.IAssetType;
import com.hrznstudio.titanium.client.screen.addon.StateButtonAddon;
import com.hrznstudio.titanium.client.screen.addon.StateButtonInfo;
import com.hrznstudio.titanium.component.bundle.LockableInventoryBundle;
import com.hrznstudio.titanium.component.button.ButtonComponent;
import com.hrznstudio.titanium.component.energy.EnergyStorageComponent;
import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.fluid.SidedFluidTankComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.util.LangUtil;
import com.hrznstudio.titanium.util.RecipeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.yxiao233.industrialforegoingextra.common.config.machine.FluidCraftingTableConfig;
import net.yxiao233.industrialforegoingextra.common.recipes.ShapedRecipe;
import net.yxiao233.industrialforegoingextra.common.recipes.ShapelessRecipe;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import net.yxiao233.industrialforegoingextra.common.registry.IFERecipes;
import net.yxiao233.industrialforegoingextra.util.MachineTransfer;
import net.yxiao233.industrialforegoingextra.util.StackData;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class FluidCraftingTableTile extends IndustrialProcessingTile<FluidCraftingTableTile> {
    @Save
    public LockableInventoryBundle<FluidCraftingTableTile> inputs;
    @Save
    public SidedFluidTankComponent<FluidCraftingTableTile> inputFluid;
    @Save
    private SidedInventoryComponent<FluidCraftingTableTile> output;
    public ShapedRecipe shapedRecipe;
    public ShapelessRecipe shapelessRecipe;
    public boolean shapedOnFinish;
    public boolean shapelessOnFinish;
    public FluidStack shapedFluidWillBeDrained;
    public FluidStack shapelessFluidWillBeDrained;
    public ShapedRecipe lastTimeShapedRecipe;
    public ShapelessRecipe lastTimeShapelessRecipe;
    private ButtonComponent buttonComponent1;
    private ButtonComponent buttonComponent2;
    @Save
    public boolean autoCraft = false;
    @Save
    public boolean isFluidRender = true;
    public FluidCraftingTableTile(BlockPos blockPos, BlockState blockState) {
        super(IFEBlocks.FLUID_CRAFTING_TABLE,102,41,blockPos,blockState);
        int slotSpacing = 22;

        this.addBundle(this.inputs = new LockableInventoryBundle<>(this,
                new SidedInventoryComponent<FluidCraftingTableTile>("input", 19 + slotSpacing, slotSpacing, 9, 0)
                        .setColor(DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(0, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(1, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(2, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(3, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(4, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(5, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(6, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(7, DyeColor.LIGHT_BLUE)
                        .setSlotToColorRender(8, DyeColor.LIGHT_BLUE)
                        .setRange(3, 3)
                        .setOutputFilter(((itemStack, integer) -> false))
                        .setOnSlotChanged((itemStack, integer) -> checkForRecipe())
                        .setSlotLimit(1)
                        .setInputFilter((itemStack, integer) -> this.output.getStackInSlot(0).isEmpty()),
                100, 64, false)
        );

        this.addInventory(this.output = (SidedInventoryComponent<FluidCraftingTableTile>) new SidedInventoryComponent<FluidCraftingTableTile>("ot", 129, 18+slotSpacing, 1,2)
                .setColor(DyeColor.ORANGE)
                .setRange(1, 1)
                .setInputFilter((stack, integer) -> false)
                .setComponentHarness(this));

        this.addTank(this.inputFluid = (SidedFluidTankComponent<FluidCraftingTableTile>) new SidedFluidTankComponent<FluidCraftingTableTile>("input_fluid", FluidCraftingTableConfig.maxInputTankSize,17,19,1)
                .setColor(DyeColor.LIME)
                .setTankType(FluidTankComponent.Type.NORMAL)
                .setComponentHarness(this)
                .setOnContentChange(this::checkForRecipe));

        this.addButton(this.buttonComponent1 = (new ButtonComponent(136, 84, 14, 14) {

            public @NotNull List<IFactory<?>> getScreenAddons() {
                return Collections.singletonList(() -> {
                    StateButtonInfo[] buttonInfo = new StateButtonInfo[2];
                    IAssetType<IAsset> asset = AssetTypes.BUTTON_SIDENESS_ENABLED;
                    String[] tip = new String[2];
                    ChatFormatting chatFormatting = ChatFormatting.GOLD;
                    tip[0] = chatFormatting + LangUtil.getString("tooltip.industrialforegoingextra.fluid_crafting_table.auto_craft", new Object[0]);
                    tip[1] = "tooltip.industrialforegoingextra.fluid_crafting_table.auto_craft_1";
                    buttonInfo[0] = new StateButtonInfo(0, asset, tip);
                    asset = AssetTypes.BUTTON_SIDENESS_DISABLED;
                    tip = new String[2];
                    tip[0] = chatFormatting + LangUtil.getString("tooltip.industrialforegoingextra.fluid_crafting_table.original", new Object[0]);
                    tip[1] = "tooltip.industrialforegoingextra.fluid_crafting_table.original_1";
                    buttonInfo[1] = new StateButtonInfo(1, asset, tip);
                    return new StateButtonAddon(this, buttonInfo) {
                        public int getState() {
                            return FluidCraftingTableTile.this.autoCraft ? 0 : 1;
                        }
                    };
                });
            }
        }).setPredicate((playerEntity, compoundNBT) -> {
            this.autoCraft = !this.autoCraft;
            this.markForUpdate();
        }).setId(2));

        this.addButton(this.buttonComponent2 = (new ButtonComponent(120, 84, 14, 14) {

            public @NotNull List<IFactory<?>> getScreenAddons() {
                return Collections.singletonList(() -> {
                    StateButtonInfo[] buttonInfo = new StateButtonInfo[2];
                    IAssetType<IAsset> asset = AssetTypes.BUTTON_SIDENESS_ENABLED;
                    String[] tip = new String[2];
                    ChatFormatting chatFormatting = ChatFormatting.GOLD;
                    tip[0] = chatFormatting + LangUtil.getString("tooltip.industrialforegoingextra.fluid_crafting_table.render_fluid", new Object[0]);
                    tip[1] = "tooltip.industrialforegoingextra.fluid_crafting_table.render_fluid_1";
                    buttonInfo[0] = new StateButtonInfo(0, asset, tip);
                    asset = AssetTypes.BUTTON_SIDENESS_DISABLED;
                    tip = new String[2];
                    tip[0] = chatFormatting + LangUtil.getString("tooltip.industrialforegoingextra.fluid_crafting_table.not_render_fluid", new Object[0]);
                    tip[1] = "tooltip.industrialforegoingextra.fluid_crafting_table.not_render_fluid_1";
                    buttonInfo[1] = new StateButtonInfo(1, asset, tip);
                    return new StateButtonAddon(this, buttonInfo) {
                        public int getState() {
                            return FluidCraftingTableTile.this.isFluidRender ? 0 : 1;
                        }
                    };
                });
            }
        }).setPredicate((playerEntity, compoundNBT) -> {
            this.isFluidRender = !this.isFluidRender;
            this.markForUpdate();
        }).setId(3));
    }

    @Override
    public boolean canIncrease() {
        if(shapedRecipe != null){
            if(this.autoCraft){
                return ItemStackUtils.insertForced(output,shapedRecipe.getOutputStack(),true).isEmpty();
            }else{
                return ItemStackUtils.insertForced(output,shapedRecipe.getOutputStack(),true).isEmpty() && !shapedOnFinish;
            }
        }else if(shapelessRecipe != null){
            if(this.autoCraft){
                return ItemStackUtils.insertForced(output,shapelessRecipe.getOutputStack(),true).isEmpty();
            }else{
                return ItemStackUtils.insertForced(output,shapelessRecipe.getOutputStack(),true).isEmpty() && !shapelessOnFinish;
            }
        }else{
            return false;
        }
    }

    private void checkForRecipe(){
        if(isServer()){
            if(shapelessRecipe != null && shapelessRecipe.matches(inputs.getInventory(),inputFluid)){
                return;
            }

            if(shapedRecipe != null && shapedRecipe.matches(inputs.getInventory(),inputFluid)){
                return;
            }

            shapelessRecipe = RecipeUtil.getRecipes(this.level, IFERecipes.SHAPELESS.asType()).stream().filter(recipe -> recipe.matches(inputs.getInventory(),inputFluid)).findFirst().orElse(null);

            if(shapelessRecipe == null){
                shapedRecipe = RecipeUtil.getRecipes(this.level, IFERecipes.SHAPED.asType()).stream().filter(recipe -> recipe.matches(inputs.getInventory(),inputFluid)).findFirst().orElse(null);
            }
        }
    }

    @Override
    public void serverTick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull FluidCraftingTableTile blockEntity) {
        super.serverTick(level, pos, state, blockEntity);
        if(!this.autoCraft){
            if(shapedOnFinish && (this.output.getStackInSlot(0).isEmpty() || this.output.getStackInSlot(0).getCount() < this.lastTimeShapedRecipe.getOutputStack().getCount())){
                for (int i = 0; i < inputs.getInventory().getSlots(); i++) {
                    ItemStackUtils.extractForced(inputs.getInventory(), i, 1);
                }
                MachineTransfer.drain(inputFluid, this.shapedFluidWillBeDrained, false);
                shapedOnFinish = false;
                this.shapedFluidWillBeDrained = null;
                this.lastTimeShapedRecipe = null;
                checkForRecipe();
            }else if(shapelessOnFinish && (this.output.getStackInSlot(0).isEmpty() || this.output.getStackInSlot(0).getCount() < this.lastTimeShapelessRecipe.getOutputStack().getCount())){
                for (int i = 0; i < inputs.getInventory().getSlots(); i++) {
                    ItemStackUtils.extractForced(inputs.getInventory(), i, 1);
                }
                MachineTransfer.drain(inputFluid, this.shapelessFluidWillBeDrained, false);
                shapelessOnFinish = false;
                this.shapelessFluidWillBeDrained = null;
                this.lastTimeShapelessRecipe = null;
                checkForRecipe();
            }

            if(lastTimeShapedRecipe != null && lastTimeShapelessRecipe == null){
                if(shapedOnFinish && !lastTimeShapedRecipe.matches(inputs.getInventory(),inputFluid)) {
                    this.output.setStackInSlot(0, ItemStack.EMPTY);
                    this.shapedOnFinish = false;
                    this.shapedFluidWillBeDrained = null;
                    this.lastTimeShapedRecipe = null;
                    checkForRecipe();
                }
            }
            if(lastTimeShapedRecipe == null && lastTimeShapelessRecipe == null && !isInputSlotsAllMatchEmpty()){
                this.output.setStackInSlot(0, ItemStack.EMPTY);
                shapedOnFinish = false;
                shapedFluidWillBeDrained = null;
                checkForRecipe();
            }

            if(lastTimeShapelessRecipe != null && lastTimeShapedRecipe == null){
                if(shapelessOnFinish && !lastTimeShapelessRecipe.matches(inputs.getInventory(),inputFluid)) {
                    this.output.setStackInSlot(0, ItemStack.EMPTY);
                    this.shapelessOnFinish = false;
                    this.shapelessFluidWillBeDrained = null;
                    this.lastTimeShapelessRecipe = null;
                    checkForRecipe();
                }
            }
            if(lastTimeShapelessRecipe == null && lastTimeShapedRecipe == null && !isInputSlotsAllMatchEmpty()){
                this.output.setStackInSlot(0, ItemStack.EMPTY);
                shapelessOnFinish = false;
                shapelessFluidWillBeDrained = null;
                checkForRecipe();
            }

        }else{
            if(shapedOnFinish && lastTimeShapedRecipe != null){
                for (int i = 0; i < inputs.getInventory().getSlots(); i++) {
                    ItemStackUtils.extractForced(inputs.getInventory(), i, 1);
                }

                MachineTransfer.drain(inputFluid, lastTimeShapedRecipe.getInputFluidStack(), false);

                this.shapedOnFinish = false;
                this.shapedFluidWillBeDrained = null;
                this.lastTimeShapedRecipe = null;
                checkForRecipe();
            }else if(shapelessOnFinish && lastTimeShapelessRecipe != null){
                for (int i = 0; i < inputs.getInventory().getSlots(); i++) {
                    ItemStackUtils.extractForced(inputs.getInventory(), i, 1);
                }

                MachineTransfer.drain(inputFluid, lastTimeShapelessRecipe.getInputFluidStack(), false);

                this.shapelessOnFinish = false;
                this.shapelessFluidWillBeDrained = null;
                this.lastTimeShapelessRecipe = null;
                checkForRecipe();
            }
        }
    }

    private boolean isInputSlotsAllMatchEmpty(){
        boolean allMatch = false;
        for (int i = 0; i < this.inputs.getInventory().getSlots(); i++) {
            if(!this.inputs.getInventory().getStackInSlot(i).isEmpty()){
                return false;
            }else{
                allMatch = true;
            }
        }

        return allMatch;
    }
    @Override
    public Runnable onFinish() {
        return () -> {
            if (shapedRecipe != null && this.output.getStackInSlot(0).isEmpty()) {
                ShapedRecipe shapedRecipe = this.shapedRecipe;

                this.shapedOnFinish = true;
                this.shapedFluidWillBeDrained = shapedRecipe.getInputFluidStack();
                this.lastTimeShapedRecipe = shapedRecipe;

                ItemStack outputStack = shapedRecipe.getOutputStack();
                ItemStackUtils.insertForced(output, outputStack, false);
            }else if(shapelessRecipe != null && this.output.getStackInSlot(0).isEmpty()){
                ShapelessRecipe shapelessRecipe = this.shapelessRecipe;

                this.shapelessOnFinish = true;
                this.shapelessFluidWillBeDrained = shapelessRecipe.getInputFluidStack();
                this.lastTimeShapelessRecipe = shapelessRecipe;

                ItemStack outputStack = shapelessRecipe.getOutputStack();
                ItemStackUtils.insertForced(output, outputStack, false);
            }
        };
    }

    @Override
    public int getMaxProgress() {
        return 1;
    }

    @NotNull
    @Override
    public FluidCraftingTableTile getSelf() {
        return this;
    }

    @NotNull
    @Override
    protected EnergyStorageComponent<FluidCraftingTableTile> createEnergyStorage() {
        return new EnergyStorageComponent<>(0,0,0,-1000,-1000);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        checkForRecipe();
    }

    @Override
    public void setLevel(@NotNull Level level) {
        super.setLevel(level);
        checkForRecipe();
    }

    @Override
    protected int getTickPower() {
        return 0;
    }

    @Override
    public void saveSettings(Player player, CompoundTag tag) {
        super.saveSettings(player,tag);
        tag.putBoolean("auto_craft",this.autoCraft);
        tag.putBoolean("is_render_fluid",this.isFluidRender);

        tag.putBoolean("FTC_locked", this.inputs.isLocked());
        CompoundTag filterTag = new CompoundTag();

        for(int i = 0; i < this.inputs.getFilter().length; ++i) {
            filterTag.put("" + i, StackData.save(this.inputs.getFilter()[i], this.level.registryAccess()));
        }

        tag.put("FTC_filter", filterTag);
    }

    @Override
    public void loadSettings(Player player, CompoundTag tag) {
        super.loadSettings(player, tag);
        this.autoCraft = tag.getBooleanOr("auto_craft", false);
        this.isFluidRender = tag.getBooleanOr("is_render_fluid", false);

        if (tag.contains("FTC_locked") || tag.contains("FCT_locked")) {
            this.inputs.setLocked(tag.getBooleanOr("FTC_locked", tag.getBooleanOr("FCT_locked", false)));
        }

        if (tag.contains("FTC_filter")) {
            CompoundTag filter = tag.getCompoundOrEmpty("FTC_filter");
            ItemStack[] slots = this.inputs.getFilter();
            for (int i = 0; i < slots.length; i++) {
                slots[i] = StackData.item(this.level.registryAccess(), filter.getCompoundOrEmpty(Integer.toString(i)));
            }
        }
    }
}
