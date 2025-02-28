package com.xdp.service;

import com.xdp.dto.VendorPFBusinessSectorDto;
import com.xdp.dto.VendorPrequalificationFormDetailDto;
import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.VendorPFBusinessSector;
import com.xdp.model.VendorPrequalificationForm;
import com.xdp.model.VendorPrequalificationFormDetail;
import com.xdp.repository.VendorPFBusinessSectorRepo;
import com.xdp.repository.VendorPrequalificationFormDetailRepo;
import com.xdp.repository.VendorPrequalificationFormRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class VendorPrequalificationFormService {

    public VendorPrequalificationFormRepo repo;
    public VendorPFBusinessSectorRepo vendorPFBusinessSectorRepo;
    public VendorPrequalificationFormDetailRepo vendorPrequalificationFormDetailRepo;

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
        return entity;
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

        VendorPrequalificationFormDto dto = VendorPrequalificationForm.toDTO(cid,uid,entity);
        dto.setVendorPFBusinessSectorId(sendorPFBusinessSectorDtos);
        dto.setVendorPrequalificationFormDetailDtos(VendorPrequalificationFormDetailDto);
        return dto;

    }

}
