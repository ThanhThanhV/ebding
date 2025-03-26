package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.Attachment;
import com.xdp.model.SupplierPreQualificationForm;
import com.xdp.repository.AttachmentRepo;
import com.xdp.repository.SupplierPreQualificationFormRepo;
import com.xdp.utils.MapUtils;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.BiddingActivities.*;

@Service
@Transactional
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SupplierPreQualificationFormService {
    SupplierPreQualificationFormRepo supplierPreQualificationFormRepo;
    AttachmentService attachmentService;
    AttachmentRepo attachmentRepo;

    public Long create(SupplierPreQualificationFormDto request, List<MultipartFile> files) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        List<Attachment> savedFile = attachmentService.save(files);
        Map<String, Attachment> attachmentMap = collectToMap(savedFile, Attachment::getFilename, Function.identity());

        SupplierPreQualificationForm insert = of(request);

        String operationalExperience = null;
        String certificateJson = null;
        String awardJson = null;
        String otherJson = null;

        if (request.getCertificates() != null) {
            request.getCertificates().forEach(certificate -> {
                certificate.setAttachmentId(attachmentMap.get(certificate.getFilename()).getId());
            });
            certificateJson = mapper.writeValueAsString(request.getCertificates());
        }

        if (request.getAwards() != null) {
            request.getAwards().forEach(award -> {
                award.setAttachmentId(attachmentMap.get(award.getFilename()).getId());
            });
            awardJson = mapper.writeValueAsString(request.getAwards());
        }
        if(request.getAwards() != null){
            request.getOthers().forEach(other -> {
                other.setAttachmentId(attachmentMap.get(other.getFilename()).getId());
            });
            otherJson = mapper.writeValueAsString(request.getOthers());
        }

        switch (fromCodeToValue(request.getType())) {
            case TC, TVTK, TVKLQS, TVGSQLDA:
                if (request.getExpConstruction() != null) {
                    List<ProjectConstructionDto> projects = request.getExpConstruction().getProjects();
                    for (ProjectConstructionDto project : projects) {
                        if (project.getProjectType() == 0) {
                            project.setAttachmentId(attachmentMap.get(project.getInfo()).getId());
                        }
                    }
                    operationalExperience = mapper.writeValueAsString(request.getExpConstruction());
                }
                break;
            case NCCNN:
                if (request.getExpForeign() != null) {
                    List<ProjectForeignDto> projects = request.getExpForeign().getProjects();
                    for (ProjectForeignDto project : projects) {
                        project.setAttachmentId(attachmentMap.get(project.getInfo()).getId());
                    }
                    operationalExperience = mapper.writeValueAsString(request.getExpForeign());
                }
                break;

            case HHDVPVDADB, DVQLVH:
                if (request.getExpService() != null) {
                    List<ProjectServiceDto> projects = request.getExpService().getProjects();
                    for (ProjectServiceDto project : projects) {
                        project.setAttachmentId(attachmentMap.get(project.getInfo()).getId());
                    }
                    operationalExperience = mapper.writeValueAsString(request.getExpService());
                }
                break;

            case BCCGH:
                if (request.getExpInsurance() != null) {
                    List<ProjectInsuranceDto> projects = request.getExpInsurance().getProjects();
                    for (ProjectInsuranceDto project : projects) {
                        project.setAttachmentId(attachmentMap.get(project.getFilename()).getId());
                    }
                    operationalExperience = mapper.writeValueAsString(request.getExpInsurance());
                }
                break;

            default:
                throw new BusinessException("type-not-true");
        }



        insert.setCertificates(certificateJson);
        insert.setAwards(awardJson);
        insert.setOperationalExperience(operationalExperience);
        insert.setOthers(otherJson);
        insert = supplierPreQualificationFormRepo.save(insert);

        for (Attachment file : savedFile) {
            file.setRefId(insert.getId());
        }
        attachmentRepo.saveAll(savedFile);
        return insert.getId();
    }

    public SupplierPreQualificationFormDto getDetailById(Long id) throws JsonProcessingException {
        SupplierPreQualificationForm exist = supplierPreQualificationFormRepo.findById(id)
                .orElseThrow(() -> new BusinessException("form-not-found"));
        ObjectMapper mapper = new ObjectMapper();
        SupplierPreQualificationFormDto result = toDto(exist);
        List<CertificateDto> certificates = mapper.readValue(exist.getCertificates(), mapper.getTypeFactory().constructCollectionType(List.class, CertificateDto.class));
        List<AwardDto> awards = mapper.readValue(exist.getAwards(), mapper.getTypeFactory().constructCollectionType(List.class, AwardDto.class));
        List<OtherInformationDto> others = mapper.readValue(exist.getOthers(), mapper.getTypeFactory().constructCollectionType(List.class, OtherInformationDto.class));
        switch (exist.getType()) {
            case TC, TVTK, TVKLQS, TVGSQLDA:
                ExpConstruction expConstruction = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpConstruction.class);
                result.setExpConstruction(expConstruction);
                break;
            case NCCNN:
                ExpForeign expForeign = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpForeign.class);
                result.setExpForeign(expForeign);
                break;
            case HHDVPVDADB, DVQLVH:
                ExpService expService = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpService.class);
                result.setExpService(expService);
                break;
            case BCCGH:
                ExpInsurance expInsurance = MapUtils.convertMapToClass(exist.getOperationalExperience(), ExpInsurance.class);
                result.setExpInsurance(expInsurance);
                break;
            default:
                throw new BusinessException("type-not-true");
        }
        result.setAwards(awards);
        result.setOthers(others);
        result.setCertificates(certificates);
        return result;
    }

    public static <T, K, V> Map<K, V> collectToMap(List<T> items,
                                                   Function<T, K> keyMapper,
                                                   Function<T, V> valueMapper) {
        return items.stream()
                .collect(Collectors.toMap(
                        keyMapper,
                        valueMapper
                ));
    }

    private SupplierPreQualificationForm of(SupplierPreQualificationFormDto request) {
        return SupplierPreQualificationForm.builder()
                .type(fromCodeToValue(request.getType()))
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .webSite(request.getWebSite())
                .fax(request.getFax())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .internationalName(request.getInternationalName())
                .businessRegistration(request.getBusinessRegistration())
                .registrationAddress(request.getRegistrationAddress())
                .taxNumber(request.getTaxNumber())
                .establishmentYear(request.getEstablishmentYear())
                .isLegalRepresentative(request.isLegalRepresentative())
                .legalName(request.getLegalName())
                .legalRole(request.getLegalRole())
                .legalEmail(request.getLegalEmail())
                .legalPhone(request.getLegalPhone())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .businessName(request.getBusinessName())
                .businessRole(request.getBusinessRole())
                .businessEmail(request.getBusinessEmail())
                .businessPhone(request.getBusinessPhone())
                .isParentCompany(request.getIsParentCompany())
                .parentCompanyName(request.getParentCompanyName())
                .parentCompanyAddress(request.getParentCompanyAddress())
                .parentCompanyEmail(request.getParentCompanyEmail())
                .parentCompanyPhone(request.getParentCompanyPhone())
                .build();
    }

    private SupplierPreQualificationFormDto toDto(SupplierPreQualificationForm request) {
        return SupplierPreQualificationFormDto.builder()
                .type(fromValueToCode(request.getType()))
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .webSite(request.getWebSite())
                .fax(request.getFax())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .internationalName(request.getInternationalName())
                .businessRegistration(request.getBusinessRegistration())
                .registrationAddress(request.getRegistrationAddress())
                .taxNumber(request.getTaxNumber())
                .establishmentYear(request.getEstablishmentYear())
                .isLegalRepresentative(request.isLegalRepresentative())
                .legalName(request.getLegalName())
                .legalRole(request.getLegalRole())
                .legalEmail(request.getLegalEmail())
                .legalPhone(request.getLegalPhone())
                .isBusinessRepresentative(request.isBusinessRepresentative())
                .businessName(request.getBusinessName())
                .businessRole(request.getBusinessRole())
                .businessEmail(request.getBusinessEmail())
                .businessPhone(request.getBusinessPhone())
                .isParentCompany(request.getIsParentCompany())
                .parentCompanyName(request.getParentCompanyName())
                .parentCompanyAddress(request.getParentCompanyAddress())
                .parentCompanyEmail(request.getParentCompanyEmail())
                .parentCompanyPhone(request.getParentCompanyPhone())
                .build();
    }

}
