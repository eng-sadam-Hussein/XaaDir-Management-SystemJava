package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.Enrollment;
import com.xaadir.attendance.domain.enums.EnrollmentStatus;
import com.xaadir.attendance.dto.EnrollmentDtos;
import com.xaadir.attendance.exception.BadRequestException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository repository;
    private final StudentRepository studentRepository;
    private final ClassroomRepository classroomRepository;
    private final TermRepository termRepository;
    private final UserRepository userRepository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<EnrollmentDtos.EnrollmentResponse> list(Long studentId, Long classId, Long termId,
                                                                 EnrollmentStatus status, Pageable pageable) {
        return PageResponse.from(repository.search(studentId, classId, termId, status, pageable), DtoMapper::enrollment);
    }
    @Transactional(readOnly = true)
    public EnrollmentDtos.EnrollmentResponse get(Long id) { return DtoMapper.enrollment(find(id)); }

    @Transactional
    public EnrollmentDtos.EnrollmentResponse create(EnrollmentDtos.EnrollmentRequest r, Long actorId) {
        Enrollment e = new Enrollment(); apply(e, r); e.setCreatedBy(userRepository.getReferenceById(actorId));
        auditContext.set(actorId, "Student enrolled");
        return DtoMapper.enrollment(repository.save(e));
    }

    @Transactional
    public EnrollmentDtos.EnrollmentResponse update(Long id, EnrollmentDtos.EnrollmentRequest r, Long actorId) {
        Enrollment e = find(id); apply(e, r); auditContext.set(actorId, "Enrollment updated");
        return DtoMapper.enrollment(repository.save(e));
    }

    @Transactional
    public EnrollmentDtos.EnrollmentResponse transferOrClose(Long id, EnrollmentStatus status, java.time.LocalDate endDate,
                                                               Long actorId) {
        if (status != EnrollmentStatus.TRANSFERRED && status != EnrollmentStatus.COMPLETED && status != EnrollmentStatus.CANCELLED)
            throw new BadRequestException("Status must be TRANSFERRED, COMPLETED, or CANCELLED");
        Enrollment e = find(id); e.setStatus(status); e.setEndDate(endDate);
        auditContext.set(actorId, "Enrollment status changed to " + status);
        return DtoMapper.enrollment(repository.save(e));
    }

    private void apply(Enrollment e, EnrollmentDtos.EnrollmentRequest r) {
        e.setStudent(studentRepository.findById(r.studentId()).orElseThrow(() -> new ResourceNotFoundException("Student not found")));
        e.setClassroom(classroomRepository.findById(r.classId()).orElseThrow(() -> new ResourceNotFoundException("Classroom not found")));
        e.setTerm(termRepository.findById(r.termId()).orElseThrow(() -> new ResourceNotFoundException("Term not found")));
        e.setEnrollmentDate(r.enrollmentDate()); e.setEndDate(r.endDate());
        e.setStatus(r.status() == null ? (e.getStatus() == null ? EnrollmentStatus.ACTIVE : e.getStatus()) : r.status());
    }
    private Enrollment find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Enrollment not found")); }
}
