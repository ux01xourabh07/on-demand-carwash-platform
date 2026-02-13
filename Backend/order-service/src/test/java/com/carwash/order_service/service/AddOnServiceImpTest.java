package com.carwash.order_service.service;

import com.carwash.order_service.dto.AddOnDTO;
import com.carwash.order_service.exception.ResourceNotFoundException;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.repository.AddOnDAO;
import com.carwash.order_service.service.implementation.AddOnServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AddOnServiceImpTest {

    private AddOnDAO addOnRepository;
    private AddOnServiceImp addOnService;

    @BeforeEach
    void setUp() {
        addOnRepository = mock(AddOnDAO.class);
        addOnService = new AddOnServiceImp();
        addOnService.addOnRepository = addOnRepository;
    }

    private AddOn getSampleAddOn() {
        AddOn addOn = new AddOn();
        addOn.setId(1L);
        addOn.setName("Perfume");
        addOn.setDescription("Fresh scent");
        addOn.setPrice(50.0);
        addOn.setActive(true);
        return addOn;
    }

    private AddOnDTO getSampleAddOnDTO() {
        AddOnDTO dto = new AddOnDTO();
        dto.setId(1L);
        dto.setName("Perfume");
        dto.setDescription("Fresh scent");
        dto.setPrice(50.0);
        return dto;
    }

    @Test
    void testGetAllAddOns() {
        when(addOnRepository.findAll()).thenReturn(Arrays.asList(getSampleAddOn()));
        List<AddOn> result = addOnService.getAllAddOns();
        assertEquals(1, result.size());
        assertEquals("Perfume", result.get(0).getName());
    }

    @Test
    void testGetAddOnByIdSuccess() {
        when(addOnRepository.findById(1L)).thenReturn(Optional.of(getSampleAddOn()));
        AddOn result = addOnService.getAddOnById(1L);
        assertEquals("Perfume", result.getName());
    }

    @Test
    void testGetAddOnByIdNotFound() {
        when(addOnRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> addOnService.getAddOnById(1L));
    }

    @Test
    void testCreateAddOn() {
        AddOn addOn = getSampleAddOn();
        when(addOnRepository.save(any(AddOn.class))).thenReturn(addOn);
        AddOnDTO result = addOnService.createAddOn(getSampleAddOnDTO());
        assertEquals("Perfume", result.getName());
    }

    @Test
    void testCreateAllAddOns() {
        List<AddOnDTO> dtos = Arrays.asList(getSampleAddOnDTO());
        List<AddOn> saved = Arrays.asList(getSampleAddOn());
        when(addOnRepository.saveAll(any())).thenReturn(saved);
        List<AddOnDTO> result = addOnService.createAllAddOn(dtos);
        assertEquals(1, result.size());
        assertEquals("Perfume", result.get(0).getName());
    }

    @Test
    void testUpdateAddOnSuccess() {
        AddOn existing = getSampleAddOn();
        AddOn updated = getSampleAddOn();
        updated.setPrice(60.0);
        when(addOnRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(addOnRepository.save(any(AddOn.class))).thenReturn(updated);

        AddOn newDetails = new AddOn();
        newDetails.setName("Perfume");
        newDetails.setDescription("Fresh scent");
        newDetails.setPrice(60.0);
        newDetails.setActive(true);

        AddOnDTO result = addOnService.updateAddOn(1L, newDetails);
        assertEquals(60.0, result.getPrice());
    }

    @Test
    void testUpdateAddOnNotFound() {
        when(addOnRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> addOnService.updateAddOn(1L, new AddOn()));
    }

    @Test
    void testDeleteAddOnSuccess() {
        AddOn addOn = getSampleAddOn();
        when(addOnRepository.findById(1L)).thenReturn(Optional.of(addOn));
        doNothing().when(addOnRepository).deleteById(1L);
        AddOnDTO result = addOnService.deleteAddOn(1L);
        assertEquals("Perfume", result.getName());
    }

    @Test
    void testDeleteAddOnNotFound() {
        when(addOnRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> addOnService.deleteAddOn(1L));
    }
}