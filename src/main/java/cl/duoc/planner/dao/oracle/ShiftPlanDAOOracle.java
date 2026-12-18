package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DatabaseConnection;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.dao.ShiftPlanDAO;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.model.ShiftPlan;


import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlanDAOOracle implements ShiftPlanDAO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ProductDAO productDAO = new ProductDAOOracle();

    @Override
    public ShiftPlan findByDate(LocalDate date) throws PersistenceException {
        String sql = "SELECT sku_partida FROM plan_turno WHERE fecha_plan = ?";

        try(Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try(ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String startingSku = rs.getString("sku_partida");
                Product starting = (startingSku == null) ? null : productDAO.findBySku(startingSku);

                return new ShiftPlan(date, starting, findOrders(con, date));
            }

        } catch (SQLException e) {
            throw new PersistenceException("No se pudo obtener el plan del " + date.format(DATE_FORMAT) + ".", e);
        }
    }

    @Override
    public ShiftPlan findLatest() throws PersistenceException {
        String sql = "SELECT MAX(fecha_plan) FROM plan_turno";
        try (Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            rs.next();
            Date latest = rs.getDate(1);

            return (latest == null) ? null : findByDate(latest.toLocalDate());
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo obtener el último plan confirmado.", e);
            
        }
    }


    @Override
    public void save(ShiftPlan plan ) throws PersistenceException {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                releaseOrders(con, plan.getDate());
                deletePlan(con, plan.getDate());
                insertPlan(con,plan);
                insertItems(con, plan);
                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo confirmar el plan del " + plan.getDate().format(DATE_FORMAT) + ".", e);
        }
    }

    @Override
    public void delete(LocalDate date) throws PersistenceException {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                releaseOrders(con, date);
                deletePlan(con, date);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo eliminar el plan del " + date.format(DATE_FORMAT) + ".", e);

        }
    }

    private List<Order> findOrders(Connection con, LocalDate date) throws SQLException {
        String sql = OrderDAOOracle.BASE_SELECT + "JOIN detalle_plan d ON d.codigo_pedido = o.codigo WHERE d.fecha_plan = ? ORDER BY d.posicion";

        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(OrderDAOOracle.mapOrder(con, rs));
                }
            }
        }

        return orders;
    }

    private void releaseOrders(Connection con, LocalDate date) throws SQLException {
        String sql = "UPDATE pedido SET estado = 'PENDIENTE' "
                + "WHERE codigo IN (SELECT codigo_pedido FROM detalle_plan WHERE fecha_plan = ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    private void deletePlan(Connection con, LocalDate date) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM plan_turno WHERE fecha_plan = ?")) {
            ps.setDate(1, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    private void insertPlan(Connection con, ShiftPlan plan) throws SQLException {
        String sql = "INSERT INTO plan_turno (fecha_plan, sku_partida, minutos_produccion, minutos_limpieza) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(plan.getDate()));
            if (plan.getStartingProduct() != null) {
                ps.setString(2, plan.getStartingProduct().getSku());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }

            ps.setInt(3, plan.getProductionMinutes());
            ps.setInt(4, plan.getCleaningMinutes());
            ps.executeUpdate();
        }
    }

    private void insertItems(Connection con, ShiftPlan plan) throws SQLException {
        String sqlItem = "INSERT INTO detalle_plan (fecha_plan, posicion, codigo_pedido) VALUES (?, ?, ?)";

        String sqlStatus = "UPDATE pedido SET estado = 'PLANIFICADO' WHERE codigo = ?";

        try (PreparedStatement psItem = con.prepareStatement(sqlItem);
        PreparedStatement psStatus = con.prepareStatement(sqlStatus)) {
            int seq = 1;
            for (Order o : plan.getOrders()) {
                psItem.setDate(1, Date.valueOf(plan.getDate()));
                psItem.setInt(2, seq++);
                psItem.setString(3, o.getCode());
                psItem.executeUpdate();

                psStatus.setString(1, o.getCode());
                psStatus.executeUpdate();
            }
        }
    }


}
