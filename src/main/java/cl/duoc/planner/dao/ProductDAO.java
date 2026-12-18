package cl.duoc.planner.dao;

import cl.duoc.planner.model.Product;

import java.util.List;

public interface ProductDAO {
    List<Product> findAll() throws PersistenceException;

    /** @return el producto, o null si no existe. */
    Product findBySku(String sku) throws PersistenceException;

    boolean existsBySku(String sku) throws PersistenceException;

    boolean existsByName(String name, String ownSku) throws PersistenceException;

    void insert(Product product) throws PersistenceException;

    void update(Product product) throws PersistenceException;

    /** @return true if the product has at least one order, in any status. */
    boolean hasOrders(String sku) throws PersistenceException;

    void delete(String sku) throws PersistenceException;
}
