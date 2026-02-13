package com.carwash.authenticate_service.service;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService {


    UserDetailsService userDetailService();
}

