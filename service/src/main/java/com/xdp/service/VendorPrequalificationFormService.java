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
        VendorFinancialData vendorFinancialData = VendorFinancialData.of(companyId, actorId, dto.getVendorFinancialDataDto());
        vendorFinancialData.setVendorPrequalificationFormId(idEntity);

        vendorFinancialDataRepo.save(vendorFinancialData);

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

        // ✅ Lưu tài liệu đính kèm form
        List<AttachmentFile> attachmentFiles = new ArrayList<>();
        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails = new ArrayList<>();
        for (AttachmentFileDto attachmentFileDto : dto.getAttachmentFileDtos()) {
            AttachmentFile attachmentFile = AttachmentFile.of(companyId, actorId, attachmentFileDto);
            attachmentFile.setParentId(idEntity);
            attachmentFiles.add(attachmentFile);

            VendorPrequalificationFormDetail vendorPrequalificationFormDetail = new VendorPrequalificationFormDetail();
            vendorPrequalificationFormDetail.setType(attachmentFile.getType());
            vendorPrequalificationFormDetail.setRatingCategory(attachmentFile.getFileName());
            vendorPrequalificationFormDetail.setUrl(attachmentFile.getUrl());
            vendorPrequalificationFormDetail.setCriteria(attachmentFile.getUrl()==null ? null : attachmentFile.getFileName());
            vendorPrequalificationFormDetail.setVendorPrequalificationFormId(idEntity);
            vendorPrequalificationFormDetail.setIsPassed(null);
            vendorPrequalificationFormDetail.setCompanyId(companyId);
            vendorPrequalificationFormDetail.setCreateBy(actorId);
            vendorPrequalificationFormDetails.add(vendorPrequalificationFormDetail);
        }
        VendorPrequalificationFormDetail autoCriteria = autoCheckVendorExist(dto.getTaxCode(),companyId,actorId);
        autoCriteria.setVendorPrequalificationFormId(idEntity);
        vendorPrequalificationFormDetails.add(autoCriteria);

        //check duplicate vendor
        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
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
    public VendorPrequalificationForm update(Long companyId, String actorId, VendorPrequalificationFormDto dto, Long id) {
        VendorPrequalificationForm entity = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new BusinessException("Not found"));
        entity.setState(dto.getState());
        entity.setIsPass(dto.getIsPass());
        entity.setReview(dto.getReview());
        entity.setVendorRatingId(dto.getVendorRatingId());
        entity.setIsInternal(dto.getIsInternal());
        entity = repo.save(entity);


        Long idEntity = entity.getId();

        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormIdAndCompanyId(id, companyId);

        for(VendorPrequalificationFormDetail vendorPrequalificationFormDetail : vendorPrequalificationFormDetails){
            for(VendorPrequalificationFormDetailDto vendorPrequalificationFormDetailDto : dto.getVendorPrequalificationFormDetailDtos()){
                if(vendorPrequalificationFormDetail.getId()==vendorPrequalificationFormDetailDto.getId()){
                    vendorPrequalificationFormDetail.setIsPassed(vendorPrequalificationFormDetailDto.getIsPassed());
                }
            }
        }

        vendorPrequalificationFormDetailRepo.saveAll(vendorPrequalificationFormDetails);
        if (entity.getIsPass() == true) {
            createVendor(companyId, actorId, entity);
        }
        return entity;
    }

    public VendorPrequalificationFormDetail autoCheckVendorExist(String taxCode, Long cid, String uid){
        Boolean isVendorExist = pushToSap.checkVendorExist(cid, uid, taxCode);
        VendorPrequalificationFormDetail vendorPrequalificationFormDetail = new VendorPrequalificationFormDetail();
        vendorPrequalificationFormDetail.setIsPassed(isVendorExist==true ? true : false);
        vendorPrequalificationFormDetail.setCompanyId(cid);
        vendorPrequalificationFormDetail.setCreateBy(uid);
        vendorPrequalificationFormDetail.setType("VENDOR_INFO");
        vendorPrequalificationFormDetail.setRatingCategory("Tên và mã số thuế của nhà thầu");
        vendorPrequalificationFormDetail.setCriteria(isVendorExist==true ? "Nhà thầu không đăng ký trùng lặp" : "Đạt");
        return vendorPrequalificationFormDetail;
    }

    public VendorDto createVendor(Long cid, String uid, VendorPrequalificationForm dto) {
        VendorDto vendorDto = new VendorDto();
        vendorDto.setCode(dto.getVendorCode());
        vendorDto.setTaxCode(dto.getTaxCode());
        vendorDto.setEmail(dto.getContactEmail());
        vendorDto.setFormalName(dto.getVendorName());
        vendorDto.setShortName(dto.getVendorName());
        vendorDto.setTaxIdentificationNumber(dto.getTaxCode());
        vendorDto.setPhoneNumber(dto.getPhoneNumber());
        vendorDto.setAddress(dto.getAddress());
        vendorDto.setIsInternal(dto.getIsInternal());
        vendorDto.setVendorRatingId(dto.getVendorRatingId());
//        if(dto.getState()==2){
//            vendorDto.setType("ASL");
//        }else if(dto.getState()==3){
//            vendorDto.setType("BSL");
//        }
        pushToSap.createVendor(cid, uid, vendorDto);
        return null;
    }


    public VendorPrequalificationFormDto findOne(Long cid, String uid, Long id) {
        VendorPrequalificationForm entity = repo.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Not found"));

        // 1️⃣ Lấy danh sách nhóm ngành
        List<VendorPFBusinessSector> vendorPFBusinessSectors =
                vendorPFBusinessSectorRepo.findAllByVendorPrequalificationFormId(entity.getId());

        List<Long> vendorPFBusinessSectorDtos = vendorPFBusinessSectors.stream()
                .map(VendorPFBusinessSector::getBusinessSectorId)
                .collect(Collectors.toList());

        // 2️⃣ Lấy danh sách VendorPrequalificationFormDetail
        List<VendorPrequalificationFormDetail> vendorPrequalificationFormDetails =
                vendorPrequalificationFormDetailRepo.findAllByVendorPrequalificationFormIdAndCompanyId(entity.getId(), cid);

        // 3️⃣ Lấy danh sách AttachmentFile theo từng VendorPrequalificationFormDetail
        List<VendorPrequalificationFormDetailDto> vendorPrequalificationFormDetailDtos = vendorPrequalificationFormDetails.stream()
                .map(vendorPrequalificationFormDetailDto -> vendorPrequalificationFormDetailDto.toDTO(cid, uid, vendorPrequalificationFormDetailDto))
                .collect(Collectors.toList());

        // 6️⃣ Lấy danh sách tài liệu đính kèm của form
        List<AttachmentFile> attachmentFilesForForm = attachmentFileRepo.findAllByParentId(id);
        List<AttachmentFileDto> attachmentFileDtos = attachmentFilesForForm.stream()
                .map(file -> file.toDTO(cid, uid, file))
                .collect(Collectors.toList());

        // 7️⃣ Lấy danh sách dữ liệu tài chính
        VendorFinancialData vendorFinancialData = vendorFinancialDataRepo.findByVendorPrequalificationFormIdAndCompanyId(id, cid);
        VendorFinancialDataDto vendorFinancialDataDto = vendorFinancialData.toDTO(cid, uid, vendorFinancialData);

        // 8️⃣ Map lại vào DTO chính
        VendorPrequalificationFormDto dto = VendorPrequalificationForm.toDTO(cid, uid, entity);
        dto.setVendorFinancialDataDto(vendorFinancialDataDto);
        dto.setAttachmentFileDtos(attachmentFileDtos);
        dto.setVendorPFBusinessSectorId(vendorPFBusinessSectorDtos);
        dto.setVendorPrequalificationFormDetailDtos(vendorPrequalificationFormDetailDtos);

        return dto;
    }
}
