package propertyinsurance;

import com.google.inject.Inject;
import com.google.inject.Provider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** JDBC-реалізація контракту збереження майна у SQLite. */
public final class SqlitePropertyPersistence implements PropertyPersistence {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS properties (
                id TEXT PRIMARY KEY,
                description TEXT,
                declaredValue REAL
            )
            """;

    private static final String UPSERT = """
            INSERT INTO properties (id, description, declaredValue)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                description = excluded.description,
                declaredValue = excluded.declaredValue
            """;

    private static final String SELECT_ALL = """
            SELECT id, description, declaredValue
            FROM properties
            ORDER BY id ASC
            """;

    private final Provider<Connection> connectionProvider;

    @Inject
    public SqlitePropertyPersistence(Provider<Connection> connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider);
    }

    @Override
    public void save(Property property) {
        Objects.requireNonNull(property, "Майно не задано.");
        if (!property.isValid()) {
            return;
        }

        try (Connection connection = openConnection()) {
            createTableIfNeeded(connection);
            try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
                statement.setString(1, property.getId());
                statement.setString(2, property.getDescription());
                statement.setDouble(3, property.getDeclaredValue());
                statement.executeUpdate();
            }
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося зберегти майно у базі SQLite.", exception);
        }
    }

    @Override
    public List<PropertyRecord> findAll() {
        List<PropertyRecord> properties = new ArrayList<>();
        try (Connection connection = openConnection()) {
            createTableIfNeeded(connection);
            try (Statement statement = connection.createStatement();
                    ResultSet results = statement.executeQuery(SELECT_ALL)) {
                while (results.next()) {
                    properties.add(new PropertyRecord(
                            results.getString("id"),
                            results.getString("description"),
                            results.getDouble("declaredValue")));
                }
            }
            return properties;
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося прочитати майно з бази SQLite.", exception);
        }
    }

    private Connection openConnection() {
        try {
            return connectionProvider.get();
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося відкрити з'єднання з базою SQLite.", exception);
        }
    }

    private void createTableIfNeeded(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }
}
