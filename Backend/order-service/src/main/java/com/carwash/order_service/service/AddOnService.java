package com.carwash.order_service.service;

import com.carwash.order_service.dto.AddOnDTO;
import com.carwash.order_service.model.AddOn;
import java.util.List;

public interface AddOnService {
    List<AddOn> getAllAddOnsActive();

    AddOn getAddOnById(Long id);

    AddOnDTO createAddOn(AddOnDTO addOn);

    AddOnDTO updateAddOn(Long id, AddOn addOnDetails);

    AddOnDTO deleteAddOn(Long id);

    List<AddOn> getAllAddOns();

    List<AddOnDTO> createAllAddOn(List<AddOnDTO> addOnDTOs);

    boolean toggleActiveStatus(Long id);
}
