package cl.duoc.planner.dao;

import cl.duoc.planner.model.ShiftPlan;

import java.time.LocalDate;


public interface ShiftPlanDAO {
    /** @return the confirmed plan of that date, or null if there is none. */
    ShiftPlan findByDate (LocalDate date) throws PersistenceException;

    /** @return the most recent confirmed plan, or null if there are none. */
    ShiftPlan findLatest() throws PersistenceException;

    /** Saves the plan (replacing the one of the same date) and marks its orders as planned, in one transaction. */
    void save(ShiftPlan plan) throws PersistenceException;

    /** Deletes the plan of that date and returns its orders to pending, in one transaction. */
    void delete(LocalDate date) throws PersistenceException;

}
