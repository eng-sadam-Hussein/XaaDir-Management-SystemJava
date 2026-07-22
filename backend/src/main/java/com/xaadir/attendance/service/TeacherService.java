package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.*;
import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.domain.enums.TeacherStatus;
import com.xaadir.attendance.domain.enums.UserStatus;
import com.xaadir.attendance.dto.TeacherDtos;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.util.PasswordPolicy;
import com.xaadir.attendance.util.TextNormalizer;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<TeacherDtos.TeacherResponse> list(String search, TeacherStatus status, Pageable pageable) {
        return PageResponse.from(teacherRepository.search(search, status, pageable), DtoMapper::teacher);
    }

    @Transactional(readOnly = true)
    public TeacherDtos.TeacherResponse get(Long id) { return DtoMapper.teacher(find(id)); }

    @Transactional(readOnly = true)
    public TeacherDtos.TeacherResponse me(Long userId) {
        return DtoMapper.teacher(teacherRepository.findByUser_Id(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found")));
    }

    @Transactional
    public TeacherDtos.TeacherResponse create(TeacherDtos.TeacherCreateRequest request, Long actorId) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) throw new ConflictException("Username already exists");
        if (userRepository.existsByEmailIgnoreCase(request.email())) throw new ConflictException("Email already exists");
        if (teacherRepository.existsByEmployeeNumberIgnoreCase(request.employeeNumber())) throw new ConflictException("Employee number already exists");
        PasswordPolicy.validate(request.password());
        auditContext.set(actorId, "Teacher account and profile created");

        User user = new User();
        user.setFullName(TextNormalizer.required(request.fullName()));
        user.setUsername(TextNormalizer.required(request.username()));
        user.setEmail(TextNormalizer.required(request.email()).toLowerCase());
        user.setPhone(TextNormalizer.optional(request.phone()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.saveAndFlush(user);

        Role role = roleRepository.findByNameIgnoreCase(RoleName.TEACHER.name())
            .orElseThrow(() -> new ResourceNotFoundException("TEACHER role is missing"));
        UserRole link = new UserRole();
        link.setId(new UserRoleId(user.getId(), role.getId()));
        link.setUser(user); link.setRole(role);
        link.setAssignedBy(userRepository.findById(actorId).orElse(null));
        userRoleRepository.saveAndFlush(link);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setEmployeeNumber(TextNormalizer.required(request.employeeNumber()));
        teacher.setSpecialization(TextNormalizer.optional(request.specialization()));
        teacher.setHireDate(request.hireDate());
        teacher.setStatus(TeacherStatus.ACTIVE);
        return DtoMapper.teacher(teacherRepository.save(teacher));
    }

    @Transactional
    public TeacherDtos.TeacherResponse update(Long id, TeacherDtos.TeacherUpdateRequest request, Long actorId) {
        Teacher teacher = find(id);
        if (!teacher.getEmployeeNumber().equalsIgnoreCase(request.employeeNumber())
            && teacherRepository.existsByEmployeeNumberIgnoreCase(request.employeeNumber())) {
            throw new ConflictException("Employee number already exists");
        }
        User user = teacher.getUser();
        userRepository.findForAuthentication(request.email()).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) throw new ConflictException("Email already exists");
        });
        auditContext.set(actorId, "Teacher profile updated");
        user.setFullName(TextNormalizer.required(request.fullName()));
        user.setEmail(TextNormalizer.required(request.email()).toLowerCase());
        user.setPhone(TextNormalizer.optional(request.phone()));
        teacher.setEmployeeNumber(TextNormalizer.required(request.employeeNumber()));
        teacher.setSpecialization(TextNormalizer.optional(request.specialization()));
        teacher.setHireDate(request.hireDate());
        teacher.setStatus(request.status() == null ? teacher.getStatus() : request.status());
        if (teacher.getStatus() == TeacherStatus.INACTIVE) user.setStatus(UserStatus.INACTIVE);
        else if (user.getStatus() == UserStatus.INACTIVE) user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return DtoMapper.teacher(teacherRepository.save(teacher));
    }

    @Transactional
    public void deactivate(Long id, Long actorId) {
        Teacher teacher = find(id);
        auditContext.set(actorId, "Teacher deactivated");
        teacher.setStatus(TeacherStatus.INACTIVE);
        teacher.getUser().setStatus(UserStatus.INACTIVE);
        userRepository.save(teacher.getUser());
        teacherRepository.save(teacher);
    }

    private Teacher find(Long id) {
        return teacherRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }
}
