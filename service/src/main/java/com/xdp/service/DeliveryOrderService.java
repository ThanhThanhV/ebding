package com.xdp.service;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.command.DeliveryOrderItemCommand;
import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.dto.DeliveryOrderDto;
import com.xdp.dto.DeliveryOrderItemDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.enums.DeliveryOrderStatus;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
@Slf4j
public class DeliveryOrderService {
    private final DeliveryOrderRepository deliveryOrderRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    private final DeliveryOrderItemRepository deliveryOrderItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final WorkflowService workflowService;
    private final PermissionService permissionService;
    private final InvoiceRepository invoiceRepository;

    public String genCode() {
        Year year = Year.now(); // Lấy năm hiện tại (VD: 2025)
        long count = deliveryOrderRepository.count() + 1; // Đếm số đơn đã có, +1 cho đơn sắp tạo

        String newCode;
        boolean codeExists;
        do {
            String formattedNumber = String.format("%04d", count); // Format về 4 chữ số, VD: 1 -> 0001
            newCode = "GR-EP-" + year + "-" + formattedNumber;
            // Kiểm tra xem code này đã tồn tại chưa
            codeExists = deliveryOrderRepository.existsByCode(newCode);

            if (codeExists) {
                count++; // Tăng count để tạo code mới
            }

        } while (codeExists); // Lặp lại cho đến khi tìm được code chưa tồn tại

        return newCode;
    }

    @Transactional
    public Long create(Long cid, String uid, DeliveryOrderCommand command) {
        command.setCode(genCode());
        command.setDeliveryOrderStatus((short) 1);
        DeliveryOrder insert = DeliveryOrder.of(cid, uid, command);
        insert.setState(ProcurementPlanStateEnum.NEW.getValue());
        insert = deliveryOrderRepository.save(insert);
        PurchaseOrder po = purchaseOrderRepository.findByIdAndCompanyId(command.getReferenceObjectId(), cid)
                .orElseThrow(() -> new BusinessException("purchase_order_not_exits"));

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                DeliveryOrder.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(insert).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), insert.getId() , entityName, entityName, insert.getCode(), variables);
        insertDeliveryOrderItem(cid, uid, insert.getId(), command.getDeliveryOrderItems());
        return insert.getId();
    }

    @Transactional
    public Long update(Long cid, String uid, DeliveryOrderCommand command) {
        DeliveryOrder exits = deliveryOrderRepository.findById(command.getId())
                .orElseThrow(() -> new BusinessException("delivery_order_not_exits"));
        BeanUtils.copyProperties(command, exits, "createdAt", "createdBy");
        exits.setUpdateBy(uid);
        deliveryOrderRepository.save(exits);
        // Lĩnh vực mua sắm đã lưu theo mã hàng: dòng FE không truyền lại thì giữ (dòng cũ bị xoá rồi chèn lại)
        Map<String, Long> savedSectors = new java.util.HashMap<>();
        deliveryOrderItemRepository.findByDeliveryOrderId(exits.getId()).stream()
                .filter(i -> i.getItemCode() != null && i.getShoppingSectorId() != null)
                .forEach(i -> savedSectors.putIfAbsent(i.getItemCode(), i.getShoppingSectorId()));
        if (command.getDeliveryOrderItems() != null) {
            command.getDeliveryOrderItems().stream()
                    .filter(c -> c.getShoppingSectorId() == null && c.getItemCode() != null)
                    .forEach(c -> c.setShoppingSectorId(savedSectors.get(c.getItemCode())));
        }
        deliveryOrderItemRepository.deleteAllByDeliveryOrderIdAndCompanyId(exits.getId(), cid);
        insertDeliveryOrderItem(cid, uid, exits.getId(), command.getDeliveryOrderItems());
        return exits.getId();
    }

    public void insertDeliveryOrderItem(Long cid, String uid, Long deliveryId, List<DeliveryOrderItemCommand> commands) {
        List<DeliveryOrderItem> orderItemInserts = new ArrayList<DeliveryOrderItem>();
        if (commands != null && !commands.isEmpty()) {
            for (DeliveryOrderItemCommand ele : commands) {
                DeliveryOrderItem orderItemInsert = DeliveryOrderItem.of(cid, uid, ele);
                orderItemInsert.setDeliveryOrderId(deliveryId);
                orderItemInserts.add(orderItemInsert);
            }
            deliveryOrderItemRepository.saveAll(orderItemInserts);
        }
    }

    public Page<DeliveryOrderDto> search(Long cid,String uid, DeliveryOrderFilter filter, Pageable pageable) {
        List<DeliveryOrderStatus> deliveryOrderStatuses = (filter.getDeliveryOrderStatuses() == null || filter.getDeliveryOrderStatuses().isEmpty())
                ? null
                : filter.getDeliveryOrderStatuses().stream().map(DeliveryOrderStatus::fromCodeToValue).toList();

        var createdByIds = !filter.getCreatedByIds().isEmpty() ? filter.getCreatedByIds() : null;
        var vendorCodelist = !filter.getVendorCodelist().isEmpty() ? filter.getVendorCodelist() : null;

        var fromDueDate = filter.getFromDueDate();
        var toDueDate   = filter.getToDueDate();

        if (fromDueDate != null && fromDueDate.toString().trim().isEmpty()) {
            fromDueDate = null;
        }
        if (toDueDate != null && toDueDate.toString().trim().isEmpty()) {
            toDueDate = null;
        }

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, DeliveryOrder.class.getSimpleName());
        List<Long> ivIds = Collections.emptyList();
        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()) {
            ivIds = invoiceRepository.findInvoiceIdByBiddingPackageCodes(cid, perm.getBiddingPackages());
        }
        if (ivIds == null) {
            ivIds = Collections.emptyList();
        }

        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(filter.getShoppingSectorIds());
        return deliveryOrderRepository.filter(cid, filter, deliveryOrderStatuses,
                perm.getFull(),
                createdByIds,
                vendorCodelist,
                fromDueDate,
                toDueDate,
                sector.flag(),
                sector.ids(),
                perm.getAllowItems(),perm.getFollow(), ivIds,
                pageable).map(DeliveryOrder::toDto);
    }

    public DeliveryOrderDto getDetail(Long cid, Long deliveryOrderId) {
        DeliveryOrder deliveryOrder = deliveryOrderRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new BusinessException("delivery_order_not_exits"));

        DeliveryOrderDto deliveryOrderDto = DeliveryOrder.toDto(deliveryOrder);

        List<DeliveryOrderItem> itemsByDeliveryOrder = deliveryOrderItemRepository.findByDeliveryOrderId(deliveryOrderId);

        List<DeliveryOrderItemDto> itemsDtoByDeliveryOrder = new ArrayList<>();
        itemsByDeliveryOrder.forEach(ele -> {
            DeliveryOrderItemDto itemDto = DeliveryOrderItem.toDto(ele);
            itemsDtoByDeliveryOrder.add(itemDto);
        });
        deliveryOrderDto.setDeliveryOrderItems(itemsDtoByDeliveryOrder);
        deliveryOrderDto.buildConfigWorkflow();
        return deliveryOrderDto;
    }

    //WorkFlowProcess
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
        if(req.get("rootId") == null){
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = deliveryOrderRepository.findByCompanyIdAndStatusAndId(cid, com.xdp.lib.utils.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new DeliveryOrder());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        DeliveryOrder to = deliveryOrderRepository.save(pr);
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.CANCELED , req); // 3 phê duyệt
    }
    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    @Transactional
    public String cancelDeliveryOrder(Long cid, String uid, Long id) {
        var deliveryOrder = deliveryOrderRepository.findById(id).orElseThrow(
                () -> new BusinessException("Không tìm thấy phiếu giao nhận với id: " + id)
        );

        if (!deliveryOrder.getState().equals(ProcurementPlanStateEnum.NEW.getValue()) &&
                !deliveryOrder.getState().equals(ProcurementPlanStateEnum.INIT.getValue())) {
            throw new BusinessException("Chỉ có thể hủy phiếu giao nhận ở trạng thái mới");
        }

        // Cập nhật trạng thái thành CANCELLED
        deliveryOrder.setState(com.xdp.utils.constant.Constants.CANCELED);
        deliveryOrder.setUpdateBy(uid);
        deliveryOrderRepository.save(deliveryOrder);

        return "Hủy phiếu giao nhận thành công";
    }
}
