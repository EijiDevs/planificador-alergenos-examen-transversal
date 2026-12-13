package cl.duoc.planner;

import cl.duoc.planner.dao.OrderDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ProductDAO;
import cl.duoc.planner.dao.oracle.OrderDAOOracle;
import cl.duoc.planner.dao.oracle.ProductDAOOracle;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.Product;

public class Main {

    public static void main(String[] args) {
        ProductDAO productDAO = new ProductDAOOracle();
        OrderDAO orderDAO = new OrderDAOOracle();
        try {
            for (Product p : productDAO.findAll()) {
                System.out.println(p.getSku() + " | " + p.getName() + " | " + p.getAllergens());
            }
            for (Order o : orderDAO.findPending()) {
                System.out.println(o.getCode() + " | " + o.getProduct().getName()
                        + " | urgente=" + o.isUrgent() + " " + o.getDispatchTime());
            }
        } catch (PersistenceException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
