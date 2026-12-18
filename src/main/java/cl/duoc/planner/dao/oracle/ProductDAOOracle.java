package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DatabaseConnection;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOOracle implements ProductDAO {

    @Override
    public List<Product> findAll() throws PersistenceException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT sku, nombre, minutos_lote, activo FROM producto ORDER BY sku";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapProduct(con, rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo obtener el catálogo de productos.", e);
        }
        return products;
    }

    @Override
    public Product findBySku(String sku) throws PersistenceException {
        String sql = "SELECT sku, nombre, minutos_lote, activo FROM producto WHERE sku = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduct(con, rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo buscar el producto " + sku + ".", e);
        }
    }

    @Override
    public boolean existsBySku(String sku) throws PersistenceException {
        return findBySku(sku) != null;
    }

    @Override
    public boolean existsByName(String name, String ownSku) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM producto WHERE UPPER(nombre) = UPPER(?) AND sku <> ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, ownSku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo validar el nombre del producto.", e);
        }
    }

    @Override
    public void insert(Product p) throws PersistenceException {
        String sql = "INSERT INTO producto (sku, nombre, minutos_lote, activo) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getSku());
                ps.setString(2, p.getName());
                ps.setInt(3, p.getMinutesPerBatch());
                ps.setInt(4, p.isActive() ? 1 : 0);
                ps.executeUpdate();
                saveAllergens(con, p);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo registrar el producto " + p.getSku() + ".", e);
        }
    }

    @Override
    public void update(Product p) throws PersistenceException {
        String sql = "UPDATE producto SET nombre = ?, minutos_lote = ?, activo = ? WHERE sku = ?";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getName());
                ps.setInt(2, p.getMinutesPerBatch());
                ps.setInt(3, p.isActive() ? 1 : 0);
                ps.setString(4, p.getSku());
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    throw new PersistenceException("El producto " + p.getSku() + " ya no existe.");
                }
                saveAllergens(con, p);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo actualizar el producto " + p.getSku() + ".", e);
        }
    }

    @Override
    public boolean hasOrders(String sku) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE sku = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo revisar si el producto " + sku + " tiene pedidos.", e);
        }
    }

    /** Its allergens go with it: producto_alergeno has ON DELETE CASCADE. */
    @Override
    public void delete(String sku) throws PersistenceException {
        String sql = "DELETE FROM producto WHERE sku = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku);
            if (ps.executeUpdate() != 1) {
                throw new PersistenceException("El producto " + sku + " ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo eliminar el producto " + sku + ".", e);
        }
    }

    /** Replaces the product's allergens: deletes the old rows and inserts the current ones. */
    private void saveAllergens(Connection con, Product p) throws SQLException {
        try (PreparedStatement delete = con.prepareStatement("DELETE FROM producto_alergeno WHERE sku = ?");
             PreparedStatement insert = con.prepareStatement("INSERT INTO producto_alergeno (sku, id_alergeno) VALUES (?, ?)")) {
            delete.setString(1, p.getSku());
            delete.executeUpdate();

            for (Allergen a : p.getAllergens()) {
                insert.setString(1, p.getSku());
                insert.setInt(2, a.getId());
                insert.executeUpdate();
            }
        }
    }

    /** Builds a product from a row with sku, nombre, minutos_lote and activo, and reads its allergens. */
    static Product mapProduct(Connection con, ResultSet rs) throws SQLException {
        String sku = rs.getString("sku");
        return new Product(
                sku,
                rs.getString("nombre"),
                rs.getInt("minutos_lote"),
                AllergenDAOOracle.findByProduct(con, sku),
                rs.getInt("activo") == 1);
    }
}
