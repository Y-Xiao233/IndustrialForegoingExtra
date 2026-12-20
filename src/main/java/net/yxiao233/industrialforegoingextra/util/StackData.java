package net.yxiao233.industrialforegoingextra.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public final class StackData {
    private StackData() {}

    public static Tag save(ItemStack stack, HolderLookup.Provider lookup) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static Tag save(FluidStack stack, HolderLookup.Provider lookup) {
        return FluidStack.OPTIONAL_CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static ItemStack item(HolderLookup.Provider lookup, Tag tag) {
        return ItemStack.OPTIONAL_CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
    }

    public static FluidStack fluid(HolderLookup.Provider lookup, Tag tag) {
        return FluidStack.OPTIONAL_CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(FluidStack.EMPTY);
    }
}
