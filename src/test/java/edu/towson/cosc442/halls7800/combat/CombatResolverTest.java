package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void fullyAbsorbedHitDoesNotApplyPoison() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Player defender = new Player("Defender", new Position(2, 1));
        defender.applyEffect(EffectType.SHIELDED, 5, 4);

        AttackResult result = CombatResolver.resolve(attacker, defender, poisonBite(),
                new ScriptedRng(0, 0, 0, 0));

        assertEquals(0, result.damage());
        assertEquals(4, result.absorbed());
        assertFalse(defender.effects().has(EffectType.POISONED));
    }

    @Test
    void hitThatGetsThroughShieldCanApplyPoison() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Player defender = new Player("Defender", new Position(2, 1));
        defender.applyEffect(EffectType.SHIELDED, 5, 2);

        AttackResult result = CombatResolver.resolve(attacker, defender, poisonBite(),
                new ScriptedRng(0, 0, 0, 0));

        assertEquals(2, result.damage());
        assertEquals(2, result.absorbed());
        assertTrue(defender.effects().has(EffectType.POISONED));
    }

    private static AttackProfile poisonBite() {
        return new AttackProfile(100, 4, 4, DamageType.PHYSICAL, 0,
                EffectType.POISONED, 100, 5, 1, "bite");
    }
}
