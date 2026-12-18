package com.university.queue.service;

import com.university.queue.config.JwtService;
import com.university.queue.domain.Admin;
import com.university.queue.dto.AdminResponse;
import com.university.queue.dto.LoginRequest;
import com.university.queue.dto.LoginResponse;
import com.university.queue.exception.NotFoundException;
import com.university.queue.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));

        Admin admin = adminRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Admin account not found"));

        String token = jwtService.generateToken(admin.getUsername(), admin.getRole());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(), AdminResponse.from(admin));
    }

    @Override
    @Transactional(readOnly = true)
    public AdminResponse currentAdmin(String username) {
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Admin account not found"));
        return AdminResponse.from(admin);
    }
}
