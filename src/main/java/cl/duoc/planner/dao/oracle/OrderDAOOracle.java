package cl.duoc.planner.dao.oracle;

import cl.duoc.planner.connection.DatabaseConnection;
import cl.duoc.planner.dao.OrderDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.OrderStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDAOOracle implements OrderDAO {
    static final String BASE_SELECT = "SELECT o.codigo, o.lotes, o.fecha_entrega, o.urgente, o.hora_despacho, o.estado, "
            + "p.sku, p.nombre, p.minutos_lote, p.activo "
            + "FROM pedido o JOIN producto p ON p.sku = o.sku ";

    @Override
    public List<Order> findAll() throws PersistenceException {
        return findList(BASE_SELECT + "ORDER BY o.codigo", "No se pudieron obtener los pedidos.");
    }

    @Override
    public List<Order> findPending() throws PersistenceException {
        return findList(BASE_SELECT + "WHERE o.estado = 'PENDIENTE' ORDER BY o.fecha_entrega, o.codigo",
                "No se pudieron obtener los pedidos pendientes.");
    }

    @Override
    public boolean existsByCode(String code) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo validar el código del pedido.", e);
        }
    }

    @Override
    public void insert(Order o) throws PersistenceException {
        String sql = "INSERT INTO pedido (codigo, sku, lotes, fecha_entrega, urgente, hora_despacho, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getCode());
            ps.setString(2, o.getProduct().getSku());
            ps.setInt(3, o.getBatches());
            ps.setDate(4, Date.valueOf(o.getDeliveryDate()));
            ps.setInt(5, o.isUrgent() ? 1 : 0);
            setDispatchTime(ps, 6, o);
            ps.setString(7, toDatabase(o.getStatus()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo registrar el pedido " + o.getCode() + ".", e);
        }
    }

    @Override
    public void update(Order o) throws PersistenceException {
        String sql = "UPDATE pedido SET sku = ?, lotes = ?, fecha_entrega = ?, urgente = ?, hora_despacho = ? "
                + "WHERE codigo = ? AND estado = 'PENDIENTE'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getProduct().getSku());
            ps.setInt(2, o.getBatches());
            ps.setDate(3, Date.valueOf(o.getDeliveryDate()));
            ps.setInt(4, o.isUrgent() ? 1 : 0);
            setDispatchTime(ps, 5, o);
            ps.setString(6, o.getCode());
            if (ps.executeUpdate() != 1) {
                throw new PersistenceException("El pedido " + o.getCode() + " ya no está pendiente o no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo actualizar el pedido " + o.getCode() + ".", e);
        }
    }

    @Override
    public void delete(String code) throws PersistenceException {
        String sql = "DELETE FROM pedido WHERE codigo = ? AND estado = 'PENDIENTE'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            if (ps.executeUpdate() != 1) {
                throw new PersistenceException("El pedido " + code + " ya no está pendiente o no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo eliminar el pedido " + code + ".", e);
        }
    }

    private List<Order> findList(String sql, String errorMessage) throws PersistenceException {
        List<Order> orders = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(con, rs));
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

    /** Builds an order from a row of BASE_SELECT. */
    static Order mapOrder(Connection con, ResultSet rs) throws SQLException {
        String time = rs.getString("hora_despacho");

        return new Order(
                rs.getString("codigo"),
                ProductDAOOracle.mapProduct(con, rs),
                rs.getInt("lotes"),
                rs.getDate("fecha_entrega").toLocalDate(),
                rs.getInt("urgente") == 1,
                time == null ? null : LocalTime.parse(time),
                fromDatabase(rs.getString("estado")));
    }

    static String toDatabase(OrderStatus status) {
        return status == OrderStatus.PLANNED ? "PLANIFICADO" : "PENDIENTE";
    }

    static OrderStatus fromDatabase(String status) {
        return "PLANIFICADO".equals(status) ? OrderStatus.PLANNED : OrderStatus.PENDING;
    }
}
