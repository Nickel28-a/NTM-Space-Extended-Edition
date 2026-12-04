package com.hbmspace.render.item;

import com.hbm.render.item.TEISRBase;
import com.hbmspace.render.misc.RocketPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class ItemRenderRocketPartSpace extends TEISRBase {

    private final RocketPart part;

    public ItemRenderRocketPartSpace(RocketPart part) {
        this.part = part;
    }

    @Override
    public void renderByItem(ItemStack stack) {
        if(part == null || part.model == null) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glTranslated(-0.25D, 0.25D, -0.25D);

        ItemCameraTransforms.TransformType renderType = type == null ? ItemCameraTransforms.TransformType.GUI : type;
        switch(renderType) {
            case THIRD_PERSON_LEFT_HAND:
            case THIRD_PERSON_RIGHT_HAND:
                GL11.glTranslated(0.2D, -0.25D, 0.6D);
            case FIRST_PERSON_LEFT_HAND:
            case FIRST_PERSON_RIGHT_HAND:
                GL11.glTranslated(0.5D, 0.0D, 0.0D);
            case GROUND:
            case FIXED:
            case HEAD:
                double scale = 0.4D;
                GL11.glScaled(scale, scale, scale);
                Minecraft.getMinecraft().renderEngine.bindTexture(part.texture);
                part.model.renderAll();
                break;
            case GUI:
                double height = part.guiheight == 0.0D ? 4.0D : part.guiheight;
                double guiScale = 10.0D / height;
                GL11.glTranslated(height / 2.0D * guiScale, 0.0D, 0.0D);
                GL11.glTranslated(-4.1D, 0.1D, 0.0D);
                GL11.glRotated(225.0D, 0.0D, 0.0D, 1.0D);
                GL11.glRotated(215.0D, 1.0D, 0.0D, 0.0D);
                GL11.glScaled(guiScale / 16.129032258064516D, guiScale / 16.129032258064516D, guiScale / 16.129032258064516D);
                GL11.glRotatef((System.currentTimeMillis() / 25L) % 360L, 0.0F, -1.0F, 0.0F);
                Minecraft.getMinecraft().renderEngine.bindTexture(part.texture);
                part.model.renderAll();
                break;
            default:
                break;
        }

        GL11.glPopMatrix();
    }
}
