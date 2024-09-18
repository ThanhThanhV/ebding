package com.xdp.service;

import com.xdp.dto.ProcurementRequestDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ProcurementRequest;
import com.xdp.model.ProcurementRequestItem;
import com.xdp.repository.ProcurementRequestItemRepo;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ProcurementRequestService {
    private final ProcurementRequestRepo repo;
    private final ProcurementRequestItemRepo itemRepo;

    public ProcurementRequestDto create(ProcurementRequestDto payload, String uid, Long cid) {
        var pr = payload.getProcurementRequest();
        pr.setCreateBy(uid);
        pr.setCompanyId(cid);
        pr.setUpdateBy(uid);
        pr.setStatus(Constants.ENTITY_ACTIVE);
        pr.setPrState(ProcurementRequestStateEnum.NEW.getValue());
        var procurementRequest = repo.save(pr);

        var listProcurementRequestItem = payload.getListProcurementRequestItem();
        listProcurementRequestItem.forEach(item -> {
            item.setProcurementRequestId(procurementRequest.getId());
            item.setCreateBy(uid);
            item.setUpdateBy(uid);
            item.setCompanyId(cid);
            item.setStatus(Constants.ENTITY_ACTIVE);
        });

        var item = itemRepo.saveAll(listProcurementRequestItem);

        return ProcurementRequestDto.builder()
                .procurementRequest(procurementRequest)
                .listProcurementRequestItem(item)
                .build();
    }

    public String update(ProcurementRequestDto payload, Long cid , String uid) {
        var pr = repo.findById(payload.getProcurementRequest().getId()).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + payload.getProcurementRequest().getId())
        );
        MapperUtils.mapIgnoreNull(payload.getProcurementRequest(), pr);
        pr.setUpdateBy(uid);

        repo.save(pr);

        List<ProcurementRequestItem> listItemNew = new ArrayList<>();

        var listItemOld = itemRepo.findAllByProcurementRequestId(pr.getId());
        var listProcurementRequestItem = payload.getListProcurementRequestItem();

        listItemOld.forEach(item -> {
            var found = listProcurementRequestItem.stream().anyMatch(i -> i.getId().equals(item.getId()));
            if(!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                itemRepo.save(item);
            }
        });

        listProcurementRequestItem.forEach(item -> {
            if(item.getId() == null) {
                item.setProcurementRequestId(pr.getId());
                item.setCreateBy(uid);
                item.setUpdateBy(uid);
                item.setCompanyId(cid);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else {
                var prItem = itemRepo.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Procurement Request Item not found with id: " + item.getId())
                );
                MapperUtils.mapIgnoreNull(item, prItem);
                prItem.setUpdateBy(uid);
                itemRepo.save(prItem);
            }
        });

        itemRepo.saveAll(listItemNew);
        return "Success";
    }

    public String delete(Long id ) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        pr.setStatus(Constants.ENTITY_INACTIVE);
        repo.save(pr);

        var listItem = itemRepo.findAllByProcurementRequestId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            itemRepo.save(item);
        });

        return "Success";
    }

    public ProcurementRequestDto getDetail(Long id , Long cid) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        var listItem = itemRepo.findAllByProcurementRequestId(id);

        return ProcurementRequestDto.builder()
                .procurementRequest(pr)
                .listProcurementRequestItem(listItem)
                .build();
    }

    public List<ProcurementRequest> getAll(Long cid) {
        return repo.findAllByCompanyIdAndStatus(cid , Constants.ENTITY_ACTIVE);
    }


}
