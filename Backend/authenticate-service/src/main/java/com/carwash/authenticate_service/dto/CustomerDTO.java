package com.carwash.authenticate_service.dto;

import com.carwash.authenticate_service.model.User;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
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

    public CustomerDTO(User user)
    {
        this.id= user.getId();
        this.userName= user.getUsername();
        this.fullName= user.getFullName();
        this.email= user.getEmail();
        this.phoneNumber= user.getPhoneNumber();
        this.profileImageUrl= user.getProfileImageUrl();
    }

}