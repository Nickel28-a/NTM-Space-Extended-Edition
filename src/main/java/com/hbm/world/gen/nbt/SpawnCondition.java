package com.hbm.world.gen.nbt;

import com.hbm.util.Tuple;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.StructureStart;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;

public class SpawnCondition {
    public final String name;
    public JigsawPiece structure;
    public Function<Tuple.Quartet<World, Random, Integer, Integer>, StructureStart> start;
    public Predicate<WorldCoordinate> checkCoordinates = coordinate -> true;
    public Predicate<Biome> canSpawn = biome -> true;
    public int spawnWeight = 1;
    public Map<String, JigsawPool> pools = new HashMap<String, JigsawPool>();
    public String startPool = "start";
    public int sizeLimit = 1;
    public int rangeLimit = 64;
    public int minHeight = 0;
    public int maxHeight = 255;

    public SpawnCondition(String name) {
        this.name = name;
    }

    SpawnCondition(String name, int weight, Predicate<Biome> canSpawn) {
        this.name = name;
        this.spawnWeight = weight;
        this.canSpawn = canSpawn != null ? canSpawn : biome -> true;
    }

    public JigsawPool getPool(String name) {
        return pools == null ? null : pools.get(name);
    }

    public void buildAll(World world, int x, int y, int z) {
        if (structure != null) {
            structure.structure.build(world, structure, x, y, z, 0, null);
            return;
        }

        JigsawPool pool = getPool(startPool);
        if (pool != null) {
            JigsawPiece piece = pool.get(world.rand);
            if (piece != null) piece.structure.build(world, piece, x, y, z, 0, null);
        }
    }

    public static class WorldCoordinate {
        public final World world;
        public final ChunkPos chunk;
        public final Random rand;

        public WorldCoordinate(World world, ChunkPos chunk, Random rand) {
            this.world = world;
            this.chunk = chunk;
            this.rand = rand;
        }
    }
}
