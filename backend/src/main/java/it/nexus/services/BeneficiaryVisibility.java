package it.nexus.services;

import java.util.List;

import org.springframework.stereotype.Component;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import lombok.RequiredArgsConstructor;

/**
 * Chi vede la scheda di un beneficiario (US-204, Q11, US-1403): Call Center e ADMIN, il proprietario, il Tutor del
 * tutoraggio aperto e i Tutor dei progetti in cui il beneficiario ha segnalazioni o tutoraggi. La usano la scheda e il
 * diario dei tutoraggi chiusi (US-1406).
 */
@Component
@RequiredArgsConstructor
public class BeneficiaryVisibility {

    private final CurrentAppUserService currentAppUserService;
    private final UserProjectRepository userProjectRepository;
    private final TicketRepository ticketRepository;
    private final TutoringRepository tutoringRepository;

    public boolean canSee(Beneficiary beneficiary) {
        if (currentAppUserService.hasGlobalVisibility()) {
            return true;
        }
        AppUser me = currentAppUserService.getCurrentAppUser();
        boolean tutoringTutor = tutoringRepository.findByBeneficiaryIdAndClosedAtIsNull(beneficiary.getId())
                .map(t -> t.getTutor().getId().equals(me.getId()))
                .orElse(false);
        if (beneficiary.getOwnerTutor().getId().equals(me.getId()) || tutoringTutor) {
            return true;
        }
        // Tutor dei progetti in cui il beneficiario ha segnalazioni o tutoraggi: dentro il progetto i dati sono
        // condivisi (Q11, US-1403)
        List<Long> myProjects = userProjectRepository.findByIdUserId(me.getId()).stream()
                .map(up -> up.getId().getProjectId())
                .toList();
        return !myProjects.isEmpty()
                && (ticketRepository.existsByBeneficiaryIdAndProjectIdIn(beneficiary.getId(), myProjects)
                        || tutoringRepository.existsByBeneficiaryIdAndProjectIdIn(beneficiary.getId(), myProjects));
    }
}
