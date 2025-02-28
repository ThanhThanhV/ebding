package com.xdp.service;

import com.xdp.dto.AttachmentFileDto;
import com.xdp.dto.VendorDto;
import com.xdp.dto.VendorPrequalificationFormDetailDto;
import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.AttachmentFile;
import com.xdp.model.VendorPFBusinessSector;
import com.xdp.model.VendorPrequalificationForm;
import com.xdp.model.VendorPrequalificationFormDetail;
import com.xdp.repository.AttachmentFileRepo;
import com.xdp.repository.VendorPFBusinessSectorRepo;
import com.xdp.repository.VendorPrequalificationFormDetailRepo;
import com.xdp.repository.VendorPrequalificationFormRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class VendorPrequalificationFormService {

    public VendorPrequalificationFormRepo repo;
    public VendorPFBusinessSectorRepo vendorPFBusinessSectorRepo;
    public VendorPrequalificationFormDetailRepo vendorPrequalificationFormDetailRepo;
    public AttachmentFileRepo attachmentFileRepo;
    public PushToSap pushToSap;
    @Transactional
    public VendorPrequalificationForm create(Long companyId, String actorId, VendorPrequalificationFormDto dto){
        VendorPrequalificationForm entity = VendorPrequalificationForm.of(companyId,actorId,dto);
        entity.setState(1);
        entity = repo.save(entity);

        Long idEntity = entity.getId();
        List<VendorPFBusinessSector> vendorPFBusinessSectors = new ArrayList<>();
        for(Long VendorPFBusinessSectorId : dto.getVendorPFBusinessSectorId()){
            VendorPFBusinessSector vendorPFBusinessSector = new VendorPFBusinessSector();
            vendorPFBusinessSector.setBusinessSectorId(VendorPFBusinessSectorId);
            vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
            vendorPFBusinessSectors.add(vendorPFBusinessSector);
        }

        List<AttachmentFile> attachmentFiles = new ArrayList<>();
        for(AttachmentFileDto attachmentFileDto : dto.getBusinessLicense()){
            AttachmentFile attachmentFile = AttachmentFile.of(companyId,actorId,attachmentFileDto);
            attachmentFile.setParentId(idEntity);
            attachmentFiles.add(attachmentFile);
        }

        attachmentFileRepo.saveAll(attachmentFiles);
        vendorPFBusinessSectorRepo.saveAll(vendorPFBusinessSectors);
        return entity;
    }

    public Page<VendorPrequalificationFormDto> getAll(Long cid, String uid, Pageable pageable) {
        List<VendorPrequalificationForm> list = repo.findAll();

        List<VendorPrequalificationFormDto> dtos = list.stream()
                .map(entity -> entity.toDTO(cid, uid, entity))
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, pageable, list.size());
    }

    @Transactional
    public VendorPrequalificationForm update(Long companyId, String actorId, VendorPrequalificationFormDto dto, Long id){
        VendorPrequalificationForm entity = repo.findById(id)
                        .orElseThrow(()-> new BusinessException("Not found"));
        entity.setState(dto.getState());
        entity.setIsPass(dto.getIsPass());
        entity = repo.save(entity);


        Long idEntity = entity.getId();
        List<VendorPFBusinessSector> vendorPFBusinessSectors = new ArrayList<>();
        for(Long VendorPFBusinessSectorId : dto.getVendorPFBusinessSectorId()){
            VendorPFBusinessSector vendorPFBusinessSector = new VendorPFBusinessSector();
            vendorPFBusinessSector.setBusinessSectorId(VendorPFBusinessSectorId);
            vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
            vendorPFBusinessSectors.add(vendorPFBusinessSector);
        }

        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails = new ArrayList<>();
        for(VendorPrequalificationFormDetailDto subDto : dto.getVendorPrequalificationFormDetailDtos()){
            VendorPrequalificationFormDetail vendorPFBusinessSector = VendorPrequalificationFormDetail.of(companyId,actorId,subDto);
            vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
            vendorPrequalificationFormDetails.add(vendorPFBusinessSector);
        }

        vendorPFBusinessSectorRepo.saveAll(vendorPFBusinessSectors);
        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
        if(entity.getIsPass()==true){
            createVendor(id,actorId,entity);
        }
        return entity;
    }

    public VendorDto createVendor(Long cid, String uid, VendorPrequalificationForm dto){

        Date today = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(today);

        Integer count = repo.countAllByCreateDate(today )+1;
        String code = String.format("ĐST%s%03d", dateStr, count);

        VendorDto vendorDto = new VendorDto();
        vendorDto.setCode(code);
        vendorDto.setTaxCode(dto.getTaxCode());
        vendorDto.setEmail(dto.getEmail());
        vendorDto.setFormalName(dto.getVendorName());
        vendorDto.setShortName(dto.getVendorName());
        pushToSap.createVendor(cid,uid,vendorDto);
        return null;
    }


    public VendorPrequalificationFormDto findOne(Long cid, String uid, Long id){
        VendorPrequalificationForm entity = repo.findById(id)
                .orElseThrow(()-> new BusinessException("Not found"));

        List<VendorPFBusinessSector> vendorPFBusinessSectors =
                vendorPFBusinessSectorRepo.findAllByVendorPrequalificationFormId(entity.getId());

        List<Long> sendorPFBusinessSectorDtos = vendorPFBusinessSectors.stream()
                .map(vendorPFBusinessSectorEntity -> vendorPFBusinessSectorEntity.getBusinessSectorId())
                .collect(Collectors.toList());

        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormId(entity.getId());

        List<VendorPrequalificationFormDetailDto> VendorPrequalificationFormDetailDto = vendorPrequalificationFormDetails.stream()
                .map(vendorPFBusinessSectorEntity -> vendorPFBusinessSectorEntity.toDTO(cid, uid, vendorPFBusinessSectorEntity))
                .collect(Collectors.toList());

        List<AttachmentFile> attachmentFiles = attachmentFileRepo.findAllByParentId(id);

        List<AttachmentFileDto> attachmentFileDtos = attachmentFiles.stream()
                .map(attachmentFileEntity -> attachmentFileEntity.toDTO(cid, uid, attachmentFileEntity))
                .collect(Collectors.toList());

        VendorPrequalificationFormDto dto = VendorPrequalificationForm.toDTO(cid,uid,entity);


        dto.setBusinessLicense(attachmentFileDtos);
        dto.setVendorPFBusinessSectorId(sendorPFBusinessSectorDtos);
        dto.setVendorPrequalificationFormDetailDtos(VendorPrequalificationFormDetailDto);
        return dto;

    }

//    public void createVendor(Long companyId, String userId, VendorDto dto) {
//        String url = "/vendor";
//        RestTemplate restTemplate = new RestTemplate();
//
//        // Tạo headers với thông tin cần thiết
//        HttpHeaders httpHeaders = new HttpHeaders();
//        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
//        httpHeaders.set("cid", String.valueOf(companyId));
//        httpHeaders.set("uid", userId);
//
//        // Tạo request body chứa VendorDto
//        HttpEntity<VendorDto> request = new HttpEntity<>(dto, httpHeaders);
//
//        // Xây dựng URI
//        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(this.uriMd + url);
//        String uriFinal = uriBuilder.toUriString();
//
//        try {
//            ResponseEntity<BaseResponse<Object>> response = restTemplate.exchange(
//                    uriFinal, HttpMethod.POST, request,
//                    new ParameterizedTypeReference<BaseResponse<Object>>() {}
//            );
//
//            if (response.getBody() != null && ("200".equals(response.getBody().getCode()) || "0".equals(response.getBody().getCode()))) {
//                System.out.println("Vendor created successfully");
//            } else {
//                throw new RuntimeException("Vendor creation failed");
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Error creating vendor: " + e.getMessage());
//        }
//    }

}
