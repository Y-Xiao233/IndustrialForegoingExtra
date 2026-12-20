package net.yxiao233.industrialforegoingextra.api.tile;

import com.hrznstudio.titanium.block.BasicTileBlock;
import com.hrznstudio.titanium.block.tile.BasicTile;
import com.hrznstudio.titanium.module.BlockWithTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

public abstract class MultiBlockTile<T extends BasicTile<T>> extends BasicTile<T> implements IBoundingTile {
    private int boundingPower;
    @SuppressWarnings("unchecked")
    public MultiBlockTile(BlockWithTile tile, BlockPos pos, BlockState state) {
        super((BasicTileBlock<T>) tile.block().get(), tile.type().get(), pos, state);
    }

    @Override
    public void onBoundingBlockPowerChange(BlockPos boundingPos, int oldLevel, int newLevel) {
        //The bounding block above forwards redstone changes to this machine
        boundingPower = newLevel;
        setChanged();
    }

    @Override
    public int getBoundingComparatorSignal(BlockPos offset) {
        //Expose the same signal a comparator reading the main block would get
        return level == null ? 0 : level.getBestNeighborSignal(worldPosition);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putInt("bounding_power", boundingPower);
    }

    @Override
    public void loadAdditional(@NotNull ValueInput tag) {
        super.loadAdditional(tag);
        boundingPower = tag.getIntOr("bounding_power", 0);
    }
}
