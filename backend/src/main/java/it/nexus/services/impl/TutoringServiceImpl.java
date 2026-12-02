package it.nexus.services.impl;

import java.time.Clock;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Project;
import it.nexus.domain.Tutoring;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.services.AuditService;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.TutoringRules;
import it.nexus.services.TutoringService;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TutoringServiceImpl implements TutoringService {

    private final TutoringRepository tutoringRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TutoringRules tutoringRules;
    private final CurrentAppUserService currentAppUserService;
    private final AuditService auditService;
    private final Clock clock;

    @Override
    public TutoringStartedDTO start(TutoringStartDTO dto) {
        AppUser me = currentAppUserService.getCurrentAppUser();
        Project project = myTutoringProject(me, dto.projectId());
        // un anonimizzato non ha più il codice fiscale: non si trova e non si avvia
        String code = dto.fiscalCode().strip().toUpperCase(Locale.ROOT);
        Beneficiary beneficiary = beneficiaryRepository.findByFiscalCode(code)
                .filter(b -> b.getAnonymizedAt() == null)
                .orElseThrow(() -> new NotFoundException("Nessun beneficiario ha questo codice fiscale"));
        tutoringRules.requireNoOpenTutoringOrTicket(beneficiary);

        // il vincolo uq_tutoring_open_beneficiary copre due avvii nello stesso istante
        Tutoring tutoring = tutoringRepository.saveAndFlush(new Tutoring(beneficiary, project, me, clock.instant()));
        // nuova attività: non è più da anonimizzare (US-1303, US-1403)
        beneficiary.clearAnonymizationDue();
        String tutoringId = TsidMapper.toExternal(tutoring.getId());
        auditService.record(AuditEntityType.BENEFICIARY, beneficiary.getId(), "TUTORING_STARTED",
                AuditChanges.of().value("project", null, project.getCode()).value("tutoring", null, tutoringId), null);
        return new TutoringStartedDTO(tutoringId, TsidMapper.toExternal(beneficiary.getId()));
    }

    /** Progetto del Tutor con il tutoraggio acceso; altrimenti errore sul campo. */
    private Project myTutoringProject(AppUser me, String projectId) {
        Long id = TsidMapper.toInternal(projectId);
        return Optional.ofNullable(id)
                .flatMap(pid -> tutoringRules.startProjects(me).stream().filter(p -> p.getId().equals(pid)).findFirst())
                .orElseThrow(() -> new FieldValidationException("projectId",
                        "Scegli uno dei tuoi progetti con il tutoraggio"));
    }
}
