package net.yxiao233.industrialforegoingextra.mixin;

import net.neoforged.fml.loading.FMLLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class IFEMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".productivebees.")) {
            var mods = FMLLoader.getCurrent().getLoadingModList();
            return mods.getModFileById("productivebees") != null && mods.getModFileById("jei") != null;
        }
        return true;
    }
}
