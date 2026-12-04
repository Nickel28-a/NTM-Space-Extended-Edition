package com.hbmspace.inventory.gui;

import net.minecraft.inventory.Container;

/**
 * Base class for this addon's GUIs.
 *
 * NTM:CE's {@code GuiInfoContainer} provided a {@code checkClick(x, y, bx, by, w, h)} helper that
 * took raw screen-space mouse coordinates and added {@code guiLeft}/{@code guiTop} internally.
 * NTM:Extended 3.x no longer has that helper, and a naive replacement that compares the raw
 * coordinates against GUI-relative rectangles silently breaks every button (nothing is clickable
 * and the hover highlight never shows). This class restores the CE behaviour.
 */
public abstract class GuiInfoContainerSpace extends com.hbm.inventory.gui.GuiInfoContainer {

    public GuiInfoContainerSpace(Container container) {
        super(container);
    }

    /** Point-in-rectangle test in GUI space; {@code x}/{@code y} are raw screen coordinates. */
    protected boolean checkClick(int x, int y, int bx, int by, int w, int h) {
        return x >= guiLeft + bx && x < guiLeft + bx + w && y >= guiTop + by && y < guiTop + by + h;
    }
}
