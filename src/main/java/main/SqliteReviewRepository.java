package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class SqliteReviewRepository implements ReviewRepository {
    private static final String DATABASE_URL = "jdbc:sqlite:data/reviews.db";

    public SqliteReviewRepository() {
        try {
            Files.createDirectories(Path.of("data"));

            try (Connection connection = open(); Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS reviews (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            product_id INTEGER NOT NULL,
                            rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
                            comment TEXT NOT NULL,
                            created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now'))
                        )
                        """);
            }
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Не удалось создать базу данных", e);
        }
    }

    @Override
    public List<Review> findAll(Long productId) {
        String sql = productId == null
                ? "SELECT * FROM reviews ORDER BY created_at DESC, id DESC"
                : "SELECT * FROM reviews WHERE product_id = ? ORDER BY created_at DESC, id DESC";

        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            if (productId != null) {
                statement.setLong(1, productId);
            }

            try (ResultSet rows = statement.executeQuery()) {
                List<Review> reviews = new ArrayList<>();
                while (rows.next()) {
                    reviews.add(readReview(rows));
                }
                return reviews;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось загрузить отзывы", e);
        }
    }

    @Override
    public Optional<Review> findById(long id) {
        String sql = "SELECT * FROM reviews WHERE id = ?";

        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readReview(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось загрузить отзыв", e);
        }
    }

    @Override
    public Review create(ReviewRequest request) {
        String sql = "INSERT INTO reviews (product_id, rating, comment) VALUES (?, ?, ?)";
        long id;

        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, request.productId());
            statement.setInt(2, request.rating());
            statement.setString(3, request.comment());
            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet rows = idStatement.executeQuery("SELECT last_insert_rowid()")) {
                rows.next();
                id = rows.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось сохранить отзыв", e);
        }

        return findById(id).orElseThrow();
    }

    @Override
    public Optional<Review> update(long id, ReviewRequest request) {
        String sql = "UPDATE reviews SET product_id = ?, rating = ?, comment = ? WHERE id = ?";
        int changed;

        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, request.productId());
            statement.setInt(2, request.rating());
            statement.setString(3, request.comment());
            statement.setLong(4, id);
            changed = statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось обновить отзыв", e);
        }

        return changed == 0 ? Optional.empty() : findById(id);
    }

    @Override
    public boolean delete(long id) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM reviews WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось удалить отзыв", e);
        }
    }

    @Override
    public Double averageRating(long productId) {
        String sql = "SELECT AVG(rating) FROM reviews WHERE product_id = ?";

        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, productId);

            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                double average = rows.getDouble(1);
                return rows.wasNull() ? null : average;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось вычислить среднюю оценку", e);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL);
    }

    private Review readReview(ResultSet row) throws SQLException {
        return new Review(
                row.getLong("id"),
                row.getLong("product_id"),
                row.getInt("rating"),
                row.getString("comment"),
                row.getString("created_at")
        );
    }
}
