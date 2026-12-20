package net.yxiao233.industrialforegoingextra.compact.jei;

import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.common.recipes.*;
import net.yxiao233.industrialforegoingextra.compact.jei.category.BlockRightClickCategory;
import net.yxiao233.industrialforegoingextra.compact.jei.category.DragonGeneratorCategory;
import net.yxiao233.industrialforegoingextra.compact.jei.category.FermenterCategory;
import net.yxiao233.industrialforegoingextra.compact.jei.category.SaucepanCategory;

public class IFERecipeType {
    public static IRecipeType<RecipeHolder<InfuserRecipe>> INFUSER = createHolderType("infuser");
    public static IRecipeType<RecipeHolder<ArcaneDragonEggForgingRecipe>> ARCANE_DRAGON_EGG_FORGING = createHolderType("arcane_dragon_egg_forging");
    public static IRecipeType<BlockRightClickCategory.BlockRightClickRecipeWrapper> BLOCK_RIGHT_CLICK = createType("block_right_click", BlockRightClickCategory.BlockRightClickRecipeWrapper.class);
    public static IRecipeType<SaucepanCategory.SaucepanRecipeWrapper> SAUCEPAN = createType("saucepan", SaucepanCategory.SaucepanRecipeWrapper.class);
    public static IRecipeType<FermenterCategory.FermenterRecipeWrapper> FERMENTER = createType("fermenter", FermenterCategory.FermenterRecipeWrapper.class);
    public static IRecipeType<DragonGeneratorCategory.DragonGeneratorRecipeWrapper> DRAGON_GENERATOR = createType("dragon_generator", DragonGeneratorCategory.DragonGeneratorRecipeWrapper.class);
    public static IRecipeType<RecipeHolder<ShapedRecipe>> SHAPED = createHolderType("shaped");
    public static IRecipeType<RecipeHolder<ShapelessRecipe>> SHAPELESS = createHolderType("shapeless");
    private static <T> IRecipeType<T> createType(String name, Class<? extends T> clazz){
        return IRecipeType.create(IndustrialForegoingExtra.MODID,name,clazz);
    }
    private static <T extends Recipe<?>> IRecipeType<RecipeHolder<T>> createHolderType(String name){
        return IRecipeHolderType.create(IndustrialForegoingExtra.makeId(name));
    }
}
