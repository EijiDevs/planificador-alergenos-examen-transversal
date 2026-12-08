package cl.duoc.planner.dao;
import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.model.Product;
import java.util.List;

public interface ProductDAOInterface {
    List<Product> findAll() throws PersistenceException;

    /**@return */
    Product findBySku(String sku) throws PersistenceException;

    boolean existsBySku(String sku) throws PersistenceException;

    boolean existsByName(String name, String ownSku) throws PersistenceException;

    void insert(Product product) throws PersistenceException;

    void update(Product product) throws PersistenceException;
}
