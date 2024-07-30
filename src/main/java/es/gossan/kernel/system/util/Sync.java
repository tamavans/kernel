package es.gossan.kernel.system.util;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.util.ConcurrentReferenceHashMap;

public abstract class Sync<D> {

    private final ConcurrentMap<D, AtomicInteger> references = new ConcurrentReferenceHashMap<>();
    private final Lock lock = new ReentrantLock();

    protected AtomicInteger getReference(D data) {
        lock.lock();
        try {
            AtomicInteger hits = references.computeIfAbsent(data, p -> new AtomicInteger(0));
            hits.incrementAndGet();
            return hits;
        } finally {
            lock.unlock();
        }
    }

    protected AtomicInteger removeReference(D data) {
        lock.lock();
        try {
            AtomicInteger e = references.get(data);
            if (e != null && e.decrementAndGet() <= 0) {
                references.remove(e);
            }
            return e;
        } finally {
            lock.unlock();
        }

    }
}
