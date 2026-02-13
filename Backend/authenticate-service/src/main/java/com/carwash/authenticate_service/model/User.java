package com.carwash.authenticate_service.model;

import com.carwash.authenticate_service.dto.CustomerDTO;
import com.carwash.authenticate_service.dto.WasherDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;


@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;  // Unique username for login

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String password;  // Hashed password

    @Column(unique = true, nullable = false)
    private String email;     // Unique email address

    @Column(nullable = false)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Lob
    private String profileImageUrl;



    private boolean active = true;         // Whether account is active
    private LocalDateTime createdAt;      // When account was created
    private LocalDateTime updatedAt;      // When account was last updated


    public User(WasherDTO washerDTO) {

        this.username = washerDTO.getUserName();

        this.fullName = washerDTO.getFullName();


        this.email = washerDTO.getEmail();

        this.phoneNumber = washerDTO.getPhoneNumber();

        this.role = Role.WASHER;

        this.profileImageUrl=washerDTO.getProfileImageUrl();
    }


    public User(CustomerDTO customerDTO) {

        this.username = customerDTO.getUserName();
        this.fullName = customerDTO.getFullName();
        this.email = customerDTO.getEmail();
        this.phoneNumber = customerDTO.getPhoneNumber();
        this.role = Role.CUSTOMER;
        this.profileImageUrl= customerDTO.getProfileImageUrl();
    }



    // Set timestamps before persisting new entity
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Update timestamp before updating entity
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }



    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}