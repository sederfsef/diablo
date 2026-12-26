package diadlo.module.impl.combat;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Ordered receive queue. The owning module serializes access with its state. */
final class BackTrackQueue<T, S> implements Iterable<BackTrackQueue.Entry<T, S>> {
    record Entry<T, S>(T packet, S listener, long received) {}
    private final ArrayDeque<Entry<T, S>> entries = new ArrayDeque<>();

    /** Returns true when the source's soft packet limit requests an immediate flush. */
    boolean add(T packet, S session, long received, int flushLimit) {
        entries.addLast(new Entry<>(packet, session, received));
        return entries.size() >= flushLimit;
    }

    Entry<T, S> poll(long through, S currentSession) {
        while (!entries.isEmpty() && entries.peekFirst().received() <= through) {
            Entry<T, S> entry = entries.removeFirst();
            if (entry.listener() == currentSession) return entry;
        }
        return null;
    }

    Entry<T, S> peekFirst() { return entries.peekFirst(); }
    boolean isEmpty() { return entries.isEmpty(); }
    int size() { return entries.size(); }
    void clear() { entries.clear(); }
    @Override public Iterator<Entry<T, S>> iterator() { return entries.iterator(); }
}
