package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.*;
import com.xaadir.attendance.domain.enums.SessionStatus;
import com.xaadir.attendance.dto.AttendanceDtos;
import com.xaadir.attendance.exception.BadRequestException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.*;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.web.PageResponse;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final TeachingAssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final AuditContextService auditContext;
    private final CurrentUserService currentUser;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public PageResponse<AttendanceDtos.SessionResponse> list(Long assignmentId, Long teacherUserId,
                                                              LocalDate dateFrom, LocalDate dateTo,
                                                              SessionStatus status, Pageable pageable) {
        return PageResponse.from(sessionRepository.search(assignmentId, teacherUserId, dateFrom, dateTo, status, pageable),
            session -> DtoMapper.session(session, null));
    }

    @Transactional(readOnly = true)
    public AttendanceDtos.SessionResponse get(Long id) {
        AttendanceSession session = detailed(id);
        authorizeSession(session);
        return DtoMapper.session(session, recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(id));
    }

    @Transactional
    public AttendanceDtos.SessionResponse create(AttendanceDtos.SessionCreateRequest r, Long actorId) {
        if (!r.endTime().isAfter(r.startTime())) throw new BadRequestException("Session end time must be after start time");
        TeachingAssignment assignment = assignmentRepository.findById(r.teachingAssignmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Teaching assignment not found"));
        authorizeAssignment(assignment);
        AttendanceSession s = new AttendanceSession();
        s.setTeachingAssignment(assignment); s.setSessionDate(r.sessionDate()); s.setStartTime(r.startTime());
        s.setEndTime(r.endTime()); s.setLessonTopic(normalize(r.lessonTopic())); s.setStatus(SessionStatus.DRAFT);
        s.setCreatedBy(userRepository.getReferenceById(actorId));
        auditContext.set(actorId, "Attendance session created");
        s = sessionRepository.save(s);
        return DtoMapper.session(s, List.of());
    }

    @Transactional
    public AttendanceDtos.SessionResponse updateDraft(Long id, AttendanceDtos.SessionUpdateRequest r, Long actorId) {
        AttendanceSession s = detailed(id); authorizeSession(s);
        if (s.getStatus() != SessionStatus.DRAFT) throw new BadRequestException("Only DRAFT sessions can be updated");
        if (!r.endTime().isAfter(r.startTime())) throw new BadRequestException("Session end time must be after start time");
        if (!s.getSessionDate().equals(r.sessionDate())
            && !recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(id).isEmpty()) {
            throw new BadRequestException("Session date cannot be changed after attendance records have been added");
        }
        auditContext.set(actorId, "Draft attendance session updated");
        s.setSessionDate(r.sessionDate()); s.setStartTime(r.startTime()); s.setEndTime(r.endTime());
        s.setLessonTopic(normalize(r.lessonTopic()));
        s = sessionRepository.save(s);
        return DtoMapper.session(s, recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(id));
    }

    @Transactional(readOnly = true)
    public List<AttendanceDtos.EligibleStudentResponse> eligibleStudents(Long sessionId) {
        AttendanceSession s = detailed(sessionId); authorizeSession(s);
        TeachingAssignment a = s.getTeachingAssignment();
        List<Enrollment> eligible = enrollmentRepository.findEligible(a.getClassroom().getId(), a.getTerm().getId(), s.getSessionDate());
        Map<Long, AttendanceRecord> current = recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(sessionId)
            .stream().collect(Collectors.toMap(r -> r.getStudent().getId(), Function.identity()));
        return eligible.stream().map(e -> {
            AttendanceRecord existing = current.get(e.getStudent().getId());
            return new AttendanceDtos.EligibleStudentResponse(e.getStudent().getId(), e.getStudent().getAdmissionNumber(),
                e.getStudent().getFullName(), existing == null ? null : existing.getAttendanceStatus(),
                existing == null ? null : existing.getRemarks());
        }).toList();
    }

    @Transactional
    public AttendanceDtos.SessionResponse saveDraftRecords(Long sessionId, AttendanceDtos.BulkAttendanceRequest request, Long actorId) {
        AttendanceSession s = detailed(sessionId); authorizeSession(s);
        if (s.getStatus() != SessionStatus.DRAFT) throw new BadRequestException("Attendance records can only be changed while the session is DRAFT");
        Set<Long> ids = new HashSet<>();
        request.records().forEach(item -> {
            if (!ids.add(item.studentId())) throw new BadRequestException("Student appears more than once in the request: " + item.studentId());
        });
        auditContext.set(actorId, "Draft attendance records saved");
        User actor = userRepository.getReferenceById(actorId);
        for (AttendanceDtos.RecordItem item : request.records()) {
            Student student = studentRepository.findById(item.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + item.studentId()));
            AttendanceRecord record = recordRepository.findByAttendanceSession_IdAndStudent_Id(sessionId, item.studentId())
                .orElseGet(AttendanceRecord::new);
            record.setAttendanceSession(s); record.setStudent(student); record.setAttendanceStatus(item.attendanceStatus());
            record.setRemarks(normalize(item.remarks())); record.setMarkedBy(actor); record.setMarkedAt(OffsetDateTime.now());
            recordRepository.save(record);
        }
        recordRepository.flush();
        return DtoMapper.session(s, recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(sessionId));
    }

    @Transactional
    public void deleteDraftRecord(Long sessionId, Long studentId, Long actorId) {
        AttendanceSession s = detailed(sessionId); authorizeSession(s);
        if (s.getStatus() != SessionStatus.DRAFT) throw new BadRequestException("Records can only be deleted from a DRAFT session");
        AttendanceRecord record = recordRepository.findByAttendanceSession_IdAndStudent_Id(sessionId, studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));
        auditContext.set(actorId, "Draft attendance record removed");
        recordRepository.delete(record);
    }

    @Transactional
    public AttendanceDtos.SessionResponse submit(Long sessionId, Long actorId) {
        AttendanceSession s = detailed(sessionId); authorizeSession(s);
        sessionRepository.submit(sessionId, actorId);
        sessionRepository.flush();
        entityManager.clear();
        return DtoMapper.session(detailed(sessionId), recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(sessionId));
    }

    @Transactional
    public AttendanceDtos.SessionResponse lock(Long sessionId, Long actorId) {
        sessionRepository.lock(sessionId, actorId);
        sessionRepository.flush();
        entityManager.clear();
        return DtoMapper.session(detailed(sessionId), recordRepository.findByAttendanceSession_IdOrderByStudent_FullName(sessionId));
    }

    @Transactional
    public AttendanceDtos.AttendanceRecordResponse correct(Long recordId, AttendanceDtos.CorrectionRequest r, Long actorId) {
        AttendanceRecord corrected = recordRepository.correct(recordId, r.attendanceStatus().name(), normalize(r.remarks()), actorId, r.reason().trim());
        recordRepository.flush();
        Long correctedId = corrected.getId();
        entityManager.clear();
        AttendanceRecord loaded = recordRepository.findById(correctedId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found after correction"));
        loaded.getStudent().getFullName(); loaded.getMarkedBy().getFullName();
        return DtoMapper.record(loaded);
    }

    @Transactional
    public void cancel(Long sessionId, Long actorId) {
        AttendanceSession s = detailed(sessionId); authorizeSession(s);
        if (s.getStatus() != SessionStatus.DRAFT) throw new BadRequestException("Only a DRAFT session can be cancelled");
        auditContext.set(actorId, "Attendance session cancelled");
        s.setStatus(SessionStatus.CANCELLED); sessionRepository.save(s);
    }

    private AttendanceSession detailed(Long id) {
        return sessionRepository.findDetailedById(id).orElseThrow(() -> new ResourceNotFoundException("Attendance session not found"));
    }

    private void authorizeSession(AttendanceSession s) { authorizeAssignment(s.getTeachingAssignment()); }

    private void authorizeAssignment(TeachingAssignment assignment) {
        if (currentUser.hasAnyRole("ADMIN", "ACADEMIC_OFFICER")) return;
        if (currentUser.hasAnyRole("TEACHER") && assignment.getTeacher().getUser().getId().equals(currentUser.id())) return;
        throw new AccessDeniedException("You are not assigned to this class and subject");
    }

    private String normalize(String value) {
        if (value == null) return null;
        String v = value.trim(); return v.isEmpty() ? null : v;
    }
}
