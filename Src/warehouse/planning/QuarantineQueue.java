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

    public void add(ReturnItem item) {
        queue.add(item);
    }

    public ReturnItem poll() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
