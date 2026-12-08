package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    private static final Position TARGET_POSITION = new Position(6, 1);

    @Test
    void thrownHarmfulPotionsApplyTheirEffectsAndIdentifyTheKind() {
        List<ExpectedEffect> cases = List.of(
                new ExpectedEffect(Potion.Kind.POISON, EffectType.POISONED, 6, 2),
                new ExpectedEffect(Potion.Kind.CONFUSION, EffectType.CONFUSED, 8, 0),
                new ExpectedEffect(Potion.Kind.BLINDNESS, EffectType.BLINDED, 10, 0),
                new ExpectedEffect(Potion.Kind.LIQUID_FIRE, EffectType.BURNING, 4, 2));

        for (ExpectedEffect expected : cases) {
            GameSession game = openGame();
            Potion potion = addPotion(game, expected.kind(), 2);
            Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, TARGET_POSITION);
            int slot = game.player().inventory().indexOf(potion);
            int startingHp = target.hp();

            CommandResult result = new ThrowCommand(slot).execute(game);

            assertTrue(result.performed(), expected.kind().toString());
            assertEquals(game.player().actionCost(), result.timeCost(), expected.kind().toString());
            assertEquals(1, potion.quantity(), expected.kind().toString());
            assertEquals(startingHp, target.hp(), expected.kind().toString());
            assertTrue(target.effects().has(expected.effect()), expected.kind().toString());
            assertEquals(expected.duration(), target.effects().remaining(expected.effect()), expected.kind().toString());
            assertEquals(expected.magnitude(), target.effects().magnitude(expected.effect()), expected.kind().toString());
            assertTrue(game.identification().isKnown(expected.kind()), expected.kind().toString());
            assertEquals(Monster.State.HUNTING, target.state(), expected.kind().toString());
            assertEquals(0, game.contents().itemStackCount(), expected.kind().toString());
        }
    }

    @Test
    void throwingAStackedPoisonPotionUsesNormalEffectStacking() {
        GameSession game = openGame();
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, TARGET_POSITION);
        target.applyEffect(EffectType.POISONED, 3, 1);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(3, target.effects().magnitude(EffectType.POISONED));
    }

    @Test
    void poisonImmuneMonsterDoesNotIdentifyThrownPoison() {
        GameSession game = openGame();
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);
        Monster target = addTarget(game, MonsterType.MEMORY_LEAK_OOZE, TARGET_POSITION);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void liquidFireRespectsFireImmunityAndWetness() {
        GameSession immuneGame = openGame();
        Potion immunePotion = addPotion(immuneGame, Potion.Kind.LIQUID_FIRE, 1);
        Monster immuneTarget = addTarget(immuneGame, MonsterType.FIREWALL_ELEMENTAL, TARGET_POSITION);
        new ThrowCommand(immuneGame.player().inventory().indexOf(immunePotion)).execute(immuneGame);

        assertFalse(immuneTarget.effects().has(EffectType.BURNING));
        assertFalse(immuneGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));

        GameSession wetGame = openGame();
        Potion wetPotion = addPotion(wetGame, Potion.Kind.LIQUID_FIRE, 1);
        Monster wetTarget = addTarget(wetGame, MonsterType.OFF_BY_ONE_GOBLIN, TARGET_POSITION);
        wetTarget.applyEffect(EffectType.WET, 5, 0);
        new ThrowCommand(wetGame.player().inventory().indexOf(wetPotion)).execute(wetGame);

        assertFalse(wetTarget.effects().has(EffectType.BURNING));
        assertFalse(wetGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void beneficialPotionIsWastedWithoutIdentificationButStillAlertsMonster() {
        GameSession game = openGame();
        Potion potion = addPotion(game, Potion.Kind.HASTE, 1);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, TARGET_POSITION);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.performed());
        assertTrue(hasMessage(game, "wasted"));
        assertFalse(target.effects().has(EffectType.HASTED));
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void blockedLiquidFireShattersOnTheLastTileAndIgnitesGrassWithoutAffectingTarget() {
        GameSession game = openGame();
        Position launch = game.player().position();
        Position obstruction = new Position(2, 1);
        Position targetPosition = new Position(4, 1);
        game.floor().setTerrain(launch, Terrain.TALL_GRASS);
        game.floor().setTerrain(obstruction, Terrain.CHASM);
        Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, targetPosition);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.performed());
        assertTrue(hasMessage(game, "falls short"));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertTrue(game.contents().fireAt(launch) > 0);
        assertEquals(0, game.contents().itemStackCount());
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void liquidFireIgnitesGrassWhereItHitsTheMonster() {
        GameSession game = openGame();
        game.floor().setTerrain(TARGET_POSITION, Terrain.TALL_GRASS);
        Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, TARGET_POSITION);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(target.effects().has(EffectType.BURNING));
        assertTrue(game.contents().fireAt(TARGET_POSITION) > 0);
        assertEquals(0, game.contents().itemStackCount());
    }

    @Test
    void potionThrowUsesTheExistingRangeAndRejectionRules() {
        GameSession game = openGame();
        Potion potion = addPotion(game, Potion.Kind.POISON, 2);
        Monster outOfRange = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(9, 1));
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertFalse(result.performed());
        assertTrue(result.message().contains("nothing in range"));
        assertEquals(2, potion.quantity());
        assertTrue(outOfRange.isAlive());

        GameSession noTargetGame = openGame();
        Potion unthrown = addPotion(noTargetGame, Potion.Kind.POISON, 2);
        CommandResult noTarget = new ThrowCommand(noTargetGame.player().inventory().indexOf(unthrown))
                .execute(noTargetGame);
        assertFalse(noTarget.performed());
        assertEquals(2, unthrown.quantity());
    }

    @Test
    void successfulPotionThrowTakesOneTurnAndIsRecorded() {
        GameSession game = openGame();
        Potion potion = addPotion(game, Potion.Kind.HASTE, 1);
        addTarget(game, MonsterType.TRAINING_DUMMY, TARGET_POSITION);
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(List.of("T:" + slot), game.recording());
        assertFalse(game.player().inventory().contains(potion));
    }

    @Test
    void throwingDartsStillDamagesMonstersAndLeavesTheDartOnTheFloor() {
        GameSession game = openGame();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 1);
        assertTrue(game.player().inventory().add(darts));
        Monster target = addTarget(game, MonsterType.TRAINING_DUMMY, TARGET_POSITION);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(darts)).execute(game);

        assertTrue(result.performed());
        assertTrue(target.hp() < target.maxHp());
        assertEquals(1, game.itemsAt(TARGET_POSITION).size());
        assertTrue(game.itemsAt(TARGET_POSITION).get(0) instanceof ThrownWeapon);
    }

    private static GameSession openGame() {
        return new GameSession(7L, new FixedFloorSource()
                .add("Test floor", "############", "#@.........#", "############"), "Tester");
    }

    private static Potion addPotion(GameSession game, Potion.Kind kind, int quantity) {
        Potion potion = new Potion(kind, quantity);
        assertTrue(game.player().inventory().add(potion));
        return game.player().inventory().ofType(Potion.class).stream()
                .filter(p -> p.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    private static Monster addTarget(GameSession game, MonsterType type, Position position) {
        Monster target = new Monster(type, position, true);
        game.addMonster(target);
        return target;
    }

    private static boolean hasMessage(GameSession game, String fragment) {
        return game.messages().all().stream().anyMatch(entry -> entry.text().contains(fragment));
    }

    private record ExpectedEffect(Potion.Kind kind, EffectType effect, int duration, int magnitude) {
    }
}
