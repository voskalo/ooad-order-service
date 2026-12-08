package ua.edu.ucu.apps.orders.delivery;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import ua.edu.ucu.apps.orders.order.Item;

/** Delivers by Ukrposhta. */
public class PostDeliveryStrategy implements Delivery {
    @Override
    public String deliver(List<Item> items) {
        long tracking = ThreadLocalRandom.current().nextLong(100_000_000L, 1_000_000_000L);
        return "Ukrposhta: " + items.size() + " item(s), tracking RR" + tracking + "UA";
    }
}
