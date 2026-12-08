package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DataBaseConnection;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class ProductDAOOracle implements ProductDAO {
    @Override
    public List<Product> findAll() throws PersistenceException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM product ORDER BY sku";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    products.add(mapProducts(rs));

                }
        } catch(SQLException e) {
            throw new PersistenceException("No se puedo obtener el catálogo de productos", e);
        }
            return products;
    }

    @Override
    public Product findBySku(String sku) throws PersistenceException {
        String sql = "SELECT * FROM product WHERE sku = ?";
        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProducts(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo buscar el producto" + sku + ".", e);
        }
    }


    @Override
    public boolean existsBySku(String sku) throws PersistenceException {
        return findBySku(sku) != null;
    }

    @Override
    public boolean existsByName(String name, String ownSku) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM product WHERE UPPER(name) = UPPER(?) AND sku <> ?";
        try(Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, ownSku);
            try (ResultSet rs = ps.executeQuery()){
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo validar el nombre del producto",e);
        }
    }

    @Override
    public void insert(Product p) throws PersistenceException{
        String sql = "INSERT INTO product (sku, name, minutes_per_batch, active, milk, egg, peanut, soy, gluten) " + "VALUES (?,?,?,?,?,?,?,?,?)";

        try (Connection con = DataBaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getSku());
            ps.setString(2, p.getName());
            ps.setInt(3,p.getMinutesPerBatch());
            ps.setInt(4, p.isActive() ? 1 : 0);
            setAllergens(ps, 5, p);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo registrar el producto " + p.getSku() + ".", e);
        }
    }

    @Override
    public void update(Product p) throws PersistenceException {
        String sql = "UPDATE product SET name = ?, minutes_per_batch = ?, active = ?, " + "milk = ?, egg = ?, peanut = ?, soy = ?, gluten = ? WHERE sku = ?";
        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setInt(2, p.getMinutesPerBatch());
            ps.setInt(3, p.isActive() ? 1 : 0);
            setAllergens(ps, 4, p);
            ps.setString(9, p.getSku());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo actualziar el producto " + p.getSku() + ".", e);
        }

    }




    private void setAllergens(PreparedStatement ps, int start, Product p) throws SQLException {
        Set<Allergen> a = p.getAllergens();
        ps.setInt(start,     a.contains(Allergen.MILK)   ? 1 : 0);
        ps.setInt(start + 1, a.contains(Allergen.EGG)    ? 1 : 0);
        ps.setInt(start + 2, a.contains(Allergen.PEANUT) ? 1 : 0);
        ps.setInt(start + 3, a.contains(Allergen.SOY)    ? 1 : 0);
        ps.setInt(start + 4, a.contains(Allergen.GLUTEN) ? 1 : 0);
    }


    public static Product mapProducts(ResultSet rs) throws SQLException {
        Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);
        if (rs.getInt("milk") == 1)   allergens.add(Allergen.MILK);
        if (rs.getInt("egg") == 1)    allergens.add(Allergen.EGG);
        if (rs.getInt("peanut") == 1) allergens.add(Allergen.PEANUT);
        if (rs.getInt("soy") == 1)    allergens.add(Allergen.SOY);
        if (rs.getInt("gluten") == 1) allergens.add(Allergen.GLUTEN);

        return new Product(
                rs.getString("sku"),
                rs.getString("name"),
                rs.getInt("minutes_per_batch"),
                allergens,
                rs.getInt("active") == 1);
    }

}
