package cl.duoc.planner.service;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.model.Product;

public class CatalogService {
    private final ProductDAO productDAO = new ProductDAO();

    public void add(Product p) {
        if (productDAO.existBySku(p.getSku())) {
            throw new BusinessRuleException("Ya existe un producto con el SKU " + p.getSku());
        }

        if (productDAO.existByName(p.getName())) {
            throw new BusinessRuleException("Ya existe un producto con el nombre " + p.getName());
        }

        productDAO.insert(p);
    }
}
