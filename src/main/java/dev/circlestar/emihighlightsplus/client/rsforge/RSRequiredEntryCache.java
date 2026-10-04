package dev.circlestar.emihighlightsplus.client.rsforge;

import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.function.Predicate;

/** One classification per entry per immutable requirement snapshot, not per delta. */
public final class RSRequiredEntryCache {
    private Object token;
    private IdentityHashMap<Object, Boolean> required = new IdentityHashMap<>();

    public Comparator<Object> comparator(Object snapshot, Comparator<Object> original,
                                         Predicate<Object> classify, Collection<?> live) {
        if (token != snapshot) {
            token = snapshot;
            required = new IdentityHashMap<>();
        } else if (required.size() > live.size() + 256) {
            // Occasional pruning; do not traverse the repository for each delta.
            var present = new IdentityHashMap<Object, Boolean>();
            for (Object entry : live) present.put(entry, Boolean.TRUE);
            required.keySet().removeIf(entry -> !present.containsKey(entry));
        }
        var cache = required;
        return (left, right) -> {
            boolean leftRequired = cache.computeIfAbsent(left, classify::test);
            boolean rightRequired = cache.computeIfAbsent(right, classify::test);
            int group = Boolean.compare(rightRequired, leftRequired);
            return group != 0 ? group : original.compare(left, right);
        };
    }
}
