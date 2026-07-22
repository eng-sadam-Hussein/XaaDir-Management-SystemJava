package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.Student;
import com.xaadir.attendance.domain.enums.StudentStatus;
import com.xaadir.attendance.dto.StudentDtos;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.StudentRepository;
import com.xaadir.attendance.util.TextNormalizer;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository repository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<StudentDtos.StudentResponse> list(String search, StudentStatus status, Pageable pageable) {
        return PageResponse.from(repository.search(search, status, pageable), DtoMapper::student);
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse get(Long id) { return DtoMapper.student(find(id)); }

    @Transactional
    public StudentDtos.StudentResponse create(StudentDtos.StudentRequest request, Long actorId) {
        if (repository.existsByAdmissionNumberIgnoreCase(request.admissionNumber())) throw new ConflictException("Admission number already exists");
        if (request.email() != null && repository.existsByEmailIgnoreCase(request.email())) throw new ConflictException("Student email already exists");
        Student s = new Student();
        apply(s, request);
        auditContext.set(actorId, "Student registered");
        return DtoMapper.student(repository.save(s));
    }

    @Transactional
    public StudentDtos.StudentResponse update(Long id, StudentDtos.StudentRequest request, Long actorId) {
        Student s = find(id);
        if (!s.getAdmissionNumber().equalsIgnoreCase(request.admissionNumber())
            && repository.existsByAdmissionNumberIgnoreCase(request.admissionNumber())) throw new ConflictException("Admission number already exists");
        if (request.email() != null && (s.getEmail() == null || !s.getEmail().equalsIgnoreCase(request.email()))
            && repository.existsByEmailIgnoreCase(request.email())) throw new ConflictException("Student email already exists");
        apply(s, request);
        auditContext.set(actorId, "Student profile updated");
        return DtoMapper.student(repository.save(s));
    }

    @Transactional
    public void withdraw(Long id, Long actorId) {
        Student s = find(id);
        auditContext.set(actorId, "Student withdrawn");
        s.setStatus(StudentStatus.WITHDRAWN);
        repository.save(s);
    }

    private void apply(Student s, StudentDtos.StudentRequest r) {
        s.setAdmissionNumber(TextNormalizer.required(r.admissionNumber()));
        s.setFullName(TextNormalizer.required(r.fullName()));
        s.setGender(r.gender()); s.setDateOfBirth(r.dateOfBirth());
        s.setEmail(r.email() == null ? null : TextNormalizer.optional(r.email()).toLowerCase());
        s.setPhone(TextNormalizer.optional(r.phone()));
        s.setGuardianName(TextNormalizer.optional(r.guardianName()));
        s.setGuardianPhone(TextNormalizer.optional(r.guardianPhone()));
        s.setAddress(TextNormalizer.optional(r.address()));
        s.setAdmissionDate(r.admissionDate());
        s.setStatus(r.status() == null ? (s.getStatus() == null ? StudentStatus.ACTIVE : s.getStatus()) : r.status());
    }

    private Student find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student not found")); }
}
