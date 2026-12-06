package co.maxifruver.app.dao;

import co.maxifruver.app.config.DatabaseConnection;
import co.maxifruver.app.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos del catálogo mediante JDBC y consultas parametrizadas. */
public class ProductDao {
    private static final String SELECT_FIELDS = "p.id_producto, p.id_categoria, c.nombre AS categoria, p.nombre, p.descripcion, p.unidad_venta, p.precio, p.disponible";

    public int create(Product product) throws SQLException {
        String sql = "INSERT INTO productos (id_categoria, nombre, descripcion, unidad_venta, precio, disponible) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProduct(statement, product, false);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                throw new SQLException("No se obtuvo el identificador del producto creado.");
            }
        }
    }

    public List<Product> findAll() throws SQLException {
        String sql = "SELECT " + SELECT_FIELDS + " FROM productos p JOIN categorias c ON c.id_categoria = p.id_categoria ORDER BY p.nombre";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (results.next()) products.add(mapProduct(results));
            return products;
        }
    }

    public Optional<Product> findById(int id) throws SQLException {
        String sql = "SELECT " + SELECT_FIELDS + " FROM productos p JOIN categorias c ON c.id_categoria = p.id_categoria WHERE p.id_producto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(mapProduct(results)) : Optional.empty();
            }
        }
    }

    public boolean update(int id, Product product) throws SQLException {
        String sql = "UPDATE productos SET id_categoria = ?, nombre = ?, descripcion = ?, unidad_venta = ?, precio = ?, disponible = ? WHERE id_producto = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProduct(statement, product, false);
            statement.setInt(7, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM productos WHERE id_producto = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private void bindProduct(PreparedStatement statement, Product product, boolean includeId) throws SQLException {
        statement.setInt(1, product.getCategoryId());
        statement.setString(2, product.getName());
        if (product.getDescription() == null || product.getDescription().isBlank()) statement.setNull(3, Types.VARCHAR);
        else statement.setString(3, product.getDescription());
        statement.setString(4, product.getSaleUnit());
        statement.setBigDecimal(5, product.getPrice());
        statement.setBoolean(6, product.isAvailable());
        if (includeId) statement.setInt(7, product.getId());
    }

    private Product mapProduct(ResultSet result) throws SQLException {
        return new Product(result.getInt("id_producto"), result.getInt("id_categoria"),
                result.getString("categoria"), result.getString("nombre"), result.getString("descripcion"),
                result.getString("unidad_venta"), result.getBigDecimal("precio"), result.getBoolean("disponible"));
    }
}
