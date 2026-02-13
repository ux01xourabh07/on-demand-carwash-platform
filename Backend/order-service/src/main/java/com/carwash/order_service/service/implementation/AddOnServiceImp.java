package com.carwash.order_service.service.implementation;

import com.carwash.order_service.dto.AddOnDTO;
import com.carwash.order_service.exception.*;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.repository.AddOnDAO;
import com.carwash.order_service.service.AddOnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AddOnServiceImp implements AddOnService {

    @Autowired
    public AddOnDAO addOnRepository;

    public List<AddOn> getAllAddOns() {
        return addOnRepository.findAll();
    }

    @Override
    public List<AddOn> getAllAddOnsActive() {
        return addOnRepository.findAllByActiveTrue();
    }

    public AddOn getAddOnById(Long id) {
        return addOnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AddOn not found with ID: " + id));
    }

    public AddOnDTO createAddOn(AddOnDTO addOn) {
        try {

            return toDTO(addOnRepository.save(toAddOn(addOn)));
        } catch (Exception ex) {
            throw new InternalServiceException("Failed to create AddOn", ex);
        }
    }

    public List<AddOnDTO> createAllAddOn(List<AddOnDTO> addOns) {
        try {
            List<AddOn> list = addOns.stream().map(this::toAddOn).collect(Collectors.toList());
            List<AddOn> saved = addOnRepository.saveAll(list);
            return saved.stream().map(this::toDTO).collect(Collectors.toList());
        } catch (Exception ex) {
            throw new InternalServiceException("Failed to create AddOns", ex);
        }
    }

    public AddOnDTO updateAddOn(Long id, AddOn addOnDetails) {
        AddOn addOn = addOnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AddOn not found with ID: " + id));
        addOn.setName(addOnDetails.getName());
        addOn.setDescription(addOnDetails.getDescription());
        addOn.setPrice(addOnDetails.getPrice());
        addOn.setActive(addOnDetails.isActive());
        return toDTO(addOnRepository.save(addOn));
    }

    public AddOnDTO deleteAddOn(Long id) {
        AddOn addOn = addOnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AddOn not found with ID: " + id));
        addOnRepository.deleteById(id);
        return toDTO(addOn);
    }

    public AddOn toAddOn(AddOnDTO addOn) {
        return new AddOn(addOn);
    }

    public AddOnDTO toDTO(AddOn addOn) {
        return new AddOnDTO(addOn);
    }


    @Override
    public boolean toggleActiveStatus(Long id) {
        AddOn addOn = addOnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with ID: " + id));

        addOn.setActive(!addOn.isActive());
        addOnRepository.save(addOn);
        return addOn.isActive();
    }
}
