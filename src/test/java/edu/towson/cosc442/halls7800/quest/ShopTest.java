package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void fullPackRejectsPurchaseWithoutSpendingGoldOrRemovingStock() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(42L));
        Player player = fullPack(18);
        Identification identification = new Identification(new SplitMixRng(43L));
        Item armor = shop.stock().get(10);
        int price = Shop.buyPrice(armor);
        player.addGold(price);

        String message = shop.buy(10, player, identification);

        assertTrue(message.contains("pack's full"));
        assertEquals(price, player.gold());
        assertTrue(shop.stock().contains(armor));
        assertFalse(player.inventory().contains(armor));
    }

    @Test
    void fullPackCanStillBuyAnItemThatStacks() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(42L));
        Player player = fullPack(17);
        Potion heldPotion = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(player.inventory().add(heldPotion));
        Identification identification = new Identification(new SplitMixRng(43L));
        Item stockedPotion = shop.stock().get(1);
        int price = Shop.buyPrice(stockedPotion);
        player.addGold(price);

        String message = shop.buy(1, player, identification);

        assertTrue(message.startsWith("You buy"));
        assertEquals(0, player.gold());
        assertEquals(2, heldPotion.quantity());
        assertFalse(shop.stock().contains(stockedPotion));
    }

    private static Player fullPack(int filledSlots) {
        Player player = new Player("Tester", new Position(1, 1));
        for (int i = 0; i < filledSlots; i++) {
            assertTrue(player.inventory().add(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));
        }
        return player;
    }
}
