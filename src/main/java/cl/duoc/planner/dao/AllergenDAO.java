package cl.duoc.planner.dao;

import cl.duoc.planner.model.Allergen;

import java.util.List;

public interface AllergenDAO {
    /** @return the allergens the plant recognizes, ordered by id. */
    List<Allergen> findAll() throws PersistenceException;
}
