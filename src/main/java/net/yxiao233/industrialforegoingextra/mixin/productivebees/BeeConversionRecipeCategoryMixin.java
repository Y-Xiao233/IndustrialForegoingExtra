package net.yxiao233.industrialforegoingextra.mixin.productivebees;

import cy.jdkdigital.productivebees.common.recipe.BeeConversionRecipe;
import cy.jdkdigital.productivebees.compat.jei.BeeConversionRecipeCategory;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.resources.Identifier;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import net.yxiao233.industrialforegoingextra.util.RecipeUtil;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(BeeConversionRecipeCategory.class)
public abstract class BeeConversionRecipeCategoryMixin implements IRecipeCategory<BeeConversionRecipe> {

    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcy/jdkdigital/productivebees/common/recipe/BeeConversionRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"))
    private void cdp2$setRecipe(IRecipeLayoutBuilder builder, BeeConversionRecipe recipe, IFocusGroup focuses, CallbackInfo ci){
        Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(recipe.source.get()))
                .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).add(egg));
        Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(recipe.result.get()))
                .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).add(egg));
    }

    @Override
    public @org.jspecify.annotations.Nullable Identifier getIdentifier(@NonNull BeeConversionRecipe recipe) {
        return RecipeUtil.getRecipeId(ModRecipeTypes.BEE_CONVERSION_TYPE.get(), recipe);
    }
}
