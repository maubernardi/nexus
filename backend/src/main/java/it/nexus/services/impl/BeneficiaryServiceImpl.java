package it.nexus.services.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.BeneficiaryLanguage;
import it.nexus.domain.CareAgency;
import it.nexus.domain.Internship;
import it.nexus.domain.Municipality;
import it.nexus.domain.StoredFile;
import it.nexus.domain.StoredFileContent;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.Zone;
import it.nexus.domain.audit.AuditChanges;
import it.nexus.domain.dto.BeneficiaryDTO;
import it.nexus.domain.dto.BeneficiaryFormDTO;
import it.nexus.domain.dto.BeneficiaryLanguageDTO;
import it.nexus.domain.dto.BeneficiaryLookupDTO;
import it.nexus.domain.dto.BeneficiarySummaryDTO;
import it.nexus.domain.dto.FiscalCodeLookupDTO;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.domain.dto.TutoringNoticeDTO;
import it.nexus.domain.enumeration.AuditEntityType;
import it.nexus.domain.enumeration.LanguageLevel;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.mapper.BeneficiaryMapper;
import it.nexus.mapper.ReferenceMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.BeneficiaryRepository;
import it.nexus.repository.CareAgencyRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.StoredFileContentRepository;
import it.nexus.repository.StoredFileRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.services.AuditService;
import it.nexus.services.BeneficiaryService;
import it.nexus.services.BeneficiaryVisibility;
import it.nexus.services.CurrentAppUserService;
import it.nexus.services.DownloadedFile;
import it.nexus.services.MunicipalityService;
import it.nexus.services.ReferralDataRules;
import it.nexus.services.TutoringRules;
import it.nexus.services.TutoringService;
import it.nexus.validation.FiscalCodes;
import it.nexus.web.errors.BadRequestException;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    /** CV: solo PDF fino a 5 MB (US-205), come il vincolo ck_stored_file_content_size. */
    static final int CV_MAX_BYTES = 5 * 1024 * 1024;
    private static final String PDF = "application/pdf";
    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    /** Per cognome e nome, come l'elenco del database; un anonimizzato può non averli (US-1303). */
    private static final Comparator<Beneficiary> BY_NAME = Comparator
            .comparing((Beneficiary b) -> Objects.toString(b.getLastName(), "").toLowerCase(Locale.ITALIAN))
            .thenComparing(b -> Objects.toString(b.getFirstName(), "").toLowerCase(Locale.ITALIAN))
            .thenComparing(Beneficiary::getId);

    private final BeneficiaryRepository beneficiaryRepository;
    private final TicketRepository ticketRepository;
    private final UserProjectRepository userProjectRepository;
    private final AuditService auditService;
    private final ZoneRepository zoneRepository;
    private final CurrentAppUserService currentAppUserService;
    private final BeneficiaryMapper mapper;
    private final StoredFileRepository storedFileRepository;
    private final StoredFileContentRepository storedFileContentRepository;
    private final InternshipRepository internshipRepository;
    private final CareAgencyRepository careAgencyRepository;
    private final TutoringRepository tutoringRepository;
    private final TutoringRules tutoringRules;
    private final BeneficiaryVisibility beneficiaryVisibility;
    private final ReferenceMapper referenceMapper;
    private final MunicipalityService municipalityService;
    private final TutoringService tutoringService;

    @Override
    public BeneficiaryDTO register(BeneficiaryFormDTO dto) {
        Zone zone = zone(dto.residenceZoneId(), null);
        requireDistinctLanguages(dto);
        requireUniqueFiscalCode(dto, null);
        requireBirthData(dto);
        // l'ente serve per la presa in carico, che nasce con il censimento (PO, 10/12; US-208)
        if (dto.careAgencyId() == null || dto.careAgencyId().isBlank()) {
            throw new FieldValidationException("careAgencyId", "Scegli l'ente che lo ha in carico");
        }
        CareAgency agency = careAgency(dto.careAgencyId(), null);
        Municipality residence = municipalityService.forAddress(dto.residenceMunicipalityId(), null,
                "residenceMunicipalityId");
        // progetto e data prima di salvare: l'errore arriva sul campo senza scrivere nulla
        tutoringService.checkCensus(dto.projectId(), dto.startDate());

        Beneficiary beneficiary = new Beneficiary(currentAppUserService.getCurrentAppUser());
        apply(beneficiary, dto, zone, agency, residence);

        Beneficiary saved = beneficiaryRepository.saveAndFlush(beneficiary);
        // dati personali: nell'audit solo l'azione, mai i valori (GDPR)
        auditService.record(AuditEntityType.BENEFICIARY, saved.getId(), "CREATE", AuditChanges.none(), null);
        // il censimento è anche la presa in carico (US-208): nella stessa transazione, o nessuno dei due
        tutoringService.startAtCensus(saved, dto.projectId(), dto.startDate());
        return toDto(saved, true);
    }

    @Override
    public BeneficiaryDTO update(String id, BeneficiaryFormDTO dto) {
        Beneficiary beneficiary = findVisible(id);
        // anonimizzato: non lo modifica più nessuno, lo si dice prima dei diritti
        if (beneficiary.getAnonymizedAt() != null) {
            throw new BadRequestException("Il beneficiario è anonimizzato: i suoi dati non si modificano più");
        }
        if (!canEdit(beneficiary)) {
            throw new AccessDeniedException("Solo il Tutor che ha in carico il beneficiario ne modifica la scheda");
        }
        // la sola modifica della scheda non conta come attività e non toglie il segno (US-1314)
        Zone zone = zone(dto.residenceZoneId(), beneficiary.getResidenceZone());
        requireDistinctLanguages(dto);
        requireUniqueFiscalCode(dto, beneficiary.getId());
        requireBirthData(dto);
        CareAgency agency = careAgency(dto.careAgencyId(), beneficiary.getCareAgency());
        requireCareRules(beneficiary, dto, agency);
        // la versione del comune già scelta resta valida anche se nel frattempo il comune è cambiato (US-1007)
        Municipality residence = municipalityService.forAddress(dto.residenceMunicipalityId(),
                beneficiary.getResidenceMunicipality(), "residenceMunicipalityId");

        Map<String, Object> before = snapshot(beneficiary);
        apply(beneficiary, dto, zone, agency, residence);
        Map<String, Object> after = snapshot(beneficiary);
        // dati personali: nell'audit solo quali campi sono cambiati, mai i valori (GDPR)
        AuditChanges changes = AuditChanges.of();
        before.forEach((field, value) -> changes.redactedIfChanged(field, value, after.get(field)));

        Beneficiary saved = beneficiaryRepository.saveAndFlush(beneficiary);
        if (!changes.asMap().isEmpty()) {
            auditService.record(AuditEntityType.BENEFICIARY, saved.getId(), "UPDATE", changes, null);
        }
        return toDto(saved, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiarySummaryDTO> listMine() {
        AppUser me = currentAppUserService.getCurrentAppUser();
        List<Beneficiary> mine = withMyTutorings(me,
                beneficiaryRepository.findByOwnerTutorIdOrderByLastNameAscFirstNameAsc(me.getId()));
        Map<Long, Long> openTickets = ticketRepository
                .findByBeneficiaryIdInAndStatusNot(mine.stream().map(Beneficiary::getId).toList(), TicketStatus.CLOSED)
                .stream()
                .collect(Collectors.toMap(t -> t.getBeneficiary().getId(), Ticket::getNumber, (a, b) -> a));
        // in tutoraggio con un altro Tutor: non si segnala (US-1407, Q21)
        Map<Long, TutoringNoticeDTO> blocking = tutoringRules
                .blockingTutorings(mine.stream().map(Beneficiary::getId).toList());
        // in carico al Tutor: la segnalazione nasce nel progetto della presa in carico (US-1414); i dati che mancano
        // per la segnalazione li elenca il modulo (US-209)
        Map<Long, ReferenceItemDTO> inCharge = tutoringRepository.findByTutorIdAndClosedAtIsNull(me.getId()).stream()
                .collect(Collectors.toMap(t -> t.getBeneficiary().getId(), t -> referenceMapper.toDto(t.getProject()),
                        (a, b) -> a));
        return mine.stream()
                .map(b -> mapper.toSummary(b).withOpenTicketNumber(openTickets.get(b.getId()))
                        .withBlockingTutoring(blocking.get(b.getId())).withInChargeProject(inCharge.get(b.getId()))
                        .withReferralMissing(ReferralDataRules.missing(b)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryDTO getById(String id) {
        Beneficiary beneficiary = findVisible(id);
        // un beneficiario anonimizzato non si modifica più (US-1303)
        return toDto(beneficiary, canEdit(beneficiary) && beneficiary.getAnonymizedAt() == null);
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryLookupDTO lookup(FiscalCodeLookupDTO dto) {
        // solo il codice esatto: nessun elenco dei beneficiari di altri (US-1403); un anonimizzato non ha più il codice
        String code = dto.fiscalCode().strip().toUpperCase(Locale.ROOT);
        Beneficiary beneficiary = beneficiaryRepository.findByFiscalCode(code)
                .filter(b -> b.getAnonymizedAt() == null)
                .orElseThrow(() -> new NotFoundException("Nessun beneficiario ha questo codice fiscale"));
        return new BeneficiaryLookupDTO(TsidMapper.toExternal(beneficiary.getId()), beneficiary.getFirstName(),
                beneficiary.getLastName(), beneficiary.getBirthYear(), canSee(beneficiary),
                tutoringRules.statusFor(beneficiary, false));
    }

    /** I beneficiari del Tutor più quelli di cui ha un tutoraggio aperto (Q14), per cognome e nome. */
    private List<Beneficiary> withMyTutorings(AppUser me, List<Beneficiary> owned) {
        Set<Long> ownedIds = owned.stream().map(Beneficiary::getId).collect(Collectors.toSet());
        List<Long> others = tutoringRepository.findByTutorIdAndClosedAtIsNull(me.getId()).stream()
                .map(t -> t.getBeneficiary().getId())
                .filter(id -> !ownedIds.contains(id))
                .toList();
        if (others.isEmpty()) {
            return owned;
        }
        List<Beneficiary> all = new ArrayList<>(owned);
        all.addAll(beneficiaryRepository.findByIdIn(others));
        all.sort(BY_NAME);
        return all;
    }

    /** Stessa risposta per inesistente e non autorizzato: non si rivela l'esistenza del beneficiario. */
    @Override
    public BeneficiaryDTO uploadCv(String id, String fileName, byte[] content) {
        Beneficiary beneficiary = ownForCv(id);
        if (content == null || content.length == 0) {
            throw new FieldValidationException("file", "Scegli il file del CV");
        }
        if (content.length > CV_MAX_BYTES) {
            throw new FieldValidationException("file", "Il CV supera i 5 MB");
        }
        // il tipo si riconosce dal contenuto, non dal nome o da quello che dichiara il browser
        if (!isPdf(content)) {
            throw new FieldValidationException("file", "Il CV deve essere un file PDF");
        }
        boolean replaced = beneficiary.getCvFile() != null;
        removeCvFile(beneficiary);
        StoredFile file = storedFileRepository.save(new StoredFile(cvName(fileName), PDF, content.length,
                sha256(content), "db:" + UUID.randomUUID()));
        storedFileContentRepository.save(new StoredFileContent(file, content));
        beneficiary.setCvFile(file);
        Beneficiary saved = beneficiaryRepository.saveAndFlush(beneficiary);
        // il nome del file può contenere il nome della persona: nell'audit solo la dimensione
        auditService.record(AuditEntityType.BENEFICIARY, saved.getId(), replaced ? "CV_REPLACED" : "CV_UPLOADED",
                AuditChanges.of().value("cvSizeBytes", null, content.length), null);
        return toDto(saved, true);
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadedFile downloadCv(String id) {
        Beneficiary beneficiary = findVisible(id);
        StoredFile file = Optional.ofNullable(beneficiary.getCvFile())
                .orElseThrow(() -> new NotFoundException("Il beneficiario non ha un CV"));
        byte[] content = storedFileContentRepository.findById(file.getId())
                .orElseThrow(() -> new NotFoundException("Il beneficiario non ha un CV")).getContent();
        return new DownloadedFile(file.getOriginalName(), file.getContentType(), content);
    }

    @Override
    public BeneficiaryDTO deleteCv(String id) {
        Beneficiary beneficiary = ownForCv(id);
        if (beneficiary.getCvFile() == null) {
            return toDto(beneficiary, true);
        }
        removeCvFile(beneficiary);
        Beneficiary saved = beneficiaryRepository.saveAndFlush(beneficiary);
        auditService.record(AuditEntityType.BENEFICIARY, saved.getId(), "CV_REMOVED", AuditChanges.none(), null);
        return toDto(saved, true);
    }

    /** Beneficiario modificabile dal Tutor corrente, non anonimizzato: gestisce il CV come la scheda (US-203, Q14). */
    private Beneficiary ownForCv(String id) {
        Beneficiary beneficiary = findVisible(id);
        if (!canEdit(beneficiary)) {
            throw new AccessDeniedException("Solo chi può modificare il beneficiario ne gestisce il CV");
        }
        if (beneficiary.getAnonymizedAt() != null) {
            throw new BadRequestException("Il beneficiario è anonimizzato: non ha più un CV");
        }
        return beneficiary;
    }

    /** Toglie il CV dal beneficiario e cancella il file (il contenuto se ne va con il file). */
    private void removeCvFile(Beneficiary beneficiary) {
        StoredFile old = beneficiary.getCvFile();
        if (old != null) {
            beneficiary.setCvFile(null);
            beneficiaryRepository.flush();
            // prima il contenuto, che può essere ancora nella sessione, poi il file
            storedFileContentRepository.deleteById(old.getId());
            storedFileRepository.delete(old);
            storedFileRepository.flush();
        }
    }

    private static boolean isPdf(byte[] content) {
        return content.length >= PDF_MAGIC.length && Arrays.equals(Arrays.copyOf(content, PDF_MAGIC.length), PDF_MAGIC);
    }

    /** Nome del file come lo ha caricato il Tutor, senza percorso e senza caratteri di controllo. */
    private static String cvName(String fileName) {
        String name = fileName == null ? "" : fileName.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[\\p{Cntrl}\"]", "").strip();
        if (name.isEmpty()) {
            name = "CV.pdf";
        }
        if (!name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            name += ".pdf";
        }
        return name.length() > 200 ? name.substring(name.length() - 200) : name;
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Scheda con i blocchi dovuti al tirocinio aperto (US-206). */
    private BeneficiaryDTO toDto(Beneficiary beneficiary, boolean editable) {
        Optional<Internship> open = openInternship(beneficiary);
        return mapper.toDto(beneficiary, editable, open.isPresent(), open.map(BeneficiaryServiceImpl::isInclusion)
                .orElse(false), beneficiary.getId() == null ? null : tutoringRules.statusFor(beneficiary, true));
    }

    /** Tirocinio aperto: la scheda del tirocinio di una segnalazione non ancora chiusa (PO, 09/11). */
    private Optional<Internship> openInternship(Beneficiary beneficiary) {
        if (beneficiary.getId() == null) {
            return Optional.empty();
        }
        return internshipRepository.findByBeneficiaryId(beneficiary.getId()).stream()
                .filter(i -> i.getTicket().getStatus() != TicketStatus.CLOSED)
                .findFirst();
    }

    private static boolean isInclusion(Internship internship) {
        return internship.getInternshipType() != null && internship.getInternshipType().isInclusion();
    }

    /**
     * Con la presa in carico aperta l'ente si cambia ma non si toglie (PO, 10/12; US-1413); se la scheda non lo ha
     * (prese in carico nate dalle segnalazioni, V70) si chiede di sceglierlo. Con un tirocinio aperto
     * l'ente non cambia; con un tirocinio di inclusione aperto nome, mail e telefono del case manager restano (US-206).
     */
    private void requireCareRules(Beneficiary beneficiary, BeneficiaryFormDTO dto, CareAgency agency) {
        boolean inCharge = tutoringRepository.findByBeneficiaryIdAndClosedAtIsNull(beneficiary.getId()).isPresent();
        if (agency == null && inCharge) {
            throw new FieldValidationException("careAgencyId", beneficiary.getCareAgency() == null
                    ? "Scegli l'ente che lo ha in carico"
                    : "L'ente non si può togliere mentre il beneficiario è preso in carico");
        }
        Optional<Internship> open = openInternship(beneficiary);
        if (open.isEmpty()) {
            return;
        }
        if (!Objects.equals(agency, beneficiary.getCareAgency())) {
            throw new FieldValidationException("careAgencyId",
                    "L'ente non si può cambiare mentre il beneficiario ha un tirocinio aperto");
        }
        if (isInclusion(open.get())) {
            String required = "Obbligatorio durante il tirocinio di inclusione";
            if (blankToNull(dto.caseManagerName()) == null) {
                throw new FieldValidationException("caseManagerName", required);
            }
            if (blankToNull(dto.caseManagerEmail()) == null) {
                throw new FieldValidationException("caseManagerEmail", required);
            }
            if (blankToNull(dto.caseManagerPhone()) == null) {
                throw new FieldValidationException("caseManagerPhone", required);
            }
        }
    }

    /** Ente attivo del catalogo, oppure quello già indicato anche se nel frattempo disattivato. */
    private CareAgency careAgency(String id, CareAgency current) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return Optional.ofNullable(TsidMapper.toInternal(id))
                .flatMap(careAgencyRepository::findById)
                .filter(a -> a.isActive() || a.equals(current))
                .orElseThrow(() -> new FieldValidationException("careAgencyId", "Ente non valido"));
    }

    private Beneficiary findVisible(String id) {
        return Optional.ofNullable(TsidMapper.toInternal(id))
                .flatMap(beneficiaryRepository::findById)
                .filter(this::canSee)
                .orElseThrow(() -> new NotFoundException("Beneficiario non trovato"));
    }

    private boolean canSee(Beneficiary beneficiary) {
        return beneficiaryVisibility.canSee(beneficiary);
    }

    private boolean isTutoringTutor(Beneficiary beneficiary) {
        return openTutoring(beneficiary)
                .map(t -> t.getTutor().getId().equals(currentAppUserService.getCurrentAppUser().getId()))
                .orElse(false);
    }

    /**
     * Chi modifica la scheda: solo il Tutor che ha in carico il beneficiario (Q14, US-1414). Chi l'ha registrato la
     * vede ancora, in sola lettura, e può prenderlo in carico se è libero (PO, 10/12).
     */
    private boolean canEdit(Beneficiary beneficiary) {
        return isTutoringTutor(beneficiary);
    }

    private Optional<Tutoring> openTutoring(Beneficiary beneficiary) {
        return beneficiary.getId() == null ? Optional.empty()
                : tutoringRepository.findByBeneficiaryIdAndClosedAtIsNull(beneficiary.getId());
    }

    /** Codice fiscale come si salva: senza spazi e in maiuscolo, come nella scheda del tirocinio (US-207). */
    private static String fiscalCode(BeneficiaryFormDTO dto) {
        return dto.fiscalCode().strip().toUpperCase(Locale.ROOT);
    }

    /**
     * Un codice fiscale, un beneficiario (US-207). L'avviso non dice chi segue l'altro: lo si ritrova con la ricerca
     * per codice fiscale di «I miei beneficiari» (US-1403). Il vincolo del database copre due registrazioni nello
     * stesso istante.
     */
    private void requireUniqueFiscalCode(BeneficiaryFormDTO dto, Long currentId) {
        String code = fiscalCode(dto);
        boolean taken = currentId == null ? beneficiaryRepository.existsByFiscalCode(code)
                : beneficiaryRepository.existsByFiscalCodeAndIdNot(code, currentId);
        if (taken) {
            throw new FieldValidationException("fiscalCode", "Questo codice fiscale è già registrato per un altro"
                    + " beneficiario: lo trovi con «Trova con il codice fiscale» in «I miei beneficiari»");
        }
    }

    /**
     * Anno o data di nascita (US-208): senza la data l'anno è obbligatorio; con la data l'anno è quello della data, dal
     * 1900, e il codice fiscale deve corrispondere alla data.
     */
    private static void requireBirthData(BeneficiaryFormDTO dto) {
        if (dto.birthDate() == null) {
            if (dto.birthYear() == null) {
                throw new FieldValidationException("birthYear", "Scrivi l'anno di nascita");
            }
            return;
        }
        if (dto.birthDate().getYear() < 1900) {
            throw new FieldValidationException("birthDate", "La data di nascita non può essere prima del 1900");
        }
        if (!FiscalCodes.matchesBirthDate(fiscalCode(dto), dto.birthDate())) {
            throw new FieldValidationException("fiscalCode", "Il codice fiscale non corrisponde alla data di nascita");
        }
    }

    /**
     * Patente (US-208): con almeno un tipo il beneficiario ce l'ha; senza tipi «nessuna» o «non indicata». «Sì» senza
     * tipi non si accetta: il possesso si deduce dai tipi.
     */
    private static void applyDrivingLicense(Beneficiary beneficiary, BeneficiaryFormDTO dto) {
        if (!dto.licenseTypes().isEmpty()) {
            beneficiary.setLicenseTypes(dto.licenseTypes().stream().sorted().toArray(LicenseType[]::new));
        } else if (Boolean.TRUE.equals(dto.hasDrivingLicense())) {
            throw new FieldValidationException("licenseTypes", "Scegli almeno un tipo di patente");
        } else if (Boolean.FALSE.equals(dto.hasDrivingLicense())) {
            beneficiary.setLicenseTypes();
        } else {
            beneficiary.clearDrivingLicense();
        }
    }

    private static void requireDistinctLanguages(BeneficiaryFormDTO dto) {
        Set<String> seen = new HashSet<>();
        for (BeneficiaryLanguageDTO language : dto.languages()) {
            if (!seen.add(language.language())) {
                throw new FieldValidationException("languages", "Ogni lingua può comparire una sola volta");
            }
        }
    }

    private static void apply(Beneficiary beneficiary, BeneficiaryFormDTO dto, Zone zone, CareAgency agency,
            Municipality residence) {
        beneficiary.setFirstName(dto.firstName().strip());
        beneficiary.setLastName(dto.lastName().strip());
        beneficiary.setFiscalCode(fiscalCode(dto));
        // con la data, l'anno è quello della data (vincolo ck_beneficiary_birth_year_date)
        if (dto.birthDate() == null) {
            beneficiary.setBirthDate(null);
            beneficiary.setBirthYear(dto.birthYear());
        } else {
            beneficiary.setBirthDate(dto.birthDate());
        }
        beneficiary.setBirthPlace(blankToNull(dto.birthPlace()));
        beneficiary.setResidenceMunicipality(residence);
        beneficiary.setResidenceStreet(blankToNull(dto.residenceStreet()));
        beneficiary.setResidenceStreetNumber(blankToNull(dto.residenceStreetNumber()));
        beneficiary.setGender(dto.gender());
        beneficiary.setNationality(dto.nationality());
        beneficiary.setCitizenship(dto.citizenship());
        beneficiary.setResidenceZone(zone);
        applyDrivingLicense(beneficiary, dto);
        beneficiary.setHasVehicle(dto.hasVehicle());
        beneficiary.setTransportMode(dto.transportMode());
        beneficiary.setHasLaw68(dto.hasLaw68());
        beneficiary.setEducationLevel(dto.educationLevel());
        beneficiary.setConstraints(blankToNull(dto.constraints()));
        applyLanguages(beneficiary, dto.languages());
        beneficiary.setEmail(blankToNull(dto.email()));
        beneficiary.setPhone(blankToNull(dto.phone()));
        beneficiary.setCareAgency(agency);
        beneficiary.setCaseManagerName(blankToNull(dto.caseManagerName()));
        beneficiary.setCaseManagerOffice(blankToNull(dto.caseManagerOffice()));
        beneficiary.setCaseManagerPhone(blankToNull(dto.caseManagerPhone()));
        beneficiary.setCaseManagerEmail(blankToNull(dto.caseManagerEmail()));
    }

    /**
     * Aggiorna le lingue sul posto: togliere e reinserire la stessa lingua violerebbe il vincolo di unicità, perché
     * Hibernate esegue gli inserimenti prima delle cancellazioni.
     */
    private static void applyLanguages(Beneficiary beneficiary, List<BeneficiaryLanguageDTO> wanted) {
        Map<String, LanguageLevel> levels = new LinkedHashMap<>();
        wanted.forEach(l -> levels.put(l.language(), l.level()));
        beneficiary.getLanguages().removeIf(l -> !levels.containsKey(l.getLanguage()));
        beneficiary.getLanguages().forEach(l -> l.setLevel(levels.remove(l.getLanguage())));
        levels.forEach((language, level) -> beneficiary.addLanguage(new BeneficiaryLanguage(language, level)));
    }

    /** Valori confrontabili dei campi, per sapere quali sono cambiati (non finiscono mai nell'audit). */
    private static Map<String, Object> snapshot(Beneficiary b) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("firstName", b.getFirstName());
        values.put("lastName", b.getLastName());
        values.put("fiscalCode", b.getFiscalCode());
        values.put("birthYear", b.getBirthYear());
        values.put("birthDate", b.getBirthDate());
        values.put("birthPlace", b.getBirthPlace());
        // la residenza è una voce sola, cambiata se cambia una delle sue parti (US-1007); il comune per id
        values.put("residence", Arrays.asList(
                b.getResidenceMunicipality() == null ? null : b.getResidenceMunicipality().getId(),
                b.getResidenceStreet(), b.getResidenceStreetNumber()));
        values.put("gender", b.getGender());
        values.put("nationality", b.getNationality());
        values.put("citizenship", b.getCitizenship());
        values.put("residenceZone", b.getResidenceZone() == null ? null : b.getResidenceZone().getId());
        values.put("hasDrivingLicense", b.getHasDrivingLicense());
        values.put("licenseTypes", List.of(b.getLicenseTypes()));
        values.put("hasVehicle", b.getHasVehicle());
        values.put("transportMode", b.getTransportMode());
        values.put("hasLaw68", b.getHasLaw68());
        values.put("educationLevel", b.getEducationLevel());
        values.put("constraints", b.getConstraints());
        values.put("languages", b.getLanguages().stream()
                .collect(Collectors.toMap(BeneficiaryLanguage::getLanguage, BeneficiaryLanguage::getLevel)));
        values.put("email", b.getEmail());
        values.put("phone", b.getPhone());
        values.put("careAgency", b.getCareAgency() == null ? null : b.getCareAgency().getId());
        values.put("caseManagerName", b.getCaseManagerName());
        values.put("caseManagerOffice", b.getCaseManagerOffice());
        values.put("caseManagerPhone", b.getCaseManagerPhone());
        values.put("caseManagerEmail", b.getCaseManagerEmail());
        return values;
    }

    /**
     * Zona attiva, oppure quella già assegnata anche se nel frattempo disattivata; vuota = non indicata (US-208).
     */
    private Zone zone(String zoneId, Zone current) {
        if (zoneId == null || zoneId.isBlank()) {
            return null;
        }
        return Optional.ofNullable(TsidMapper.toInternal(zoneId))
                .flatMap(zoneRepository::findById)
                // per id: la zona già assegnata arriva spesso come proxy di Hibernate (relazione LAZY)
                .filter(z -> z.isActive() || current != null && z.getId().equals(current.getId()))
                .orElseThrow(() -> new FieldValidationException("residenceZoneId", "Zona non valida"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
