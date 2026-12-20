package net.yxiao233.industrialforegoingextra.api.jei;

import com.hrznstudio.titanium.api.client.AssetTypes;
import com.hrznstudio.titanium.client.screen.asset.DefaultAssetProvider;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.common.gui.AllGuiTextures;
import net.yxiao233.industrialforegoingextra.util.TooltipCallBackHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class AbstractJEICategory<T> implements IRecipeCategory<T>{
    public final IRecipeType<T> type;
    public Component title;
    public IDrawable background;
    public final IDrawable icon;
    public final Item iconItem;

    public AbstractJEICategory(IGuiHelper helper, IRecipeType<T> type, Component title, Item icon, int width, int height) {
        Identifier TEXTURE = Identifier.fromNamespaceAndPath(IndustrialForegoingExtra.MODID,"textures/gui/empty.png");
        this.type = type;
        this.title = title;
        this.background = helper.createDrawable(TEXTURE,0,0,width,height);
        this.iconItem = icon;
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,new ItemStack(icon));
    }
    @Override
    public @NotNull IRecipeType<T> getRecipeType() {
        return type;
    }
    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    public <I extends RecipeInput, R extends Recipe<I>> net.minecraft.world.item.crafting.@Nullable RecipeType<R> getRecipe(){
        return null;
    }

    public void addRecipes(IRecipeRegistration registration){

    }
    @Override
    public int getWidth() { return background.getWidth(); }

    @Override
    public int getHeight() { return background.getHeight(); }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }
    @Override
    public abstract void setRecipe(@NotNull IRecipeLayoutBuilder iRecipeLayoutBuilder, @NotNull T t, @NotNull IFocusGroup iFocusGroup);
    @Override
    public void draw(@NotNull T recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY){
        this.background.draw(guiGraphics, 0, 0);
    }
    public void addTooltips(GuiGraphicsExtractor guiGraphics, int width, int height, Component[] components, int x, int y,double mouseX, double mouseY){
        Font font = Minecraft.getInstance().font;
        List<FormattedCharSequence> list = new ArrayList<>();

        if(mouseX >= x && mouseY >= y && mouseX <= width + x && mouseY <= height + y) {
            for (Component component : components) {
                list.add(component.getVisualOrderText());
            }

            guiGraphics.setTooltipForNextFrame(font,list,(int) mouseX, (int) mouseY);
        }
    }

    public void addEnergyBarTooltip(GuiGraphicsExtractor guiGraphics, Class<?> clazz,int width, int height, int x, int y,double mouseX, double mouseY){
        int powerPerTick = 0, maxProgress = 0;
        try {
            for (int i = 0; i < clazz.getFields().length; i++) {
                Field field = clazz.getFields()[i];
                if(field.getName().equals("powerPerTick")){
                    powerPerTick = field.getInt(field.getName());
                }else if(field.getName().equals("maxProgress")){
                    maxProgress = field.getInt(field.getName());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        addTooltips(guiGraphics,width,height,new Component[]{
                        Component.translatable("jei.industrialforegoingextra.power").withStyle(ChatFormatting.GOLD).append(Component.literal(String.valueOf(powerPerTick)).withStyle(ChatFormatting.WHITE)).append(Component.literal(" FE/tick").withStyle(ChatFormatting.DARK_AQUA)),
                        Component.translatable("jei.industrialforegoingextra.progress").withStyle(ChatFormatting.GOLD).append(Component.literal(String.valueOf(maxProgress)).withStyle(ChatFormatting.WHITE)).append(Component.literal(" tick").withStyle(ChatFormatting.DARK_AQUA)),
                        Component.translatable("jei.industrialforegoingextra.total").withStyle(ChatFormatting.GOLD).append(Component.literal(String.valueOf(maxProgress * powerPerTick)).withStyle(ChatFormatting.WHITE)).append(Component.literal(" FE").withStyle(ChatFormatting.DARK_AQUA))},
                x,y,mouseX,mouseY
        );
    }

    public void addEnergyBarTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY, int stored, int capacity){
        Rectangle rec = Objects.requireNonNull(DefaultAssetProvider.DEFAULT_PROVIDER.getAsset(AssetTypes.ENERGY_BACKGROUND)).getArea();
        if (new Rectangle(0, 12, rec.width, rec.height).contains(mouseX, mouseY)) {
            Component[] components = new Component[2];
            String s = String.valueOf(ChatFormatting.GOLD);
            components[0] = Component.literal(s + Component.translatable("tooltip.titanium.power").getString());
            s = (new DecimalFormat()).format((long)stored);
            components[1] = Component.literal(s + String.valueOf(ChatFormatting.GOLD) + "/" + String.valueOf(ChatFormatting.WHITE) + (new DecimalFormat()).format((long)capacity) + String.valueOf(ChatFormatting.DARK_AQUA) + " FE");
            tooltip.add(FormattedText.composite(components));
        }
    }

    public void addTooltipOnTexture(GuiGraphicsExtractor guiGraphics, int width, int height, Component component, int x, int y,double mouseX, double mouseY){
        Font font = Minecraft.getInstance().font;

        if(mouseX >= x && mouseY >= y && mouseX <= width + x && mouseY <= height + y) {
            guiGraphics.setTooltipForNextFrame(font, component, (int) mouseX, (int) mouseY);
        }
    }
    public void drawTextureWithTooltip(GuiGraphicsExtractor guiGraphics, AllGuiTextures allGuiTextures, Component component, int x, int y, double mouseX, double mouseY){
        allGuiTextures.render(guiGraphics,x,y);
        addTooltipOnTexture(guiGraphics,allGuiTextures.width,allGuiTextures.height,component,x,y,mouseX,mouseY);
    }
    public IDrawable drawSlot(double chance){
        AllGuiTextures allJEITextures = null;

        if(chance >= 1){
            allJEITextures = AllGuiTextures.BASIC_SLOT;
        }else{
            allJEITextures = AllGuiTextures.CHANCE_SLOT;
        }

        AllGuiTextures finalAllJEITextures = allJEITextures;
        return new IDrawable() {
            @Override
            public int getWidth() {
                return finalAllJEITextures.width;
            }

            @Override
            public int getHeight() {
                return finalAllJEITextures.height;
            }

            @Override
            public void draw(@NotNull GuiGraphicsExtractor guiGraphics, int i, int i1) {
                finalAllJEITextures.render(guiGraphics,i,i1);
            }
        };
    }

    public IRecipeSlotRichTooltipCallback addChanceTooltip(double chance){
        if(chance >= 1){
            return null;
        }
        return (view, tooltip) ->{
            tooltip.add(Component.translatable("jei.industrialforegoingextra.chance", (chance >= 0.01 ? (int) (chance * 100) : "< 1") + "%").withStyle(ChatFormatting.GOLD));
        };
    }

    public IRecipeSlotRichTooltipCallback addText(String translatableKey, ChatFormatting style){
        return (view, tooltip) ->{
            tooltip.add(Component.translatable(translatableKey).withStyle(style));
        };
    }

    public IRecipeSlotRichTooltipCallback addText(TooltipCallBackHelper... tooltips){
        return (view, tooltip) ->{
            for (TooltipCallBackHelper tooltipCallBackHelper : tooltips) {
                tooltip.add(tooltipCallBackHelper.component());
            }
        };
    }
}
