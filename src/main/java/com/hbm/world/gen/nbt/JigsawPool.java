package com.hbm.world.gen.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JigsawPool {
    public String fallback;
    private final List<Entry> entries = new ArrayList<Entry>();
    private int totalWeight;

    public void add(JigsawPiece piece, int weight) {
        if (piece == null || weight <= 0) return;
        entries.add(new Entry(piece, weight));
        totalWeight += weight;
    }

    public int getAverageWeight() {
        return entries.isEmpty() ? 0 : totalWeight / entries.size();
    }

    public JigsawPiece get(Random rand) {
        if (entries.isEmpty() || totalWeight <= 0) return null;
        int value = rand.nextInt(totalWeight);
        for (Entry entry : entries) {
            value -= entry.weight;
            if (value < 0) return entry.piece;
        }
        return entries.get(entries.size() - 1).piece;
    }

    private static class Entry {
        private final JigsawPiece piece;
        private final int weight;

        private Entry(JigsawPiece piece, int weight) {
            this.piece = piece;
            this.weight = weight;
        }
    }
}
