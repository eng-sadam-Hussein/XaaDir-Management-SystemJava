package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.*;
import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.domain.enums.UserStatus;
import com.xaadir.attendance.dto.UserDtos;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.util.PasswordPolicy;
import com.xaadir.attendance.util.TextNormalizer;
import com.xaadir.attendance.web.PageResponse;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditContextService auditContext;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public PageResponse<UserDtos.UserResponse> list(String search, UserStatus status, Pageable pageable) {
        return PageResponse.from(userRepository.search(search, status, pageable), user ->
            DtoMapper.user(userRepository.findDetailedById(user.getId()).orElseThrow()));
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse get(Long id) {
        return DtoMapper.user(detailed(id));
    }

    @Transactional
    public UserDtos.UserResponse create(UserDtos.UserCreateRequest request, Long actorId) {
        ensureUnique(request.username(), request.email(), null);
        PasswordPolicy.validate(request.password());
        User user = new User();
        user.setFullName(TextNormalizer.required(request.fullName()));
        user.setUsername(TextNormalizer.required(request.username()));
        user.setEmail(TextNormalizer.required(request.email()).toLowerCase());
        user.setPhone(TextNormalizer.optional(request.phone()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        auditContext.set(actorId, "User account created");
        user = userRepository.saveAndFlush(user);
        replaceRoles(user, request.roles(), actorId);
        return DtoMapper.user(detailed(user.getId()));
    }

    @Transactional
    public UserDtos.UserResponse update(Long id, UserDtos.UserUpdateRequest request, Long actorId) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ensureUnique(user.getUsername(), request.email(), id);
        auditContext.set(actorId, "User account updated");
        user.setFullName(TextNormalizer.required(request.fullName()));
        user.setEmail(TextNormalizer.required(request.email()).toLowerCase());
        user.setPhone(TextNormalizer.optional(request.phone()));
        user.setStatus(request.status() == null ? user.getStatus() : request.status());
        userRepository.saveAndFlush(user);
        replaceRoles(user, request.roles(), actorId);
        return DtoMapper.user(detailed(id));
    }

    @Transactional
    public void resetPassword(Long id, String newPassword, Long actorId) {
        PasswordPolicy.validate(newPassword);
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        auditContext.set(actorId, "Administrator reset user password");
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void deactivate(Long id, Long actorId) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (id.equals(actorId)) throw new ConflictException("You cannot deactivate your own account");
        auditContext.set(actorId, "User account deactivated");
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
    }

    private User detailed(Long id) {
        return userRepository.findDetailedById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void ensureUnique(String username, String email, Long currentId) {
        userRepository.findForAuthentication(username).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) throw new ConflictException("Username already exists");
        });
        userRepository.findForAuthentication(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) throw new ConflictException("Email already exists");
        });
    }

    private void replaceRoles(User user, Set<RoleName> requestedRoles, Long actorId) {
        if (requestedRoles == null || requestedRoles.isEmpty()) throw new ConflictException("At least one role is required");
        userRoleRepository.deleteByUser_Id(user.getId());
        User actor = actorId == null ? null : userRepository.findById(actorId).orElse(null);
        for (RoleName roleName : requestedRoles) {
            Role role = roleRepository.findByNameIgnoreCase(roleName.name())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            UserRole link = new UserRole();
            link.setId(new UserRoleId(user.getId(), role.getId()));
            link.setUser(user);
            link.setRole(role);
            link.setAssignedBy(actor);
            userRoleRepository.save(link);
        }
        userRoleRepository.flush();
        entityManager.clear();
    }
}
