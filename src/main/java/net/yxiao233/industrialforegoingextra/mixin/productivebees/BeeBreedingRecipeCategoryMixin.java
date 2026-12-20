package net.yxiao233.industrialforegoingextra.mixin.productivebees;

import cy.jdkdigital.productivebees.common.recipe.BeeBreedingRecipe;
import cy.jdkdigital.productivebees.compat.jei.BeeBreedingRecipeCategory;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.resources.Identifier;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import net.yxiao233.industrialforegoingextra.util.RecipeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(BeeBreedingRecipeCategory.class)
public abstract class BeeBreedingRecipeCategoryMixin implements IRecipeCategory<BeeBreedingRecipe> {
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcy/jdkdigital/productivebees/common/recipe/BeeBreedingRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"))
    private void cdp2$setRecipe(IRecipeLayoutBuilder builder, BeeBreedingRecipe recipe, IFocusGroup focuses, CallbackInfo ci){
        Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(recipe.parent1.get()))
                .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).add(egg));
        Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(recipe.parent2.get()))
                .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).add(egg));
        Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(recipe.offspring.get()))
                .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).add(egg));
    }

    @Override
    public @Nullable Identifier getIdentifier(@NotNull BeeBreedingRecipe recipe) {
        return RecipeUtil.getRecipeId(ModRecipeTypes.BEE_BREEDING_TYPE.get(), recipe);
    }
}
