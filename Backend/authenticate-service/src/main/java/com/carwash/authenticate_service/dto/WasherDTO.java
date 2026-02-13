package com.carwash.authenticate_service.dto;

import com.carwash.authenticate_service.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Data Transfer Object for Washer")
public class WasherDTO {

    private long id;
    @NotBlank(message = "Username is mandatory")
    @Size(min = 4, message = "Username must be at least 4 characters long")
    @Schema(description = "Washer's unique username", example = "john_wash")
    private String userName;

    @NotBlank(message = "Full name is required")
    @Schema(description = "Full name of the washer", example = "John Doe")
    private String fullName;


    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Schema(description = "Email address of the washer", example = "john@example.com")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    @Schema(description = "Phone number of the washer", example = "9876543210")
    private String phoneNumber;

    private String profileImageUrl;

    public WasherDTO(User user)
    {
        this.id= user.getId();
        this.userName= user.getUsername();
        this.fullName= user.getFullName();
        this.email= user.getEmail();
        this.phoneNumber= user.getPhoneNumber();
        this.profileImageUrl= user.getProfileImageUrl();

    }
}
