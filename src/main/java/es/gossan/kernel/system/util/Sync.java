package es.gossan.kernel.system.util;

import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.util.ConcurrentReferenceHashMap;

/**
 * Clase abstracta que proporciona una infraestructura para gestionar el acceso sincronizado a datos mediante un contador de referencias.
 *
 * @param <D>
 *            Tipo de dato que representa la clave de referencia.
 */
public abstract class Sync<D> {

    private final ConcurrentMap<D, AtomicInteger> references = new ConcurrentReferenceHashMap<>();
    private final Lock lock = new ReentrantLock();

    /**
     * Obtiene y aumenta el contador de referencias para un dato específico.
     *
     * @param data
     *            Dato del que se desea obtener la referencia.
     * @return El contador atómico asociado al dato.
     */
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

    /**
     * Disminuye el contador de referencias para un dato específico. Si el contador llega a cero, se elimina la entrada del mapa.
     *
     * @param data
     *            Dato del que se desea remover la referencia.
     * @return El contador atómico asociado al dato antes de la eliminación.
     */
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
