package it.nexus.domain;

import java.io.Serial;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.RetentionStatus;
import it.nexus.domain.enumeration.TransportMode;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Beneficiario (tirocinante). Contiene dati personali e di categoria particolare ({@code hasLaw68}, {@code constraints}):
 * protetti dal controllo degli accessi, mai nei log. Dopo l'anonimizzazione nome e cognome possono essere nulli.
 */
@Getter
@Setter
@Entity
@Table(name = "beneficiary")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Beneficiary extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_tutor_id", nullable = false)
    private AppUser ownerTutor;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "birth_year", nullable = false)
    private Integer birthYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    /** ISO 3166-1 alpha-2. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "nationality", length = 2)
    private String nationality;

    /** ISO 3166-1 alpha-2. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "citizenship", length = 2)
    private String citizenship;

    /** Zona di residenza; {@code null} = non indicata (facoltativa al censimento, US-208). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residence_zone_id")
    private Zone residenceZone;

    /** Patente: {@code null} = non indicata; coerente con {@code licenseTypes} (vincolo del database). */
    @Setter(AccessLevel.NONE)
    @Column(name = "has_driving_license")
    private Boolean hasDrivingLicense;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "license_types", nullable = false, length = 5)
    private LicenseType[] licenseTypes = new LicenseType[0];

    /** Mezzo proprio; {@code null} = non indicato (US-208). */
    @Column(name = "has_vehicle")
    private Boolean hasVehicle;

    /** Mezzo di trasporto abituale; {@code null} = non indicato, ma serve per la segnalazione (US-209). */
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_mode", length = 20)
    private TransportMode transportMode;

    /** Iscrizione al collocamento mirato (L. 68/99): dato di categoria particolare; {@code null} = non indicata. */
    @Column(name = "has_law68")
    private Boolean hasLaw68;

    @Enumerated(EnumType.STRING)
    @Column(name = "education_level", length = 30)
    private EducationLevel educationLevel;

    /** Vincoli (barriere, allergie…): può contenere dati sanitari. */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "constraints")
    private String constraints;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cv_file_id")
    private StoredFile cvFile;

    /** Contatti (US-206): per i documenti del tirocinio. */
    @Column(name = "email", length = 254)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    /**
     * Ente che ha in carico il beneficiario (US-206): serve ai tirocini di inclusione. Rivela che la persona è seguita
     * dai servizi sociali o sanitari: dato delicato, come la L. 68/99.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "care_agency_id")
    private CareAgency careAgency;

    /** Case manager dell'ente (US-206). */
    @Column(name = "case_manager_name", length = 200)
    private String caseManagerName;

    @Column(name = "case_manager_office", length = 300)
    private String caseManagerOffice;

    @Column(name = "case_manager_phone", length = 30)
    private String caseManagerPhone;

    @Column(name = "case_manager_email", length = 254)
    private String caseManagerEmail;

    /** Codice fiscale (US-207), in maiuscolo; manca nei beneficiari registrati prima, «da completare». */
    @Column(name = "fiscal_code", length = 16)
    private String fiscalCode;

    /** Data di nascita (US-208, prima nella scheda del tirocinio): con la data, l'anno di nascita è quello della data. */
    @Setter(AccessLevel.NONE)
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "birth_place", length = 200)
    private String birthPlace;

    /** Residenza (US-208, prima nella scheda del tirocinio): versione del comune, via e numero civico. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "residence_municipality_id")
    private Municipality residenceMunicipality;

    @Column(name = "residence_street", length = 300)
    private String residenceStreet;

    @Column(name = "residence_street_number", length = 20)
    private String residenceStreetNumber;

    @Column(name = "anonymized_at")
    private Instant anonymizedAt;

    /** Segnato dal job notturno: nessuna attività da più del periodo di conservazione (US-1303). */
    @Setter(AccessLevel.NONE)
    @Column(name = "anonymization_due_since")
    private Instant anonymizationDueSince;

    /** Motivo per cui i dati si tengono oltre il periodo di conservazione (US-1303). */
    @Setter(AccessLevel.NONE)
    @Column(name = "kept_reason", length = 500)
    private String keptReason;

    @OneToMany(mappedBy = "beneficiary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BeneficiaryLanguage> languages = new ArrayList<>();

    /** Stato della conservazione dei dati, {@code null} se normale (US-1303). */
    public RetentionStatus getRetention() {
        if (anonymizedAt != null) {
            return RetentionStatus.ANONYMIZED;
        }
        if (keptReason != null) {
            return RetentionStatus.KEPT;
        }
        return anonymizationDueSince != null ? RetentionStatus.TO_ANONYMIZE : null;
    }

    /** Nuova segnalazione: il conteggio riparte e il beneficiario non è più da anonimizzare (US-1303, US-1314). */
    public void clearAnonymizationDue() {
        anonymizationDueSince = null;
    }

    /** I dati si tengono per sempre, con il motivo (decisione del PO, 07/11). */
    public void keep(String reason) {
        keptReason = reason;
        anonymizationDueSince = null;
    }

    /**
     * Anonimizzazione (decisione del PO, 07/11): di nome e cognome restano le iniziali; si cancellano vincoli e CV, e i
     * dati identificativi: codice fiscale, data e luogo di nascita, residenza (US-208). Restano anno di nascita, genere,
     * cittadinanza, zona, titolo di studio, patente e lingue, per le statistiche.
     */
    public void anonymize(Instant now) {
        firstName = initial(firstName);
        lastName = initial(lastName);
        constraints = null;
        cvFile = null;
        fiscalCode = null;
        birthDate = null;
        birthPlace = null;
        residenceMunicipality = null;
        residenceStreet = null;
        residenceStreetNumber = null;
        email = null;
        phone = null;
        careAgency = null;
        caseManagerName = null;
        caseManagerOffice = null;
        caseManagerPhone = null;
        caseManagerEmail = null;
        anonymizedAt = now;
        anonymizationDueSince = null;
    }

    private static String initial(String name) {
        String value = name == null ? "" : name.strip();
        return value.isEmpty() ? null : value.substring(0, value.offsetByCodePoints(0, 1)).toUpperCase(Locale.ITALIAN);
    }

    /** Imposta i tipi di patente e mantiene coerente il flag di possesso (vincolo del database). */
    public void setLicenseTypes(LicenseType... licenseTypes) {
        this.licenseTypes = licenseTypes == null ? new LicenseType[0] : licenseTypes.clone();
        this.hasDrivingLicense = this.licenseTypes.length > 0;
    }

    /**
     * Patente non indicata (US-208): nessun tipo. Con la patente indicata si usa {@link #setLicenseTypes}, che ne deduce
     * il possesso dai tipi.
     */
    public void clearDrivingLicense() {
        this.licenseTypes = new LicenseType[0];
        this.hasDrivingLicense = null;
    }

    /** Data di nascita: l'anno di nascita diventa quello della data (US-208, vincolo del database). */
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
        if (birthDate != null) {
            this.birthYear = birthDate.getYear();
        }
    }

    public LicenseType[] getLicenseTypes() {
        return licenseTypes.clone();
    }

    /** Nuovo beneficiario del Tutor indicato (proprietario). */
    public Beneficiary(AppUser ownerTutor) {
        this.ownerTutor = ownerTutor;
    }

    public void addLanguage(BeneficiaryLanguage language) {
        language.setBeneficiary(this);
        languages.add(language);
    }
}
