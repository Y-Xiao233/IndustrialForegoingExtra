package net.yxiao233.industrialforegoingextra.common.registry;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class IFERenderTypes {
    public static final RenderType GHOST = RenderTypes.translucentMovingBlock();
    public static final RenderType WORK_AREA = RenderTypes.debugQuads();

    private IFERenderTypes() {}
}
