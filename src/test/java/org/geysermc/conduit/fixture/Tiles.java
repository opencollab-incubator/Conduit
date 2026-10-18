package org.geysermc.conduit.fixture;

public class Tiles {
    static void init() {
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    TileRegistry.register("tile_" + x + "_" + y + "_" + z);
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            registerEdge(i);
        }
    }

    static void registerEdge(int index) {
        TileRegistry.register("edge_" + index);
    }

    static int search() {
        int found = 0;
        for (int x = 0; x < 500; x++) {
            for (int y = 0; y < 500; y++) {
                for (int z = 0; z < 500; z++) {
                    found += probe(x, y, z);
                }
            }
        }
        return found;
    }

    static int probe(int x, int y, int z) {
        return x ^ y ^ z;
    }
}
