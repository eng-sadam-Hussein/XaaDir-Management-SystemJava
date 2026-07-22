package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.*;
import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.domain.enums.UserStatus;
import com.xaadir.attendance.dto.AuthDtos;
import com.xaadir.attendance.dto.UserDtos;
import com.xaadir.attendance.exception.BadRequestException;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.security.JwtService;
import com.xaadir.attendance.security.UserPrincipal;
import com.xaadir.attendance.util.PasswordPolicy;
import com.xaadir.attendance.util.TextNormalizer;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditContextService auditContext;
    private final EntityManager entityManager;

    @Transactional
    public UserDtos.UserResponse bootstrapAdmin(AuthDtos.BootstrapAdminRequest request) {
        if (userRepository.count() > 0) {
            throw new ConflictException("Administrator bootstrap is disabled because users already exist");
        }
        PasswordPolicy.validate(request.password());
        User user = new User();
        user.setFullName(TextNormalizer.required(request.fullName()));
        user.setUsername(TextNormalizer.required(request.username()));
        user.setEmail(TextNormalizer.required(request.email()).toLowerCase());
        user.setPhone(TextNormalizer.optional(request.phone()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        auditContext.set(null, "Initial administrator account created");
        user = userRepository.saveAndFlush(user);
        Role role = roleRepository.findByNameIgnoreCase(RoleName.ADMIN.name())
            .orElseThrow(() -> new ResourceNotFoundException("ADMIN role is missing"));
        UserRole userRole = new UserRole();
        userRole.setId(new UserRoleId(user.getId(), role.getId()));
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.saveAndFlush(userRole);
        entityManager.clear();
        return DtoMapper.user(userRepository.findDetailedById(user.getId()).orElseThrow());
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        var authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.login(), request.password()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findDetailedById(principal.id())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        auditContext.set(user.getId(), "Successful login");
        user.setLastLoginAt(OffsetDateTime.now());
        userRepository.save(user);
        String token = jwtService.generateToken(principal);
        return new AuthDtos.AuthResponse(token, "Bearer", jwtService.expiresInSeconds(), DtoMapper.user(user));
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse me(Long userId) {
        return DtoMapper.user(userRepository.findDetailedById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    @Transactional
    public void changePassword(Long userId, AuthDtos.ChangePasswordRequest request) {
        PasswordPolicy.validate(request.newPassword());
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from the current password");
        }
        auditContext.set(userId, "User changed own password");
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
