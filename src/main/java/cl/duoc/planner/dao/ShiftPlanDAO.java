package cl.duoc.planner.dao;

import cl.duoc.planner.model.ShiftPlan;
import javafx.css.CssParser;

import java.time.LocalDate;


public interface ShiftPlanDAO {
    /**@return */
    ShiftPlan findByDate (LocalDate date) throws PersistenceException;

    /**@return*/
    ShiftPlan findLatest() throws PersistenceException;

    void save(ShiftPlan plan) throws PersistenceException;

    void delete(LocalDate date) throws PersistenceException;

}
