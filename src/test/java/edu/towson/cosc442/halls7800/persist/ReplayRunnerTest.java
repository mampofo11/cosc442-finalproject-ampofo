package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        playPattern(original, 5);

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void savedRecordCanReconstructAnIntermediatePrefix() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        playPattern(original, 5);

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession expectedPrefix = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        playPattern(expectedPrefix, 2);
        GameSession replayedPrefix = ReplayRunner.replay(saved, 6);

        assertEquals(expectedPrefix.turn(), replayedPrefix.turn());
        assertEquals(expectedPrefix.player().position(), replayedPrefix.player().position());
        assertEquals(expectedPrefix.player().hp(), replayedPrefix.player().hp());
        assertEquals(expectedPrefix.player().satiety(), replayedPrefix.player().satiety());
        assertEquals(expectedPrefix.render(), replayedPrefix.render());
        assertEquals(RunRecord.of(expectedPrefix).actions(), RunRecord.of(replayedPrefix).actions());
    }

    private static void playPattern(GameSession game, int cycles) {
        for (int i = 0; i < cycles; i++) {
            game.submit(new MoveCommand(Direction.EAST));
            game.submit(new SearchCommand());
            game.submit(new WaitCommand());
        }
    }
}
