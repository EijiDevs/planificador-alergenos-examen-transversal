package cl.duoc.planner.dao;
import cl.duoc.planner.model.Order;
import java.util.List;

public interface OrderDAO {
    List<Order> findAll() throws PersistenceException;

    List<Order> findPending() throws PersistenceException;

    boolean existsByCode(String code) throws PersistenceException;

    void insert(Order order) throws PersistenceException;

    void update(Order order) throws PersistenceException;

    void delete(String code) throws  PersistenceException;
}
