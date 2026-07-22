package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.Subject;
import com.xaadir.attendance.domain.enums.SubjectStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.SubjectRepository;
import com.xaadir.attendance.util.TextNormalizer;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectService {
    private final SubjectRepository repository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<AcademicDtos.SubjectResponse> list(String search, SubjectStatus status, Pageable pageable) {
        return PageResponse.from(repository.search(search, status, pageable), DtoMapper::subject);
    }
    @Transactional(readOnly = true)
    public AcademicDtos.SubjectResponse get(Long id) { return DtoMapper.subject(find(id)); }

    @Transactional
    public AcademicDtos.SubjectResponse create(AcademicDtos.SubjectRequest r, Long actorId) {
        if (repository.existsBySubjectCodeIgnoreCase(r.subjectCode())) throw new ConflictException("Subject code already exists");
        Subject s = new Subject(); apply(s, r); auditContext.set(actorId, "Subject created");
        return DtoMapper.subject(repository.save(s));
    }

    @Transactional
    public AcademicDtos.SubjectResponse update(Long id, AcademicDtos.SubjectRequest r, Long actorId) {
        Subject s = find(id);
        if (!s.getSubjectCode().equalsIgnoreCase(r.subjectCode()) && repository.existsBySubjectCodeIgnoreCase(r.subjectCode()))
            throw new ConflictException("Subject code already exists");
        apply(s, r); auditContext.set(actorId, "Subject updated");
        return DtoMapper.subject(repository.save(s));
    }

    @Transactional
    public void deactivate(Long id, Long actorId) {
        Subject s = find(id); auditContext.set(actorId, "Subject deactivated");
        s.setStatus(SubjectStatus.INACTIVE); repository.save(s);
    }

    private void apply(Subject s, AcademicDtos.SubjectRequest r) {
        s.setSubjectCode(TextNormalizer.required(r.subjectCode())); s.setSubjectName(TextNormalizer.required(r.subjectName()));
        s.setDescription(TextNormalizer.optional(r.description()));
        s.setStatus(r.status() == null ? (s.getStatus() == null ? SubjectStatus.ACTIVE : s.getStatus()) : r.status());
    }
    private Subject find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Subject not found")); }
}
