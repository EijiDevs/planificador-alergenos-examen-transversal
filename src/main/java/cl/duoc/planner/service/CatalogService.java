package cl.duoc.planner.service;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.dao.oracle.ProductDAOOracle;
import cl.duoc.planner.model.Product;

public class CatalogService {
    private final ProductDAO productDAO = new ProductDAOOracle();

    public void add(Product p) throws PersistenceException {
        if (productDAO.existsBySku(p.getSku())) {
            throw new BusinessRuleException("Ya existe un producto con el SKU " + p.getSku());
        }

        if (productDAO.existsByName(p.getName(), p.getSku())) {
            throw new BusinessRuleException("Ya existe un producto con el nombre " + p.getName());
        }

        productDAO.insert(p);
    }
}
