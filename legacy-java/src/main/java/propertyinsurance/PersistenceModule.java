package propertyinsurance;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Guice-модуль зв'язування предметного контракту з локальним SQLite. */
public final class PersistenceModule extends AbstractModule {
    private final Path databasePath;

    public PersistenceModule() {
        this(Path.of("target", "propertyinsurance.db"));
    }

    public PersistenceModule(Path databasePath) {
        this.databasePath = databasePath.toAbsolutePath().normalize();
    }

    @Override
    protected void configure() {
        bind(PropertyPersistence.class).to(SqlitePropertyPersistence.class);
    }

    @Provides
    Connection provideConnection() {
        try {
            Files.createDirectories(databasePath.getParent());
            return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException(
                    "Не вдалося підготувати файл бази SQLite: " + databasePath,
                    exception);
        }
    }
}
