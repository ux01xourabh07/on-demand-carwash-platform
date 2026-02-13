package com.carwash.order_service.config;

import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.repository.AddOnDAO;
import com.carwash.order_service.repository.PlanDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;



@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final PlanDAO planDAO;
    private final AddOnDAO addOnDAO;

    @Override
    public void run(String... args) throws Exception {
        loadPlans();
        loadAddOns();
    }

    private void loadPlans() {
        if (planDAO.count() == 0) {
            planDAO.save(new Plan(null, "Basic Wash", "Exterior wash and tire cleaning", 15.00, "Admin", true));
            planDAO.save(new Plan(null, "Standard Wash", "Basic wash plus interior vacuum", 25.00, "Admin", true));
            planDAO.save(new Plan(null, "Premium Wash", "Standard wash plus dashboard polish and window cleaning", 35.00, "Admin", true));
            planDAO.save(new Plan(null, "Deluxe Wash", "Premium wash plus wax coating and air freshener", 45.00, "Admin", true));
            planDAO.save(new Plan(null, "Ultimate Wash", "Deluxe wash plus leather conditioning and engine bay clean", 60.00, "Admin", true));
        }
    }

    private void loadAddOns() {
        if (addOnDAO.count() == 0) {
            addOnDAO.save(new AddOn(null, "Wax Coating", "Protective wax coating for paint", 10.00, true));
            addOnDAO.save(new AddOn(null, "Interior Deep Clean", "Deep cleaning of seats and carpets", 15.00, true));
            addOnDAO.save(new AddOn(null, "Engine Bay Clean", "Complete engine bay cleaning", 20.00, true));
            addOnDAO.save(new AddOn(null, "Leather Conditioning", "Conditioning for leather seats", 12.00, true));
            addOnDAO.save(new AddOn(null, "Tire Shine", "Premium tire shine treatment", 8.00, true));
            addOnDAO.save(new AddOn(null, "Air Freshener", "Long-lasting air freshener", 5.00, true));
            addOnDAO.save(new AddOn(null, "Headlight Restoration", "Restore cloudy headlights", 25.00, true));
            addOnDAO.save(new AddOn(null, "Ceramic Coating", "Premium ceramic paint protection", 50.00, true));
            addOnDAO.save(new AddOn(null, "Undercarriage Wash", "Complete undercarriage cleaning", 18.00, true));
            addOnDAO.save(new AddOn(null, "Pet Hair Removal", "Specialized pet hair removal", 22.00, true));
        }
    }
}