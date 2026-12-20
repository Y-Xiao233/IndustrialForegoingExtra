package net.yxiao233.industrialforegoingextra.mixin.industrialforegoing;

import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleEnergyHandler.class)
public interface SimpleEnergyHandlerAccessor {
    @Accessor("capacity")
    void setCapacity(int capacity);

    @Accessor("maxInsert")
    void setMaxReceive(int maxReceive);

    @Accessor("maxExtract")
    void setMaxExtract(int maxExtract);
}
