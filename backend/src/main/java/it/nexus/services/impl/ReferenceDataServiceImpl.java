package it.nexus.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.domain.dto.MyProjectDTO;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.BusinessCategoryRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.CompetenceSiteRepository;
import it.nexus.repository.ContactRoleRepository;
import it.nexus.repository.HiringFormulaRepository;
import it.nexus.repository.InternshipTypeRepository;
import it.nexus.repository.ClosureReasonRepository;
import it.nexus.repository.NoHireReasonRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.InternshipTypeRules;
import it.nexus.services.ReferenceDataService;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReferenceDataServiceImpl implements ReferenceDataService {

    private final ZoneRepository zoneRepository;
    private final JobCategoryRepository jobCategoryRepository;
    private final InternshipTypeRepository internshipTypeRepository;
    private final HiringFormulaRepository hiringFormulaRepository;
    private final NoHireReasonRepository noHireReasonRepository;
    private final ClosureReasonRepository closureReasonRepository;
    private final BusinessCategoryRepository businessCategoryRepository;
    private final ContactRoleRepository contactRoleRepository;
    private final ProjectRepository projectRepository;
    private final InternshipTypeRules internshipTypeRules;
    private final CareAgencyRepository careAgencyRepository;
    private final CompetenceSiteRepository competenceSiteRepository;
    private final CurrentAppUserService currentAppUserService;
    private final ReferenceMapper mapper;

    @Override
    public List<ReferenceItemDTO> activeZones() {
        return zoneRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeJobCategories() {
        return jobCategoryRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeInternshipTypes() {
        return internshipTypeRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> projectInternshipTypes(String projectId) {
        return Optional.ofNullable(TsidMapper.toInternal(projectId))
                .flatMap(projectRepository::findById)
                .map(project -> internshipTypeRules.choosable(project, null))
                .orElse(List.of());
    }

    @Override
    public List<ReferenceItemDTO> activeCompetenceSites(String projectId) {
        Long id = TsidMapper.toInternal(projectId);
        return id == null ? List.of()
                : competenceSiteRepository.findActiveForProject(id).stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeCareAgencies() {
        return careAgencyRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeHiringFormulas() {
        return hiringFormulaRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeNoHireReasons() {
        return noHireReasonRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeInterruptionReasons() {
        return closureReasonRepository.findByActiveTrueOrderByNameAsc().stream()
                .filter(r -> !r.isRegular())
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<ReferenceItemDTO> activeBusinessCategories() {
        return businessCategoryRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeContactRoles() {
        return contactRoleRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<ReferenceItemDTO> activeProjects() {
        return projectRepository.findByActiveTrueOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    @Override
    public List<MyProjectDTO> myActiveProjects() {
        Long userId = currentAppUserService.getCurrentAppUser().getId();
        return projectRepository.findActiveAssignedTo(userId).stream()
                .map(p -> new MyProjectDTO(TsidMapper.toExternal(p.getId()), p.getCode(), p.getName(),
                        p.isReferralsEnabled(), p.isTutoringEnabled()))
                .toList();
    }
}
