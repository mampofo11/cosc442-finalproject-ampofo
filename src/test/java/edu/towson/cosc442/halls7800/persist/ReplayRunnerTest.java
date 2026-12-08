package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.ThrowCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Pathfinder;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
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

    @Test
    void successfulPotionThrowIsPreservedBySavedRunReplay() {
        GameSession original = seededGameWithVisibleTarget();
        Potion potion = original.player().inventory().ofType(Potion.class).get(0);
        int slot = original.player().inventory().indexOf(potion);
        var throwResult = original.submit(new ThrowCommand(slot));
        assertTrue(throwResult.performed(), throwResult.message());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession replayed = ReplayRunner.replay(saved);

        assertTrue(saved.actions().contains("T:" + slot));
        assertEquals(original.turn(), replayed.turn());
        assertEquals(original.player().position(), replayed.player().position());
        assertEquals(original.player().hp(), replayed.player().hp());
        assertEquals(original.render(), replayed.render());
        assertEquals(saved.actions(), RunRecord.of(replayed).actions());
    }

    @Test
    void turingEasterEggIsRecreatedBySavedRunReplay() {
        GameSession original = GameFactory.newGame(2024L, "Turing", Difficulty.GRADUATE);
        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession replayed = ReplayRunner.replay(saved);

        assertEquals(original.messages().all().size(), replayed.messages().all().size());
        assertTrue(replayed.messages().all().stream()
                .anyMatch(entry -> entry.text().contains("A green cursor blinks")));
        assertEquals(saved.actions(), RunRecord.of(replayed).actions());
    }

    private static GameSession seededGameWithVisibleTarget() {
        GameSession game = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        moveToDownStairs(game);
        assertTrue(game.submit(StairsCommand.descend()).performed());
        moveWithinThrowRange(game);
        return game;
    }

    private static void moveWithinThrowRange(GameSession game) {
        for (int attempts = 0; attempts < 100; attempts++) {
            if (hasVisibleTarget(game)) {
                return;
            }
            Position destination = Pathfinder.reachableFrom(game.floor(), game.player().position(), true).stream()
                    .filter(position -> !game.isOccupied(position))
                    .filter(position -> canThrowFrom(game, position))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("A seeded monster should be reachable within throw range."));
            Direction direction = nextDirectionToward(game, destination);
            assertNotNull(direction, "A seeded monster should be reachable within throw range.");
            assertTrue(game.submit(new MoveCommand(direction)).performed());
        }
        throw new AssertionError("Could not move into range of a visible monster.");
    }

    private static boolean hasVisibleTarget(GameSession game) {
        return game.monsters().stream().anyMatch(monster ->
                game.player().position().distanceTo(monster.position()) <= ThrownWeapon.RANGE
                        && game.currentFloor().isVisible(monster.position())
                        && LineOfSight.isClear(game.floor(), game.player().position(), monster.position()));
    }

    private static boolean canThrowFrom(GameSession game, Position from) {
        return game.monsters().stream().anyMatch(monster ->
                monster.isAlive() && from.distanceTo(monster.position()) <= ThrownWeapon.RANGE
                        && LineOfSight.isClear(game.floor(), from, monster.position()));
    }

    private static void playPattern(GameSession game, int cycles) {
        for (int i = 0; i < cycles; i++) {
            game.submit(new MoveCommand(Direction.EAST));
            game.submit(new SearchCommand());
            game.submit(new WaitCommand());
        }
    }

    private static void moveToDownStairs(GameSession game) {
        Position exit = game.floor().positionsOf(Terrain.STAIRS_DOWN).get(0);
        for (int attempts = 0; !game.player().position().equals(exit) && attempts < 100; attempts++) {
            Direction direction = nextDirectionToward(game, exit);
            assertNotNull(direction, "Atrium down stairs should be reachable.");
            assertTrue(game.submit(new MoveCommand(direction)).performed());
        }
        assertEquals(exit, game.player().position());
    }

    private static Direction nextDirectionToward(GameSession game, Position destination) {
        List<Position> path = Pathfinder.findPath(game.floor(), game.player().position(), destination,
                true, game::isOccupied);
        if (path.isEmpty()) {
            return null;
        }
        Position next = path.get(0);
        for (Direction direction : Direction.values()) {
            if (game.player().position().step(direction).equals(next)) {
                return direction;
            }
        }
        return null;
    }
}
