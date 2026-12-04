package com.hbm.util;

import org.lwjgl.opengl.GL11;

public class RenderUtil {

    public static void pushAttrib(int attrib) {
        GL11.glPushAttrib(attrib);
    }

    public static void popAttrib() {
        GL11.glPopAttrib();
    }
}
