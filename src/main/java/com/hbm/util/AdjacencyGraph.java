package com.hbm.util;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class AdjacencyGraph<T> {

    private final HashMap<T, HashSet<T>> adjacencyMatrix = new HashMap<>();

    public void add(T node, HashSet<T> neighbors) {
        if (contains(node)) {
            return;
        }

        HashSet<T> validNeighbors = new HashSet<>();
        if (neighbors != null) {
            for (T neighbor : neighbors) {
                if (adjacencyMatrix.containsKey(neighbor)) {
                    validNeighbors.add(neighbor);
                    adjacencyMatrix.get(neighbor).add(node);
                }
            }
        }
        adjacencyMatrix.put(node, validNeighbors);
    }

    public boolean contains(T node) {
        return adjacencyMatrix.containsKey(node);
    }

    public boolean isNeighbor(T first, T second) {
        HashSet<T> neighbors = adjacencyMatrix.get(first);
        return neighbors != null && neighbors.contains(second);
    }

    public final Set<T> getKeys() {
        return new HashSet<>(adjacencyMatrix.keySet());
    }

    public HashSet<T> getAllNodesConnectedToNode(T node) {
        HashSet<T> connected = new HashSet<>();
        if (!contains(node)) {
            return connected;
        }

        ArrayDeque<T> queue = new ArrayDeque<>();
        queue.add(node);
        connected.add(node);
        while (!queue.isEmpty()) {
            T current = queue.removeFirst();
            for (T neighbor : adjacencyMatrix.get(current)) {
                if (connected.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return connected;
    }

    public boolean doesPathExist(T from, T to) {
        return getAllNodesConnectedToNode(from).contains(to);
    }

    public Collection<T> removeAllNodesConnectedTo(T node) {
        HashSet<T> connected = getAllNodesConnectedToNode(node);
        for (T entry : connected) {
            remove(entry);
        }
        return connected;
    }

    public void remove(T node) {
        HashSet<T> neighbors = adjacencyMatrix.remove(node);
        if (neighbors == null) {
            return;
        }
        for (T neighbor : neighbors) {
            HashSet<T> set = adjacencyMatrix.get(neighbor);
            if (set != null) {
                set.remove(node);
            }
        }
    }

    public void clear() {
        adjacencyMatrix.clear();
    }

    public int size() {
        return adjacencyMatrix.size();
    }
}
