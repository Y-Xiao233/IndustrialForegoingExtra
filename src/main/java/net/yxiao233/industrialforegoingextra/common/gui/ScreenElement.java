package net.yxiao233.industrialforegoingextra.common.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ScreenElement {

    void render(GuiGraphicsExtractor guiGraphics, int x, int y);
    void render(GuiGraphicsExtractor guiGraphics, int x, int y, int extraValue,ExtraType extraType);
    void render(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height);
    int getWidth();
    int getHeight();

    public enum ExtraType{
        HEIGHT,
        WIDTH;
    }
}
