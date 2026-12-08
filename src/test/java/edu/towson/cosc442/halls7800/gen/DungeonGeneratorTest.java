package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class DungeonGeneratorTest {

    @Test
    void sameSeedProducesSameFloorAcrossRepresentativeSeedsAndDepths() {
        DungeonGenerator generator = new DungeonGenerator();
        long[] seeds = {0L, 1L, 42L, 12345L, -987654321L};
        int[] depths = {1, 3, 7, 9};

        for (long seed : seeds) {
            for (int depth : depths) {
                Floor first = generator.generate(depth, seed, true);
                Floor second = generator.generate(depth, seed, true);
                String context = "seed=" + seed + ", depth=" + depth;

                assertEquals(AsciiRenderer.render(first, null, false),
                        AsciiRenderer.render(second, null, false), context);
                assertEquals(first.entrance(), second.entrance(), context);
                assertEquals(first.exit(), second.exit(), context);
                assertEquals(first.rooms().size(), second.rooms().size(), context);
            }
        }
    }
}
