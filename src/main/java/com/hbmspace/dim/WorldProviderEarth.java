package com.hbmspace.dim;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.DimensionType;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

public class WorldProviderEarth extends WorldProviderCelestial {

    @Override
    public void init() {
        this.biomeProvider = this.world.provider.getBiomeProvider();
    }

    @Override
    public boolean hasLife() {
        return true;
    }

    @Override
	public boolean canRespawnHere() {
		return true;
	}

    @Override
    public DimensionType getDimensionType(){return DimensionType.OVERWORLD;}

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getSkyRenderer() {
        return super.getSkyRenderer();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public @NotNull Vec3d getSkyColor(@NotNull Entity camera, float partialTicks) {
        float celestialAngle = world.getCelestialAngle(partialTicks);
        float brightness = MathHelper.cos(celestialAngle * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F;
        brightness = MathHelper.clamp(brightness, 0.0F, 1.0F);

        BlockPos pos = new BlockPos(camera);
        Biome biome = world.getBiome(pos);
        int color = biome.getSkyColorByTemp(biome.getTemperature(pos));
        float red = (float) (color >> 16 & 255) / 255.0F;
        float green = (float) (color >> 8 & 255) / 255.0F;
        float blue = (float) (color & 255) / 255.0F;

        red *= brightness;
        green *= brightness;
        blue *= brightness;

        float rain = world.getRainStrength(partialTicks);
        if (rain > 0.0F) {
            float gray = (red * 0.3F + green * 0.59F + blue * 0.11F) * 0.6F;
            float factor = 1.0F - rain * 0.75F;
            red = red * factor + gray * (1.0F - factor);
            green = green * factor + gray * (1.0F - factor);
            blue = blue * factor + gray * (1.0F - factor);
        }

        float thunder = world.getThunderStrength(partialTicks);
        if (thunder > 0.0F) {
            float gray = (red * 0.3F + green * 0.59F + blue * 0.11F) * 0.2F;
            float factor = 1.0F - thunder * 0.75F;
            red = red * factor + gray * (1.0F - factor);
            green = green * factor + gray * (1.0F - factor);
            blue = blue * factor + gray * (1.0F - factor);
        }

        return new Vec3d(red, green, blue);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public @NotNull Vec3d getFogColor(float celestialAngle, float partialTicks) {
        float brightness = MathHelper.cos(celestialAngle * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F;
        brightness = MathHelper.clamp(brightness, 0.0F, 1.0F);
        return new Vec3d(0.7529412F * brightness, 0.84705883F * brightness, 1.0F * brightness);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getCloudHeight() {
        return 128.0F;
    }

    @Override
    public int getMoonPhase(long worldTime) {
        return super.getMoonPhase(worldTime);
    }
    
}
