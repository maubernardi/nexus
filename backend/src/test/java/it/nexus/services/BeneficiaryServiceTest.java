package it.nexus.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.CareAgency;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Zone;
import it.nexus.domain.dto.BeneficiaryFormDTO;
import it.nexus.domain.dto.BeneficiaryLanguageDTO;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.LanguageLevel;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.BeneficiaryMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.services.impl.BeneficiaryServiceImpl;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;

@ExtendWith(MockitoExtension.class)
class BeneficiaryServiceTest {

    @Mock BeneficiaryRepository beneficiaries;
    @Mock ZoneRepository zones;
    @Mock TicketRepository tickets;
    @Mock UserProjectRepository userProjects;
    @Mock AuditService audit;
    @Mock CurrentAppUserService currentUser;
    @Mock BeneficiaryMapper mapper;
    @Mock InternshipRepository internships;
    @Mock CareAgencyRepository careAgencies;
    @Mock MunicipalityService municipalities;
    @Mock TutoringService tutorings;
    @InjectMocks BeneficiaryServiceImpl service;

    private static final String ZONE_ID = TsidMapper.toExternal(123L);
    private static final String AGENCY_ID = TsidMapper.toExternal(456L);
    private static final String PROJECT_ID = TsidMapper.toExternal(789L);
    private static final LocalDate START = LocalDate.of(2026, 12, 1);

    private static BeneficiaryFormDTO dto(List<BeneficiaryLanguageDTO> languages) {
        return dto(ZONE_ID, null, Set.of(LicenseType.CQC, LicenseType.B), 1998, null, AGENCY_ID, languages);
    }

    private static BeneficiaryFormDTO dto(String zoneId, Boolean hasLicense, Set<LicenseType> licenses,
            Integer birthYear, LocalDate birthDate, String agencyId, List<BeneficiaryLanguageDTO> languages) {
        return new BeneficiaryFormDTO(" Mario ", "Rossi", " rssmra85t10a562s ", birthYear, Gender.M, "IT", "IT", zoneId,
                hasLicense, licenses, false, null, false, null, "", languages, null, null, agencyId, null, null, null,
                null, birthDate, null, null, null, null, PROJECT_ID, START);
    }

    private void censusReady() {
        when(currentUser.getCurrentAppUser()).thenReturn(TestEntities.user("tutor1", Role.TUTOR));
        when(careAgencies.findById(456L)).thenReturn(Optional.of(new CareAgency("ENTE", "Ente")));
        when(beneficiaries.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private Beneficiary saved() {
        ArgumentCaptor<Beneficiary> saved = ArgumentCaptor.forClass(Beneficiary.class);
        verify(beneficiaries).saveAndFlush(saved.capture());
        return saved.getValue();
    }

    @Test
    void register_impostaProprietarioPatenteDerivataENomiPuliti() {
        censusReady();
        when(zones.findById(123L)).thenReturn(Optional.of(TestEntities.zone("ZNORD")));

        service.register(dto(List.of(new BeneficiaryLanguageDTO("it", LanguageLevel.MADRELINGUA))));

        Beneficiary saved = saved();
        assertThat(saved.getOwnerTutor().getUsername()).isEqualTo("tutor1");
        assertThat(saved.getFirstName()).isEqualTo("Mario");
        // codice fiscale senza spazi e in maiuscolo (US-207)
        assertThat(saved.getFiscalCode()).isEqualTo("RSSMRA85T10A562S");
        assertThat(saved.getHasDrivingLicense()).isTrue();
        assertThat(saved.getLicenseTypes()).containsExactly(LicenseType.B, LicenseType.CQC);
        assertThat(saved.getConstraints()).isNull();
    }

    /** Censimento (US-208): progetto e data controllati prima di salvare, presa in carico dopo il salvataggio. */
    @Test
    void register_apreLaPresaInCaricoDopoIlSalvataggio() {
        censusReady();

        service.register(dto(null, null, Set.of(), 1998, null, AGENCY_ID, List.of()));

        InOrder order = inOrder(tutorings, beneficiaries, audit);
        order.verify(tutorings).checkCensus(PROJECT_ID, START);
        order.verify(beneficiaries).saveAndFlush(any());
        order.verify(audit).record(any(), any(), eq("CREATE"), any(), any());
        order.verify(tutorings).startAtCensus(any(), eq(PROJECT_ID), eq(START));
    }

    @Test
    void register_progettoNonValido_nonSalva() {
        when(careAgencies.findById(456L)).thenReturn(Optional.of(new CareAgency("ENTE", "Ente")));
        doThrow(new FieldValidationException("projectId", "Scegli uno dei tuoi progetti attivi"))
                .when(tutorings).checkCensus(PROJECT_ID, START);

        assertThatThrownBy(() -> service.register(dto(null, null, Set.of(), 1998, null, AGENCY_ID, List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("projectId");
        verify(beneficiaries, never()).saveAndFlush(any());
    }

    @Test
    void register_senzaEnte_rifiuta() {
        assertThatThrownBy(() -> service.register(dto(null, null, Set.of(), 1998, null, null, List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("careAgencyId");
        verify(beneficiaries, never()).saveAndFlush(any());
    }

    /** Zona, patente, mezzo proprio e L. 68/99 facoltativi (US-208, PO 11/12). */
    @Test
    void register_datiDelCallCenterNonIndicati() {
        censusReady();

        service.register(new BeneficiaryFormDTO("Mario", "Rossi", "RSSMRA85T10A562S", 1985, Gender.M, null, null, null,
                null, null, null, null, null, null, null, null, null, null, AGENCY_ID, null, null, null, null, null,
                null, null, null, null, PROJECT_ID, START));

        Beneficiary saved = saved();
        assertThat(saved.getResidenceZone()).isNull();
        assertThat(saved.getHasDrivingLicense()).isNull();
        assertThat(saved.getLicenseTypes()).isEmpty();
        assertThat(saved.getHasVehicle()).isNull();
        assertThat(saved.getHasLaw68()).isNull();
    }

    @Test
    void register_senzaPatente() {
        censusReady();

        service.register(dto(null, false, Set.of(), 1998, null, AGENCY_ID, List.of()));

        assertThat(saved().getHasDrivingLicense()).isFalse();
    }

    @Test
    void register_patenteSenzaTipi_rifiuta() {
        when(currentUser.getCurrentAppUser()).thenReturn(TestEntities.user("tutor1", Role.TUTOR));
        when(careAgencies.findById(456L)).thenReturn(Optional.of(new CareAgency("ENTE", "Ente")));

        assertThatThrownBy(() -> service.register(dto(null, true, Set.of(), 1998, null, AGENCY_ID, List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("licenseTypes");
    }

    @Test
    void register_annoDallaDataDiNascita() {
        censusReady();

        service.register(dto(null, null, Set.of(), 1990, LocalDate.of(1985, 12, 10), AGENCY_ID, List.of()));

        Beneficiary saved = saved();
        assertThat(saved.getBirthDate()).isEqualTo(LocalDate.of(1985, 12, 10));
        assertThat(saved.getBirthYear()).isEqualTo(1985);
    }

    @Test
    void register_senzaAnnoNeData_rifiuta() {
        assertThatThrownBy(() -> service.register(dto(null, null, Set.of(), null, null, AGENCY_ID, List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("birthYear");
    }

    @Test
    void register_codiceFiscaleDiUnAltraData_rifiuta() {
        assertThatThrownBy(() -> service.register(
                dto(null, null, Set.of(), null, LocalDate.of(1985, 12, 11), AGENCY_ID, List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("fiscalCode");
    }

    @Test
    void register_rifiutaLinguaRipetuta() {
        when(zones.findById(123L)).thenReturn(Optional.of(TestEntities.zone("ZNORD")));

        assertThatThrownBy(() -> service.register(dto(List.of(
                new BeneficiaryLanguageDTO("it", LanguageLevel.C1), new BeneficiaryLanguageDTO("it", LanguageLevel.B1)))))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("languages");
        verify(beneficiaries, never()).saveAndFlush(any());
    }

    @Test
    void register_rifiutaZonaDisattivata() {
        Zone closed = TestEntities.zone("ZCHIUSA");
        closed.setActive(false);
        when(zones.findById(123L)).thenReturn(Optional.of(closed));

        assertThatThrownBy(() -> service.register(dto(List.of())))
                .isInstanceOf(FieldValidationException.class)
                .extracting("field").isEqualTo("residenceZoneId");
    }

    @Test
    void getById_idNonValido_notFound() {
        assertThatThrownBy(() -> service.getById("xyz")).isInstanceOf(NotFoundException.class);
    }
}
