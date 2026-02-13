package com.carwash.admin_service.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;

    private String username;  // Unique username for login

    private String fullName;

    private String password;  // Hashed password

    private String email;     // Unique email address

    private String phoneNumber;

    private Role role;

    private String profileImageUrl;



    private boolean active = true;         // Whether account is active
    private LocalDateTime createdAt;      // When account was created
    private LocalDateTime updatedAt;      // When account was last updated

}