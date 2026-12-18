package cl.duoc.planner.service;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.AllergenDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.model.Allergen;
import cl.duoc.planner.model.Product;

import java.util.List;
import java.util.ArrayList;

public class CatalogService {
    private final ProductDAO productDAO;
    private final AllergenDAO allergenDAO;

    public CatalogService(ProductDAO productDAO, AllergenDAO allergenDAO) {
        this.productDAO = productDAO;
        this.allergenDAO = allergenDAO;
    }

    public List<Allergen> findAllergens() throws PersistenceException {
        return allergenDAO.findAll();
    }

    public List<Product> findAll() throws PersistenceException {
        return productDAO.findAll();
    }

    public List<Product> findActive() throws PersistenceException {
        List<Product> active = new ArrayList<>();

        for (Product p: productDAO.findAll()) {
            if(p.isActive()) {
                active.add(p);
            }
        }

        return active;
    }

    public void add(Product p) throws PersistenceException {
        validateRequired(p);
        if(productDAO.existsBySku(p.getSku())) {
            throw new BusinessRuleException("Ya existe un producto con el SKU " + p.getSku());
        }

        validateUniqueName(p);
        productDAO.insert(p);
    }

    public void update(Product p) throws PersistenceException {
        validateRequired(p);
        validateUniqueName(p);
        productDAO.update(p);
    }

    public void deactivate(Product p) throws PersistenceException {
        p.setIsActive(false);
        productDAO.update(p);
    }

    /** A product with orders (in any status) is never deleted, only deactivated. */
    public void delete(Product p) throws PersistenceException {
        if (productDAO.hasOrders(p.getSku())) {
            throw new BusinessRuleException("El producto " + p.getSku() + " tiene pedidos: no se puede eliminar, solo desactivar.");
        }
        productDAO.delete(p.getSku());
    }

    private void validateRequired(Product p) {
        if(p.getSku() == null || p.getSku().isBlank()) {
            throw new BusinessRuleException("El SKU es obligatorio");
        }

        if(p.getName() == null || p.getName().isBlank()) {
            throw new BusinessRuleException("El nombre del producto no puede estar vacío");
        }
    }

    public void validateUniqueName(Product p) throws PersistenceException {
        if (productDAO.existsByName(p.getName(), p.getSku())) {
            throw new BusinessRuleException("Ya existe un producto con el nombre " + p.getName());
        }
    }

}
