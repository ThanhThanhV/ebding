package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class VendorPrequalificationFormService {

    public VendorPrequalificationFormRepo repo;
    public VendorPFBusinessSectorRepo vendorPFBusinessSectorRepo;
    public VendorPrequalificationFormDetailRepo vendorPrequalificationFormDetailRepo;
    public AttachmentFileRepo attachmentFileRepo;
    public PushToSap pushToSap;
    public VendorFinancialDataRepo vendorFinancialDataRepo;

    @Transactional
    public VendorPrequalificationForm create(Long companyId, String actorId, VendorPrequalificationFormDto dto) {
        VendorPrequalificationForm entity = VendorPrequalificationForm.of(companyId, actorId, dto);
        entity.setState(1);
        entity = repo.save(entity);

        Long idEntity = entity.getId();

        // ✅ Lưu danh sách `VendorFinancialData`
        List<VendorFinancialData> vendorFinancialDatas = dto.getVendorFinancialDataDtos().stream()
                .map(vendorFinancialDataDto -> {
                    VendorFinancialData vendorFinancialData = VendorFinancialData.of(companyId, actorId, vendorFinancialDataDto);
                    vendorFinancialData.setVendorPrequalificationFormId(idEntity);
                    return vendorFinancialData;
                })
                .collect(Collectors.toList());
        vendorFinancialDataRepo.saveAll(vendorFinancialDatas);

        // ✅ Lưu danh sách `VendorPFBusinessSector`
        List<VendorPFBusinessSector> vendorPFBusinessSectors = dto.getVendorPFBusinessSectorId().stream()
                .map(sectorId -> {
                    VendorPFBusinessSector vendorPFBusinessSector = new VendorPFBusinessSector();
                    vendorPFBusinessSector.setBusinessSectorId(sectorId);
                    vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
                    return vendorPFBusinessSector;
                })
                .collect(Collectors.toList());
        vendorPFBusinessSectorRepo.saveAll(vendorPFBusinessSectors);

//        // ✅ Lưu danh sách `VendorPrequalificationFormDetail` (để có ID)
//        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails = dto.getVendorPrequalificationFormDetailDtos().stream()
//                .map(subDto -> {
//                    VendorPrequalificationFormDetail detail = VendorPrequalificationFormDetail.of(companyId, actorId, subDto);
//                    detail.setVendorPrequalificationFormId(idEntity);
//                    return detail;
//                })
//                .collect(Collectors.toList());
//        vendorPrequalificationFormDetails = vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails); // Lưu để lấy ID
//
//        // ✅ Lấy ID từ `VendorPrequalificationFormDetail` để tạo `AttachmentFile`
//        for (int i = 0; i < vendorPrequalificationFormDetails.size(); i++) {
//            VendorPrequalificationFormDetail detail = vendorPrequalificationFormDetails.get(i);
//            VendorPrequalificationFormDetailDto subDto = dto.getVendorPrequalificationFormDetailDtos().get(i); // Lấy DTO tương ứng (đúng index)
//
//            if (subDto.getAttachmentFileDto() != null) {
//                AttachmentFile attachmentFile = AttachmentFile.of(companyId, actorId, subDto.getAttachmentFileDto());
//                attachmentFile.setParentId(detail.getId()); // Gán ID vừa được lưu từ DB
//                attachmentFiles.add(attachmentFile);
//            }
//        }

        // ✅ Lưu tài liệu đính kèm form
                List<AttachmentFile> attachmentFiles = new ArrayList<>();

        for (AttachmentFileDto attachmentFileDto : dto.getAttachmentFileDtos()) {
            AttachmentFile attachmentFile = AttachmentFile.of(companyId, actorId, attachmentFileDto);
            attachmentFile.setParentId(idEntity);
            attachmentFiles.add(attachmentFile);
        }

        attachmentFileRepo.saveAll(attachmentFiles); // Lưu tất cả attachment files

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

//        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails = new ArrayList<>();
//        for(VendorPrequalificationFormDetailDto subDto : dto.getVendorPrequalificationFormDetailDtos()){
//            VendorPrequalificationFormDetail vendorPFBusinessSector = VendorPrequalificationFormDetail.of(companyId,actorId,subDto);
//            vendorPFBusinessSector.setVendorPrequalificationFormId(idEntity);
//            vendorPrequalificationFormDetails.add(vendorPFBusinessSector);
//        }

        vendorPFBusinessSectorRepo.saveAll(vendorPFBusinessSectors);
//        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
        if(entity.getIsPass()==true){
            createVendor(id,actorId,entity);
        }
        return entity;
    }

    public VendorDto createVendor(Long cid, String uid, VendorPrequalificationForm dto){
//        Date today = new Date();
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
//        String dateStr = formatter.format(today);
//
//        Integer count = repo.countAllByCreateDate(today )+1;
//        String code = String.format("ĐST%s%03d", dateStr, count);
        VendorDto vendorDto = new VendorDto();
        vendorDto.setCode(dto.getVendorCode());
        vendorDto.setTaxCode(dto.getTaxCode());
        vendorDto.setEmail(dto.getContactEmail());
        vendorDto.setFormalName(dto.getVendorName());
        vendorDto.setShortName(dto.getVendorName());
        pushToSap.createVendor(cid,uid,vendorDto);
        return null;
    }


    public VendorPrequalificationFormDto findOne(Long cid, String uid, Long id) {
        VendorPrequalificationForm entity = repo.findById(id)
                .orElseThrow(() -> new BusinessException("Not found"));

        // 1️⃣ Lấy danh sách nhóm ngành
        List<VendorPFBusinessSector> vendorPFBusinessSectors =
                vendorPFBusinessSectorRepo.findAllByVendorPrequalificationFormId(entity.getId());

        List<Long> vendorPFBusinessSectorDtos = vendorPFBusinessSectors.stream()
                .map(VendorPFBusinessSector::getBusinessSectorId)
                .collect(Collectors.toList());

        // 2️⃣ Lấy danh sách VendorPrequalificationFormDetail
        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormId(entity.getId());

        // 3️⃣ Lấy danh sách AttachmentFile theo từng VendorPrequalificationFormDetail
        List<Long> detailIds = vendorPrequalificationFormDetails.stream()
                .map(VendorPrequalificationFormDetail::getId)
                .collect(Collectors.toList());

        List<AttachmentFile> attachmentFiles = attachmentFileRepo.findAllByParentIdIn(detailIds);

        // 4️⃣ Map (Key = parentId của AttachmentFile, Value = AttachmentFileDto)
//        Map<Long, AttachmentFileDto> attachmentFileMap = attachmentFiles.stream()
//                .collect(Collectors.toMap(
//                        AttachmentFile::getParentId,
//                        file -> file.toDTO(cid, uid, file),
//                        (existing, replacement) -> existing // Tránh lỗi duplicate key
//                ));

        // 5️⃣ Chuyển đổi VendorPrequalificationFormDetail -> DTO + Gán AttachmentFileDto đúng
//        List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos = vendorPrequalificationFormDetails.stream()
//                .map(detail -> {
//                    VendorPrequalificationFormDetailDto detailDto = detail.toDTO(cid, uid, detail);
//                    detailDto.setAttachmentFileDto(attachmentFileMap.get(detail.getId())); // Gán file đính kèm đúng detail
//                    return detailDto;
//                })
//                .collect(Collectors.toList());

        // 6️⃣ Lấy danh sách tài liệu đính kèm của form
        List<AttachmentFile> attachmentFilesForForm = attachmentFileRepo.findAllByParentId(id);
        List<AttachmentFileDto> attachmentFileDtos = attachmentFilesForForm.stream()
                .map(file -> file.toDTO(cid, uid, file))
                .collect(Collectors.toList());

        // 7️⃣ Lấy danh sách dữ liệu tài chính
        List<VendorFinancialData> vendorFinancialDatas = vendorFinancialDataRepo.findAllByVendorPrequalificationFormId(id);
        List<VendorFinancialDataDto> vendorFinancialDataDtos = vendorFinancialDatas.stream()
                .map(data -> data.toDTO(cid, uid, data))
                .collect(Collectors.toList());

        // 8️⃣ Map lại vào DTO chính
        VendorPrequalificationFormDto dto = VendorPrequalificationForm.toDTO(cid, uid, entity);
        dto.setVendorFinancialDataDtos(vendorFinancialDataDtos);
        dto.setAttachmentFileDtos(attachmentFileDtos);
        dto.setVendorPFBusinessSectorId(vendorPFBusinessSectorDtos);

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
