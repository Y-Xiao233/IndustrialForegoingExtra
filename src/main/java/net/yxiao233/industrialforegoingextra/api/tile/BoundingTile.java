package net.yxiao233.industrialforegoingextra.api.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.yxiao233.industrialforegoingextra.api.block.BoundingBlock;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity of the {@link BoundingBlock} filler block. Stores the position of the main block and redirects
 * redstone/comparator queries back to it.
 */
public class BoundingTile extends BlockEntity {

    @Nullable
    private BlockPos mainPos;
    private int currentRedstoneLevel;
    public BoundingTile(BlockPos pos, BlockState state) {
        super(IFEBlocks.BOUNDING.type().get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        // The main position is only available while this block entity is still attached.
        if (level instanceof ServerLevel server && mainPos != null && !mainPos.equals(pos)
                && server.getBlockEntity(mainPos) instanceof IBoundingTile) {
            server.removeBlock(mainPos, false);
        }
        super.preRemoveSideEffects(pos, state);
    }

    public void setMainLocation(@Nullable BlockPos pos) {
        mainPos = pos == null ? null : pos.immutable();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            //Belt-and-braces: also send our data to all players tracking this chunk right away, so the client always
            // learns the main position even if the initial chunk packet was built before it was set
            if (level instanceof ServerLevel serverLevel) {
                Packet<?> packet = ClientboundBlockEntityDataPacket.create(this);
                for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(worldPosition), false)) {
                    player.connection.send(packet);
                }
            }
        }
    }

    public boolean hasMainPos() {
        return mainPos != null;
    }

    public BlockPos getMainPos() {
        return mainPos == null ? worldPosition : mainPos;
    }

    @Nullable
    public IBoundingTile getMain() {
        if (level == null || mainPos == null) {
            return null;
        }
        BlockEntity tile = level.getBlockEntity(mainPos);
        return tile instanceof IBoundingTile main ? main : null;
    }

    /**
     * Gets the capability to expose at this bounding block position by proxying to the main block entity, or null if
     * the main block entity has not enabled it for this offset (see
     * {@link IBoundingTile#isOffsetCapabilityDisabled(BlockCapability, Direction, BlockPos)}).
     */
    @Nullable
    public <T> T getOffsetCapability(BlockCapability<T, @Nullable Direction> capability, @Nullable Direction side, BlockPos offset) {
        IBoundingTile main = getMain();
        return main == null ? null : main.getOffsetCapability(capability, side, offset);
    }

    public void onNeighborChange(Level level) {
        int power = level.getBestNeighborSignal(worldPosition);
        if (currentRedstoneLevel != power) {
            IBoundingTile main = getMain();
            if (main != null) {
                main.onBoundingBlockPowerChange(worldPosition, currentRedstoneLevel, power);
            }
            currentRedstoneLevel = power;
        }
    }

    public int getComparatorSignal() {
        IBoundingTile main = getMain();
        if (main != null) {
            return main.getBoundingComparatorSignal(worldPosition.subtract(getMainPos()));
        }
        return 0;
    }

    /**
     * Required so the client learns the main position when the world is loaded from disk. The client only receives
     * block entity data when {@link BlockEntity#getUpdatePacket()} returns non-null, and by default it returns null.
     */
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void loadAdditional(@NotNull ValueInput tag) {
        super.loadAdditional(tag);
        mainPos = tag.read("main_pos", BlockPos.CODEC).orElse(null);
        currentRedstoneLevel = tag.getIntOr("redstone", 0);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput tag) {
        super.saveAdditional(tag);
        if (mainPos != null) {
            tag.store("main_pos", BlockPos.CODEC, mainPos);
        }
        tag.putInt("redstone", currentRedstoneLevel);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag updateTag = super.getUpdateTag(registries);
        if (mainPos != null) {
            updateTag.store("main_pos", BlockPos.CODEC, mainPos);
        }
        updateTag.putInt("redstone", currentRedstoneLevel);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull ValueInput tag) {
        super.handleUpdateTag(tag);
        mainPos = tag.read("main_pos", BlockPos.CODEC).orElse(null);
        currentRedstoneLevel = tag.getIntOr("redstone", 0);
    }
}
