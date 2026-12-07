package volleyball.stats.backend.importer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Synchronizacja zbioru rekordów z danymi z FIVB: istniejący rekord jest aktualizowany,
 * brakujący dodawany, a (opcjonalnie) nieodwiedzone na końcu usuwane.
 * Jedna instancja obsługuje jedną "paczkę" rekordów, np. statystyki jednego meczu.
 */
final class Upserter<E, K> {

    private final JpaRepository<E, ?> repository;
    private final Map<K, E> byKey = new HashMap<>();
    private final Set<K> touched = new HashSet<>();

    Upserter(JpaRepository<E, ?> repository, Collection<E> current, Function<E, K> keyOf) {
        this.repository = repository;
        current.forEach(entity -> byKey.put(keyOf.apply(entity), entity));
    }

    /** Aktualizuje rekord o danym kluczu albo tworzy nowy; zwraca zapisany rekord. */
    E upsert(K key, Supplier<E> create, Consumer<E> update) {
        var entity = byKey.get(key);

        if (entity == null) {
            entity = repository.save(create.get());
            byKey.put(key, entity);
        } else {
            update.accept(entity);
        }

        touched.add(key);
        return entity;
    }

    /** Usuwa rekordy, których nie dotknął żaden {@link #upsert}. */
    void deleteUntouched() {
        var stale = byKey.entrySet().stream()
                .filter(entry -> !touched.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .toList();

        repository.deleteAll(stale);
    }
}
