package ua.edu.ucu.apps.orders.delivery;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import ua.edu.ucu.apps.orders.order.Item;

/** Delivers by DHL courier. */
public class DhlDeliveryStrategy implements Delivery {
    @Override
    public String deliver(List<Item> items) {
        long tracking = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        return "DHL Express: " + items.size() + " item(s), tracking JD" + tracking;
    }
}
