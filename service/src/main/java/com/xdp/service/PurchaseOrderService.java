package com.xdp.service;


import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.dto.PurchaseOrderSearchDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.utils.enums.PurchaseOrderStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;

    public PurchaseOrderDTO create(PurchaseOrderDTO payload, String userId, Long companyId) throws Exception {

        boolean exists = purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId);
        if (exists) {
            throw new Exception("Purchase Order Code already exists");
        }
        var purchaseOrder = new PurchaseOrder();
        purchaseOrder = MapperUtils.map(payload, purchaseOrder);
        purchaseOrder.setStatus(Constants.ENTITY_ACTIVE);
        purchaseOrder.setCreateBy(userId);
        purchaseOrder.setCompanyId(companyId);
        purchaseOrder.setUpdateBy(userId);
        purchaseOrder.setPoState(PurchaseOrderStateEnum.NEW.getValue());
        var entity = purchaseOrderRepository.save(purchaseOrder);

        var listPurchaseOrderItem = payload.getPurchaseOrderItemList();
        listPurchaseOrderItem.forEach(item -> {
            item.setPurchaseOrderId(entity.getId());
            item.setCreateBy(userId);
            item.setUpdateBy(userId);
            item.setCompanyId(companyId);
            item.setStatus(Constants.ENTITY_ACTIVE);
        });

        var items = purchaseOrderItemRepository.saveAll(listPurchaseOrderItem);

//        PurchaseOrder ncr = (PurchaseOrder) workflowService.startRequest(purchaseOrder, companyId, userId, ProcurementPlan.class.getSimpleName(), "eprocure_purchase_planning", purchaseOrder.getPurchaseOrderName(), "vi");


        return purchaseOrder.toDto(purchaseOrder,items);
    }

    public PurchaseOrderDTO getDetail(Long id, Long companyId) {
        PurchaseOrder entity = purchaseOrderRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<PurchaseOrderItem> listPurchaseOrderItem = purchaseOrderItemRepository.findAllByPurchaseOrderId(entity.getId());


        return entity.toDto(entity,listPurchaseOrderItem);
    }

    public String update(PurchaseOrderDTO payload, String userId, Long companyId) {
        var purchaseOrder = purchaseOrderRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Purchase Order not found with id: " + payload.getId())
        );
        if (payload.getPurchaseOrderCode() != null && !payload.getPurchaseOrderCode().equals(purchaseOrder.getPurchaseOrderCode())) {
            boolean isCodeExist = purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId);
            if (isCodeExist) {
                throw new RuntimeException("Purchase Order with code " + payload.getPurchaseOrderCode() + " already exists.");
            }
        }
        MapperUtils.mapIgnoreNull(payload , purchaseOrder);
        purchaseOrder.setUpdateBy(userId);

        purchaseOrderRepository.save(purchaseOrder);

        var listItemOld = purchaseOrderItemRepository.findAllByPurchaseOrderId(purchaseOrder.getId());
        var listPurchaseOrderItem = payload.getPurchaseOrderItemList();

        List<PurchaseOrderItem> listItemNew = new ArrayList<>();

        listItemOld.forEach(item -> {
            var found = listPurchaseOrderItem.stream().anyMatch(i -> i.getId().equals(item.getId()));
            if(!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                purchaseOrderItemRepository.save(item);
            }
        });

        listPurchaseOrderItem.forEach(item -> {
            if(item.getId() == null) {
                item.setPurchaseOrderId(purchaseOrder.getId());
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else {
                var poItem = purchaseOrderItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Purchase Order Item not found with id: " + item.getId())
                );
                MapperUtils.mapIgnoreNull(item, poItem);
                poItem.setUpdateBy(userId);
                purchaseOrderItemRepository.save(poItem);
            }
        });

        purchaseOrderItemRepository.saveAll(listItemNew);
        return "Success";
    }

    public String delete(Long id) {
        var purchaseOrder = purchaseOrderRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Purchase Order not found with id: " + id)
        );
        purchaseOrder.setStatus(Constants.ENTITY_INACTIVE);
        purchaseOrderRepository.save(purchaseOrder);

        var listItem = purchaseOrderItemRepository.findAllByPurchaseOrderId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            purchaseOrderItemRepository.save(item);
        });

        return "Success";
    }

    public Page<PurchaseOrder> search(PurchaseOrderSearchDto searchDto, Long cid , Pageable pageable) {

        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();

        return purchaseOrderRepository.search(cid ,
                search ,
                pageable
        );
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = purchaseOrderRepository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new PurchaseOrder());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setPoState(stage);
        purchaseOrderRepository.save(pr);
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public List<PurchaseOrder> getAll(Long cid) {
        return purchaseOrderRepository.findAllByCompanyIdAndStatus(cid , Constants.ENTITY_ACTIVE);
    }
}
