package cl.duoc.planner.service;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.OrderDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.model.Order;

import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO;

    public OrderService(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
    }

    public List<Order> findAll() throws PersistenceException {
        return orderDAO.findAll();
    }

    public List<Order> findPending() throws PersistenceException {
        return orderDAO.findPending();
    }

    public void add(Order o) throws PersistenceException {
        if(o.getCode() == null || o.getCode().isBlank()) {
            throw new BusinessRuleException("El código del pedido es obligatorio");
        }

        if(orderDAO.existsByCode(o.getCode())) {
            throw new BusinessRuleException("Ya existe un pedido con el código " + o.getCode());
        }

        validateProduct(o);
        orderDAO.insert(o);
    }

    public void update(Order o) throws PersistenceException {
        validateEditable(o);
        validateProduct(o);
        orderDAO.update(o);
    }

    public void delete(Order o) throws PersistenceException{
        validateEditable(o);
        orderDAO.delete(o.getCode());
    }

    private void validateEditable(Order o) {
        if(!o.isEditable()) {
            throw new BusinessRuleException("El pedido " + o.getCode() + " ya está planificado: no se puede modificar ni eliminar");
        }
    }

    private void validateProduct(Order o) {
        if (o.getProduct() == null) {
            throw  new BusinessRuleException("Selecciona el producto del pedido");
        }

        if(!o.getProduct().isActive()) {
            throw new BusinessRuleException("El producto " + o.getProduct().getName() + " está desactivado");
        }
    }
}
