package com.carwash.authenticate_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasswordVerificationRequest {

private String username;
private String currentPassword;
private String newPassword;

}
