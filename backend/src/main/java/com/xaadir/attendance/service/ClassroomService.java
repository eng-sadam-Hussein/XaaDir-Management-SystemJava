package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.Classroom;
import com.xaadir.attendance.domain.enums.ClassroomStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.ClassroomRepository;
import com.xaadir.attendance.util.TextNormalizer;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClassroomService {
    private final ClassroomRepository repository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public PageResponse<AcademicDtos.ClassroomResponse> list(String search, ClassroomStatus status, Pageable pageable) {
        return PageResponse.from(repository.search(search, status, pageable), DtoMapper::classroom);
    }

    @Transactional(readOnly = true)
    public AcademicDtos.ClassroomResponse get(Long id) { return DtoMapper.classroom(find(id)); }

    @Transactional
    public AcademicDtos.ClassroomResponse create(AcademicDtos.ClassroomRequest r, Long actorId) {
        if (repository.existsByClassNameIgnoreCaseAndSectionIgnoreCase(r.className(), r.section()))
            throw new ConflictException("Class and section already exist");
        Classroom c = new Classroom(); apply(c, r); auditContext.set(actorId, "Classroom created");
        return DtoMapper.classroom(repository.save(c));
    }

    @Transactional
    public AcademicDtos.ClassroomResponse update(Long id, AcademicDtos.ClassroomRequest r, Long actorId) {
        Classroom c = find(id);
        if ((!c.getClassName().equalsIgnoreCase(r.className()) || !c.getSection().equalsIgnoreCase(r.section()))
            && repository.existsByClassNameIgnoreCaseAndSectionIgnoreCase(r.className(), r.section()))
            throw new ConflictException("Class and section already exist");
        apply(c, r); auditContext.set(actorId, "Classroom updated");
        return DtoMapper.classroom(repository.save(c));
    }

    @Transactional
    public void deactivate(Long id, Long actorId) {
        Classroom c = find(id); auditContext.set(actorId, "Classroom deactivated");
        c.setStatus(ClassroomStatus.INACTIVE); repository.save(c);
    }

    private void apply(Classroom c, AcademicDtos.ClassroomRequest r) {
        c.setClassName(TextNormalizer.required(r.className())); c.setSection(TextNormalizer.required(r.section()));
        c.setLevel(TextNormalizer.optional(r.level())); c.setRoom(TextNormalizer.optional(r.room())); c.setCapacity(r.capacity());
        c.setStatus(r.status() == null ? (c.getStatus() == null ? ClassroomStatus.ACTIVE : c.getStatus()) : r.status());
    }
    private Classroom find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Classroom not found")); }
}
