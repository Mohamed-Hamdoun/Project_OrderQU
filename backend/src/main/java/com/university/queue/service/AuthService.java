package com.university.queue.service;

import com.university.queue.dto.AdminResponse;
import com.university.queue.dto.LoginRequest;
import com.university.queue.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    AdminResponse currentAdmin(String username);
}
