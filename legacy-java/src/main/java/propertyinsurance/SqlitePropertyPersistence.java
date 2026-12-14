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
                description TEXT NOT NULL,
                declaredValue REAL NOT NULL
            )
            """;

    private static final String INSERT = """
            INSERT INTO properties (id, description, declaredValue)
            VALUES (?, ?, ?)
            """;

    private static final String UPDATE = """
            UPDATE properties
            SET description = ?, declaredValue = ?
            WHERE id = ?
            """;

    private static final String DELETE = "DELETE FROM properties WHERE id = ?";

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
        boolean exists = findAll().stream()
                .anyMatch(record -> record.id().equals(property.getId()));
        if (exists) {
            update(property.getId(), property.getDescription(), property.getDeclaredValue());
        } else {
            create(property);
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

    @Override
    public CreateResult create(Property property) {
        Objects.requireNonNull(property);
        try (Connection connection = openConnection()) {
            createTableIfNeeded(connection);
            try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
                statement.setString(1, property.getId());
                statement.setString(2, property.getDescription());
                statement.setDouble(3, property.getDeclaredValue());
                statement.executeUpdate();
                return CreateResult.CREATED;
            } catch (SQLException exception) {
                if (exception.getErrorCode() == 19
                        || "23505".equals(exception.getSQLState())) {
                    return CreateResult.DUPLICATE;
                }
                throw exception;
            }
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося створити майно у базі SQLite.", exception);
        }
    }

    @Override
    public UpdateResult update(String id, String description, double declaredValue) {
        try (Connection connection = openConnection()) {
            createTableIfNeeded(connection);
            try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
                statement.setString(1, description);
                statement.setDouble(2, declaredValue);
                statement.setString(3, id);
                int changed = statement.executeUpdate();
                return changed > 0 ? UpdateResult.UPDATED : UpdateResult.NOT_FOUND;
            }
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося виправити майно у базі SQLite.", exception);
        }
    }

    @Override
    public DeleteResult delete(String id) {
        try (Connection connection = openConnection()) {
            createTableIfNeeded(connection);
            try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
                statement.setString(1, id);
                int deleted = statement.executeUpdate();
                return deleted > 0 ? DeleteResult.DELETED : DeleteResult.NOT_FOUND;
            }
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Не вдалося видалити майно з бази SQLite.", exception);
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
