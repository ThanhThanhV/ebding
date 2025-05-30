package com.xdp.service;


import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.ProcurementRequestItemDto;
import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.dto.PurchaseOrderSearchDto;
import com.xdp.dto.fm.BudgetTransactionDTO;
import com.xdp.dto.fm.IntegrationConfigDTO;
import com.xdp.dto.fm.request.IntegratedTransactionRequest;
import com.xdp.dto.fm.response.BudgetTransactionResponse;
import com.xdp.dto.fm.response.IntegratedTransactionResponse;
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
import java.util.*;

@Service
@AllArgsConstructor
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final ProcurementRequestService procurementRequestService;

    private final WorkflowService workflowService;

    private final FmService fmService;

    private final String SOUCRE = "ebidding-service-v2";
    private final String TYPE = "PO";


    protected IntegratedTransactionRequest toIntegratedTransactionRequest(Long cid, String uid, PurchaseOrderDTO payload, Boolean isThrow) {
        IntegratedTransactionRequest request = new IntegratedTransactionRequest();

        request.setName(payload.getPurchaseOrderName());
        request.setSource(SOUCRE);
        request.setDocumentCode(payload.getPurchaseOrderCode() != null ? payload.getPurchaseOrderCode() : "PO-" + UUID.randomUUID());
        request.setTransactionType(TYPE);
        request.setTransactionDate(payload.getExpectTransactionDate());
        request.setResponsibleId(uid);
        request.setDescription(payload.getDescription());
        request.setThrow(isThrow);


        //temperary fixed value until there is another way to automatically get configs
        IntegrationConfigDTO config = new IntegrationConfigDTO();
        config.setSourceModule("md-service");
        config.setSourceBusinessObject("orgCode");
        config.setTargetModule("fm-service");
        config.setTargetBusinessObject("fundCenterCode");
        List<IntegrationConfigDTO> configRequests = List.of(config);
        //set config to request
        request.setIntegrationConfigDTOs(configRequests);

        List<BudgetTransactionDTO> budgetTransactions = new ArrayList<>();

        for( PurchaseOrderItem item : payload.getPurchaseOrderItemList()) {
            BudgetTransactionDTO budgetTransaction = new BudgetTransactionDTO();
            budgetTransaction.setFundCode(payload.getFundCode());
            Map<String, Object> conversionField = new HashMap<>();
            conversionField.put("orgCode", payload.getRequestUnitCode());
            budgetTransaction.setConversionField(conversionField);
            budgetTransaction.setFundCenterCode(null);
            budgetTransaction.setCommitmentItemCode(item.getCommitmentItemCode());
            budgetTransaction.setRefTransactionType(null);
            BigDecimal beforeTaxAmount = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal taxAmount = beforeTaxAmount.multiply(item.getTax().divide(BigDecimal.valueOf(100)));
            BigDecimal amount = beforeTaxAmount.add(taxAmount);
            budgetTransaction.setAmount(amount);
            budgetTransaction.setDescription(item.getDescription());
            budgetTransaction.setUnit(payload.getCurrencyCode());
            budgetTransaction.setIntegrationKey(item.getIntegrationKey());
            budgetTransactions.add(budgetTransaction);
        }

        //set budgetTransaction to request
        request.setBudgetTransactionDTOs(budgetTransactions);

        return request;
    }

    public BudgetTransactionResponse checkIntegration(Long cid, String uid, PurchaseOrderDTO payload) {

        ProcurementRequestDto procurementRequestDto = procurementRequestService.getDetailByCode(cid, payload.getPrCode());
        if (procurementRequestDto == null) {
            throw new ResourceNotFoundException("Procurement Request not found with id: " + payload.getReferenceItemId());
        }
        Map<String, ProcurementRequestItemDto> purchaseOrderItemMap = new HashMap<>();
        if(procurementRequestDto.getListProcurementRequestItem() != null) {
            for (ProcurementRequestItemDto item : procurementRequestDto.getListProcurementRequestItem()) {
                purchaseOrderItemMap.put(item.getItemCode(), item);
            }
        }

        payload.setFundCode(procurementRequestDto.getFundCode());
        payload.setRequestUnitCode(procurementRequestDto.getRequestUnitCode());
        payload.getPurchaseOrderItemList().forEach( item -> {
            ProcurementRequestItemDto procurementRequestItemDto = purchaseOrderItemMap.get(item.getPurchaseOrderItemCode());
            if (procurementRequestItemDto == null) {
                throw new BusinessException("Không tìm thấy HHDV tương ứng với mã: " + item.getIntegrationKey());
            }
            item.setCommitmentItemCode(procurementRequestItemDto.getCommitmentItemCode());
            item.setIntegrationKey(payload.getPurchaseOrderCode() + "_" + item.getPurchaseOrderItemCode());
        });

        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid, payload, true);
        return fmService.checkData(cid, uid, integratedTransactionRequest);

    }

    public IntegratedTransactionRequest bindFromResToReq(
            IntegratedTransactionResponse response,
            IntegratedTransactionRequest request) {
        request.setId(response.getBudgetSpendingDTO().getId());
        request.setCode(response.getBudgetSpendingDTO().getCode());
        request.getBudgetTransactionDTOs().forEach(budgetTransaction -> {
            // Bind budget transaction id from response to request
            for (BudgetTransactionDTO budgetTransactionResponse : response.getBudgetTransactionDTOs()) {
                if (budgetTransaction.getIntegrationKey().equals(budgetTransactionResponse.getIntegrationKey())) {
                    MapperUtils.copy(
                            budgetTransactionResponse,
                            budgetTransaction,
                            "amount", "commitmentItemCode", "unit", "integrationKey", "conversionField", "description"
                    );
                }
            }
        });
        return request;
    }

    public PurchaseOrderDTO create(PurchaseOrderDTO payload, String userId, Long companyId) {

        // Kiểm tra xem Purchase Order Code đã tồn tại hay chưa
//        if (purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId)) {
//            throw new IllegalArgumentException("Purchase Order Code already exists");
//        }
        ProcurementRequestDto procurementRequestDto = procurementRequestService.getDetailByCode(companyId, payload.getPrCode());
        if (procurementRequestDto == null) {
            throw new ResourceNotFoundException("Procurement Request not found with id: " + payload.getReferenceItemId());
        }
        Map<String, ProcurementRequestItemDto> purchaseOrderItemMap = new HashMap<>();
        if(procurementRequestDto.getListProcurementRequestItem() != null) {
            for (ProcurementRequestItemDto item : procurementRequestDto.getListProcurementRequestItem()) {
                purchaseOrderItemMap.put(item.getItemCode(), item);
            }
        }

        payload.setFundCode(procurementRequestDto.getFundCode());
        payload.setRequestUnitCode(procurementRequestDto.getRequestUnitCode());
        payload.getPurchaseOrderItemList().forEach( item -> {
            ProcurementRequestItemDto procurementRequestItemDto = purchaseOrderItemMap.get(item.getPurchaseOrderItemCode());
            if (procurementRequestItemDto == null) {
                throw new BusinessException("Không tìm thấy HHDV tương ứng với mã: " + item.getIntegrationKey());
            }
            item.setCommitmentItemCode(procurementRequestItemDto.getCommitmentItemCode());
            item.setIntegrationKey(payload.getPurchaseOrderCode() + "_" + item.getPurchaseOrderItemCode());
        });

        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(companyId, userId, payload, true);
        // Gọi dịch vụ FM để tạo giao dịch ngân sách
        IntegratedTransactionResponse fmResponse = fmService.create(companyId, userId, integratedTransactionRequest);

        // Tạo đối tượng PurchaseOrder từ DTO
        var purchaseOrder = MapperUtils.map(payload, new PurchaseOrder());
//        purchaseOrder.setPurchaseOrderCode("PO-" + UUID.randomUUID());
        purchaseOrder.setStatus(Constants.ENTITY_ACTIVE);
        purchaseOrder.setCreateBy(userId);
        purchaseOrder.setCompanyId(companyId);
        purchaseOrder.setUpdateBy(userId);
        purchaseOrder.setPoState(PurchaseOrderStateEnum.NEW.getValue());

        if(fmResponse != null) {
            if(fmResponse.getBudgetSpendingDTO() != null) {
                if(fmResponse.getBudgetSpendingDTO().getId() != null) {
                    purchaseOrder.setBudgetSpendingId(fmResponse.getBudgetSpendingDTO().getId());
                } else {
                    throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPurchaseOrderCode());
                }
            }
        }

        PurchaseOrder ncr = (PurchaseOrder) workflowService.startRequest(purchaseOrder, companyId, userId, PurchaseOrder.class.getSimpleName(), "purchase_order_v2", purchaseOrder.getPurchaseOrderName(), "vi");

        // Lưu đối tượng PurchaseOrder vào DB
        var savedPurchaseOrder = purchaseOrderRepository.save(purchaseOrder);

        // Lấy danh sách PurchaseOrderItem từ payload
        var listPurchaseOrderItem = payload.getPurchaseOrderItemList();
        Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
        if(fmResponse != null && fmResponse.getBudgetTransactionDTOs() != null) {
            for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
            }
        }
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
            BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
            if (budgetTransaction != null) {
                item.setBudgetTransactionId(budgetTransaction.getId());
            } else {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
            }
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

    public IntegratedTransactionResponse cancelIntegration(Long cid, String uid, Long id) {
        var po = purchaseOrderRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        if(!po.getState().equals("INIT")) {
            throw new BusinessException("Không thể huỷ yêu cầu tích hợp đã được phê duyệt hoặc đang xử lý");
        }
        if(po.getBudgetSpendingId() == null) {
            throw new BusinessException("Yêu cầu mua sắm này không có ngân sách tương ứng, không thể hủy tích hợp");
        }

        IntegratedTransactionResponse fmResponse = fmService.cancel(cid, uid, po.getBudgetSpendingId());
        if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
            throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + id);
        }
        po.setState("CANCELED");
        po.setPoState("CANCELED");
        po.setUpdateBy(uid);
        po.setModifiedDate(new Date());
        purchaseOrderRepository.save(po);
        return fmResponse;
    }

    public String update(PurchaseOrderDTO payload, String userId, Long companyId) {
        // Tìm kiếm PurchaseOrder dựa trên ID
        var purchaseOrder = purchaseOrderRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Purchase Order not found with id: " + payload.getId())
        );

        // Cập nhật các trường thông tin từ payload vào purchaseOrder (ignore null fields)
        MapperUtils.mapIgnoreNull(payload, purchaseOrder);
        purchaseOrder.setUpdateBy(userId);
        IntegratedTransactionResponse currentRequest = fmService.getById(companyId, userId, purchaseOrder.getBudgetSpendingId());
        if (currentRequest == null || currentRequest.getBudgetSpendingDTO() == null) {
            throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPurchaseOrderCode());
        }

        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(companyId, userId, payload, true);
        integratedTransactionRequest = bindFromResToReq(currentRequest, integratedTransactionRequest);
        IntegratedTransactionResponse fmResponse = fmService.update(companyId, userId, purchaseOrder.getBudgetSpendingId(), integratedTransactionRequest);
        if(fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
            throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPurchaseOrderCode());
        } else {
            purchaseOrder.setBudgetSpendingId(fmResponse.getBudgetSpendingDTO().getId());
        }

        Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
        if(fmResponse != null && fmResponse.getBudgetTransactionDTOs() != null) {
            for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
            }
        }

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
            BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
            if (budgetTransaction != null) {
                item.setBudgetTransactionId(budgetTransaction.getId());
            } else {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
            }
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
