package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.TeachingAssignment;
import com.xaadir.attendance.domain.enums.AssignmentStatus;
import com.xaadir.attendance.dto.AssignmentDtos;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeachingAssignmentService {
    private final TeachingAssignmentRepository repository;
    private final TeacherRepository teacherRepository;
    private final ClassroomRepository classroomRepository;
    private final SubjectRepository subjectRepository;
    private final TermRepository termRepository;
    private final UserRepository userRepository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<AssignmentDtos.AssignmentResponse> list(Long teacherId, Long classId, Long subjectId, Long termId,
                                                                 AssignmentStatus status, Pageable pageable) {
        return PageResponse.from(repository.search(teacherId, classId, subjectId, termId, status, pageable), DtoMapper::assignment);
    }

    @Transactional(readOnly = true)
    public List<AssignmentDtos.AssignmentResponse> mine(Long userId) {
        return repository.findByTeacher_User_IdAndStatus(userId, AssignmentStatus.ACTIVE).stream().map(DtoMapper::assignment).toList();
    }

    @Transactional(readOnly = true)
    public AssignmentDtos.AssignmentResponse get(Long id) { return DtoMapper.assignment(find(id)); }

    @Transactional
    public AssignmentDtos.AssignmentResponse create(AssignmentDtos.AssignmentRequest r, Long actorId) {
        TeachingAssignment a = new TeachingAssignment(); apply(a, r); a.setCreatedBy(userRepository.getReferenceById(actorId));
        auditContext.set(actorId, "Teaching assignment created");
        return DtoMapper.assignment(repository.save(a));
    }

    @Transactional
    public AssignmentDtos.AssignmentResponse update(Long id, AssignmentDtos.AssignmentRequest r, Long actorId) {
        TeachingAssignment a = find(id); apply(a, r); auditContext.set(actorId, "Teaching assignment updated");
        return DtoMapper.assignment(repository.save(a));
    }

    @Transactional
    public void deactivate(Long id, Long actorId) {
        TeachingAssignment a = find(id); auditContext.set(actorId, "Teaching assignment deactivated");
        a.setStatus(AssignmentStatus.INACTIVE); repository.save(a);
    }

    private void apply(TeachingAssignment a, AssignmentDtos.AssignmentRequest r) {
        a.setTeacher(teacherRepository.findById(r.teacherId()).orElseThrow(() -> new ResourceNotFoundException("Teacher not found")));
        a.setClassroom(classroomRepository.findById(r.classId()).orElseThrow(() -> new ResourceNotFoundException("Classroom not found")));
        a.setSubject(subjectRepository.findById(r.subjectId()).orElseThrow(() -> new ResourceNotFoundException("Subject not found")));
        a.setTerm(termRepository.findById(r.termId()).orElseThrow(() -> new ResourceNotFoundException("Term not found")));
        a.setEffectiveFrom(r.effectiveFrom()); a.setEffectiveTo(r.effectiveTo());
        a.setStatus(r.status() == null ? (a.getStatus() == null ? AssignmentStatus.ACTIVE : a.getStatus()) : r.status());
    }
    private TeachingAssignment find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Teaching assignment not found")); }
}
