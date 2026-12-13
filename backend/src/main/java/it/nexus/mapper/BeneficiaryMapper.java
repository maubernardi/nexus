package it.nexus.mapper;

import java.util.Arrays;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import it.nexus.domain.Beneficiary;
import it.nexus.domain.BeneficiaryLanguage;
import it.nexus.domain.dto.BeneficiaryDTO;
import it.nexus.domain.dto.BeneficiaryLanguageDTO;
import it.nexus.domain.dto.BeneficiarySummaryDTO;
import it.nexus.domain.dto.BeneficiaryTutoringDTO;
import it.nexus.domain.enumeration.LicenseType;

@Mapper(uses = ReferenceMapper.class, imports = {TsidMapper.class, MunicipalityMapper.class})
public interface BeneficiaryMapper {

    @Mapping(target = "id", expression = "java(TsidMapper.toExternal(beneficiary.getId()))")
    @Mapping(target = "hasDrivingLicense", source = "beneficiary.hasDrivingLicense")
    @Mapping(target = "hasVehicle", source = "beneficiary.hasVehicle")
    @Mapping(target = "hasLaw68", source = "beneficiary.hasLaw68")
    @Mapping(target = "residenceMunicipality",
            expression = "java(MunicipalityMapper.toDto(beneficiary.getResidenceMunicipality()))")
    @Mapping(target = "ownerTutorName",
            expression = "java(beneficiary.getOwnerTutor().getFirstName() + \" \" + beneficiary.getOwnerTutor().getLastName())")
    @Mapping(target = "cvFileName",
            expression = "java(beneficiary.getCvFile() == null ? null : beneficiary.getCvFile().getOriginalName())")
    @Mapping(target = "cvSizeBytes",
            expression = "java(beneficiary.getCvFile() == null ? null : beneficiary.getCvFile().getSizeBytes())")
    BeneficiaryDTO toDto(Beneficiary beneficiary, boolean editable, boolean careAgencyLocked,
            boolean caseManagerRequired, BeneficiaryTutoringDTO tutoring);

    @Mapping(target = "id", expression = "java(TsidMapper.toExternal(beneficiary.getId()))")
    @Mapping(target = "residenceZoneName", source = "residenceZone.name")
    @Mapping(target = "openTicketNumber", ignore = true)
    @Mapping(target = "blockingTutoring", ignore = true)
    @Mapping(target = "inChargeProject", ignore = true)
    @Mapping(target = "referralMissing", ignore = true)
    @Mapping(target = "fiscalCodeMissing",
            expression = "java(beneficiary.getFiscalCode() == null && beneficiary.getAnonymizedAt() == null)")
    BeneficiarySummaryDTO toSummary(Beneficiary beneficiary);

    BeneficiaryLanguageDTO toDto(BeneficiaryLanguage language);

    default List<LicenseType> licenseTypes(LicenseType[] types) {
        return types == null ? List.of() : Arrays.stream(types).sorted().toList();
    }
}
