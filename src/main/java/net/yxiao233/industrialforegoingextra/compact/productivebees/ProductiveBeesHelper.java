package net.yxiao233.industrialforegoingextra.compact.productivebees;

import com.hrznstudio.titanium.util.RecipeUtil;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.item.SpawnEgg;
import cy.jdkdigital.productivebees.common.recipe.BeeBreedingRecipe;
import cy.jdkdigital.productivebees.common.recipe.BeeConversionRecipe;
import cy.jdkdigital.productivebees.common.recipe.BeeFishingRecipe;
import cy.jdkdigital.productivebees.common.recipe.BeeSpawningRecipe;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import cy.jdkdigital.productivebees.util.BeeHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ProductiveBeesHelper {
    private static final Identifier CONFIGURABLE_BEE = Identifier.parse("productivebees:configurable_bee");

    public static @Nullable ItemStack beeEggFromEntity(@Nullable EntityType<?> entityType) {
        if (entityType == null) return null;
        return beeEggFromKey(BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
    }

    public static @Nullable ItemStack beeEggFromEntity(@Nullable BeeIngredient beeIngredient) {
        if (beeIngredient == null) return null;
        if(!beeIngredient.isConfigurable()){
            return beeEggFromEntity(beeIngredient.getBeeEntity());
        }
        Identifier entityKey = beeIngredient.getBeeType();
        if (entityKey == null || entityKey.equals(BuiltInRegistries.ENTITY_TYPE.getDefaultKey())) {
            return null;
        }
        Identifier configurableKey = Identifier.parse("productivebees:spawn_egg_configurable_bee");
        Item configurableItem = BuiltInRegistries.ITEM.getValue(configurableKey);
        if (configurableItem == Items.AIR) return null;
        ItemStack stack = configurableItem.getDefaultInstance();
        CompoundTag entityData = new CompoundTag();
        var beeType = BuiltInRegistries.ENTITY_TYPE.getValue(CONFIGURABLE_BEE);
        entityData.putString("type",entityKey.toString());
        stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(beeType, entityData));
        return stack;
    }

    public static @Nullable ItemStack beeEggFromKey(Identifier beeKey){
        if(beeKey.equals(BuiltInRegistries.ENTITY_TYPE.getDefaultKey())){
            return null;
        }
        if (beeKey.equals(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.BEE))) {
            return Items.BEE_SPAWN_EGG.getDefaultInstance();
        }
        Identifier itemKey = Identifier.fromNamespaceAndPath(beeKey.getNamespace(), "spawn_egg_" + beeKey.getPath());
        Item item = BuiltInRegistries.ITEM.getValue(itemKey);
        if(item == Items.AIR){
            return null;
        }
        return item.getDefaultInstance().copy();
    }

    public static boolean isBeeEgg(ItemStack stack){
        return stack.is(Items.BEE_SPAWN_EGG) || stack.getItem() instanceof SpawnEgg;
    }

    public static @Nullable EntityType<?> entityTypeFromBeeEgg(ItemStack stack) {
        return isBeeEgg(stack) ? SpawnEggItem.getType(stack) : null;
    }

    public static @Nullable String getBeeType(ItemStack stack) {
        EntityType<?> entityType = entityTypeFromBeeEgg(stack);
        if (entityType == null) return null;

        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        if (!CONFIGURABLE_BEE.equals(key)) return key.toString();

        var data = stack.get(DataComponents.ENTITY_DATA);
        if (data == null) return null;
        String type = data.copyTagWithoutId().getStringOr("type", "");
        Identifier id = Identifier.tryParse(type);
        return id == null || id.getPath().isEmpty() ? null : id.toString();
    }

    public static String getBeeType(EntityType<? extends Bee> entityType){
        if(entityType != null){
            return BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
        }
        return null;
    }

    public static boolean matchBreedingRecipe(BeeBreedingRecipe recipe, Level level, ItemStack stack1, ItemStack stack2){
        String first = getBeeType(stack1);
        String second = getBeeType(stack2);
        return first != null && second != null
                && recipe.matches(new BeeHelper.IdentifierInventory(first, second), level);
    }

    public static boolean matchBeeSpawningRecipe(BeeSpawningRecipe recipe, ItemStack nest, ItemStack heldItem){
        return recipe.ingredient.test(nest) && recipe.spawnItem.test(heldItem);
    }

    public static List<BeeSpawningRecipe> getBeeSpawningRecipesMatched(Level level, ItemStack nest, ItemStack heldItem){
        return List.copyOf(RecipeUtil.getRecipes(level, ModRecipeTypes.BEE_SPAWNING_TYPE.get()).stream().filter(recipe -> matchBeeSpawningRecipe(recipe, nest, heldItem)).toList());
    }

    public static ItemStack getBeeSpawningRecipeOutput(Level level, BeeSpawningRecipe recipe){
        List<BeeSpawningRecipe> beeSpawningRecipesMatched = getBeeSpawningRecipesMatched(level, recipe.ingredient.items().findFirst().map(bee -> bee.value().getDefaultInstance()).orElse(ItemStack.EMPTY), recipe.spawnItem.items().findFirst().map(bee -> bee.value().getDefaultInstance()).orElse(ItemStack.EMPTY));
        List<BeeIngredient> bees = new ArrayList<>();
        beeSpawningRecipesMatched.forEach(matched -> {
            bees.addAll(matched.output.stream().map(Supplier::get).toList());
        });
        return bees.isEmpty() ? null : beeEggFromEntity(bees.get(level.getRandom().nextInt(bees.size())));
    }

    public static ItemStack getBeeFishingRecipeOutput(Level level){
        List<BeeFishingRecipe> recipes = RecipeUtil.getRecipes(level, ModRecipeTypes.BEE_FISHING_TYPE.get());
        List<BeeIngredient> bees = new ArrayList<>();
        recipes.forEach(recipe ->{
            bees.add(recipe.output.get());
        });
        return bees.isEmpty() ? null : beeEggFromEntity(bees.get(level.getRandom().nextInt(bees.size())));
    }

    public static boolean matchBeeConversionRecipe(BeeConversionRecipe recipe, Level level, ItemStack bee, ItemStack item){
        String type = getBeeType(bee);
        if (type == null || item.isEmpty()) return false;
        String itemId = BuiltInRegistries.ITEM.getKey(item.getItem()).toString();
        return recipe.matches(new BeeHelper.IdentifierInventory(type, itemId), level);
    }
}
