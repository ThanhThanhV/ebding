package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.CertificateDto;
import com.xdp.dto.SupplierPreQualificationFormDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.Attachment;
import com.xdp.model.SupplierPreQualificationForm;
import com.xdp.repository.AttachmentRepo;
import com.xdp.repository.SupplierPreQualificationFormRepo;
import com.xdp.utils.constant.BiddingActivities;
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

        request.getCertificates().forEach(certificate -> {
            certificate.setAttachmentInfo(attachmentMap.get(certificate.getAttachmentInfo()).getId());
        });

        String certificateJson = mapper.writeValueAsString(request.getCertificates());
        insert.setCertificateTable(certificateJson);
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
        List<CertificateDto> certificates = mapper.readValue(exist.getCertificateTable(), mapper.getTypeFactory().constructCollectionType(List.class, CertificateDto.class));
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
                .type(BiddingActivities.fromCodeToValue(request.getType()))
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
                .build();
    }
    private SupplierPreQualificationFormDto toDto(SupplierPreQualificationForm request) {
        return SupplierPreQualificationFormDto.builder()
                .type(BiddingActivities.fromValueToCode(request.getType()))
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
                .build();
    }

}
