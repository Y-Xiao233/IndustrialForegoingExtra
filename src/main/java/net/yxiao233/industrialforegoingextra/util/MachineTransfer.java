package net.yxiao233.industrialforegoingextra.util;

import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class MachineTransfer {
    private MachineTransfer() {}

    public static int drain(FluidTankComponent<?> tank, int amount, boolean simulate) {
        return drain(tank, tank.getFluid().copyWithAmount(amount), simulate);
    }

    public static int drain(FluidTankComponent<?> tank, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) return 0;
        try (var tx = Transaction.openRoot()) {
            int removed = tank.extractForced(FluidResource.of(stack), stack.getAmount(), tx);
            if (!simulate) tx.commit();
            return removed;
        }
    }

    public static int fill(FluidTankComponent<?> tank, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) return 0;
        try (var tx = Transaction.openRoot()) {
            int added = tank.insertForced(FluidResource.of(stack), stack.getAmount(), tx);
            if (!simulate) tx.commit();
            return added;
        }
    }
}
