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

import java.math.BigDecimal;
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

    public PurchaseOrderDTO create(PurchaseOrderDTO payload, String userId, Long companyId) {

        // Kiểm tra xem Purchase Order Code đã tồn tại hay chưa
        if (purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId)) {
            throw new IllegalArgumentException("Purchase Order Code already exists");
        }

        // Tạo đối tượng PurchaseOrder từ DTO
        var purchaseOrder = MapperUtils.map(payload, new PurchaseOrder());
        purchaseOrder.setStatus(Constants.ENTITY_ACTIVE);
        purchaseOrder.setCreateBy(userId);
        purchaseOrder.setCompanyId(companyId);
        purchaseOrder.setUpdateBy(userId);
        purchaseOrder.setPoState(PurchaseOrderStateEnum.NEW.getValue());

        // Lưu đối tượng PurchaseOrder vào DB
        var savedPurchaseOrder = purchaseOrderRepository.save(purchaseOrder);

        // Lấy danh sách PurchaseOrderItem từ payload
        var listPurchaseOrderItem = payload.getPurchaseOrderItemList();

        // Tính tổng giá trị Order Value
        BigDecimal orderValue = listPurchaseOrderItem.stream()
                .map(PurchaseOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Cập nhật các thông tin cho từng PurchaseOrderItem và thêm vào danh sách cần lưu
        listPurchaseOrderItem.forEach(item -> {
            item.setPurchaseOrderId(savedPurchaseOrder.getId());
            item.setCreateBy(userId);
            item.setUpdateBy(userId);
            item.setCompanyId(companyId);
            item.setStatus(Constants.ENTITY_ACTIVE);
        });

        // Cập nhật lại OrderValue cho PurchaseOrder
        savedPurchaseOrder.setOrderValue(orderValue);
        purchaseOrderRepository.save(savedPurchaseOrder);

        // Lưu tất cả PurchaseOrderItem vào DB
        var savedItems = purchaseOrderItemRepository.saveAll(listPurchaseOrderItem);

        // Trả về DTO
        return savedPurchaseOrder.toDto(savedPurchaseOrder, savedItems);
    }

    public PurchaseOrderDTO getDetail(Long id, Long companyId) {
        PurchaseOrder entity = purchaseOrderRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<PurchaseOrderItem> listPurchaseOrderItem = purchaseOrderItemRepository.findAllByPurchaseOrderId(entity.getId());


        return entity.toDto(entity,listPurchaseOrderItem);
    }

    public String update(PurchaseOrderDTO payload, String userId, Long companyId) {
        // Tìm kiếm PurchaseOrder dựa trên ID
        var purchaseOrder = purchaseOrderRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Purchase Order not found with id: " + payload.getId())
        );

        // Kiểm tra xem mã code có thay đổi không và nếu có, kiểm tra xem mã code mới có tồn tại trong DB không
        if (payload.getPurchaseOrderCode() != null && !payload.getPurchaseOrderCode().equals(purchaseOrder.getPurchaseOrderCode())) {
            boolean isCodeExist = purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId);
            if (isCodeExist) {
                throw new RuntimeException("Purchase Order with code " + payload.getPurchaseOrderCode() + " already exists.");
            }
        }

        // Cập nhật các trường thông tin từ payload vào purchaseOrder (ignore null fields)
        MapperUtils.mapIgnoreNull(payload, purchaseOrder);
        purchaseOrder.setUpdateBy(userId);

        // Cập nhật PurchaseOrder vào cơ sở dữ liệu
        purchaseOrderRepository.save(purchaseOrder);

        // Lấy danh sách các PurchaseOrderItem cũ từ cơ sở dữ liệu
        var listItemOld = purchaseOrderItemRepository.findAllByPurchaseOrderId(purchaseOrder.getId());
        var listPurchaseOrderItem = payload.getPurchaseOrderItemList();

        List<PurchaseOrderItem> listItemNew = new ArrayList<>();

        // Duyệt qua danh sách các PurchaseOrderItem cũ, nếu không còn tồn tại trong payload thì set trạng thái Inactive
        listItemOld.forEach(item -> {
            var found = listPurchaseOrderItem.stream().anyMatch(i -> i.getId().equals(item.getId()));
            if (!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                purchaseOrderItemRepository.save(item);
            }
        });

        // Tính toán orderValue (tổng giá trị của tất cả PurchaseOrderItem)
        BigDecimal orderValue = BigDecimal.ZERO;

        for (var item : listPurchaseOrderItem) {
            if (item.getId() == null) { // Trường hợp thêm mới PurchaseOrderItem
                item.setPurchaseOrderId(purchaseOrder.getId());
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else { // Trường hợp cập nhật PurchaseOrderItem đã tồn tại
                var poItem = purchaseOrderItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Purchase Order Item not found with id: " + item.getId())
                );
                MapperUtils.mapIgnoreNull(item, poItem);
                poItem.setUpdateBy(userId);
                purchaseOrderItemRepository.save(poItem);
            }

            // Tính tổng giá trị
            orderValue = orderValue.add(item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO);
        }

        // Cập nhật orderValue vào PurchaseOrder và lưu lại
        purchaseOrder.setOrderValue(orderValue);
        purchaseOrderRepository.save(purchaseOrder);

        // Lưu danh sách các PurchaseOrderItem mới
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
