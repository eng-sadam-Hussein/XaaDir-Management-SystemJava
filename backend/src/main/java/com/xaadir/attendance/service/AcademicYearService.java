package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.AcademicYear;
import com.xaadir.attendance.domain.enums.AcademicYearStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.exception.BadRequestException;
import com.xaadir.attendance.exception.ConflictException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.AcademicYearRepository;
import com.xaadir.attendance.util.TextNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicYearService {
    private final AcademicYearRepository repository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public List<AcademicDtos.AcademicYearResponse> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream().map(DtoMapper::academicYear).toList();
    }

    @Transactional(readOnly = true)
    public AcademicDtos.AcademicYearResponse get(Long id) { return DtoMapper.academicYear(find(id)); }

    @Transactional
    public AcademicDtos.AcademicYearResponse create(AcademicDtos.AcademicYearRequest r, Long actorId) {
        if (repository.existsByNameIgnoreCase(r.name())) throw new ConflictException("Academic year name already exists");
        validateDates(r);
        AcademicYear a = new AcademicYear(); apply(a, r);
        auditContext.set(actorId, "Academic year created");
        if (r.current()) clearCurrent();
        return DtoMapper.academicYear(repository.save(a));
    }

    @Transactional
    public AcademicDtos.AcademicYearResponse update(Long id, AcademicDtos.AcademicYearRequest r, Long actorId) {
        AcademicYear a = find(id);
        if (!a.getName().equalsIgnoreCase(r.name()) && repository.existsByNameIgnoreCase(r.name())) throw new ConflictException("Academic year name already exists");
        validateDates(r);
        auditContext.set(actorId, "Academic year updated");
        if (r.current()) clearCurrent();
        apply(a, r);
        return DtoMapper.academicYear(repository.save(a));
    }

    @Transactional
    public AcademicDtos.AcademicYearResponse setCurrent(Long id, Long actorId) {
        AcademicYear a = find(id);
        auditContext.set(actorId, "Current academic year changed");
        clearCurrent();
        a.setStatus(AcademicYearStatus.ACTIVE);
        a.setCurrent(true);
        return DtoMapper.academicYear(repository.save(a));
    }

    private void clearCurrent() {
        repository.findByCurrentTrue().ifPresent(current -> { current.setCurrent(false); repository.save(current); });
        repository.flush();
    }

    private void validateDates(AcademicDtos.AcademicYearRequest r) {
        if (!r.startDate().isBefore(r.endDate())) throw new BadRequestException("Academic year start date must be before end date");
        if (r.current() && r.status() != null && r.status() != AcademicYearStatus.ACTIVE) throw new BadRequestException("Current academic year must be ACTIVE");
    }

    private void apply(AcademicYear a, AcademicDtos.AcademicYearRequest r) {
        a.setName(TextNormalizer.required(r.name())); a.setStartDate(r.startDate()); a.setEndDate(r.endDate());
        a.setStatus(r.status() == null ? (a.getStatus() == null ? AcademicYearStatus.PLANNED : a.getStatus()) : r.status());
        a.setCurrent(r.current());
        if (a.isCurrent()) a.setStatus(AcademicYearStatus.ACTIVE);
    }

    private AcademicYear find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Academic year not found")); }
}
