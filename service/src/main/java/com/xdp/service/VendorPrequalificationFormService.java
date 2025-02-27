package com.xdp.service;

import com.xdp.dto.VendorPFBusinessSectorDto;
import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.model.VendorPFBusinessSector;
import com.xdp.model.VendorPrequalificationForm;
import com.xdp.repository.VendorPFBusinessSectorRepo;
import com.xdp.repository.VendorPrequalificationFormRepo;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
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

    @Transactional
    public VendorPrequalificationForm create(Long companyId, String actorId, VendorPrequalificationFormDto dto){
        VendorPrequalificationForm entity = VendorPrequalificationForm.of(companyId,actorId,dto);

        entity = repo.save(entity);
        Long idEntity = entity.getId();
        List<VendorPFBusinessSector> vendorPFBusinessSectors = new ArrayList<>();
        for(VendorPFBusinessSectorDto subDto : dto.getVendorPFBusinessSectorDtos()){
            VendorPFBusinessSector vendorPFBusinessSector = VendorPFBusinessSector.of(companyId,actorId,subDto);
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

}
