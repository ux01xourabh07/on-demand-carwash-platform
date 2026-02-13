package com.carwash.order_service.service;


import com.carwash.order_service.dto.PlanDTO;
import com.carwash.order_service.model.Plan;

import java.util.List;

public interface PlanService {
    boolean createPlan(PlanDTO dto);
    boolean createPlans(List<PlanDTO> dto);
    List<Plan> getAllPlans();

    List<Plan> getAllPlansActive();

    Plan getPlanById(Long id);

    String deletePlanByID(Long orderID);


    Plan updatePlan(Plan plan);

    boolean toggleActiveStatus(Long id);
}
