package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile or potion from a pack slot at the nearest visible monster within range.
 * Missiles land where their flight stops and can be picked up again; potions shatter on impact.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon) && !(item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (item instanceof Potion potion) {
            player.inventory().removeOne(potion);
            shatterPotion(session, potion, target, landing);
            return CommandResult.acted(player.actionCost());
        }

        ThrownWeapon missiles = (ThrownWeapon) item;
        ThrownWeapon one = (ThrownWeapon) player.inventory().removeOne(missiles);
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, one.profile(player.accuracy()), true);
            session.placeItem(target.position(), one);
        } else {
            session.placeItem(landing, one);
            session.message("The " + one.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    private static void shatterPotion(GameSession session, Potion potion, Monster target, Position landing) {
        boolean hitsTarget = landing.equals(target.position());
        if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, landing);
        }
        if (!hitsTarget) {
            session.message("The " + potion.name(session.identification()) + " falls short and shatters.");
            return;
        }
        target.alert();
        target.setLastKnownPlayerPosition(session.player().position());

        EffectType effect;
        int duration;
        int magnitude;
        switch (potion.kind()) {
            case POISON -> {
                effect = EffectType.POISONED;
                duration = 6;
                magnitude = 2;
            }
            case CONFUSION -> {
                effect = EffectType.CONFUSED;
                duration = 8;
                magnitude = 0;
            }
            case BLINDNESS -> {
                effect = EffectType.BLINDED;
                duration = 10;
                magnitude = 0;
            }
            case LIQUID_FIRE -> {
                effect = EffectType.BURNING;
                duration = 4;
                magnitude = 2;
            }
            default -> {
                session.message("The potion shatters on " + target.object() + ", but it is wasted.");
                return;
            }
        }

        EffectManager.Outcome outcome = target.applyEffect(effect, duration, magnitude);
        if (outcome == EffectManager.Outcome.APPLIED || outcome == EffectManager.Outcome.STACKED) {
            boolean newlyKnown = session.identification().learn(potion.kind());
            String prefix = newlyKnown
                    ? "It was a potion of " + potion.kind().displayName() + "! "
                    : "";
            session.message(prefix + target.subject() + " " + target.verb("are") + " " + effect.adjective() + ".");
        } else {
            session.message("The potion shatters on " + target.object() + ", but has no effect.");
        }
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
