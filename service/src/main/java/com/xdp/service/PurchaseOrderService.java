package com.xdp.service;


import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.DocumentTypeEnum;
import com.xdp.fm.sdk.api.SharedTransactionAPI;
import com.xdp.fm.sdk.dto.BudgetTransactionDTO;
import com.xdp.fm.sdk.payload.request.IntegratedTransactionRequest;
import com.xdp.fm.sdk.payload.response.BudgetTransactionResponse;
import com.xdp.fm.sdk.payload.response.IntegratedTransactionResponse;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import com.xdp.utils.enums.PurchaseOrderStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.xdp.service.erp.PurchaseOrderApprovedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import com.xdp.extern.EContractClient;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PurchaseOrderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseOrderService.class);

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    private final ContractRepo contractRepo;
    private final EContractClient eContractClient;

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final ProcurementRequestService procurementRequestService;

    private final WorkflowService workflowService;

    private final FmService fmService;
    private final ExchangeSharedService exchangeSharedService;
    private final UnitSharedService unitSharedService;
    private final MdService mdService;

    private final DocumentRepository documentRepository;
    private final SupplierQuotationRepository supplierQuotationRepository;
    private final SharedTransactionAPI shareTransactionAPI;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher eventPublisher;
    private final FmGateService fmGateService;

    private final String SOUCRE = "ebidding-service-v2";
    private final String TYPE = "PO";

    protected void validIntegration(Long cid, PurchaseOrderDTO payload, Boolean checkPr) {

        if (payload.getExpectTransactionDate() == null) {
            throw new BusinessException("Ngày giao dịch dự kiến không được để trống");
        }
        if (payload.getPurchaseOrderItemList() == null || payload.getPurchaseOrderItemList().isEmpty()) {
            throw new BusinessException("Danh sách yêu cầu mua sắm không được để trống");
        }
        for (PurchaseOrderItem item : payload.getPurchaseOrderItemList()) {
            if((item.getPrCode() == null || item.getPrCode().isEmpty()) && Boolean.TRUE.equals(checkPr)) {
                throw new BusinessException("Mã yêu cầu mua sắm không được để trống");
            }
            if((item.getRefDocumentCode() == null || item.getRefDocumentCode().isEmpty()) && Boolean.TRUE.equals(checkPr)) {
                throw new BusinessException("Mã tài liệu tham chiếu không được để trống");
            }
            if((item.getRefTransactionType() == null || item.getRefTransactionType().isEmpty()) && Boolean.TRUE.equals(checkPr)) {
                throw new BusinessException("Loại giao dịch tham chiếu không được để trống");
            }
            if( item.getCommitmentItemCode() == null || item.getCommitmentItemCode().isEmpty()) {
                throw new BusinessException("Mã khoản mục không được để trống");
            }
//            if((item.getFundCode() == null || item.getFundCode().isEmpty()) && Boolean.TRUE.equals(checkPr)) {
//                throw new BusinessException("Mã quỹ không được để trống");
//            }
            if((item.getRequestUnitCode() == null || item.getRequestUnitCode().isEmpty()) && Boolean.TRUE.equals(checkPr)) {
                throw new BusinessException("Mã đơn vị yêu cầu không được để trống");
            }
            if(item.getPurchaseOrderItemCode() == null || item.getPurchaseOrderItemCode().isEmpty()) {
                throw new BusinessException("Mã HHDV không được để trống");
            }
            if(item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Đơn giá không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
            if(item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new BusinessException("Số lượng không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
            if(item.getTax() == null || item.getTax().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Thuế không được để trống hoặc nhỏ hơn 0");
            }
            if(item.getCurrencyCode() == null || item.getCurrencyCode().isEmpty()) {
                throw new BusinessException("Mã tiền tệ không được để trống");
            }
            if(item.getIntegrationKey() == null || item.getIntegrationKey().isEmpty()) {
                throw new BusinessException("Mã tích hợp không được để trống");
            }

        }
    }

    protected IntegratedTransactionRequest toIntegratedTransactionRequest(Long cid, String uid,
                                                                          PurchaseOrderDTO payload, Boolean isThrow,
                                                                          Boolean checkPr) {
        IntegratedTransactionRequest request = new IntegratedTransactionRequest();
        validIntegration(cid, payload, checkPr);
        request.setName(payload.getPurchaseOrderName());
        request.setSource(SOUCRE);
        request.setDocumentCode(payload.getPurchaseOrderCode() != null ? payload.getPurchaseOrderCode() : "PO-" + UUID.randomUUID());
        request.setTransactionType(TYPE);
        request.setTransactionDate(payload.getExpectTransactionDate());
        request.setResponsibleId(uid);
        request.setDescription(payload.getDescription());
        


        /*//temperary fixed value until there is another way to automatically get configs
        IntegrationConfigDTO config = new IntegrationConfigDTO();
        config.setSourceModule("md-service");
        config.setSourceBusinessObject("orgCode");
        config.setTargetModule("fm-service");
        config.setTargetBusinessObject("fundCenterCode");
        List<IntegrationConfigDTO> configRequests = List.of(config);
        //set config to request
        request.setIntegrationConfigDTOs(configRequests);*/


        List<UnitInfo> unitInfos = unitSharedService.getUnitIsCurrency(cid);
        String baseCurrencyCode = unitInfos.stream()
                .filter(UnitInfo::isBase)
                .map(UnitInfo::getCode)
                .findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn vị tiền tệ cơ sở"));

        List<BudgetTransactionDTO> budgetTransactions = new ArrayList<>();

        for( PurchaseOrderItem item : payload.getPurchaseOrderItemList()) {
            BudgetTransactionDTO budgetTransaction = new BudgetTransactionDTO();
            budgetTransaction.setFundCode(item.getFundCode());
            Map<String, Object> conversionField = new HashMap<>();
            conversionField.put("orgCode", item.getRequestUnitCode());
            budgetTransaction.setConversionField(conversionField);
            budgetTransaction.setFundCenterCode(null);
            budgetTransaction.setCommitmentItemCode(item.getCommitmentItemCode());
            budgetTransaction.setRefTransactionType(item.getRefTransactionType());
            budgetTransaction.setRefDocumentCode(item.getRefDocumentCode());
            String currencyCode = item.getCurrencyCode();
            BigDecimal beforeTaxAmount = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal exchangeBeforeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    beforeTaxAmount, payload.getExpectTransactionDate(), false);
            BigDecimal taxAmount = item.getTax().multiply(beforeTaxAmount).divide(BigDecimal.valueOf(100));
            BigDecimal exchangeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    taxAmount, payload.getExpectTransactionDate(), false);
            BigDecimal exchangeAmount = exchangeBeforeTaxAmount.add(exchangeTaxAmount);
            budgetTransaction.setAmount(exchangeAmount);
            budgetTransaction.setAmountBeforeTax(beforeTaxAmount);
            budgetTransaction.setTaxRate(item.getTax());
            budgetTransaction.setDescription(item.getDescription());
            budgetTransaction.setUnit(baseCurrencyCode);
            budgetTransaction.setIntegrationKey(item.getIntegrationKey());
            budgetTransactions.add(budgetTransaction);
        }

        //set budgetTransaction to request
        request.setBudgetTransactionDTOs(budgetTransactions);

        return request;
    }

    /**
     * Bổ sung (trong bộ nhớ) requestUnitCode / commitmentItemCode / fundCode / currencyCode cho hàng PO đang thiếu,
     * theo cùng logic {@link #addFieldListItem}: hàng có prCode lấy theo YCMS, không có thì theo header PO.
     * PO tạo mới không chạy addFieldListItem (create đang bỏ) nên hàng PO chưa từng sửa sẽ thiếu các trường này
     * → hoá đơn lấy theo hàng PO báo "Mã đơn vị yêu cầu không được để trống". Không ghi DB.
     */
    public void fillMissingItemFieldsFromPr(Long cid, PurchaseOrderDTO purchaseOrder) {
        if (purchaseOrder == null || purchaseOrder.getPurchaseOrderItemList() == null) return;
        boolean missing = purchaseOrder.getPurchaseOrderItemList().stream().anyMatch(i ->
                StringUtils.isBlank(i.getRequestUnitCode()) || StringUtils.isBlank(i.getCommitmentItemCode()));
        if (!missing) return;
        // Giữ giá trị sẵn có trên hàng PO, chỉ điền chỗ trống
        Map<PurchaseOrderItem, String[]> before = new IdentityHashMap<>();
        purchaseOrder.getPurchaseOrderItemList().forEach(i -> before.put(i, new String[]{
                i.getRequestUnitCode(), i.getCommitmentItemCode(), i.getFundCode(), i.getCurrencyCode(),
                i.getIntegrationKey(), i.getRefDocumentCode(), i.getRefTransactionType()}));
        try {
            addFieldListItem(cid, purchaseOrder);
        } catch (Exception e) {
            log.warn("fillMissingItemFieldsFromPr {}: {}", purchaseOrder.getPurchaseOrderCode(), e.getMessage());
        }
        before.forEach((i, v) -> {
            if (StringUtils.isNotBlank(v[0])) i.setRequestUnitCode(v[0]);
            if (StringUtils.isNotBlank(v[1])) i.setCommitmentItemCode(v[1]);
            if (StringUtils.isNotBlank(v[2])) i.setFundCode(v[2]);
            if (StringUtils.isNotBlank(v[3])) i.setCurrencyCode(v[3]);
            i.setIntegrationKey(v[4]);
            i.setRefDocumentCode(v[5]);
            i.setRefTransactionType(v[6]);
            if (StringUtils.isBlank(i.getRequestUnitCode())) i.setRequestUnitCode(purchaseOrder.getRequestUnitCode());
        });
    }

    private Boolean addFieldListItem(Long cid, PurchaseOrderDTO payload){
        List<String> prCodes = payload.getPurchaseOrderItemList().stream()
                .filter(purchaseOrderItem -> purchaseOrderItem.getPrCode() != null && !purchaseOrderItem.getPrCode().isEmpty())
                .map(PurchaseOrderItem::getPrCode)
                .distinct()
                .toList();
        Boolean checkPr = Boolean.FALSE;
        if (!prCodes.isEmpty()){
            List<ProcurementRequestDto> procurementRequestDtos = procurementRequestService.getDetailByCodes(cid, prCodes);
            if (procurementRequestDtos.isEmpty()) {
                throw new ResourceNotFoundException("Procurement Request not found");
            }
            Map<String, ProcurementRequestItemDto> procurementRequestItemDtoMap = new HashMap<>();
            if(procurementRequestDtos.stream().anyMatch(
                    pr -> pr.getListProcurementRequestItem() != null && !pr.getListProcurementRequestItem().isEmpty())) {
                // Lấy danh sách ProcurementRequestItem từ ProcurementRequestDto
                for( ProcurementRequestDto procurementRequestDto : procurementRequestDtos) {
                    if (procurementRequestDto.getListProcurementRequestItem() == null || procurementRequestDto.getListProcurementRequestItem().isEmpty()) {
                        throw new BusinessException("Không tìm thấy danh sách HHDV trong yêu cầu mua sắm: " + procurementRequestDto.getPrCode());
                    }

                    for (ProcurementRequestItemDto item : procurementRequestDto.getListProcurementRequestItem()) {
                        procurementRequestItemDtoMap.put(procurementRequestDto.getPrCode() + "_" + item.getItemCode(), item);
                    }
                }
            }

            payload.getPurchaseOrderItemList().forEach( item -> {
                ProcurementRequestDto procurementRequestDto = procurementRequestDtos.stream()
                        .filter(pr -> pr.getPrCode().equals(item.getPrCode()))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu mua sắm với mã: " + item.getPrCode()));
                ProcurementRequestItemDto existingItem = procurementRequestItemDtoMap.get(item.getPrCode()
                        + "_" +item.getPurchaseOrderItemCode());
                if (existingItem != null) {
                    item.setCommitmentItemCode(existingItem.getCommitmentItemCode());
                    item.setFundCode(procurementRequestDto.getFundCode());
                    item.setRequestUnitCode(procurementRequestDto.getRequestUnitCode());
                    item.setCurrencyCode(procurementRequestDto.getCurrencyCode());
                    item.setRefDocumentCode(procurementRequestDto.getPrCode());
                    item.setRefTransactionType("PR");
                    item.setIntegrationKey(payload.getPurchaseOrderCode() + "_" + item.getPurchaseOrderItemCode());
                }
                else {
                    throw new BusinessException("Không tìm thấy mã HHDV trong yêu cầu mua sắm: " + item.getPurchaseOrderItemCode());
                }

            });
            checkPr = Boolean.TRUE;
        }else {
            payload.getPurchaseOrderItemList().forEach( item -> {
                item.setIntegrationKey(payload.getPurchaseOrderCode() + "_" + item.getPurchaseOrderItemCode());
                item.setFundCode(payload.getFundCode());
                item.setRequestUnitCode(payload.getRequestUnitCode());
            });
        }
        return checkPr;
    }

    public BudgetTransactionResponse checkIntegration(Long cid, String uid, PurchaseOrderDTO payload) {
        Boolean checkPr = addFieldListItem(cid, payload);
        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid, payload, false, checkPr);
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);

    }

    public IntegratedTransactionRequest bindFromResToReq(
            IntegratedTransactionResponse response,
            IntegratedTransactionRequest request) {
        Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
        if (response.getBudgetTransactionDTOs() != null) {
            for (BudgetTransactionDTO budgetTransaction : response.getBudgetTransactionDTOs()) {
                budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
            }
        }

        request.setId(response.getBudgetSpendingDTO().getId());
        request.setCode(response.getBudgetSpendingDTO().getCode());

        List<BudgetTransactionDTO> result = new ArrayList<>();
        request.getBudgetTransactionDTOs().forEach(budgetTransaction -> {
            // Bind budget transaction id from response to request
            BudgetTransactionDTO budgetTransactionResponse = budgetTransactionMap.get(budgetTransaction.getIntegrationKey());
            if (budgetTransactionResponse != null) {
                MapperUtils.copy(
                        budgetTransactionResponse,
                        budgetTransaction,
                        "amount", "amountBeforeTax", "taxRate", "commitmentItemCode", "unit", "integrationKey", "conversionField",
                        "description", "prCode", "refTransactionType", "refDocumentCode", "fundCode", "fundCenterCode"
                );
                result.add(budgetTransaction);
                budgetTransactionMap.remove(budgetTransaction.getIntegrationKey());
            } else {
                result.add(budgetTransaction);

            }

        });

        Set<Long> deleteTransactionIds = budgetTransactionMap.values().stream().map(BudgetTransactionDTO::getId)
                .collect(Collectors.toSet());
        request.setBudgetTransactionDTOs(result);
        if(!deleteTransactionIds.isEmpty()) {
            request.setDeleteIds(deleteTransactionIds);
        }
        return request;
    }

    public BudgetTransactionResponse checkValidIntegration(Long cid, String uid, IntegratedTransactionRequest integratedTransactionRequest)
    {
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);
    }

    @Transactional
    public PurchaseOrderDTO create(PurchaseOrderDTO payload, String userId, Long companyId) {
//        IntegratedTransactionResponse fmResponse = new IntegratedTransactionResponse();
        PurchaseOrder purchaseOrder = new PurchaseOrder();
//        boolean fmCancelled = false; // cờ tránh cancel trùng khi lỗi ngoài try FM
        // Ngoài try: catch bên dưới bọc mọi lỗi thành "Error creating PO: ..." → mất thông báo cho người dùng
        checkDuplicatePoFromQuotation(companyId, payload.getObjectType(), payload.getReferenceItemId(),
                payload.getVendorCode(), null);

        try {
            long count = purchaseOrderRepository.countAllByCompanyId(companyId) + 1;
            Calendar calendar = Calendar.getInstance();
            int currentYear = calendar.get(Calendar.YEAR);
            String prCode = String.format("PO-%d-%03d", currentYear, count);
            payload.setPurchaseOrderCode(prCode);
            // Kiểm tra xem Purchase Order Code đã tồn tại hay chưa
            if (purchaseOrderRepository.existsByPurchaseOrderCodeAndCompanyId(payload.getPurchaseOrderCode(), companyId)) {
                throw new BusinessException("Purchase Order Code already exists");
            }
            // Điền requestUnitCode / commitmentItemCode / fundCode / currencyCode / integrationKey cho hàng PO
            // (theo YCMS qua prCode, không có PR thì theo header PO). Commit ee2a67350 (14/08/2026) comment dòng này
            // cùng khối tích hợp FM nên hàng PO tạo mới bị thiếu các trường → hoá đơn báo "Mã đơn vị yêu cầu không được để trống".
            // Không chặn tạo PO khi hàng không khớp YCMS (FM đã tắt ở create) — chỉ log.
            try {
                addFieldListItem(companyId, payload);
            } catch (Exception e) {
                LOGGER.warn("create PO {}: không bổ sung được trường hàng từ YCMS: {}", payload.getPurchaseOrderCode(), e.getMessage());
            }



            // Tạo đối tượng PurchaseOrder từ DTO
            purchaseOrder = MapperUtils.map(payload, new PurchaseOrder());
            clearErpSyncFields(purchaseOrder);
//        purchaseOrder.setPurchaseOrderCode("PO-" + UUID.randomUUID());
            purchaseOrder.setStatus(Constants.ENTITY_ACTIVE);
            purchaseOrder.setCreateBy(userId);
            purchaseOrder.setCompanyId(companyId);
            purchaseOrder.setUpdateBy(userId);
            purchaseOrder.setPoState(PurchaseOrderStateEnum.NEW.getValue());

            purchaseOrder = purchaseOrderRepository.save(purchaseOrder);



            // Lấy danh sách PurchaseOrderItem từ payload
            var listPurchaseOrderItem = payload.getPurchaseOrderItemList();

            // Tính tổng giá trị Order Value
            BigDecimal orderValue = listPurchaseOrderItem.stream()
                    .map(PurchaseOrderItem::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Cập nhật các thông tin cho từng PurchaseOrderItem và thêm vào danh sách cần lưu
            Long poId = purchaseOrder.getId();
            listPurchaseOrderItem.forEach(item -> {
                item.setPurchaseOrderId(poId);
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
            });

            // Cập nhật lại OrderValue cho PurchaseOrder
            purchaseOrder.setOrderValue(orderValue);
            purchaseOrder = purchaseOrderRepository.save(purchaseOrder);

            // Lưu tất cả PurchaseOrderItem vào DB
            var savedItems = purchaseOrderItemRepository.saveAll(listPurchaseOrderItem);

            // ========== TÍCH HỢP FM ==========
//            Long budgetSpendingId = null; // dùng để cancel nếu cần
//            try {
//                IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(
//                        companyId, userId, payload, false, checkPr);
//                BudgetTransactionResponse valid = checkValidIntegration(companyId, userId,
//                        integratedTransactionRequest);
//                if (valid == null || valid.getCountError() > 0) {
//                    throw new BusinessException(
//                            "Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
//                }
//
//                fmResponse = shareTransactionAPI.create(RequestContext.of(companyId, userId), integratedTransactionRequest);
//
//                // Kiểm tra kết quả trả về từ FM chặt chẽ
//                if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null
//                        || fmResponse.getBudgetSpendingDTO().getId() == null) {
//                    throw new BusinessException(
//                            "Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: "
//                                    + payload.getPurchaseOrderCode());
//                }
//
//                budgetSpendingId = fmResponse.getBudgetSpendingDTO().getId();
//                purchaseOrder.setBudgetSpendingId(budgetSpendingId);
//                purchaseOrder.setState(ProcurementRequestStateEnum.NEW.getValue());
//                purchaseOrder.setPoState(ProcurementRequestStateEnum.NEW.getValue());
//                purchaseOrder = purchaseOrderRepository.save(purchaseOrder);
//
//                Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
//                if (fmResponse.getBudgetTransactionDTOs() != null) {
//                    for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
//                        budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
//                    }
//                }
//
//                // Cập nhật lại BudgetTransactionId cho từng PurchaseOrderItem
//                for (PurchaseOrderItem item : savedItems) {
//                    BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
//                    if (budgetTransaction != null) {
//                        item.setBudgetTransactionId(budgetTransaction.getId());
//                    } else {
//                        throw new BusinessException(
//                                "Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
//                    }
//                }
//                // Lưu lại PurchaseOrderItem với BudgetTransactionId đã cập nhật
//                savedItems = purchaseOrderItemRepository.saveAll(savedItems);
//
//            } catch (Exception e) {
//                // Nếu FM đã tạo thành công (có budgetSpendingId) thì hủy giao dịch
//                if (budgetSpendingId != null) {
//                    shareTransactionAPI.delete(RequestContext.of(companyId, userId), budgetSpendingId);
//                    fmCancelled = true;
//                    LOGGER.error("Error creating Purchase Order: {}, cancel FM",
//                            purchaseOrder.getPurchaseOrderCode());
//                }
//                // Xóa PO tạm nếu đã lưu
//                if (purchaseOrder.getId() != null) {
//                    purchaseOrderRepository.deleteById(purchaseOrder.getId());
//                    LOGGER.error("Error creating Purchase Order: {}, delete PO",
//                            purchaseOrder.getPurchaseOrderCode());
//                }
//                LOGGER.error("Error creating FM request: {} with exception: {}", e.getMessage(), fmResponse);
//                throw new BusinessException("Có lỗi khi tích hợp FM {} " , e.getMessage());
//            }

            // Khởi động workflow
            String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                    PurchaseOrder.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
            Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(purchaseOrder).getMap());

            workflowService.startRequest(RequestContext.of(companyId, userId), purchaseOrder.getId(), entityName,
                    entityName,
                    purchaseOrder.getPurchaseOrderCode(), variables);
            // Lưu đối tượng PurchaseOrder vào DB
            // Trả về DTO
            return purchaseOrder.toDto(purchaseOrder, savedItems);

        } catch (Exception e) {
            // Nếu lỗi xảy ra sau khi FM đã tích hợp thành công, tiến hành cancel (nếu chưa cancel)
//            if (!fmCancelled
//                    && ((fmResponse.getBudgetSpendingDTO() != null && fmResponse.getBudgetSpendingDTO().getId() != null)
//                    || purchaseOrder.getBudgetSpendingId() != null)) {
//                Long budgetSpendingId = fmResponse.getBudgetSpendingDTO() != null
//                        ? fmResponse.getBudgetSpendingDTO().getId()
//                        : purchaseOrder.getBudgetSpendingId();
//                fmService.cancel(companyId, userId, budgetSpendingId);
//                LOGGER.error("Error creating Purchase Order: {}, cancel FM", purchaseOrder.getPurchaseOrderCode());
//            }
            // Xóa PO nếu đã lưu
            if (purchaseOrder.getId() != null) {
                purchaseOrderRepository.deleteById(purchaseOrder.getId());
                LOGGER.error("Error creating Purchase Order: {}, delete PO", purchaseOrder.getPurchaseOrderCode());
            }
            LOGGER.error("Error creating PO: {}", e.getMessage());
            throw new BusinessException("Error creating PO: {}", e.getMessage());
        }
    }

    public PurchaseOrderDTO getDetail(Long id, Long companyId) {
        PurchaseOrder entity = purchaseOrderRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<PurchaseOrderItem> listPurchaseOrderItem = purchaseOrderItemRepository.findAllByPurchaseOrderId(entity.getId());


        PurchaseOrderDTO dto = entity.toDto(entity,listPurchaseOrderItem);
        dto.buildConfigWorkflow();
        fillReferenceLabel(dto, companyId);
        return dto;
    }

    /**
     * Điền nhãn gói mua sắm và NCC đang gắn trên PO.
     * Người xử lý công việc không phải người tạo PO nên gói mua sắm không nằm trong danh sách
     * họ được xem (GET /bidding-package lọc theo phân quyền dữ liệu) — không có nhãn thì màn
     * chi tiết hiện id trần. Chỉ tra theo id đã lưu trên PO và giới hạn trong cùng company.
     */
    private void fillReferenceLabel(PurchaseOrderDTO dto, Long companyId) {
        if (!"UNDER50".equalsIgnoreCase(dto.getObjectType())) return;

        if (dto.getReferenceItemId() != null) {
            biddingPackageRepository.findByIdAndCompanyId(dto.getReferenceItemId(), companyId)
                    .ifPresent(bp -> {
                        dto.setReferenceItemCode(bp.getCode());
                        dto.setReferenceItemName(bp.getName());
                    });
        }
        // vendorId của PO mua sắm nhỏ lẻ là id dòng shortlist gói thầu (bidding_package_vendor),
        // không phải id NCC trong danh mục → tra danh mục NCC không bao giờ ra tên.
        if (dto.getVendorId() != null) {
            biddingPackageVendorRepository.findByIdAndCompanyId(dto.getVendorId(), companyId)
                    .ifPresent(bpv -> dto.setVendorName(bpv.getFormalName()));
        }
    }

    public PurchaseOrderDTO getDetailByCode(String code, Long companyId) {
        PurchaseOrder entity = purchaseOrderRepository.findByPurchaseOrderCodeAndCompanyIdAndStatus(code, companyId, Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with code: " + code));

        List<PurchaseOrderItem> listPurchaseOrderItem = purchaseOrderItemRepository.findAllByPurchaseOrderId(entity.getId());


        return entity.toDto(entity,listPurchaseOrderItem);
    }

    public IntegratedTransactionResponse cancelIntegration(Long cid, String uid, Long id) {
        var po = purchaseOrderRepository.findByIdAndCompanyId(id, cid).orElseThrow(
                () -> new BusinessException("Không tìm thấy đơn mua hàng: " + id)
        );
        if(po.getPoState() == null || !po.getPoState().equals(PurchaseOrderStateEnum.NEW.getValue())) {
            throw new BusinessException("Không thể huỷ yêu cầu tích hợp đã được phê duyệt hoặc đang xử lý");
        }
        // create PO đã bỏ giữ ngân sách FM từ 14/08/2026 → PO tạo sau đó không có budgetSpendingId:
        // vẫn huỷ được, chỉ bỏ qua bước gọi FM. PO cũ còn giữ ngân sách thì huỷ giao dịch FM như trước.
        IntegratedTransactionResponse fmResponse = new IntegratedTransactionResponse();
        if (po.getBudgetSpendingId() != null) {
            fmResponse = shareTransactionAPI.cancel(RequestContext.of(cid, uid), po.getBudgetSpendingId());
            if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với đơn mua hàng: " + po.getPurchaseOrderCode());
            }
        }
        po.setState(ProcurementRequestStateEnum.CANCELLED.getValue());
        po.setPoState(ProcurementRequestStateEnum.CANCELLED.getValue());
        po.setUpdateBy(uid);
        po.setModifiedDate(Instant.now());
        purchaseOrderRepository.save(po);
        return fmResponse;
    }

    public String update(PurchaseOrderDTO payload, String userId, Long companyId) {
        // Tìm kiếm PurchaseOrder dựa trên ID
        var purchaseOrder = purchaseOrderRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Purchase Order not found with id: " + payload.getId())
        );

        // Đã thành PO mua hàng bên ERP thì sửa ở đây là hai bên lệch nhau mà không ai biết.
        if (purchaseOrder.getErpPoCode() != null) {
            throw new BusinessException("PO đã đồng bộ sang PO mua hàng ERP " + purchaseOrder.getErpPoCode()
                    + ", không sửa được");
        }

        // Cập nhật các trường thông tin từ payload vào purchaseOrder (ignore null fields)
        PurchaseOrder erpSnapshot = new PurchaseOrder();
        copyErpSyncFields(purchaseOrder, erpSnapshot);
        MapperUtils.mapIgnoreNull(payload, purchaseOrder);
        // Trường đồng bộ ERP chỉ PurchaseOrderErpSyncService được ghi — bỏ giá trị client gửi lên.
        copyErpSyncFields(erpSnapshot, purchaseOrder);
        // Sửa PO sang gói/NCC đã có PO khác theo cùng báo giá → chặn như lúc tạo
        checkDuplicatePoFromQuotation(companyId, purchaseOrder.getObjectType(), purchaseOrder.getReferenceItemId(),
                purchaseOrder.getVendorCode(), purchaseOrder.getId());
        purchaseOrder.setUpdateBy(userId);

        Boolean checkPr = addFieldListItem(companyId, payload);

        // PO không có budgetSpendingId (create đã bỏ tích hợp FM từ 14/08/2026) hoặc tenant không bật FM thì
        // không có giao dịch FM để cập nhật. Gọi FM với id null sẽ lỗi. Cùng cách xử lý với syncStage.
        boolean fmIntegrated = purchaseOrder.getBudgetSpendingId() != null && fmGateService.isFmEnabled(companyId, userId);
        Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
        if (fmIntegrated) {
            IntegratedTransactionResponse currentRequest = shareTransactionAPI.getById(RequestContext.of(companyId, userId), purchaseOrder.getBudgetSpendingId());
            if (currentRequest == null || currentRequest.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPurchaseOrderCode());
            }

            IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(companyId, userId, payload, false, checkPr);
            integratedTransactionRequest = bindFromResToReq(currentRequest, integratedTransactionRequest);
            BudgetTransactionResponse valid = checkValidIntegration(companyId, userId, integratedTransactionRequest);
            if (valid == null || (valid.getCountError() != null && valid.getCountError() > 0)) {
                throw new BusinessException("Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
            }
            IntegratedTransactionResponse fmResponse = shareTransactionAPI.update(RequestContext.of(companyId, userId), purchaseOrder.getBudgetSpendingId(), integratedTransactionRequest);
            if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPurchaseOrderCode());
            }
            purchaseOrder.setBudgetSpendingId(fmResponse.getBudgetSpendingDTO().getId());
            if (fmResponse.getBudgetTransactionDTOs() != null) {
                for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                    budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
                }
            }
        } else {
            LOGGER.info("Skip FM update (FM disabled or no budget spending): poCode: {}, poId: {}",
                    purchaseOrder.getPurchaseOrderCode(), purchaseOrder.getId());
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
            if (fmIntegrated) {
                BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
                if (budgetTransaction != null) {
                    item.setBudgetTransactionId(budgetTransaction.getId());
                } else {
                    throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
                }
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


    /**
     * Mã các PO còn hiệu lực đã tạo từ báo giá NCC (gói + NCC của báo giá) — FE dùng để vô hiệu hoá
     * nút "Tạo PO" ở hồ sơ chào giá. Cùng điều kiện với {@link #checkDuplicatePoFromQuotation}.
     */
    public List<String> getActivePoCodesByQuotation(Long cid, Long quotationId) {
        SupplierQuotation quotation = supplierQuotationRepository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, quotationId).orElse(null);
        if (quotation == null
                || StringUtils.isBlank(quotation.getBiddingPackageCode())
                || StringUtils.isBlank(quotation.getVendorCode())) {
            return new ArrayList<>();
        }
        String packageId = biddingPackageRepository
                .findByCompanyIdAndCodeAndStatus(cid, quotation.getBiddingPackageCode(), Constants.ENTITY_ACTIVE)
                .map(p -> String.valueOf(p.getId()))
                .orElse(null);
        if (packageId == null) return new ArrayList<>();
        return purchaseOrderRepository.findActiveCodesByPackageAndVendor(
                cid, "UNDER50", packageId, quotation.getVendorCode(), null);
    }

    /**
     * Một báo giá NCC (gói mua sắm lẻ + NCC) chỉ được sinh 1 PO còn hiệu lực (chưa xoá, chưa huỷ).
     * PO không lưu id báo giá nên khoá theo cặp (referenceItemId = id gói, vendorCode); chỉ áp dụng khi
     * cặp này có báo giá NCC — PO mua sắm lẻ không qua báo giá giữ nguyên hành vi cũ.
     */
    private void checkDuplicatePoFromQuotation(Long companyId, String objectType, String referenceItemId,
                                               String vendorCode, Long excludeId) {
        if (!"UNDER50".equals(objectType) || StringUtils.isBlank(referenceItemId) || StringUtils.isBlank(vendorCode)) {
            return;
        }
        String biddingPackageCode = biddingPackageRepository.findByIdAndCompanyId(referenceItemId, companyId)
                .map(BiddingPackage::getCode)
                .orElse(null);
        if (StringUtils.isBlank(biddingPackageCode)
                || supplierQuotationRepository.findLatestByPackageAndVendor(companyId, biddingPackageCode, vendorCode).isEmpty()) {
            return;
        }
        List<String> existed = purchaseOrderRepository.findActiveCodesByPackageAndVendor(
                companyId, objectType, referenceItemId, vendorCode, excludeId);
        if (!existed.isEmpty()) {
            throw new BusinessException("Báo giá của NCC " + vendorCode + " thuộc gói " + biddingPackageCode
                    + " đã được tạo đơn mua hàng " + String.join(", ", existed) + ", không tạo thêm PO được");
        }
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

    public Page<PurchaseOrder> search(PurchaseOrderSearchDto searchDto, Long cid , String uid , Pageable pageable) {

        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();
        var createdByIds = !searchDto.getCreatedByIds().isEmpty() ? searchDto.getCreatedByIds() : null;
        var vendorCodeList = !searchDto.getVendorCodeList().isEmpty() ? searchDto.getVendorCodeList() : null;
        var fromDueDate = searchDto.getFromDueDate();
        var toDueDate   = searchDto.getToDueDate();
        PermissionResultDto perm = permissionService.checkPermission(cid, uid, PurchaseOrder.class.getSimpleName());
        List<String> biddingPackageIds = Collections.emptyList();
        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()) {
            biddingPackageIds = biddingPackageRepository.getAllByCodes(cid, perm.getBiddingPackages());
        }
        if (biddingPackageIds == null) {
            biddingPackageIds = Collections.emptyList();
        }
        if (searchDto.getFromDueDate() != null) {
            fromDueDate = searchDto.getFromDueDate();
        }
        if (searchDto.getToDueDate() != null) {
            toDueDate = searchDto.getToDueDate();
        }

        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(searchDto.getShoppingSectorIds());
        return purchaseOrderRepository.search(cid ,
                search ,
                createdByIds,
                vendorCodeList,
                fromDueDate,
                toDueDate,
                sector.flag(),
                sector.ids(),
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                biddingPackageIds,
                pageable
        );
    }
    public List<PurchaseOrderInfoDTO> getPurchaseOrdersByVendorCode(Long companyId, String userId, String vendorCode) {
        // Lấy danh sách PO theo vendor code
        List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findByCompanyIdAndVendorCodeAndStatus(
                companyId, vendorCode, Constants.ENTITY_ACTIVE, PurchaseOrderStateEnum.APPROVED.getValue());

        if (purchaseOrders.isEmpty()) {
            return Collections.emptyList();
        }

        // Parallel fetch external data để giảm thời gian chờ
        CompletableFuture<Vendor2Dto> vendorFuture = CompletableFuture.supplyAsync(() -> fetchVendor(companyId, vendorCode));
        CompletableFuture<Map<Long, BankGeneralDto>> bankGeneralMapFuture = CompletableFuture.supplyAsync(() -> fetchBankGeneralMap(companyId));

        try {
            // Đợi tất cả các tác vụ hoàn thành
            CompletableFuture.allOf(vendorFuture, bankGeneralMapFuture).join();

            Vendor2Dto vendor = vendorFuture.get();
            Map<Long, BankGeneralDto> bankGeneralMap = bankGeneralMapFuture.get();

            // Batch load PO items để tránh N+1 query
            Set<Long> poIds = purchaseOrders.stream().map(PurchaseOrder::getId).collect(Collectors.toSet());
            Map<Long, List<PurchaseOrderItem>> poItemsMap = purchaseOrderItemRepository.findAllByPurchaseOrderIdIn(poIds)
                    .stream()
                    .collect(Collectors.groupingBy(PurchaseOrderItem::getPurchaseOrderId));

            // Batch load contracts và bidding packages
            Map<Long, Contract> contractMap = loadContracts(purchaseOrders);
            Map<Long, String> eContractNumberMap = loadEContractNumbers(companyId, userId, purchaseOrders);
            Map<String, BiddingPackage> biddingPackageMap = loadBiddingPackages(purchaseOrders);

            // Convert to DTO với parallel processing
            return purchaseOrders.parallelStream()
                    .map(po -> buildPurchaseOrderInfoDTO(po, vendor, bankGeneralMap,
                            poItemsMap.getOrDefault(po.getId(), Collections.emptyList()),
                            contractMap, eContractNumberMap, biddingPackageMap))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            LOGGER.error("Error processing purchase orders for vendor: {}", vendorCode, e);
            throw new BusinessException("Lỗi khi xử lý danh sách đơn hàng: " + e.getMessage());
        }
    }

    private Vendor2Dto fetchVendor(Long companyId, String vendorCode) {
        try {
            List<Vendor2Dto> vendors = mdService.listVendor2(companyId);
            return vendors.stream()
                    .filter(v -> vendorCode.equals(v.getCode()))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            LOGGER.warn("Could not fetch vendor info for code: {}", vendorCode, e);
            return null;
        }
    }

    private Map<Long, BankDto> fetchBankMap(Long companyId) {
        try {
            List<BankDto> banks = mdService.getAllBanks(companyId);
            return banks != null ? banks.stream()
                    .filter(bank -> bank.getId() != null)
                    .collect(Collectors.toMap(BankDto::getId, Function.identity()))
                    : Collections.emptyMap();
        } catch (Exception e) {
            LOGGER.warn("Could not fetch bank info for company: {}", companyId, e);
            return Collections.emptyMap();
        }
    }

    private Map<Long, BankGeneralDto> fetchBankGeneralMap(Long companyId) {
        try {
            List<BankGeneralDto> banksGeneral = mdService.getAllBanksGeneral(companyId);
            return banksGeneral != null ? banksGeneral.stream()
                    .filter(bank -> bank.getId() != null)
                    .collect(Collectors.toMap(BankGeneralDto::getId, Function.identity()))
                    : Collections.emptyMap();
        } catch (Exception e) {
            LOGGER.warn("Could not fetch bank general info for company: {}", companyId, e);
            return Collections.emptyMap();
        }
    }

    private Map<Long, Contract> loadContracts(List<PurchaseOrder> purchaseOrders) {
        Set<Long> contractIds = purchaseOrders.stream()
                .filter(po -> "CONTRACT".equalsIgnoreCase(po.getObjectType()) && po.getReferenceItemId() != null)
                .map(po -> Long.valueOf(po.getReferenceItemId()))
                .collect(Collectors.toSet());

        if (contractIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return contractRepo.findAllById(contractIds).stream()
                .collect(Collectors.toMap(Contract::getId, Function.identity()));
    }

    /**
     * Số HĐ của các PO theo hợp đồng eContract (objectType = ECONTRACT), khoá theo id HĐ.
     * Ăn theo phân quyền eContract của người gọi: HĐ họ không được xem thì không có số HĐ.
     */
    private Map<Long, String> loadEContractNumbers(Long companyId, String userId, List<PurchaseOrder> purchaseOrders) {
        Set<Long> contractIds = new HashSet<>();
        for (PurchaseOrder po : purchaseOrders) {
            if (!"ECONTRACT".equalsIgnoreCase(po.getObjectType()) || po.getReferenceItemId() == null) {
                continue;
            }
            try {
                contractIds.add(Long.valueOf(po.getReferenceItemId()));
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid econtract referenceItemId: {} for PO: {}", po.getReferenceItemId(), po.getPurchaseOrderCode());
            }
        }
        if (contractIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return eContractClient.getContractNumbers(companyId, userId, contractIds);
    }

    private Map<String, BiddingPackage> loadBiddingPackages(List<PurchaseOrder> purchaseOrders) {
        Set<String> biddingPackageIds = purchaseOrders.stream()
                .filter(po -> "UNDER50".equalsIgnoreCase(po.getObjectType()) && po.getReferenceItemId() != null)
                .map(PurchaseOrder::getReferenceItemId)
                .collect(Collectors.toSet());

        if (biddingPackageIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return biddingPackageRepository.findAllById(biddingPackageIds).stream()
                .collect(Collectors.toMap(BiddingPackage::getId, Function.identity()));
    }

    private PurchaseOrderInfoDTO buildPurchaseOrderInfoDTO(PurchaseOrder po, Vendor2Dto vendor,
                                                           Map<Long, BankGeneralDto> bankGeneralMap,
                                                           List<PurchaseOrderItem> items, Map<Long, Contract> contractMap,
                                                           Map<Long, String> eContractNumberMap,
                                                           Map<String, BiddingPackage> biddingPackageMap) {

        PurchaseOrderInfoDTO dto = new PurchaseOrderInfoDTO();

        // Set basic PO info
        dto.setVendorCode(po.getVendorCode());
        dto.setPoNumber(po.getPurchaseOrderCode());
        dto.setTotalValueAfterTax(po.getOrderValue());
        dto.setPurchaseOrderDate(po.getOrderDate());
        dto.setExpectedTransactionDate(po.getExpectTransactionDate());
        dto.setPurchaseOrderName(po.getPurchaseOrderName());
        dto.setPoStatus(po.getPoState());

        // Set contract number
        dto.setContractNumber(getContractNumberOptimized(po, contractMap, eContractNumberMap, biddingPackageMap));

        // Set currency code
        String currencyCode = items.isEmpty() ? "VND" :
                Optional.ofNullable(items.get(0).getCurrencyCode()).orElse("VND");
        dto.setCurrencyCode(currencyCode);

        // Set vendor name
        dto.setVendorName(vendor != null ? vendor.getFormalName() : "Unknown Vendor");
        if (vendor == null) {
            LOGGER.warn("Vendor not found for code: {}", po.getVendorCode());
        }

        // Set bank info
        setBankInfoOptimized(dto, po, vendor, bankGeneralMap, contractMap);

        return dto;
    }

    private void setBankInfoOptimized(PurchaseOrderInfoDTO dto, PurchaseOrder po, Vendor2Dto vendor,
                                      Map<Long, BankGeneralDto> bankGeneralMap,
                                      Map<Long, Contract> contractMap) {

        if ("CONTRACT".equalsIgnoreCase(po.getObjectType()) && po.getReferenceItemId() != null) {
            setContractBankInfo(dto, po, bankGeneralMap, contractMap);
        } else if ("UNDER50".equalsIgnoreCase(po.getObjectType())
                // HĐ eContract không lưu id ngân hàng theo danh mục → lấy tài khoản theo NCC.
                || "ECONTRACT".equalsIgnoreCase(po.getObjectType())) {
            setVendorBankInfo(dto, vendor, bankGeneralMap);
        }
    }

    private void setContractBankInfo(PurchaseOrderInfoDTO dto, PurchaseOrder po,
                                     Map<Long, BankGeneralDto> bankGeneralMap,
                                     Map<Long, Contract> contractMap) {
        try {
            Long contractId = Long.valueOf(po.getReferenceItemId());
            Contract contract = contractMap.get(contractId);

            if (contract != null) {
                dto.setBankNumber(contract.getVendorBankAccountNumber());

                if (contract.getVendorBankId() != null) {
                    BankGeneralDto bank = bankGeneralMap.get(contract.getVendorBankId());
                    if (bank != null) {
                        dto.setBankCode(bank.getCode());
                        dto.setBankName(bank.getName());
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Could not set contract bank info for PO: {}", po.getPurchaseOrderCode(), e);
        }
    }

    private void setVendorBankInfo(PurchaseOrderInfoDTO dto, Vendor2Dto vendor, Map<Long, BankGeneralDto> bankMap) {
        if (vendor != null && vendor.getBankAccounts() != null && !vendor.getBankAccounts().isEmpty()) {
            VendorBankAccountDto bankAccount = vendor.getBankAccounts().iterator().next();

            if (bankAccount != null) {
                dto.setBankNumber(bankAccount.getAccountNumber());

                if (bankAccount.getBankId() != null) {
                    BankGeneralDto bank = bankMap.get(bankAccount.getBankId());
                    if (bank != null) {
                        dto.setBankCode(bank.getCode());
                        dto.setBankName(bank.getName());
                    }
                }
            }
        }
    }

    private String getContractNumberOptimized(PurchaseOrder po, Map<Long, Contract> contractMap,
                                              Map<Long, String> eContractNumberMap,
                                              Map<String, BiddingPackage> biddingPackageMap) {
        if (po.getObjectType() == null || po.getReferenceItemId() == null) {
            return null;
        }

        try {
            String objectType = po.getObjectType().toUpperCase();
            switch (objectType) {
                case "CONTRACT":
                    Long contractId = Long.valueOf(po.getReferenceItemId());
                    Contract contract = contractMap.get(contractId);
                    return contract != null ? contract.getContractNumber() : null;

                case "ECONTRACT":
                    return eContractNumberMap.get(Long.valueOf(po.getReferenceItemId()));

                case "UNDER50":
                    BiddingPackage biddingPackage = biddingPackageMap.get(po.getReferenceItemId());
                    return biddingPackage != null ? biddingPackage.getCode() : null;

                default:
                    LOGGER.warn("Unknown objectType: {} for PO: {}", po.getObjectType(), po.getPurchaseOrderCode());
                    return null;
            }
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid referenceItemId format: {} for PO: {}", po.getReferenceItemId(), po.getPurchaseOrderCode(), e);
            return null;
        } catch (Exception e) {
            LOGGER.warn("Error getting contract number for PO: {}, objectType: {}, referenceItemId: {}",
                    po.getPurchaseOrderCode(), po.getObjectType(), po.getReferenceItemId(), e);
            return null;
        }
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncReturn( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementRequestStateEnum.RETURNED.getValue(), req); // trả lại
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void synCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.CANCELLED.getValue(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("rootId") == null){
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = purchaseOrderRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new PurchaseOrder());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setPoState(stage);
        purchaseOrderRepository.save(pr);

        // PO không có budgetSpendingId (create đã bỏ tích hợp FM từ 14/08/2026) hoặc tenant không bật FM thì
        // không có gì để đồng bộ. Gọi FM với id null sẽ nhận 400 FM-4008, rollback cả việc duyệt và làm tiến
        // trình quy trình kẹt vĩnh viễn ở bước callback (workflow không gọi lại). Cùng cách xử lý với
        // ProcurementRequestService.syncStage.
        if (pr.getBudgetSpendingId() == null || !fmGateService.isFmEnabled(cid, uid)) {
            LOGGER.info("Skip sync stage to FM (FM disabled or no budget spending): poCode: {}, poId: {}, stage: {}",
                    pr.getPurchaseOrderCode(), pr.getId(), stage);
        } else {
            syncStageToFm(cid, uid, stage, pr);
        }

        // 16/12/2026: ngắt đồng bộ sang PO mua hàng ERP (scm-po) — FE chuyển thẳng sang màn scm-po và tạo PO bằng
        // API của scm-po. Bỏ comment để bật lại.
        // Duyệt xong → tạo PO mua hàng ERP. Listener chỉ chạy sau khi giao dịch này commit, và lỗi ERP
        // không làm hỏng việc duyệt (xem PurchaseOrderErpSyncListener).
//        if (PurchaseOrderStateEnum.APPROVED.getValue().equals(stage)) {
//            eventPublisher.publishEvent(new PurchaseOrderApprovedEvent(cid, uid, pr.getId()));
//        }
    }

    private void syncStageToFm(Long cid, String uid, String stage, PurchaseOrder pr) {
        Integer stateFm = null;
        if (ProcurementRequestStateEnum.PENDING.getValue().equals(stage)) {
            stateFm = 2; // 2 chờ phê duyệt
        } else if (ProcurementRequestStateEnum.APPROVED.getValue().equals(stage)) {
            stateFm = 1; // 1 đã phê duyệt
        } else if (ProcurementRequestStateEnum.COMPLETED.getValue().equals(stage)) {
            stateFm = 1; // 1 hoàn thành
        } else if (ProcurementRequestStateEnum.CANCELLED.getValue().equals(stage)) {
            stateFm = 3; // 3 từ chối
            // Không gọi cancelIntegration: syncStage đã set poState = CANCELLED nên hàm đó luôn ném lỗi
            // "Không thể huỷ..." (yêu cầu poState NEW), làm hỏng việc huỷ quy trình; và nó gọi FM cancel
            // trùng với changeStatus(3) bên dưới. Cùng cách xử lý với ProcurementRequestService.syncStage.
        } else if (ProcurementRequestStateEnum.NEW.getValue().equals(stage)) {
            stateFm = 5; // 5 mới
        } else if (ProcurementRequestStateEnum.REJECT.getValue().equals(stage)) {
            stateFm = 6; // 3 trả lai
        } else if(ProcurementRequestStateEnum.RETURNED.getValue().equals(stage)) {
            stateFm = 6; // 6 trả lại
        } else {
            throw new BusinessException("Trạng thái không hợp lệ");
        }
        try {
            if (stateFm == null) {
                throw new BusinessException("Trạng thái không hợp lệ");
            }
            LOGGER.info("Sync stage to FM: {}, prCode: {}, prId: {}, stateFm: {}", stage, pr.getPrCode(), pr.getId(), stateFm);
            IntegratedTransactionResponse fmResponse =  shareTransactionAPI.changeStatus(RequestContext.of(cid, uid), pr.getBudgetSpendingId(), stateFm);
        } catch (Exception e) {
            LOGGER.error("Error while syncing stage: {}", e.getMessage());
            throw new BusinessException("Lỗi khi đồng bộ trạng thái: " + e.getMessage());
        }
    }

    private static void clearErpSyncFields(PurchaseOrder po) {
        po.setErpPoCode(null);
        po.setErpPoId(null);
        po.setErpSyncState(null);
        po.setErpSyncMessage(null);
        po.setErpSyncedAt(null);
    }

    private static void copyErpSyncFields(PurchaseOrder from, PurchaseOrder to) {
        to.setErpPoCode(from.getErpPoCode());
        to.setErpPoId(from.getErpPoId());
        to.setErpSyncState(from.getErpSyncState());
        to.setErpSyncMessage(from.getErpSyncMessage());
        to.setErpSyncedAt(from.getErpSyncedAt());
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

    /** Màn hình nguồn hiển thị ở cột "Màn hình" của bảng Tài liệu tham chiếu. */
    private static final String SCREEN_PURCHASE_ORDER = "Khởi tạo đơn mua hàng";
    private static final String SCREEN_SUPPLIER_QUOTATION = "Báo giá nhà cung cấp";
    private static final String REF_TYPE_PURCHASE_ORDER = "purchase_order";
    private static final String REF_TYPE_SUPPLIER_QUOTATION = "SupplierQuotation";

    private static String documentTypeName(String type) {
        if (type == null || type.isBlank()) return null;
        try {
            return MessageContext.getMessage(DocumentTypeEnum.valueOf(type).getValue(), LocaleContextHolder.getLocale());
        } catch (IllegalArgumentException ex) {
            return type;
        }
    }

    /**
     * Toàn bộ tài liệu của một đơn mua hàng, dùng cho Thanh toán NCC bên eOffice.
     * Gồm 2 nguồn: (1) file gắn trực tiếp vào PO (ref_type = purchase_order), không lọc theo state;
     * (2) tài liệu PO tự tham chiếu từ báo giá NCC nguồn (ORG-TASK-001678, Ngân yêu cầu bổ sung
     * 02/12/2026 — TTNCC phải thấy ĐÚNG những gì PO đang hiện ở panel "Tài liệu tham chiếu" của nó).
     * KHÔNG gom theo chuỗi PR/gói thầu/hợp đồng rộng hơn.
     */
    public List<PurchaseOrderDocumentDTO> getAllDocumentByCode(Long cid, String code){

        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByPurchaseOrderCodeAndCompanyId(code, cid);
        if (purchaseOrder == null) return new ArrayList<>() ;

        List<PurchaseOrderDocumentDTO> ownDocs = documentRepository
                .findAllByRef(cid, REF_TYPE_PURCHASE_ORDER, String.valueOf(purchaseOrder.getId()), Constants.ENTITY_ACTIVE)
                .stream().map(doc -> {
                    PurchaseOrderDocumentDTO dto = new PurchaseOrderDocumentDTO();
                    dto.setAttachmentId(doc.getFileId());
                    dto.setAttachmentName(doc.getTitleName());
                    dto.setAttachmentState(doc.getState());
                    dto.setAttachmentType(doc.getRefType());
                    dto.setScreen(SCREEN_PURCHASE_ORDER);
                    dto.setType(doc.getType());
                    dto.setTypeName(documentTypeName(doc.getType()));
                    dto.setUpdateBy(doc.getUpdateBy() != null ? doc.getUpdateBy() : doc.getCreateBy());
                    dto.setCreateDate(doc.getCreateDate());
                    return dto;
                }).toList();

        List<PurchaseOrderDocumentDTO> referenceDocs = getReferenceDocumentByPurchaseOrder(cid, purchaseOrder.getId())
                .stream().<PurchaseOrderDocumentDTO>map(ref -> PurchaseOrderDocumentDTO.builder()
                        .attachmentId(ref.getLastFileId())
                        .attachmentName(ref.getTitleName() != null ? ref.getTitleName() : ref.getName())
                        .attachmentType(REF_TYPE_SUPPLIER_QUOTATION)
                        .screen(ref.getScreen())
                        .type(ref.getType())
                        .typeName(ref.getTypeName())
                        .updateBy(ref.getUpdateBy())
                        .createDate(ref.getCreateDate())
                        .build())
                .toList();

        List<PurchaseOrderDocumentDTO> all = new ArrayList<>(ownDocs);
        all.addAll(referenceDocs);
        return all;
    }

    /**
     * Tài liệu của báo giá NCC là nguồn của đơn mua hàng (ORG-TASK-001678).
     * PO không lưu id báo giá nên suy lại theo (gói mua sắm của PO + NCC của PO), lấy phiên bản báo giá mới nhất.
     * Chỉ áp dụng PO mua sắm lẻ (objectType = UNDER50); trường hợp khác trả rỗng để FE ẩn panel.
     */
    public List<ReferenceDocumentDTO> getReferenceDocumentByPurchaseOrder(Long cid, Long purchaseOrderId) {
        PurchaseOrder po = purchaseOrderRepository.findByIdAndCompanyId(purchaseOrderId, cid).orElse(null);
        if (po == null
                || !"UNDER50".equals(po.getObjectType())
                || StringUtils.isBlank(po.getReferenceItemId())
                || StringUtils.isBlank(po.getVendorCode())) {
            return new ArrayList<>();
        }

        String biddingPackageCode = biddingPackageRepository
                .findByIdAndCompanyId(po.getReferenceItemId(), cid)
                .map(BiddingPackage::getCode)
                .orElse(null);
        if (StringUtils.isBlank(biddingPackageCode)) return new ArrayList<>();

        List<SupplierQuotation> quotations = supplierQuotationRepository
                .findLatestByPackageAndVendor(cid, biddingPackageCode, po.getVendorCode());
        if (quotations.isEmpty()) return new ArrayList<>();

        return documentsByQuotation(cid, quotations.get(0).getId());
    }

    /**
     * Tài liệu của báo giá NCC theo thẳng quotationId — dùng lúc TẠO MỚI PO (chưa có bản ghi
     * purchase_order nào để suy ngược), khi FE đã prefill từ 1 báo giá cụ thể (?fromQuotation=).
     */
    public List<ReferenceDocumentDTO> getReferenceDocumentByQuotation(Long cid, Long quotationId) {
        boolean exists = supplierQuotationRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, quotationId).isPresent();
        if (!exists) return new ArrayList<>();
        return documentsByQuotation(cid, quotationId);
    }

    private List<ReferenceDocumentDTO> documentsByQuotation(Long cid, Long quotationId) {
        return documentRepository
                .findAllByRef(cid, REF_TYPE_SUPPLIER_QUOTATION, String.valueOf(quotationId), Constants.ENTITY_ACTIVE)
                .stream().map(doc -> ReferenceDocumentDTO.builder()
                        .id(doc.getId())
                        .name(doc.getName())
                        .titleName(doc.getTitleName())
                        .screen(SCREEN_SUPPLIER_QUOTATION)
                        .type(doc.getType())
                        .typeName(documentTypeName(doc.getType()))
                        .updateBy(doc.getUpdateBy() != null ? doc.getUpdateBy() : doc.getCreateBy())
                        .createDate(doc.getCreateDate())
                        .approvalFileId(doc.getApprovalFileId())
                        .notes(doc.getNotes())
                        .lastFileId(doc.getFileId())
                        .build())
                .toList();
    }
}
