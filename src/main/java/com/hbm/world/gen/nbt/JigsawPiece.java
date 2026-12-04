package com.hbm.world.gen.nbt;

import net.minecraft.block.Block;
import net.minecraft.world.gen.structure.StructureComponent;

import java.util.Map;

public class JigsawPiece {
    public final String name;
    public final NBTStructure structure;
    public Map<Block, StructureComponent.BlockSelector> blockTable;
    public boolean conformToTerrain;
    public boolean alignToTerrain;
    public int heightOffset;
    public StructureComponent.BlockSelector platform;
    public int instanceLimit = Integer.MAX_VALUE;
    public boolean required;

    public JigsawPiece(String name, NBTStructure structure) {
        this(name, structure, 0);
    }

    public JigsawPiece(String name, NBTStructure structure, int heightOffset) {
        this.name = name;
        this.structure = structure;
        this.heightOffset = heightOffset;
    }
}
