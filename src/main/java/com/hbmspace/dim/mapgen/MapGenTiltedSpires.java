package com.hbmspace.dim.mapgen;

import com.hbmspace.dim.noise.DoublePerlinNoiseSampler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

import java.util.Random;

public class MapGenTiltedSpires extends MapGenBase {
	
	private final int chanceHigh;
	private final int chanceLow;
	private final float threshold;

	public int minSize = 6;
	public int maxSize = 16;
	public float minPoint = 0.5F;
	public float maxPoint = 4.0F;
	public float minTilt = 0.2F;
	public float maxTilt = 2.5F;
	public boolean curve = false;
	public int mid = 64;

	public Block regolith;
	public Block rock;

	private DoublePerlinNoiseSampler perlin;

	// Note that the chance is effectively squared, so make it lower than you normally would
	public MapGenTiltedSpires(int chanceHigh, int chanceLow, float threshold) {
		this.chanceHigh = chanceHigh;
		this.chanceLow = chanceLow;
		this.threshold = threshold * 2F - 1F; // normalizing to -1, 1 for perlin
		range = 4;
	}

	public void setRange(int range) {
		this.range = range;
	}

	// Fix falling gravel lag
	@Override
	public void generate(World worldObj, int chunkX, int chunkZ, ChunkPrimer primer) {
		if (world != worldObj) {
			this.perlin = DoublePerlinNoiseSampler.create(new Random(rand.nextLong()), -8, 1.0D, 2.0D);
		}

		boolean previousFallInstantly = BlockFalling.fallInstantly;
		BlockFalling.fallInstantly = true;
		try {
			super.generate(worldObj, chunkX, chunkZ, primer);
		} finally {
			BlockFalling.fallInstantly = previousFallInstantly;
		}
	}

	// This function is looped over from -this.range to +this.range on both XZ axes.
	@Override
	protected void recursiveGenerate(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, ChunkPrimer chunkPrimer) {
		if(perlin == null || maxSize < minSize || rock == null || regolith == null) return;

		int chance = perlin.sample(offsetX * 16, 0, offsetZ * 16) > threshold ? chanceHigh : chanceLow;
		if(chance <= 0) return;

		if (rand.nextInt(chance) == Math.abs(offsetX) % chance && rand.nextInt(chance) == Math.abs(offsetZ) % chance) {

			float coneRadius = rand.nextInt(maxSize - minSize + 1) + minSize;
			float point = maxPoint > minPoint ? rand.nextFloat() * rand.nextFloat() * (maxPoint - minPoint) + minPoint : minPoint;
			float stretch = 1F / Math.max(0.001F, point);
			float direction = rand.nextFloat() * (float) Math.PI * 2F;
			float tilt = maxTilt > minTilt ? rand.nextFloat() * (maxTilt - minTilt) + minTilt : minTilt;

			if (curve) tilt *= 0.01;

			int xCoord = -offsetX + chunkX;
			int zCoord = -offsetZ + chunkZ;

			// tilt offset
			float tx = (float) Math.cos(direction) * tilt;
			float tz = (float) Math.sin(direction) * tilt;

			// backwards offset (to reduce required range, improving performance)
			int ox = (int) (tx * (curve ? 800 : 8));
			int oz = (int) (tz * (curve ? 800 : 8));

			for (int bx = 15; bx >= 0; bx--) {
				for (int bz = 15; bz >= 0; bz--) {
					int d = 0;

					for (int y = mid + 63; y >= 0; y--) {
						int index = (bx * 16 + bz) * 256 + y;

						IBlockState currentState = chunkPrimer.getBlockState(bx, y, bz);

						if (currentState.getBlock() == Blocks.AIR || !currentState.isOpaqueCube()) {
							int x = xCoord * 16 + bx - ox;
							int z = zCoord * 16 + bz - oz;
							int oy = y - mid;

							float factor = (float) oy;
							if (curve) factor *= factor;

							x += tx * factor;
							z += tz * factor;

							float rs = x * x + z * z;
							float radiusSqr = coneRadius - oy * stretch;
							if (radiusSqr > 0) radiusSqr *= radiusSqr;

							if (rs < radiusSqr) {
								chunkPrimer.setBlockState(bx, y, bz, rock.getDefaultState());
								if (d == 1) chunkPrimer.setBlockState(bx, y + 1, bz, regolith.getDefaultState());
								d++;
							} else if (d > 0) {
								break;
							}
						} else {
							break;
						}
					}
				}
			}
		}
	}

}
