package it.nexus.domain;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import it.nexus.domain.enumeration.CompanyMissingData;
import it.nexus.domain.enumeration.RegistryOutcome;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Azienda ospitante. Si disattiva, non si cancella (ha storico e audit trail). */
@Getter
@Setter
@Entity
@Table(name = "company")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /** Partita IVA: 11 cifre, unica tranne il segnaposto {@link CompanyPlaceholders#VAT_CODE} (US-508). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "vat_code", nullable = false, length = 11)
    private String vatCode;

    /** Indirizzo della sede legale (via e numero civico); il comune è a parte (US-1007). */
    @Column(name = "legal_address", length = 300)
    private String legalAddress;

    /** Versione del comune della sede legale scelta dall'elenco ufficiale (US-1007). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "legal_municipality_id")
    private Municipality legalMunicipality;

    /** Categoria merceologica dal catalogo dell'ADMIN (US-509); facoltativa. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_category_id")
    private BusinessCategory businessCategory;

    /** Zona del catalogo (US-511), facoltativa: la sceglie il Call Center, il Tutor la usa come filtro. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    /** Descrizione dell'attività, testo libero (US-509): in Access il campo «Paese». */
    @Column(name = "activity", length = 200)
    private String activity;

    /** Sede operativa (US-510): indirizzo e versione del comune, come la sede legale. */
    @Column(name = "operating_address", length = 300)
    private String operatingAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operating_municipality_id")
    private Municipality operatingMunicipality;

    // la colonna contact_person resta per il ripristino della release precedente (A16): V47 l'ha copiata nei referenti

    @Column(name = "phone", length = 30)
    private String phone;

    /** Cellulare, fax e seconda email dell'azienda (US-510). */
    @Column(name = "mobile", length = 30)
    private String mobile;

    @Column(name = "fax", length = 30)
    private String fax;

    @Column(name = "email", length = 254)
    private String email;

    @Column(name = "secondary_email", length = 254)
    private String secondaryEmail;

    /**
     * Referenti (US-510), in ordine: sostituiti in blocco quando cambiano. Nell'elenco delle aziende arrivano a lotti,
     * senza moltiplicare le righe della ricerca.
     */
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    @Setter(AccessLevel.NONE)
    private List<CompanyContact> contacts = new ArrayList<>();

    /** Affidabilità per il Call Center, da 1 a 4 stelle (US-514); {@code null} = non valutata. */
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "reliability")
    private Integer reliability;

    /** Interesse al progetto, uno o due pollici alzati (US-514); {@code null} = non valutato. */
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "project_interest")
    private Integer projectInterest;

    /** Nave scuola (US-515): adatta a un primo tirocinio; la segnano operatori e ADMIN. */
    @Column(name = "training_ship", nullable = false)
    private boolean trainingShip;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    /*
     * Società del Registro Imprese abbinata (US-516): tutti i dati o nessuno (ck_company_registry_complete). Si
     * cambiano solo con i metodi qui sotto.
     */
    @Column(name = "registry_vat_code", length = 11)
    @Setter(AccessLevel.NONE)
    private String registryVatCode;

    @Column(name = "registry_name", length = 300)
    @Setter(AccessLevel.NONE)
    private String registryName;

    @Column(name = "registry_town", length = 100)
    @Setter(AccessLevel.NONE)
    private String registryTown;

    @Column(name = "registry_cancelled")
    @Setter(AccessLevel.NONE)
    private Boolean registryCancelled;

    @Enumerated(EnumType.STRING)
    @Column(name = "registry_outcome", length = 10)
    @Setter(AccessLevel.NONE)
    private RegistryOutcome registryOutcome;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private long version;

    /** Nuova azienda (US-501); gli altri dati si impostano con i setter. */
    public Company(String name, String vatCode) {
        this.name = name;
        this.vatCode = vatCode;
    }

    /** Aggiunge un referente in fondo all'elenco. */
    public void addContact(String name, ContactRole role, String phone, String mobile, String email) {
        contacts.add(new CompanyContact(this, contacts.size(), name, role, phone, mobile, email));
    }

    /** La società del Registro Imprese abbinata (US-516), oppure {@code null}. */
    public RegistrySociety registrySociety() {
        return registryOutcome == null ? null
                : new RegistrySociety(registryVatCode, registryName, registryTown, registryCancelled);
    }

    /** Proposta da valutare (US-516): solo finché manca la partita IVA. */
    public boolean isRegistryToEvaluate() {
        return registryOutcome == RegistryOutcome.PROPOSED && CompanyPlaceholders.isVatCode(vatCode);
    }

    /** La partita IVA è ancora quella trascritta dal Registro (US-516), non cambiata a mano. */
    public boolean isRegistryVatCode() {
        return registryOutcome == RegistryOutcome.APPLIED && vatCode.equals(registryVatCode);
    }

    /** Propone la società, da valutare a mano (US-516). */
    public void proposeRegistry(RegistrySociety society) {
        registry(society, RegistryOutcome.PROPOSED);
    }

    /** Trascrive la partita IVA della società (US-516); il nome dell'azienda non cambia. */
    public void applyRegistry(RegistrySociety society) {
        registry(society, RegistryOutcome.APPLIED);
        vatCode = society.vatCode();
    }

    /** «Non è lei» (US-516): la proposta resta come scartata, perché un'importazione nuova non la riproponga. */
    public void rejectRegistry() {
        registryOutcome = RegistryOutcome.REJECTED;
    }

    /** Toglie la proposta (US-516): l'importazione con i file nuovi non la trova più. */
    public void clearRegistry() {
        registryVatCode = null;
        registryName = null;
        registryTown = null;
        registryCancelled = null;
        registryOutcome = null;
    }

    private void registry(RegistrySociety society, RegistryOutcome outcome) {
        registryVatCode = society.vatCode();
        registryName = society.name();
        registryTown = society.town();
        registryCancelled = society.cancelled();
        registryOutcome = outcome;
    }

    /** Dati arrivati vuoti dal database attuale e ancora da completare (US-508), in ordine. */
    public List<CompanyMissingData> missingData() {
        List<CompanyMissingData> missing = new ArrayList<>();
        if (CompanyPlaceholders.isName(name)) {
            missing.add(CompanyMissingData.NAME);
        }
        if (CompanyPlaceholders.isVatCode(vatCode)) {
            missing.add(CompanyMissingData.VAT_CODE);
        }
        return List.copyOf(missing);
    }
}
