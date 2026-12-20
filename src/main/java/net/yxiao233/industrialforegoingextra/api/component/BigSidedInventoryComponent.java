package net.yxiao233.industrialforegoingextra.api.component;

import com.hrznstudio.titanium.component.IComponentHarness;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.util.FacingUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class BigSidedInventoryComponent<T extends IComponentHarness> extends SidedInventoryComponent<T> {
    private static final Codec<ItemStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(ItemStack::typeHolder),
            ExtraCodecs.intRange(1, Integer.MAX_VALUE).fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
    ).apply(instance, ItemStack::new));

    public BigSidedInventoryComponent(String name, int xPos, int yPos, int size, int position) {
        super(name, xPos, yPos, size, position);
    }

    @Override
    protected int getCapacity(int slot, ItemResource resource) {
        return getSlotLimit(slot);
    }

    @Override
    public @NotNull CompoundTag serializeNBT(HolderLookup.Provider provider) {
        ListTag nbtTagList = new ListTag();

        for(int i = 0; i < this.stacks.size(); ++i) {
            if (!this.stacks.get(i).isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putInt("Slot", i);
                nbtTagList.add(save(this.stacks.get(i),provider,itemTag));
            }
        }

        CompoundTag nbt = new CompoundTag();
        nbt.put("Items", nbtTagList);
        nbt.putInt("Size", this.stacks.size());

        CompoundTag compound = new CompoundTag();

        for (FacingUtil.Sideness facing : this.getFacingModes().keySet()) {
            compound.putString(facing.name(), this.getFacingModes().get(facing).name());
        }

        nbt.put("FacingModes", compound);
        return nbt;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.stacks.clear();
        ListTag tagList = nbt.getListOrEmpty("Items");

        for(int i = 0; i < tagList.size(); ++i) {
            CompoundTag itemTags = tagList.getCompoundOrEmpty(i);
            int slot = itemTags.getIntOr("Slot", -1);
            if (slot >= 0 && slot < this.stacks.size()) {
                parse(provider, itemTags).ifPresent(stack -> {
                    this.stacks.set(slot,stack);
                });
            }
        }

        if (nbt.contains("FacingModes")) {
            CompoundTag compound = nbt.getCompoundOrEmpty("FacingModes");

            for (String face : compound.keySet()) {
                this.getFacingModes().put(FacingUtil.Sideness.valueOf(face), FaceMode.valueOf(compound.getString(face).orElseThrow()));
            }
        }
    }

    private Tag save(ItemStack stack, HolderLookup.Provider levelRegistryAccess, Tag outputTag) {
        if (stack.isEmpty()) {
            throw new IllegalStateException("Cannot encode empty ItemStack");
        } else {
            return CODEC.encode(stack, levelRegistryAccess.createSerializationContext(NbtOps.INSTANCE), outputTag).getOrThrow();
        }
    }

    private static Optional<ItemStack> parse(HolderLookup.Provider lookupProvider, Tag tag) {
        return CODEC.parse(lookupProvider.createSerializationContext(NbtOps.INSTANCE), tag).resultOrPartial(error -> {
            IndustrialForegoingExtra.LOGGER.error("Tried to load invalid item: '{}'", error);
        });
    }
}
