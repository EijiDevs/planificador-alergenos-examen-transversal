package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DataBaseConnection;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.dao.ShiftPlanDAO;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.Product;
import cl.duoc.planner.model.ShiftPlan;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlanDAOOracle implements ShiftPlanDAO {

    private final ProductDAO productDAO = new ProductDAOOracle();

    @Override
    public ShiftPlan findByDate(LocalDate date) throws PersistenceException {
        String sql = "SELECT starting_sku FROM shift_plan WHERE plan_date = ?";

        try(Connection con = DataBaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try(ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String startingSku = rs.getString("starting_sku");
                Product starting = (startingSku == null) ? null : productDAO.findBySku(startingSku);

                return new ShiftPlan(date, starting, findOrders(con, date));
            }

        } catch (SQLException e) {
            throw new PersistenceException("No se pudo obtener el plan del " + date, e);
        }
    }

    @Override
    public ShiftPlan findLatest() throws PersistenceException {
        String sql = "SELECT MAX(plan_date) FROM shift_plan";
        try (Connection con = DataBaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            rs.next();
            Date latest = rs.getDate(1);

            return (latest == null) ? null : findByDate(latest.toLocalDate());
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo obtener el ultimo plan confirmado", e);
            
        }
    }


    @Override
    public void save(ShiftPlan plan ) throws PersistenceException {
        try (Connection con = DataBaseConnection.getConnection()) {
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
            throw new PersistenceException("No se pudo confirmar el plan del " + plan.getDate(), e);
        }
    }

    @Override
    public void delete(LocalDate date) throws PersistenceException {
        try (Connection con = DataBaseConnection.getConnection()) {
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
            throw new PersistenceException("No se pudo eliminar el plan del " + date, e);

        }
    }

    private List<Order> findOrders(Connection con, LocalDate date) throws SQLException {
        String sql = OrderDAOOracle.BASE_SELECT + "JOIN plan_item i on i.order_code = o.code WHERE i.plan_date = ? ORDER BY i.seq_no";

        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(OrderDAOOracle.mapOrder(rs));
                }
            }
        }

        return orders;
    }

    private void releaseOrders(Connection con, LocalDate date) throws SQLException {
        String sql = "UPDATE customer_order SET status = 'PENDING' " + "WHERE code IN (SELECT order_code FROM plan_item WHERE plan_date = ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    private void deletePlan(Connection con, LocalDate date) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM shift_plan WHERE plan_date = ?")) {
            ps.setDate(1, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    private void insertPlan(Connection con, ShiftPlan plan) throws SQLException {
        String sql = "INSERT INTO shift_plan (plan_date, starting_sku, production_minutes, cleaning_minutes, total_minutes) " + "VALUES (?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(plan.getDate()));
            if (plan.getStartingProduct() != null) {
                ps.setString(2, plan.getStartingProduct().getSku());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }

            ps.setInt(3, plan.getProductionMinutes());
            ps.setInt(4, plan.getCleaningMinutes());
            ps.setInt(5, plan.getTotalMinutes());
            ps.executeUpdate();
        }
    }

    private void insertItems(Connection con, ShiftPlan plan) throws SQLException {
        String sqlItem = "INSERT INTO plan_item (plan_date, seq_no, order_code) VALUES (?,?,?)";

        String sqlStatus = "UPDATE customer_order SET status = 'PLANNED' WHERE code = ?";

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
