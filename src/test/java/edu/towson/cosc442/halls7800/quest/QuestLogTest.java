package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void lostRequirementsProgressCountsPagesInAStack() {
        GameSession game = GameFactory.newGame(61L, "Tester", Difficulty.UNDERGRADUATE);
        Quest requirements = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        requirements.start();

        assertTrue(game.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        game.quests().update(game);
        assertEquals(1, requirements.progress());

        assertTrue(game.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        game.quests().update(game);
        assertEquals(2, requirements.progress());

        assertTrue(game.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        game.quests().update(game);
        assertEquals(3, requirements.progress());
    }
}
