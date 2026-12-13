package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DataBaseConnection;
import cl.duoc.planner.dao.OrderDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.OrderStatus;
import cl.duoc.planner.model.Product;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class OrderDAOOracle implements OrderDAO {
    static final String BASE_SELECT = "SELECT o.code, o.batches, o.delivery_date, o.urgent, o.dispatch_time, o.status, " + "p.sku, p.name, p.minutes_per_batch, p.active, p.milk, p.egg, p.peanut, p.soy, p.gluten " + "FROM customer_order o JOIN product p ON p.sku = o.sku ";

    @Override
    public List<Order> findAll() throws PersistenceException {
        return findList(BASE_SELECT + "ORDER BY o.code", "No se pudieron obtener los pedidos");
    }

    @Override
    public List<Order> findPending() throws PersistenceException {
        return findList(BASE_SELECT + "WHERE o.status = 'PENDING' ORDER BY o.delivery_date, o.code", "No se pudieron obtener los pedidos pendientes");
    }

    @Override
    public boolean existsByCode(String code) throws  PersistenceException {
        String sql = "SELECT COUNT(*) FROM customer_order WHERE code = ?";
        try (Connection con = DataBaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo validar el código del pedido", e);
        }
    }

    @Override
    public void insert(Order o) throws PersistenceException {
        String sql = "INSERT INTO customer_order (code, sku, batches, delivery_date, urgent, dispatch_time, status) " + "VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DataBaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getCode());
            ps.setString(2, o.getProduct().getSku());
            ps.setInt(3, o.getBatches());
            ps.setDate(4, Date.valueOf(o.getDeliveryDate()));
            ps.setInt(5, o.isUrgent() ? 1: 0);
            setDispatchTime(ps, 6, o);
            ps.setString(7, o.getStatus().name());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("No se pudo registrar el pedido " + o.getCode(), e);
        }
    }

    @Override
    public void update(Order o) throws PersistenceException {
        String sql = "UPDATE customer_order SET sku = ?, batches = ?, delivery_date = ?, urgent = ?, dispatch_time = ? " + "WHERE code = ? AND status = 'PENDING'";

        try (Connection con = DataBaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getProduct().getSku());
            ps.setInt(2, o.getBatches());
            ps.setDate(3, Date.valueOf(o.getDeliveryDate()));
            ps.setInt(4, o.isUrgent() ? 1 : 0);
            setDispatchTime(ps, 5, o);
            ps.setString(6, o.getCode());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("No se puedo actualizar el pedido " + o.getCode(), e);
        }
    }

    @Override
    public void delete(String code) throws PersistenceException {
        String sql = "DELETE FROM customer_order WHERE code = ? AND status = 'PENDING'";

        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("No se puedo eliminar el pedido " + code , e);
        }
    }

    private List<Order> findList(String sql, String errorMessage) throws PersistenceException {
        List<Order> orders = new ArrayList<>();
        try (Connection con = DataBaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            throw new PersistenceException(errorMessage, e);
        }

        return orders;

    }

    private void setDispatchTime(PreparedStatement ps, int index, Order o) throws SQLException {
        if (o.getDispatchTime() != null) {
            ps.setString(index, o.getDispatchTime().toString());
        } else {
            ps.setNull(index, Types.VARCHAR);
        }
    }

    static Order mapOrder (ResultSet rs) throws SQLException {
        Product product = ProductDAOOracle.mapProducts(rs);

        String time = rs.getString("dispatch_time");

        return new Order (
                rs.getString("code"),
                product,
                rs.getInt("batches"),
                rs.getDate("delivery_date").toLocalDate(),
                rs.getInt("urgent") == 1,
                time == null ? null : LocalTime.parse(time),
                OrderStatus.valueOf(rs.getString("status"))
        );
    }


}
