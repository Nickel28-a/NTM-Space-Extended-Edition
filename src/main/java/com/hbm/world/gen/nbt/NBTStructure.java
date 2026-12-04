package com.hbm.world.gen.nbt;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

public class NBTStructure {
    private static final Map<Integer, List<SpawnCondition>> weightedMap = new HashMap<Integer, List<SpawnCondition>>();
    private static final Map<Integer, List<SpawnCondition>> customSpawnMap = new HashMap<Integer, List<SpawnCondition>>();
    private static final Map<String, SpawnCondition> namedMap = new HashMap<String, SpawnCondition>();

    private final ResourceLocation location;
    private Template template;
    private boolean triedLoad;

    public NBTStructure(ResourceLocation location) {
        this.location = location;
    }

    public static void register() {
    }

    public static void registerStructure(int dimension, SpawnCondition spawn) {
        if (spawn == null) return;
        namedMap.put(spawn.name, spawn);
        Map<Integer, List<SpawnCondition>> target = spawn.checkCoordinates != null && !isDefaultWeightedSpawn(spawn)
                ? customSpawnMap
                : weightedMap;
        target.computeIfAbsent(dimension, k -> new ArrayList<SpawnCondition>()).add(spawn);
    }

    public static void registerStructure(SpawnCondition spawn, int[] dimensions) {
        if (dimensions == null) return;
        for (int dimension : dimensions) registerStructure(dimension, spawn);
    }

    public static void registerNullWeight(int dimension, int weight) {
        registerNullWeight(dimension, weight, null);
    }

    public static void registerNullWeight(int dimension, int weight, Predicate<Biome> canSpawn) {
        if (weight <= 0) return;
        weightedMap.computeIfAbsent(dimension, k -> new ArrayList<SpawnCondition>())
                .add(new SpawnCondition("__null_" + dimension + "_" + weight, weight, canSpawn));
    }

    public static List<String> listStructures() {
        List<String> names = new ArrayList<String>(namedMap.keySet());
        Collections.sort(names);
        return names;
    }

    public static SpawnCondition getStructure(String name) {
        return namedMap.get(name);
    }

    public static void saveArea(String name, World world, int x, int y, int z, int sizeX, int sizeY, int sizeZ, Set<?> ignoredBlocks) {
        Template template = new Template();
        template.takeBlocksFromWorld(world, new BlockPos(x, y, z), new BlockPos(sizeX, sizeY, sizeZ), true, Blocks.STRUCTURE_VOID);
        NBTTagCompound tag = template.writeToNBT(new NBTTagCompound());

        File out = new File("structures", name.endsWith(".nbt") ? name : name + ".nbt");
        File parent = out.getParentFile();
        if (parent != null) parent.mkdirs();
        try (FileOutputStream stream = new FileOutputStream(out)) {
            CompressedStreamTools.writeCompressed(tag, stream);
        } catch (Exception ignored) {
        }
    }

    public void build(World world, int x, int y, int z) {
        build(world, x, y, z, 0);
    }

    public void build(World world, int x, int y, int z, int rotation) {
        Template template = load();
        if (template == null || world == null) return;
        PlacementSettings settings = new PlacementSettings()
                .setMirror(Mirror.NONE)
                .setRotation(rotationFromInt(rotation))
                .setIgnoreEntities(false)
                .setIgnoreStructureBlock(true);
        template.addBlocksToWorld(world, new BlockPos(x, y, z), settings, 2);
    }

    public void build(World world, JigsawPiece piece, int x, int y, int z, int rotation, String fromPool) {
        if (piece != null) {
            if (piece.alignToTerrain) y = world.getHeight(new BlockPos(x, 0, z)).getY();
            y += piece.heightOffset;
        }
        build(world, x, y, z, rotation);
    }

    public List<JigsawConnection> getConnectionPool(EnumFacing facing, String pool) {
        return Collections.emptyList();
    }

    public int rotateX(int x, int z, int rotation) {
        switch (Math.floorMod(rotation, 4)) {
            case 1: return z;
            case 2: return -x;
            case 3: return -z;
            default: return x;
        }
    }

    public int rotateZ(int x, int z, int rotation) {
        switch (Math.floorMod(rotation, 4)) {
            case 1: return -x;
            case 2: return -z;
            case 3: return x;
            default: return z;
        }
    }

    private Template load() {
        if (triedLoad) return template;
        triedLoad = true;

        String path = "assets/" + location.getNamespace() + "/" + location.getPath();
        try (InputStream stream = NBTStructure.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) return null;
            Template loaded = new Template();
            loaded.read(CompressedStreamTools.readCompressed(stream));
            template = loaded;
        } catch (Exception ignored) {
            template = null;
        }
        return template;
    }

    private static Rotation rotationFromInt(int rotation) {
        switch (Math.floorMod(rotation, 4)) {
            case 1: return Rotation.CLOCKWISE_90;
            case 2: return Rotation.CLOCKWISE_180;
            case 3: return Rotation.COUNTERCLOCKWISE_90;
            default: return Rotation.NONE;
        }
    }

    private static boolean isDefaultWeightedSpawn(SpawnCondition spawn) {
        return spawn.structure != null || spawn.start != null || (spawn.pools != null && !spawn.pools.isEmpty());
    }

    public static class GenStructure extends MapGenStructure {
        private static final int DEFAULT_MIN_CHUNKS = 8;
        private static final int DEFAULT_MAX_CHUNKS = 32;
        private final Random rand = new Random();
        private World world;
        private SpawnCondition nextSpawn;

        public void generateStructures(World world, Random random, IChunkProvider chunkProvider, int chunkX, int chunkZ) {
            this.world = world;
            SpawnCondition spawn = getStructureAt(world, chunkX, chunkZ);
            if (spawn == null) return;

            int x = chunkX * 16 + 8;
            int z = chunkZ * 16 + 8;
            int y = world.getHeight(new BlockPos(x, 0, z)).getY();
            y = Math.max(spawn.minHeight, Math.min(spawn.maxHeight, y));
            if (spawn.structure != null) {
                spawn.structure.structure.build(world, spawn.structure, x, y, z, random.nextInt(4), null);
            } else {
                spawn.buildAll(world, x, y, z);
            }
        }

        @Override
        public String getStructureName() {
            return "NBTStructures";
        }

        @Override
        public BlockPos getNearestStructurePos(World world, BlockPos pos, boolean findUnexplored) {
            return null;
        }

        @Override
        protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
            nextSpawn = getSpawnAtCoords(chunkX, chunkZ);
            return nextSpawn != null;
        }

        @Override
        protected StructureStart getStructureStart(int chunkX, int chunkZ) {
            return new Start(world, rand, nextSpawn, chunkX, chunkZ);
        }

        public SpawnCondition getStructureAt(World world, int chunkX, int chunkZ) {
            this.world = world;
            rand.setSeed(world.getSeed());
            long xSeed = rand.nextLong();
            long zSeed = rand.nextLong();
            rand.setSeed((long) chunkX * xSeed ^ (long) chunkZ * zSeed ^ world.getSeed());
            rand.nextInt();
            return getSpawnAtCoords(chunkX, chunkZ);
        }

        private SpawnCondition getSpawnAtCoords(int chunkX, int chunkZ) {
            if (world == null) return null;
            int dimension = world.provider.getDimension();
            List<SpawnCondition> custom = customSpawnMap.get(dimension);
            if (custom != null) {
                SpawnCondition.WorldCoordinate coordinate = new SpawnCondition.WorldCoordinate(world, new ChunkPos(chunkX, chunkZ), rand);
                for (SpawnCondition spawn : custom) {
                    if (spawn.checkCoordinates.test(coordinate)) return spawn;
                }
            }

            List<SpawnCondition> weighted = weightedMap.get(dimension);
            if (weighted == null || weighted.isEmpty()) return null;

            int max = getStructureMaxChunks();
            int min = Math.min(getStructureMinChunks(), max - 1);
            int regionX = Math.floorDiv(chunkX, max);
            int regionZ = Math.floorDiv(chunkZ, max);
            rand.setSeed((long) regionX * 341873128712L + (long) regionZ * 132897987541L + world.getSeed() + 996996996L - dimension);
            int candidateX = regionX * max + rand.nextInt(Math.max(1, max - min)) + min;
            int candidateZ = regionZ * max + rand.nextInt(Math.max(1, max - min)) + min;
            if (chunkX != candidateX || chunkZ != candidateZ) return null;

            Biome biome = world.getBiome(new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8));
            return findSpawn(weighted, biome);
        }

        private SpawnCondition findSpawn(List<SpawnCondition> weighted, Biome biome) {
            int total = 0;
            List<SpawnCondition> valid = new ArrayList<SpawnCondition>();
            for (SpawnCondition spawn : weighted) {
                if (spawn.canSpawn == null || spawn.canSpawn.test(biome)) {
                    total += Math.max(0, spawn.spawnWeight);
                    valid.add(spawn);
                }
            }
            if (total <= 0) return null;

            int value = rand.nextInt(total);
            for (SpawnCondition spawn : valid) {
                value -= Math.max(0, spawn.spawnWeight);
                if (value < 0) return spawn.structure == null && spawn.start == null && (spawn.pools == null || spawn.pools.isEmpty()) ? null : spawn;
            }
            return null;
        }

        private static int getStructureMinChunks() {
            return getStructureConfigInt("structureMinChunks", DEFAULT_MIN_CHUNKS);
        }

        private static int getStructureMaxChunks() {
            return Math.max(2, getStructureConfigInt("structureMaxChunks", DEFAULT_MAX_CHUNKS));
        }

        private static int getStructureConfigInt(String field, int fallback) {
            try {
                Class<?> config = Class.forName("com.hbm.config.StructureConfig");
                return config.getField(field).getInt(null);
            } catch (Throwable ignored) {
                return fallback;
            }
        }
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        public Start(World world, Random rand, SpawnCondition spawn, int chunkX, int chunkZ) {
            super(chunkX, chunkZ);
            if (spawn == null) return;
            int x = chunkX * 16 + 8;
            int z = chunkZ * 16 + 8;
            int y = world.getHeight(new BlockPos(x, 0, z)).getY();
            y = Math.max(spawn.minHeight, Math.min(spawn.maxHeight, y));
            if (spawn.structure != null) {
                spawn.structure.structure.build(world, spawn.structure, x, y, z, rand.nextInt(4), null);
            } else {
                spawn.buildAll(world, x, y, z);
            }
            updateBoundingBox();
        }
    }

    public static class JigsawConnection {
        public final BlockPos pos;
        public final EnumFacing dir;
        public String targetName;
        public boolean isRollable;
        public String poolName;
        public int placementPriority;
        public int selectionPriority;

        public JigsawConnection(BlockPos pos, EnumFacing dir) {
            this.pos = pos;
            this.dir = dir;
        }
    }
}
