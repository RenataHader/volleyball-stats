package volleyball.stats.backend.importer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Blokada importu w całej bazie (PostgreSQL advisory lock), żeby dwie instancje aplikacji
 * nie importowały jednocześnie. Blokada jest sesyjna, dlatego trzymamy jedno połączenie
 * przez cały import i zwalniamy ją jawnie przed zwróceniem połączenia do puli.
 */
@Slf4j
@Component
public class ImportLock {

    // Dowolna stała, byle unikalna w obrębie bazy.
    private static final long LOCK_KEY = 0x766F6C6C65794C4BL;

    private final DataSource dataSource;

    public ImportLock(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** @return uchwyt do zamknięcia po imporcie albo pusty, jeśli import trwa w innej instancji */
    public Optional<Handle> tryAcquire() {
        Connection connection = null;

        try {
            connection = dataSource.getConnection();

            try (var statement = connection.prepareStatement("select pg_try_advisory_lock(?)")) {
                statement.setLong(1, LOCK_KEY);

                try (var result = statement.executeQuery()) {
                    if (result.next() && result.getBoolean(1)) {
                        return Optional.of(new Handle(connection));
                    }
                }
            }

            connection.close();
            return Optional.empty();
        } catch (SQLException exception) {
            closeQuietly(connection);
            throw new IllegalStateException("Cannot acquire import lock", exception);
        }
    }

    private static void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
            // połączenie i tak jest już nieużyteczne
        }
    }

    public static final class Handle implements AutoCloseable {
        private final Connection connection;

        private Handle(Connection connection) {
            this.connection = connection;
        }

        @Override
        public void close() {
            try (var statement = connection.prepareStatement("select pg_advisory_unlock(?)")) {
                statement.setLong(1, LOCK_KEY);
                statement.execute();
            } catch (SQLException exception) {
                log.warn("Could not release import lock", exception);
            } finally {
                closeQuietly(connection);
            }
        }
    }
}
