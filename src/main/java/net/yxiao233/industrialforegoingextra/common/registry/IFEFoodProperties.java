package net.yxiao233.industrialforegoingextra.common.registry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class IFEFoodProperties {
    public static final Consumable APPLE_CORE_EFFECTS = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 10), 1.0f))
            .build();
    public static final FoodProperties APPLE_CORE = new FoodProperties.Builder()
            .alwaysEdible()
            .nutrition(1)
            .saturationModifier(0.1f)
            .build();
}
