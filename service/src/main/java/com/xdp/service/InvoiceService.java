package com.xdp.service;

import com.aspose.pdf.operators.Re;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.fm.sdk.api.SharedTransactionAPI;
import com.xdp.fm.sdk.api.SharedTransactionAPI;
import com.xdp.fm.sdk.dto.BudgetTransactionDTO;
import com.xdp.fm.sdk.payload.request.IntegratedTransactionRequest;
import com.xdp.fm.sdk.payload.response.BudgetTransactionResponse;
import com.xdp.fm.sdk.payload.response.IntegratedTransactionResponse;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;

@Service
@Slf4j
@AllArgsConstructor
public class InvoiceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvoiceService.class);
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PurchaseOrderService purchaseOrderService;
    private final FmService fmService;
    private final ExchangeSharedService exchangeSharedService;
    private final UnitSharedService unitSharedService;
    private final WorkflowService workflowService;
    private final SharedTransactionAPI shareTransactionAPI;
    private final MdService mdService;
    private final ApplicationContext applicationContext;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final ProcurementRequestRepo procurementRequestRepo;
    private final PermissionService permissionService;
    private final BiddingPackageRepository biddingPackageRepository;

    private final String SOUCRE = "ebidding-service-v2";
    private final String TYPE = "INV";

    /**
     * Bật/tắt kiểm soát ngân sách (FM) cho hoá đơn: {@code nspace.budget-check.invoice-enabled} (mặc định false — tạm tắt).
     * Tắt thì hoá đơn vẫn lưu + khởi tạo quy trình, không gọi fm-service (check/create/update/changeStatus/cancel).
     * Đọc qua Environment vì class dùng @AllArgsConstructor (không thêm được field @Value).
     */
    private boolean isInvoiceFmEnabled() {
        return Boolean.TRUE.equals(applicationContext.getEnvironment()
                .getProperty("nspace.budget-check.invoice-enabled", Boolean.class, false));
    }

    protected void validIntegration(Long cid, InvoiceDto payload) {

        if (payload.getIssueDate() == null) {
            throw new BusinessException("Ngày chứng từ không được để trống");
        }
        if (payload.getInvoiceItemListDto() == null || payload.getInvoiceItemListDto().isEmpty()) {
            throw new BusinessException("Danh sách HHDV không được để trống");
        }
        for (InvoiceItem item : payload.getInvoiceItemListDto()) {
            if (StringUtils.isEmpty(item.getPurchaseOrderItemCode())) {
                throw new BusinessException("Mã HHDV không được để trống");
            }
            if (item.getItemPrice() == null || item.getItemPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Giá HHDV không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new BusinessException("Số lượng HHDV không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
//            if (StringUtils.isEmpty(item.getFundCode())) {
//                throw new BusinessException("Mã nguồn ngân sách không được để trống");
//            }
            if (StringUtils.isEmpty(item.getRequestUnitCode())) {
                throw new BusinessException("Mã đơn vị yêu cầu không được để trống");
            }
            if (StringUtils.isEmpty(item.getCommitmentItemCode())) {
                throw new BusinessException("Mã khoản mục không được để trống");
            }
            if (StringUtils.isEmpty(item.getCurrencyCode())) {
                throw new BusinessException("Mã tiền tệ không được để trống");
            }
            if (StringUtils.isEmpty(item.getIntegrationKey())) {
                throw new BusinessException("Mã tích hợp không được để trống");
            }
            if (item.getTaxPercent() == null || item.getTaxPercent().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Thuế không được để trống hoặc nhỏ hơn 0");
            }
            if (item.getTaxPercent().compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BusinessException("Thuế không được lớn hơn 100%");
            }
            if (StringUtils.isEmpty(item.getRefTransactionType())) {
                throw new BusinessException("Loại giao dịch tham chiếu không được để trống");
            }
            if (StringUtils.isEmpty(item.getRefDocumentCode())) {
                throw new BusinessException("Mã chứng từ tham chiếu không được để trống");
            }
            if (StringUtils.isEmpty(item.getPoCode())) {
                throw new BusinessException("Mã đơn hàng không được để trống");
            }
            if (StringUtils.isEmpty(item.getInvoiceItemName())) {
                throw new BusinessException("Tên HHDV không được để trống");
            }
            if (item.getItemPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Giá HHDV không được nhỏ hơn 0");
            }


        }
    }

    protected IntegratedTransactionRequest toIntegratedTransactionRequest(Long cid, String uid, InvoiceDto payload, Boolean isThrow) {
        IntegratedTransactionRequest request = new IntegratedTransactionRequest();
        validIntegration(cid, payload);
        request.setName(payload.getInvoiceName());
        request.setSource(SOUCRE);
        request.setDocumentCode(payload.getInvoiceCode());
        request.setTransactionType(TYPE);
        request.setTransactionDate(payload.getIssueDate());
        request.setResponsibleId(uid);
        request.setDescription(null);


        /*//temperary fixed value until there is another way to automatically get configs
        IntegrationConfigDTO config = new IntegrationConfigDTO();
        config.setSourceModule("md-service");
        config.setSourceBusinessObject("orgCode");
        config.setTargetModule("fm-service");
        config.setTargetBusinessObject("fundCenterCode");
        List<IntegrationConfigDTO> configRequests = List.of(config);
        //set config to request
        request.setIntegrationConfigDTOs(configRequests);*/

        List<BudgetTransactionDTO> budgetTransactions = new ArrayList<>();
        List<UnitInfo> unitInfos = unitSharedService.getUnitIsCurrency(cid);
        String baseCurrencyCode = unitInfos.stream()
                .filter(UnitInfo::isBase)
                .map(UnitInfo::getCode)
                .findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn vị tiền tệ cơ sở"));

        for (InvoiceItem item : payload.getInvoiceItemListDto()) {
            BudgetTransactionDTO budgetTransaction = new BudgetTransactionDTO();
            budgetTransaction.setFundCode(item.getFundCode());
            Map<String, Object> conversionField = new HashMap<>();
            conversionField.put("orgCode", item.getRequestUnitCode());
            budgetTransaction.setConversionField(conversionField);
            budgetTransaction.setFundCenterCode(null);
            budgetTransaction.setCommitmentItemCode(item.getCommitmentItemCode());
            budgetTransaction.setRefTransactionType(item.getRefTransactionType());
            budgetTransaction.setRefDocumentCode(item.getRefDocumentCode());
            String currencyCode = item.getCurrencyCode() != null ? item.getCurrencyCode() : payload.getCurrencyCode();
            BigDecimal beforeTaxAmount = item.getItemPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal exchangeBeforeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    beforeTaxAmount, payload.getIssueDate(), false);
            BigDecimal taxAmount = item.getTaxPercent().multiply(beforeTaxAmount).divide(BigDecimal.valueOf(100));
            BigDecimal exchangeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    taxAmount, payload.getIssueDate(), false);
            BigDecimal exchangeAmount = exchangeBeforeTaxAmount.add(exchangeTaxAmount);
            budgetTransaction.setAmount(exchangeAmount);
            budgetTransaction.setAmountBeforeTax(beforeTaxAmount);
            budgetTransaction.setTaxRate(item.getTaxPercent());
            budgetTransaction.setDescription(payload.getNote());
            budgetTransaction.setUnit(baseCurrencyCode);
            budgetTransaction.setIntegrationKey(item.getIntegrationKey());
            budgetTransactions.add(budgetTransaction);
        }

        //set budgetTransaction to request
        request.setBudgetTransactionDTOs(budgetTransactions);

        return request;
    }

    public BudgetTransactionResponse checkIntegration(Long cid, String uid, InvoiceDto payload) {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        long count = invoiceRepository.countByCompanyId(cid) + 1;
        String invCode = String.format("IV-%d-%04d", currentYear, count);
        payload.setInvoiceCode(invCode);
        PurchaseOrderDTO purchaseOrderDTO = purchaseOrderService.getDetailByCode(payload.getPurchaseOrderCode(), cid);
        if (purchaseOrderDTO == null) {
            throw new ResourceNotFoundException("Purchase Order not found with code: " + payload.getPurchaseOrderCode());
        }
        // Hàng PO tạo mới chưa có requestUnitCode/commitmentItemCode (PO.create không điền) → bổ sung theo YCMS/header PO
        purchaseOrderService.fillMissingItemFieldsFromPr(cid, purchaseOrderDTO);
        Map<String, PurchaseOrderItem> purchaseOrderItemMap = new HashMap<>();
        if (purchaseOrderDTO.getPurchaseOrderItemList() != null) {
            for (PurchaseOrderItem item : purchaseOrderDTO.getPurchaseOrderItemList()) {
                purchaseOrderItemMap.put(item.getPurchaseOrderItemCode(), item);
            }
        }
        payload.getInvoiceItemListDto().forEach(item -> {
            PurchaseOrderItem purchaseOrderItem = purchaseOrderItemMap.get(item.getPurchaseOrderItemCode());
            if (purchaseOrderItem == null) {
                throw new BusinessException("Không tìm thấy HHDV tương ứng với mã: " + item.getIntegrationKey());
            }
            item.setRequestUnitCode(purchaseOrderItem.getRequestUnitCode());
            item.setFundCode(purchaseOrderItem.getFundCode());
            item.setCurrencyCode(purchaseOrderItem.getCurrencyCode());
            item.setPoCode(purchaseOrderDTO.getPurchaseOrderCode());
            item.setCommitmentItemCode(purchaseOrderItem.getCommitmentItemCode());
            item.setRefTransactionType("PO");
            item.setRefDocumentCode(purchaseOrderDTO.getPurchaseOrderCode());
            item.setIntegrationKey(payload.getInvoiceCode() + "_" + item.getPurchaseOrderItemCode());
        });

        if (!isInvoiceFmEnabled()) {
            // FM tắt: trả kết quả "hợp lệ" rỗng để FE (BillDetail.checkIntegration) cho lưu tiếp
            return BudgetTransactionResponse.builder()
                    .validDTOs(new ArrayList<>()).warningDTOs(new ArrayList<>()).errorDTOs(new ArrayList<>())
                    .countValid(0).countWarning(0).countError(0)
                    .ignored(true)
                    .build();
        }
        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid, payload, false);
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);

    }

    public BudgetTransactionResponse checkValidIntegration(Long cid, String uid, IntegratedTransactionRequest integratedTransactionRequest) {
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    protected long getInvoiceCount(Long companyId) {
        return invoiceRepository.countByCompanyIdIncludeDeleted(companyId);
    }


    public InvoiceDto create(InvoiceDto payload, String userId, Long companyId) throws Exception {
        // Lấy count trước khi bắt đầu transaction chính
        long count = getInvoiceCount(companyId) + 1;

        // Bắt đầu transaction chính
        return createInvoiceWithTransaction(payload, userId, companyId, count);
    }


    @Transactional
    public InvoiceDto createInvoiceWithTransaction(InvoiceDto payload, String userId, Long companyId, long count) throws Exception {

        Invoice invoice = new Invoice();

        try {
            Calendar calendar = Calendar.getInstance();
            int currentYear = calendar.get(Calendar.YEAR);
            String invCode = String.format("IV-%d-%04d", currentYear, count);
            payload.setInvoiceCode(invCode);
            boolean exists = invoiceRepository.existsByInvoiceCodeAndCompanyId(payload.getInvoiceCode(), companyId);
            if (exists) {
                throw new Exception("Invoice Code already exists");
            }
            PurchaseOrderDTO purchaseOrderDTO = purchaseOrderService.getDetailByCode(payload.getPurchaseOrderCode(), companyId);
            if (purchaseOrderDTO == null) {
                throw new ResourceNotFoundException("Purchase Order not found with code: " + payload.getPurchaseOrderCode());
            }
            purchaseOrderService.fillMissingItemFieldsFromPr(companyId, purchaseOrderDTO);
            Map<String, PurchaseOrderItem> purchaseOrderItemMap = new HashMap<>();
            if (purchaseOrderDTO.getPurchaseOrderItemList() != null) {
                for (PurchaseOrderItem item : purchaseOrderDTO.getPurchaseOrderItemList()) {
                    purchaseOrderItemMap.put(item.getPurchaseOrderItemCode(), item);
                }
            }

            payload.getInvoiceItemListDto().forEach(item -> {
                PurchaseOrderItem purchaseOrderItem = purchaseOrderItemMap.get(item.getPurchaseOrderItemCode());
                if (purchaseOrderItem == null) {
                    throw new BusinessException("Không tìm thấy HHDV tương ứng với mã: " + item.getIntegrationKey());
                }
                item.setCommitmentItemCode(purchaseOrderItem.getCommitmentItemCode());
                item.setRequestUnitCode(purchaseOrderItem.getRequestUnitCode());
                item.setFundCode(purchaseOrderItem.getFundCode());
                item.setCurrencyCode(purchaseOrderItem.getCurrencyCode());
                item.setPoCode(purchaseOrderDTO.getPurchaseOrderCode());
                item.setRefTransactionType("PO");
                item.setRefDocumentCode(purchaseOrderDTO.getPurchaseOrderCode());
                item.setIntegrationKey(payload.getInvoiceCode() + "_" + item.getPurchaseOrderItemCode());
            });

            invoice = MapperUtils.map(payload, invoice);



            invoice.setStatus(Constants.ENTITY_ACTIVE);
            invoice.setCreateBy(userId);
            invoice.setCompanyId(companyId);
            invoice.setUpdateBy(userId);
            invoice = invoiceRepository.save(invoice);


            List<InvoiceItem> listInvoiceItem = new ArrayList<>();

            Long invoiceId = invoice.getId();
            for( InvoiceItem item : payload.getInvoiceItemListDto()) {
                var invoiceItem = new InvoiceItem();
                MapperUtils.map(item, invoiceItem);
                invoiceItem.setInvoiceId(invoiceId);
                invoiceItem.setCreateBy(userId);
                invoiceItem.setUpdateBy(userId);
                invoiceItem.setCompanyId(companyId);
                invoiceItem.setStatus(Constants.ENTITY_ACTIVE);
                listInvoiceItem.add(invoiceItem);
            }
            listInvoiceItem = invoiceItemRepository.saveAll(listInvoiceItem);

            if (!isInvoiceFmEnabled()) {
                // FM tắt: không giữ ngân sách, chỉ khởi tạo quy trình phê duyệt.
                // create() gọi thẳng method này (không qua proxy) nên @Transactional không rollback → tự xoá khi lỗi.
                try {
                    startInvoiceWorkflow(companyId, userId, invoice);
                } catch (Exception e) {
                    invoiceItemRepository.deleteAll(listInvoiceItem);
                    invoiceRepository.delete(invoice);
                    LOGGER.error("Invoice {} deleted: khởi tạo quy trình lỗi: {}", invoice.getId(), e.getMessage());
                    throw new BusinessException("Không thể tạo hoá đơn: lỗi khởi tạo quy trình phê duyệt: {}", e.getMessage());
                }
                return invoice.toDto(invoice, listInvoiceItem);
            }

            // ========== TÍCH HỢP FM ==========
            Long budgetSpendingId = null; // Dùng để cancel nếu cần
            try {
                IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(companyId, userId,
                        payload, false);
                BudgetTransactionResponse valid = checkValidIntegration(companyId, userId, integratedTransactionRequest);
                if (valid == null || valid.getCountError() > 0) {
                    throw new BusinessException(
                            "Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
                }

                IntegratedTransactionResponse fmResponse = shareTransactionAPI.create(RequestContext.of(companyId, userId),
                        integratedTransactionRequest);

                // Kiểm tra kết quả FM chặt chẽ
                if (fmResponse == null || fmResponse.getBudgetTransactionDTOs() == null
                        || fmResponse.getBudgetSpendingDTO() == null
                        || fmResponse.getBudgetSpendingDTO().getId() == null) {
                    throw new BusinessException(
                            "Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getFundCode());
                }

                budgetSpendingId = fmResponse.getBudgetSpendingDTO().getId();
                invoice.setBudgetSpendingId(budgetSpendingId);
                invoice = invoiceRepository.save(invoice);

                Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
                for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                    budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
                }

                listInvoiceItem.forEach(item -> {
                    BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
                    if (budgetTransaction != null) {
                        item.setBudgetTransactionId(budgetTransaction.getId());
                    } else {
                        throw new BusinessException(
                                "Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
                    }
                });
                listInvoiceItem = invoiceItemRepository.saveAll(listInvoiceItem);

                startInvoiceWorkflow(companyId, userId, invoice);

                return invoice.toDto(invoice, listInvoiceItem);

            } catch (Exception e) {
                // Nếu FM đã tạo thành công (có budgetSpendingId) thì hủy giao dịch
                if (budgetSpendingId != null) {
                    shareTransactionAPI.delete(RequestContext.of(companyId, userId), budgetSpendingId);
                }

                // Xóa invoice tạm nếu đã lưu
                if (invoice.getId() != null) {
                    invoiceRepository.delete(invoice);
                    LOGGER.error("Invoice with id {} was deleted due to error during creation: {}", invoice.getId(),
                            e.getMessage());
                }

                LOGGER.error("Error creating invoice: {}", e.getMessage());
                throw new BusinessException("Không thể hoá đơn, vui lòng kiểm tra lại dữ liệu: {}", e.getMessage());
            }

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Unexpected error creating invoice", e);
            throw new BusinessException("Không thể tạo hoá đơn, vui lòng kiểm tra lại dữ liệu: {}", e.getMessage());
        }
    }

    private void startInvoiceWorkflow(Long companyId, String userId, Invoice invoice) {
        VendorDto vendor = mdService.getVendorById(companyId, invoice.getVendorId());
        String title = vendor != null && vendor.getFormalName() != null ? vendor.getFormalName() : invoice.getInvoiceCode();
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                Invoice.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(invoice).getMap());
        workflowService.startRequest(RequestContext.of(companyId, userId), invoice.getId(), entityName,
                entityName, title, variables);
    }

    public InvoiceDto getDetail(Long id, Long companyId) {
        Invoice entity = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));

        List<InvoiceItem> listItem = invoiceItemRepository.findAllByInvoiceId(entity.getId());
//        sendCallApiQLDAEventToKafka(entity.getCompanyId(), entity);
        InvoiceDto invoiceDto = entity.toDto(entity, listItem);
        invoiceDto.buildConfigWorkflow();
        return invoiceDto;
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
                        "amount", "amountBeforeTax", "taxRate", "commitmentItemCode", "unit", "integrationKey", "conversionField", "description"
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
        if (!deleteTransactionIds.isEmpty()) {
            request.setDeleteIds(deleteTransactionIds);
        }
        return request;
    }

    public IntegratedTransactionResponse cancelIntegration(Long cid, String uid, Long id) {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Invoice not found with id: " + id)
        );

        if (invoice.getBudgetSpendingId() == null) {
            throw new BusinessException("Hoá đơn này không có ngân sách tương ứng, không thể hủy tích hợp");
        }

        // Sử dụng cancelBy thay vì cancel theo ID
        IntegratedTransactionResponse fmResponse = shareTransactionAPI.cancelBy(RequestContext.of(cid, uid), SOUCRE, invoice.getInvoiceCode());
        if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
            throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã hoá đơn: " + invoice.getInvoiceCode());
        }

        invoice.setState(CommonState.CANCELED.getCode());
        invoice.setUpdateBy(uid);
        invoice.setModifiedDate(Instant.now());
        invoiceRepository.save(invoice);

        return fmResponse;
    }

    public String update(InvoiceDto payload, String userId, Long companyId) {
        var invoice = invoiceRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Invoice not found with id: " + payload.getId())
        );
        // Kiểm tra xem biddingPackageId đã tồn tại chưa (trừ chính nó ra)
        if (payload.getInvoiceCode() != null) {
            boolean exists = invoiceRepository.existsByInvoiceCodeAndIdNot(
                    payload.getInvoiceCode(), payload.getId());
            if (exists) {
                throw new RuntimeException("Invoice code already exists: " + payload.getInvoiceCode());
            }
        }
        PurchaseOrderDTO purchaseOrderDTO = purchaseOrderService.getDetailByCode(payload.getPurchaseOrderCode(), companyId);
        if (purchaseOrderDTO == null) {
            throw new ResourceNotFoundException("Purchase Order not found with code: " + payload.getPurchaseOrderCode());
        }
        purchaseOrderService.fillMissingItemFieldsFromPr(companyId, purchaseOrderDTO);
        Map<String, PurchaseOrderItem> purchaseOrderItemMap = new HashMap<>();
        if (purchaseOrderDTO.getPurchaseOrderItemList() != null) {
            for (PurchaseOrderItem item : purchaseOrderDTO.getPurchaseOrderItemList()) {
                purchaseOrderItemMap.put(item.getPurchaseOrderItemCode(), item);
            }
        }

        payload.getInvoiceItemListDto().forEach(item -> {
            PurchaseOrderItem purchaseOrderItem = purchaseOrderItemMap.get(item.getPurchaseOrderItemCode());
            if (purchaseOrderItem == null) {
                throw new BusinessException("Không tìm thấy HHDV tương ứng với mã: " + item.getIntegrationKey());
            }
            item.setCommitmentItemCode(purchaseOrderItem.getCommitmentItemCode());
            item.setRequestUnitCode(purchaseOrderItem.getRequestUnitCode());
            item.setFundCode(purchaseOrderItem.getFundCode());
            item.setCurrencyCode(purchaseOrderItem.getCurrencyCode());
            item.setPoCode(purchaseOrderDTO.getPurchaseOrderCode());
            item.setRefTransactionType("PO");
            item.setRefDocumentCode(purchaseOrderDTO.getPurchaseOrderCode());
            item.setIntegrationKey(payload.getInvoiceCode() + "_" + item.getPurchaseOrderItemCode());
        });

        // FM tắt hoặc hoá đơn chưa có giao dịch ngân sách (tạo lúc FM tắt) → không gọi fm-service
        boolean fmIntegrated = isInvoiceFmEnabled() && invoice.getBudgetSpendingId() != null;
        Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
        if (fmIntegrated) {
            IntegratedTransactionResponse currentRequest = shareTransactionAPI.getById(RequestContext.of(companyId, userId), invoice.getBudgetSpendingId());
            if (currentRequest == null || currentRequest.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã hóa đơn: " + payload.getInvoiceCode());
            }
            IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(companyId, userId, payload, false);
            integratedTransactionRequest = bindFromResToReq(currentRequest, integratedTransactionRequest);
            BudgetTransactionResponse valid = checkValidIntegration(companyId, userId, integratedTransactionRequest);
            if (valid == null || valid.getCountError() > 0) {
                throw new BusinessException("Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
            }
            IntegratedTransactionResponse fmResponse = shareTransactionAPI.update(RequestContext.of(companyId, userId), invoice.getBudgetSpendingId(), integratedTransactionRequest);
            if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã hoá đơn: " + payload.getInvoiceCode());
            } else {
                invoice.setBudgetSpendingId(fmResponse.getBudgetSpendingDTO().getId());
            }
            if (fmResponse.getBudgetTransactionDTOs() != null) {
                for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                    budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
                }
            }
        }

        MapperUtils.mapIgnoreNull(payload, invoice);
        invoice.setUpdateBy(userId);

        invoiceRepository.save(invoice);

        var listItemOld = invoiceItemRepository.findAllByInvoiceId(invoice.getId());
        var listInvoiceItem = payload.getInvoiceItemListDto();

        List<InvoiceItem> listItemNew = new ArrayList<>();

        listItemOld.forEach(item -> {
            var found = listInvoiceItem.stream()
                    .anyMatch(i -> i.getId() != null && i.getId().equals(item.getId()));  // Kiểm tra null trước khi so sánh
            if (!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                invoiceItemRepository.save(item);
            }
        });

        listInvoiceItem.forEach(item -> {
            BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(item.getIntegrationKey());
            if (budgetTransaction != null) {
                item.setBudgetTransactionId(budgetTransaction.getId());
            } else if (fmIntegrated) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã HHDV: " + item.getIntegrationKey());
            }
            if (item.getId() == null) {
                item.setInvoiceId(invoice.getId());
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);

                listItemNew.add(item);
            } else {
                var iItem = invoiceItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Invoice Item not found with id: " + item.getId())
                );
                iItem.setInvoiceItemName(item.getInvoiceItemName());
                iItem.setUnitOfMeasurement(item.getUnitOfMeasurement());
                iItem.setQuantity(item.getQuantity());
                iItem.setItemPrice(item.getItemPrice());
                iItem.setTaxPercent(item.getTaxPercent());
                iItem.setTotalAmount(item.getTotalAmount());
                iItem.setUpdateBy(userId);
                invoiceItemRepository.save(iItem);
            }
        });

        invoiceItemRepository.saveAll(listItemNew);
        return "Success";

    }

    public String delete(Long id) {
        var pr = invoiceRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        pr.setStatus(Constants.ENTITY_INACTIVE);
        invoiceRepository.save(pr);

        var listItem = invoiceItemRepository.findAllByInvoiceId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            invoiceItemRepository.save(item);
        });

        return "Success";
    }

    public Page<Invoice> search(InvoiceSearchDto searchDto, Long cid, String uid, Pageable pageable) throws ParseException {
//        var planCode = searchDto.getPlanCode() == null ? "#" : searchDto.getPlanCode();
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();
        var contractId = !searchDto.getContractId().isEmpty() ? searchDto.getContractId() : null;
        var createdByIds = !searchDto.getCreatedByIds().isEmpty() ? searchDto.getCreatedByIds() : null;
        var purchaseRequisitionId = !searchDto.getPurchaseRequisitionId().isEmpty() ? searchDto.getPurchaseRequisitionId() : null;
        var currencyCode = !searchDto.getCurrencyCode().isEmpty() ? searchDto.getCurrencyCode() : null;
        var vendorId = !searchDto.getVendorId().isEmpty() ? searchDto.getVendorId() : null;
        var state = !searchDto.getState().isEmpty() ? searchDto.getState() : null;
//        from date of creating pr
        Instant fromDate = null;
//        to date of creating pr
        Instant toDate = null;
        if (searchDto.getFromDate() != null) {
            fromDate = DateFormatter.formatDate(searchDto.getFromDate());
        }
        if (searchDto.getToDate() != null) {
            toDate = DateFormatter.formatDate(searchDto.getToDate());
        }
        Instant fromDueDate = null;
//        to date of creating pr
        Instant toDueDate = null;
        if (searchDto.getFromDueDate() != null) {
            fromDueDate = DateFormatter.formatDate(searchDto.getFromDueDate());
        }
        if (searchDto.getToDueDate() != null) {
            toDueDate = DateFormatter.formatDate(searchDto.getToDueDate());
        }


        PermissionResultDto perm = permissionService.checkPermission(cid, uid, Invoice.class.getSimpleName());
        List<String> procurementRequestIds = Collections.emptyList();
        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()) {
             procurementRequestIds = purchaseOrderRepository.findPurchaseOrderCodesByBiddingPackageCodes(cid, perm.getBiddingPackages());
        }
        if (procurementRequestIds == null) {
            procurementRequestIds = Collections.emptyList();
        }
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(searchDto.getShoppingSectorIds());
        return invoiceRepository.search(cid, search,
                fromDate, 1, toDate, 1,
                fromDueDate,toDueDate, contractId,
                createdByIds,
                purchaseRequisitionId, currencyCode, vendorId, state,
                sector.flag(), sector.ids(),
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),procurementRequestIds,
                pageable);
    }

    public List<Invoice> getAll(Long cid) {
        return invoiceRepository.findAllByCompanyId(cid);
    }

    public List<Invoice> findAllByVendorId(String vendorId, Long companyId, String uid) {
        PermissionResultDto perm = permissionService.checkPermission(companyId, uid, Invoice.class.getSimpleName());
        List<String> procurementRequestIds = Collections.emptyList();
        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()) {
            procurementRequestIds = purchaseOrderRepository.findPurchaseOrderCodesByBiddingPackageCodes(companyId, perm.getBiddingPackages());
        }
        if (procurementRequestIds == null) {
            procurementRequestIds = Collections.emptyList();
        }
//        return invoiceRepository.findAllByVendorIdAndCompanyId(vendorId, companyId);
        return invoiceRepository.findAllByVendorIdAndCompanyIdAndState(companyId,vendorId,  "APPROVED", perm.getAllowItems(), perm.getFull(), perm.getFollow(), procurementRequestIds);
    }

//    public Page<Invoice> filter(Long companyId, String userId, String query, List<String> contractId, List<String> purchaseRequisitionId,
//                                               List<String> currencyCode, List<String> vendorId, String from, String to,
//                                               Pageable pageable) throws ParseException {
////        from date of creating pr
//        Instant fromDate = null;

    ////        to date of creating pr
//        Instant toDate = null;
//
//        if (StringUtils.isEmpty(query)) {
//            query = "#";
//        }
//        if (vendorId == null || vendorId.isEmpty()) {
//            vendorId = null;
//        }
//        if (purchaseRequisitionId == null || purchaseRequisitionId.isEmpty()) {
//            purchaseRequisitionId = null;
//        }
//        if (currencyCode == null || currencyCode.isEmpty()) {
//            currencyCode = null;
//        }
//
//        if (from != null) {
//            fromDate = DateFormatter.formatDate(from);
//        }
//        if (to != null) {
//            toDate = DateFormatter.formatDate(to);
//        }
//
//
//        Page<Invoice> pageInvoice = invoiceRepository.filter(companyId, query,
//                fromDate, toDate, contractId, purchaseRequisitionId, currencyCode, vendorId,
//                pageable);
//
//        List<Invoice> dtos = MapperUtils.map(pageInvoice.getContent(), Invoice.class);
//        return new PageImpl<>(dtos, pageable, pageInvoice.getTotalElements());
//    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.PENDING.getCode(), req); //
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.REJECT.getCode(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.APPROVED.getCode(), req); // 3 phê duyệt
    }

    public void syncCompleted(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.COMPLTED.getCode(), req); // 3 phê duyệt
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.INIT.getCode(), req); // 3 phê duyệt
    }


    public void synCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.CANCELED.getCode(), req); // 3 phê duyệt
    }

    @Transactional
    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        Invoice invoice = invoiceRepository.findByCompanyIdAndStatusAndId(cid, ACTIVE_STATUS, Long.parseLong(req.get("rootId").toString())).orElse(new Invoice());
        if (invoice.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        invoice.setState(stage);
        invoiceRepository.save(invoice);

        // FM tắt hoặc hoá đơn không có giao dịch ngân sách → chỉ đổi trạng thái (vẫn đẩy QLDA khi duyệt)
        if (!isInvoiceFmEnabled() || invoice.getBudgetSpendingId() == null) {
            if (ProcurementRequestStateEnum.APPROVED.getValue().equals(stage)) {
                sendCallApiQLDAEventToKafka(invoice.getCompanyId(), invoice);
            }
            return;
        }

        Integer stateFm = null;
        if (ProcurementRequestStateEnum.PENDING.getValue().equals(stage) ||
                CommonState.AWAITING_APPROVAL.getCode().equals(stage)) {
            stateFm = 2; // 2 chờ phê duyệt
        } else if (ProcurementRequestStateEnum.APPROVED.getValue().equals(stage)) {
            sendCallApiQLDAEventToKafka(invoice.getCompanyId(), invoice);
            stateFm = 1; // 1 đã phê duyệt
        } else if (ProcurementRequestStateEnum.COMPLETED.getValue().equals(stage)) {
            stateFm = 1; // 1 hoàn thành
        } else if (ProcurementRequestStateEnum.CANCELED.getValue().equals(stage)) {
            stateFm = 3; // 3 từ chối
            cancelIntegration(cid, uid, invoice.getId());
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
            LOGGER.info("Sync stage to FM: {}, prCode: {}, prId: {}, stateFm: {}", stage, invoice.getInvoiceCode(), invoice.getId(), stateFm);
            IntegratedTransactionResponse fmResponse =  shareTransactionAPI.changeStatus(RequestContext.of(cid, uid), invoice.getBudgetSpendingId(), stateFm);
        } catch (Exception e) {
            LOGGER.error("Error while syncing stage: {}", e.getMessage());
            throw new BusinessException("Lỗi khi đồng bộ trạng thái: " + e.getMessage());
        }
    }

    private void sendCallApiQLDAEventToKafka(Long companyId,
                                             Invoice invoice) {

        try {
            EventRequest<Map<String, Object>> eventRequest = new EventRequest<>();
            Map<String, Object> payload = new HashMap<>();
            ObjectMapper objectMapper = new ObjectMapper();
            Map vendorInfo = objectMapper.convertValue(invoice, Map.class);
            payload.put("action", "sync");
            payload.put("data", vendorInfo);
            payload.put("event", "invoice-created");
            payload.put("uid", invoice.getCreateBy() != null ? invoice.getCreateBy() : "system");
            payload.put("entity", "invoice");
            eventRequest.setPayload(payload);
            eventRequest.setCompanyId(companyId);
            eventRequest.setEvent("sync-data");
            StaticContextAccessor.getBean(EventPublish.class).publish("ebidding-service-v2", companyId, eventRequest);

            log.info("--------> eventRequest: {}", eventRequest);
            log.info("Invoice event sent to Kafka successfully for invoice: {}", invoice.getId());
        } catch (Exception ignored) {
        }

    }

    public void sendApiCallQLDA(Long cid, Map<String, Object> data){
        Long id = getAsType(data, "id", Long.class);
        String vendorId = getAsType(data, "vendorId", String.class);

        CompletableFuture<Long> getVendorId = applicationContext.getBean(InvoiceService.class)
                .getVendorById(cid, vendorId, mdService);
        CompletableFuture<List<InvoiceItem>> getInvoiceItem = applicationContext.getBean(InvoiceService.class)
                .getLisInvoiceItem(id, invoiceItemRepository);

        // Chờ tất cả công việc hoàn thành
        CompletableFuture.allOf(
                getVendorId, getInvoiceItem
        ).join();

        // Lấy kết quả
        Long vId = getVendorId.join();
        List<InvoiceItem> invoiceItemList = getInvoiceItem.join();

        log.info("vId {} ", vId);

        List<String> prCodes = invoiceItemList.stream()
                .map(InvoiceItem::getPrCode)
                .filter(Objects::nonNull)
                .toList();

        if (prCodes.isEmpty()) return;

        log.info("prCodes {} ", prCodes);

        Map<String, List<InvoiceItem>> groupedInvoiceItemByPrCode = invoiceItemList.stream()
                .collect(Collectors.groupingBy(InvoiceItem::getPrCode));

        List<ProcurementRequest> procurementRequests = procurementRequestRepo
                .findByCompanyIdAndPrCodeIn(cid, prCodes);

        if (procurementRequests.isEmpty()) return;

        groupedInvoiceItemByPrCode.forEach((prCode, list) -> procurementRequests
                .stream().filter(procurementRequest1 -> procurementRequest1.getPrCode().equals(prCode))
                .findFirst().ifPresent(procurementRequest ->{
                    List<InvoiceItemListDto> arr = list.stream().map(invoiceItem -> {
                        InvoiceItemListDto dto = new InvoiceItemListDto();
                        dto.setPurchaseOrderItemCode(invoiceItem.getPurchaseOrderItemCode());
                        dto.setName(invoiceItem.getInvoiceItemName());
                        dto.setQuantity(invoiceItem.getQuantity());
                        dto.setItemPrice(invoiceItem.getItemPrice());
                        dto.setTaxPercent(invoiceItem.getTaxPercent());
                        dto.setUnit(invoiceItem.getUnitOfMeasurement());
                        dto.setRefId(invoiceItem.getRefId());
                        log.info("------> refId {} ", invoiceItem.getRefId());
                        return dto;
                    })
                            .toList();
                    mdService.createProjectInvoice(cid, procurementRequest.getProjectId(),
                            procurementRequest.getVersionId(), vId, arr, data);
                    mdService.createProjectInvoiceCourse(cid, procurementRequest.getProjectId(),
                            procurementRequest.getVersionId(), vId, arr, data);
                    mdService.createProjectSaleService(cid, procurementRequest.getProjectId(),
                            procurementRequest.getVersionId(), vId, arr, data);
        }));

    }

    @SuppressWarnings("unchecked")
    public static <T> T getAsType(Map<String, Object> map, String key, Class<T> type) {
        Object value = map.get(key);
        if (type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected CompletableFuture<Long> getVendorById(Long cid, String id, MdService service) {
        Long newId = 0L;
        if (id != null && !id.isEmpty()) {
            try {
                VendorDto vendorDto = service.getVendorById(cid, id);
                if (vendorDto != null && vendorDto.getNewId() != null) {
                    newId = vendorDto.getNewId();
                }
            } catch (Exception e) {
                log.info("find vendor error with message {} ", e.getMessage());
            }
        }
        return CompletableFuture.completedFuture(newId);
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected CompletableFuture<List<InvoiceItem>> getLisInvoiceItem(Long id, InvoiceItemRepository repo) {
        List<InvoiceItem> arr = new ArrayList<>();
        if (id != null) {
            try {
                arr = repo.findAllByInvoiceId(id);
            } catch (Exception e) {
                log.info("find all invoice item error with message {} ", e.getMessage());
            }
        }
        return CompletableFuture.completedFuture(arr);
    }
}
