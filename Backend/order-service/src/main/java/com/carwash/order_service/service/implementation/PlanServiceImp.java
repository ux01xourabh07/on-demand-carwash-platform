package com.carwash.order_service.service.implementation;

import com.carwash.order_service.dto.PlanDTO;
import com.carwash.order_service.exception.*;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.repository.PlanDAO;
import com.carwash.order_service.service.PlanService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanServiceImp implements PlanService {

    private final PlanDAO planDAO;

    public PlanServiceImp(PlanDAO planDAO, RabbitTemplate rabbitTemplate) {
        this.planDAO = planDAO;
    }

    @Override
    public boolean createPlan(PlanDTO dto) {
        try {
            Plan pkg = new Plan( dto);
            planDAO.save(pkg);
            return true;
        } catch (Exception ex) {
            throw new InternalServiceException("Failed to create plan", ex);
        }
    }

    @Override
    public boolean createPlans(List<PlanDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            throw new BadRequestException("Plan list cannot be null or empty");
        }

        try {
            for (PlanDTO dto : dtoList) {
                Plan pkg = new Plan(dto);
                planDAO.save(pkg);
            }
            return true;
        } catch (Exception ex) {
            throw new InternalServiceException("Failed to create plans", ex);
        }
    }

    @Override
    public List<Plan> getAllPlans() {
        return planDAO.findAll();
    }
    @Override
    public List<Plan> getAllPlansActive() {
        return planDAO.findAllByActiveTrue();
    }

    @Override
    public Plan getPlanById(Long id) {

        return planDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found with ID: " + id));
    }
    @Override
    public String deletePlanByID(Long orderID)
    {
        Plan plan=planDAO.findById(orderID)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found with ID: " + orderID+". Fails to delete plan"));
        planDAO.delete(plan);
        return "Plan is deleted by OrderID: "+orderID;
    }

    @Override
    public Plan updatePlan(Plan plan) {
        Plan planOpt =planDAO.findById(plan.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found with ID: " + plan.getId()+". Fails to update planOpt"));
        planOpt.setPlanName(plan.getPlanName());
        planOpt.setPrice(plan.getPrice());
        planOpt.setDescription(plan.getDescription());
        return planDAO.save(planOpt);
    }

    @Override
    public boolean toggleActiveStatus(Long id) {
        Plan plan = planDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with ID: " + id));

        plan.setActive(!plan.isActive());
        planDAO.save(plan);
        return plan.isActive();
    }

}
