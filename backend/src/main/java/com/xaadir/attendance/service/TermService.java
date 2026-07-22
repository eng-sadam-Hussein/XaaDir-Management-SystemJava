package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.Term;
import com.xaadir.attendance.domain.enums.TermStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.exception.BadRequestException;
import com.xaadir.attendance.exception.ResourceNotFoundException;
import com.xaadir.attendance.repository.AcademicYearRepository;
import com.xaadir.attendance.repository.TermRepository;
import com.xaadir.attendance.util.TextNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TermService {
    private final TermRepository repository;
    private final AcademicYearRepository academicYearRepository;
    private final AuditContextService auditContext;

    @Transactional(readOnly = true)
    public List<AcademicDtos.TermResponse> list(Long academicYearId) {
        List<Term> terms = academicYearId == null ? repository.findAll() : repository.findByAcademicYearIdOrderByStartDate(academicYearId);
        return terms.stream().map(DtoMapper::term).toList();
    }

    @Transactional(readOnly = true)
    public AcademicDtos.TermResponse get(Long id) { return DtoMapper.term(find(id)); }

    @Transactional
    public AcademicDtos.TermResponse create(AcademicDtos.TermRequest r, Long actorId) {
        Term t = new Term(); apply(t, r); auditContext.set(actorId, "Academic term created");
        return DtoMapper.term(repository.save(t));
    }

    @Transactional
    public AcademicDtos.TermResponse update(Long id, AcademicDtos.TermRequest r, Long actorId) {
        Term t = find(id); apply(t, r); auditContext.set(actorId, "Academic term updated");
        return DtoMapper.term(repository.save(t));
    }

    @Transactional
    public AcademicDtos.TermResponse activate(Long id, Long actorId) {
        Term target = find(id);
        auditContext.set(actorId, "Active academic term changed");
        repository.findFirstByAcademicYearIdAndStatus(target.getAcademicYear().getId(), TermStatus.ACTIVE)
            .filter(existing -> !existing.getId().equals(target.getId()))
            .ifPresent(existing -> {
                existing.setStatus(TermStatus.CLOSED);
                repository.save(existing);
                repository.flush();
            });
        target.setStatus(TermStatus.ACTIVE);
        return DtoMapper.term(repository.save(target));
    }

    private void apply(Term t, AcademicDtos.TermRequest r) {
        if (r.startDate().isAfter(r.endDate())) throw new BadRequestException("Term start date cannot be after end date");
        t.setAcademicYear(academicYearRepository.findById(r.academicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year not found")));
        t.setName(TextNormalizer.required(r.name())); t.setStartDate(r.startDate()); t.setEndDate(r.endDate());
        t.setStatus(r.status() == null ? (t.getStatus() == null ? TermStatus.PLANNED : t.getStatus()) : r.status());
    }

    private Term find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Term not found")); }
}
