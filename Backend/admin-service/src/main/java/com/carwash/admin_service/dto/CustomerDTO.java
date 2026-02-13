package com.carwash.admin_service.dto;

import com.carwash.admin_service.model.Customer;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {

    private Long id;

    @NotBlank
    private String userName;

    @NotBlank
    private String fullName;



    @Email
    @NotBlank
    private String email;

    @Pattern(regexp = "^[+]*[(]{0,1}[0-9]{1,4}[)]{0,1}[-\\s\\./0-9]*$")
    private String phoneNumber;

    private String profileImageUrl;

    public CustomerDTO(Customer customer)
    {
        this.userName=customer.getUserName();
        this.fullName=customer.getFullName();
        this.email=customer.getEmail();
        this.phoneNumber=customer.getPhoneNumber();
        this.profileImageUrl=customer.getProfileImageUrl();
    }
}