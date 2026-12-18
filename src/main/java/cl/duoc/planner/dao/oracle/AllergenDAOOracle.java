package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DatabaseConnection;
import cl.duoc.planner.dao.AllergenDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.model.Allergen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AllergenDAOOracle implements AllergenDAO {

    @Override
    public List<Allergen> findAll() throws PersistenceException {
        List<Allergen> allergens = new ArrayList<>();
        String sql = "SELECT id_alergeno, nombre FROM alergeno ORDER BY id_alergeno";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                allergens.add(new Allergen(rs.getInt("id_alergeno"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudieron obtener los alérgenos.", e);
        }
        return allergens;
    }

    /** The allergens of one product, read with a connection that is already open. */
    static Set<Allergen> findByProduct(Connection con, String sku) throws SQLException {
        Set<Allergen> allergens = new HashSet<>();
        String sql = "SELECT a.id_alergeno, a.nombre FROM producto_alergeno pa "
                + "JOIN alergeno a ON a.id_alergeno = pa.id_alergeno WHERE pa.sku = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    allergens.add(new Allergen(rs.getInt("id_alergeno"), rs.getString("nombre")));
                }
            }
        }
        return allergens;
    }
}
