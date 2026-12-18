package cl.duoc.planner.service;

import cl.duoc.planner.BusinessRuleException;
import cl.duoc.planner.dao.OrderDAO;
import cl.duoc.planner.dao.PersistenceException;
import cl.duoc.planner.dao.ShiftPlanDAO;
import cl.duoc.planner.model.Order;
import cl.duoc.planner.model.OrderStatus;
import cl.duoc.planner.model.PlanItem;
import cl.duoc.planner.model.ShiftPlan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlanner {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ShiftPlanDAO shiftPlanDAO;
    private final OrderDAO orderDAO;

    public ShiftPlanner(ShiftPlanDAO shiftPlanDAO, OrderDAO orderDAO) {
        this.shiftPlanDAO = shiftPlanDAO;
        this.orderDAO = orderDAO;
    }

    /** @return the confirmed plan of that date, or null if there is none. */
    public ShiftPlan findPlan(LocalDate date) throws PersistenceException {
        return shiftPlanDAO.findByDate(date);
    }

    /** @return the confirmed plan of the day before, or null if there is none. */
    public ShiftPlan findPreviousDayPlan(LocalDate date) throws PersistenceException {
        return shiftPlanDAO.findByDate(date.minusDays(1));
    }
    public ShiftPlan newPlan(LocalDate date) throws PersistenceException {
        validateNewPlanDate(date);
        ShiftPlan previous = findPreviousDayPlan(date);

        return new ShiftPlan(date, previous == null ? null : previous.getLastProduct(), new ArrayList<>());
    }

    public void validateNewPlanDate(LocalDate date) throws PersistenceException {
        if(date.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Solo se pueden crear planes desde hoy en adelante");
        }

        if (shiftPlanDAO.findByDate(date) != null ) {
            throw new BusinessRuleException("La fecha " + date.format(DATE_FORMAT) + " ya tiene un plan confirmado");
        }

        ShiftPlan latest = shiftPlanDAO.findLatest();
        if (latest != null && !date.isAfter(latest.getDate())) {
            throw new BusinessRuleException("El plan nuevo debe ser posterior al último plan confirmado (" + latest.getDate().format(DATE_FORMAT) + ")");
        }
    }

    public boolean canModify(LocalDate date) throws PersistenceException {
        ShiftPlan latest = shiftPlanDAO.findLatest();
        return latest != null && latest.getDate().equals(date) && !date.isBefore(LocalDate.now());
    }

    public List<Order> findAvailableOrders(ShiftPlan plan) throws PersistenceException {
        List<Order> available = new ArrayList<>();
        for (Order o : orderDAO.findPending()) {
            if(!plan.containsOrder(o.getCode())) {
                available.add(o);
            }
        }

        ShiftPlan saved = shiftPlanDAO.findByDate(plan.getDate());
        if(saved != null) {
            for (Order o : saved.getOrders()) {
                if(!plan.containsOrder(o.getCode())) {
                    // Taken out of the plan being edited: it is offered as pending, so it shows its LATE mark.
                    o.setStatus(OrderStatus.PENDING);
                    available.add(o);
                }
            }
        }

        return available;
    }

    public List<String> getWarnings(ShiftPlan plan) {
        List<String> warnings = new ArrayList<>();

        if(plan.isExceeded()) {
            warnings.add("Este plan excede el turno normal por " + plan.getOvertimeMinutes() + " minutos. El plan dura " + plan.getTotalMinutes() + " minutos y el turno es de " + ShiftPlan.SHIFT_MINUTES + ". La línea terminaría a las " + plan.getEndTime());
        }

        for (PlanItem item : plan.getItems()) {
            if(!item.meetsDispatch()) {
                warnings.add("El pedido urgente " + item.getOrder().getCode() + " termina a las " + item.getEndTime() + " y su despacho es a las " + item.getOrder().getDispatchTime());
            }
        }
        return warnings;
    }

    /** @param warningAccepted true when the planner already accepted the overtime or late-urgent warnings. */
    public void confirm(ShiftPlan plan, boolean warningAccepted) throws PersistenceException {
        if (plan.isEmpty()) {
            throw new BusinessRuleException("No se puede confirmar un plan vacío");
        }

        if (shiftPlanDAO.findByDate(plan.getDate()) == null) {
            validateNewPlanDate(plan.getDate());
        } else if (!canModify(plan.getDate())) {
            throw new BusinessRuleException("Solo se puede editar el plan confirmado más reciente, y desde hoy en adelante");
        }

        if(!warningAccepted && !getWarnings(plan).isEmpty()) {
            throw new BusinessRuleException("El plan excede el turno o deja un urgente atrasado: debe confirmarse explícitamente");
        }

        shiftPlanDAO.save(plan);

    }

    public void delete(LocalDate date) throws PersistenceException {
        if(!canModify(date)) {
            throw new BusinessRuleException("Solo se puede eliminar el plan confirmado más reciente, y desde hoy en adelante");
        }

        shiftPlanDAO.delete(date);
    }
}
