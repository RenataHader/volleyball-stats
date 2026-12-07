package volleyball.stats.backend.importer;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpserterTest {

    record Item(int key, String value) {}

    @SuppressWarnings("unchecked")
    private final JpaRepository<Item, Long> repository = mock(JpaRepository.class);

    @Test
    void updatesExistingCreatesMissingAndDeletesUntouched() {
        var kept = new Item(1, "old");
        var stale = new Item(2, "stale");
        var created = new Item(3, "new");
        when(repository.save(any(Item.class))).thenReturn(created);

        var upserter = new Upserter<>(repository, List.of(kept, stale), Item::key);
        var updated = new ArrayList<Item>();

        assertSame(kept, upserter.upsert(1, () -> new Item(1, "x"), updated::add));
        assertSame(created, upserter.upsert(3, () -> created, updated::add));
        upserter.deleteUntouched();

        assertEquals(List.of(kept), updated);
        verify(repository).deleteAll(List.of(stale));
    }

    @Test
    void duplicateKeyInSourceUpdatesInsteadOfCreatingTwice() {
        var created = new Item(5, "new");
        when(repository.save(any(Item.class))).thenReturn(created);

        var upserter = new Upserter<>(repository, List.<Item>of(), Item::key);
        var updated = new ArrayList<Item>();

        upserter.upsert(5, () -> created, updated::add);
        upserter.upsert(5, () -> created, updated::add);

        verify(repository).save(any(Item.class));
        assertEquals(List.of(created), updated);
    }
}
