package Src.warehouse.planning;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import Src.warehouse.model.ReturnItem;

/**
 * Queue to manage quarantined return items, ordered by latest first (timestamp DESC),
 * ties by returnId ASC.
 */
public class QuarantineQueue {
    private final Queue<ReturnItem> queue = new PriorityQueue<>(
            Comparator.comparing(ReturnItem::getTimestamp).reversed()
                    .thenComparing(ReturnItem::getReturnId)
    );

    public final void add(ReturnItem item) {
        queue.add(item);
    }

    public final ReturnItem poll() {
        return queue.poll();
    }

    public final boolean isEmpty() {
        return queue.isEmpty();
    }
}
