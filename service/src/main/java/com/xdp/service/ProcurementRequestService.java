package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.SingleEventSentByTemplateCommand;
import com.xdp.dto.*;
import com.xdp.fm.sdk.api.SharedTransactionAPI;
import com.xdp.fm.sdk.dto.BudgetTransactionDTO;
import com.xdp.fm.sdk.payload.request.IntegratedTransactionRequest;
import com.xdp.fm.sdk.payload.response.BudgetTransactionResponse;
import com.xdp.fm.sdk.payload.response.IntegratedTransactionResponse;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.exceptions.EntityNotFoundException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.DateUtil;
import com.xdp.lib.utils.EntityCloneUtils;
import com.xdp.lib.utils.MapUtils;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.md.sdk.dto.UnitInfo;
import com.xdp.md.sdk.shared.ExchangeSharedService;
import com.xdp.md.sdk.shared.OrgSharedService;
import com.xdp.md.sdk.shared.UnitSharedService;
import com.xdp.model.*;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.*;
import com.xdp.utils.*;
import com.xdp.utils.constant.Constants;
import com.xdp.service.erp.ProcurementRequestScmApprovedEvent;
import com.xdp.service.erp.ProcurementRequestScmSyncService;
import org.springframework.context.ApplicationEventPublisher;
import com.xdp.utils.enums.EventActionEnum;
import com.xdp.utils.enums.EventCodeEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import com.xdp.utils.enums.ProcurementRequestUsageStateEnum;
import com.xdp.utils.excel_helper.ExcelProcurementRequestUtils;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.xdp.utils.constant.Constants.*;

@Service
@Slf4j
@AllArgsConstructor
public class ProcurementRequestService {
    private final ProcurementRequestRepo repo;
    private final ProcurementRequestItemRepo itemRepo;
    private final WorkflowService workflowService;
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final EbiddingMdShareService ebiddingMdShareService;
    private final HcmService hcmService;
    private final EventService eventService;
    private final ProcurementRequestTaskRepo procurementRequestTaskRepo;
    private final ExchangeSharedService exchangeSharedService;
    private final UnitSharedService unitSharedService;
    private final SharedTransactionAPI shareTransactionAPI;
    private final MdService mdService;
    private final ItemCatalogV2Service itemCatalogV2;
    private final PermissionService permissionService;
    private final BpcMdService bpcMdService;
    private final OrgSharedService orgSharedService;

    // khai báo fmService
    private final FmService fmService;
    private final FmGateService fmGateService;

    // Tích hợp PO-GR: YCMS đã duyệt được đồng bộ sang PR của scm-po
    private final ProcurementRequestScmSyncService scmSyncService;
    private final ApplicationEventPublisher eventPublisher;

    private final String SOUCRE = "ebidding-service-v2";
    private final String TYPE = "PR";

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcurementRequestService.class);

    public void valid(Long cid, String uid, ProcurementRequestDto payload) {
        if (payload.getOrderTypeId() == null) {
            throw new BusinessException("Loại yêu cầu mua sắm không được để trống");
        }

        if (payload.getListProcurementRequestItem().isEmpty()) {
            throw new BusinessException("Danh sách yêu cầu mua sắm không được để trống");
        }

        List<Long> orgIds = payload.getListProcurementRequestItem().stream()
                .map(ProcurementRequestItemDto::getOrgId)
                .filter(Objects::nonNull)
                .toList();
        List<Map<String, Object>> orgDtoList = orgSharedService.getOrgByIds(cid, uid, orgIds, ACTIVE_STATUS);
        Map<Long, Map<String, Object>> orgMap = orgDtoList.stream()
                .collect(Collectors.toMap(
                        orgDto -> Long.parseLong(orgDto.get("id").toString()),
                        orgDto -> orgDto
                ));

        for (ProcurementRequestItemDto item : payload.getListProcurementRequestItem()){
            if (item.getOrgId() == null) {
                throw new BusinessException("Phòng ban không được để trống");
            }
            Map<String, Object> orgDto = orgMap.get(item.getOrgId());
            if (orgDto == null) {
                throw new BusinessException("Phòng ban không tồn tại hoặc không hoạt động");
            }
            String orgCode = orgDto.get("code").toString();
            item.setOrgCode(orgCode);
        }
        // else if
        // (!payload.getPrType().equals(ProcurementRequestEnum.Normal.getValue())
        // && !payload.getPrType().equals(ProcurementRequestEnum.Bidding.getValue())
        // && !payload.getPrType().equals(ProcurementRequestEnum.Special.getValue())) {
        // throw new BusinessException("Loại yêu cầu mua sắm không hợp lệ");
        // }
        // if (payload.getCurrencyCode() == null) {
        // throw new BusinessException("Loại tiền tệ không được để trống");
        // }
    }

    protected void validIntegration(Long cid, ProcurementRequestDto payload) {
        if (payload.getRequestUnitCode() == null) {
            throw new BusinessException("Đơn vị yêu cầu không được để trống");
        }
//        if (payload.getFundCode() == null) {
//            throw new BusinessException("Mã nguồn vốn không được để trống");
//        }
        if (payload.getPrName() == null || payload.getPrName().isEmpty()) {
            throw new BusinessException("Tên yêu cầu mua sắm không được để trống");
        }
        if (payload.getExpectTransactionDate() == null) {
            throw new BusinessException("Ngày giao dịch dự kiến không được để trống");
        }
        if (payload.getListProcurementRequestItem() == null || payload.getListProcurementRequestItem().isEmpty()) {
            throw new BusinessException("Danh sách yêu cầu mua sắm không được để trống");
        }
        for (ProcurementRequestItemDto item : payload.getListProcurementRequestItem()) {
            if (item.getItemCode() == null || item.getItemCode().isEmpty()) {
                throw new BusinessException("Mã hàng hoá dịch vụ không được để trống");
            }
            if (item.getItemPrice() == null || item.getItemPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Giá hàng hoá dịch vụ không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
            if (item.getItemQuantity() == null || item.getItemQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Số lượng hàng hoá dịch vụ không được để trống hoặc nhỏ hơn hoặc bằng 0");
            }
            if (item.getCommitmentItemCode() == null || item.getCommitmentItemCode().isEmpty()) {
                throw new BusinessException("Mã khoản mục không được để trống");
            }
        }
    }

    protected IntegratedTransactionRequest toIntegratedTransactionRequest(Long cid, String uid,
            ProcurementRequestDto payload,
            Boolean isThrow) {
        validIntegration(cid, payload);
        IntegratedTransactionRequest request = new IntegratedTransactionRequest();

        request.setName(payload.getPrName());
        request.setSource(SOUCRE);
        request.setDocumentCode(payload.getPrCode());
        request.setTransactionType(TYPE);
        request.setTransactionDate(payload.getExpectTransactionDate());
        request.setResponsibleId(uid);
        request.setDescription(payload.getDescription());
        

        /*
         * //temperary fixed value until there is another way to automatically get
         * configs
         * IntegrationConfigDTO config = new IntegrationConfigDTO();
         * config.setSourceModule("md-service");
         * config.setSourceBusinessObject("orgCode");
         * config.setTargetModule("fm-service");
         * config.setTargetBusinessObject("fundCenterCode");
         * List<IntegrationConfigDTO> configRequests = List.of(config);
         * //set config to request
         * request.setIntegrationConfigDTOs(configRequests);
         */

        List<BudgetTransactionDTO> budgetTransactions = new ArrayList<>();

        List<UnitInfo> unitInfos = unitSharedService.getUnitIsCurrency(cid);
        String baseCurrencyCode = unitInfos.stream()
                .filter(UnitInfo::isBase)
                .map(UnitInfo::getCode)
                .findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn vị tiền tệ cơ sở"));

        for (ProcurementRequestItemDto item : payload.getListProcurementRequestItem()) {
            BudgetTransactionDTO budgetTransaction = new BudgetTransactionDTO();
            budgetTransaction.setFundCode(payload.getFundCode());
            Map<String, Object> conversionField = new HashMap<>();
            conversionField.put("orgCode", item.getOrgCode());
            budgetTransaction.setConversionField(conversionField);
            budgetTransaction.setFundCenterCode(null);
            budgetTransaction.setCommitmentItemCode(item.getCommitmentItemCode());
            budgetTransaction.setRefTransactionType(null);
            String currencyCode = item.getCurrencyCode() != null ? item.getCurrencyCode() : payload.getCurrencyCode();
            BigDecimal beforeTaxAmount = item.getItemPrice().multiply(item.getItemQuantity());
            BigDecimal exchangeBeforeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    beforeTaxAmount, payload.getExpectTransactionDate(), false);
            if (exchangeBeforeTaxAmount == null) {
                exchangeBeforeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                        beforeTaxAmount, payload.getExpectTransactionDate(), false);
            }
            BigDecimal taxAmount = item.getTax().multiply(beforeTaxAmount).divide(BigDecimal.valueOf(100));
            BigDecimal exchangeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                    taxAmount, payload.getExpectTransactionDate(), false);
            if (exchangeTaxAmount == null) {
                exchangeTaxAmount = exchangeSharedService.exchangeFromToBaseCurrency(cid, currencyCode,
                        taxAmount, payload.getExpectTransactionDate(), false);
            }
            BigDecimal exchangeAmount = exchangeBeforeTaxAmount.add(exchangeTaxAmount);
            budgetTransaction.setAmount(exchangeAmount);
            budgetTransaction.setAmountBeforeTax(exchangeBeforeTaxAmount);
            budgetTransaction.setTaxRate(item.getTax());
            budgetTransaction.setDescription(item.getDescription());
            budgetTransaction.setUnit(baseCurrencyCode);
            budgetTransaction.setIntegrationKey(item.getIntegrationKey());
            budgetTransactions.add(budgetTransaction);
        }

        // set budgetTransaction to request
        request.setBudgetTransactionDTOs(budgetTransactions);

        return request;
    }

    public BudgetTransactionResponse checkIntegration(Long cid, String uid, ProcurementRequestDto payload) {
        valid(cid, uid, payload);
        // Tenant ngoài whitelist FM: bỏ qua check ngân sách (và validIntegration() kèm theo
        // yêu cầu bắt buộc commitmentItemCode) để khớp với luồng create() đã gate.
        if (!fmGateService.isFmEnabled(cid, uid)) {
            return new BudgetTransactionResponse();
        }
        Calendar calendar = Calendar.getInstance();

        int currentYear = calendar.get(Calendar.YEAR);

        calendar.set(currentYear, Calendar.JANUARY, 1, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Instant startDate = calendar.getTime().toInstant();

        calendar.set(currentYear, Calendar.DECEMBER, 31, 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Instant endDate = calendar.getTime().toInstant();
        long count = repo.countByCreateDateBetween(startDate, endDate) + 1;
        String prCode = String.format("PR-%d-%03d", currentYear, count);
        payload.setPrCode(prCode);
        IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid, payload,
                false);
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);

    }

    public BudgetTransactionResponse checkValidIntegration(Long cid, String uid,
            IntegratedTransactionRequest integratedTransactionRequest) {
        return shareTransactionAPI.checkData(RequestContext.of(cid, uid), integratedTransactionRequest);
    }

    @Transactional
    public ProcurementRequestDto create(ProcurementRequestDto payload, String uid, Long cid) {
        ProcurementRequest pr = new ProcurementRequest();
        try {
            valid(cid, uid, payload);
            // Bật tích hợp PO-GR: chặn ngay lúc gửi duyệt những gì PR scm-po sẽ từ chối
            scmSyncService.validateForSubmit(cid, payload.getCurrencyCode(), payload.getStartDate(),
                    payload.getContractNumber(), payload.getDefaultScmType(), payload.getDefaultScmPurchaseType(),
                    payload.getListProcurementRequestItem());
            Calendar calendar = Calendar.getInstance();
            int currentYear = calendar.get(Calendar.YEAR);
            // calendar.set(currentYear, Calendar.JANUARY, 1);
            // Instant startDate = calendar.getTime();
            // calendar.set(currentYear, Calendar.DECEMBER, 31);
            // Instant endDate = calendar.getTime();
            long count = repo.countByCompanyId(cid) + 1;
            String prCode = String.format("PR-%d-%03d", currentYear, count);
            payload.setPrCode(prCode);
            Set<String> existedKeys = new HashSet<>();
            payload.getListProcurementRequestItem().forEach(x -> {
//                x.setIntegrationKey(prCode + "_" + x.getItemCode() + "_" + x.getOriginatingUnit());
                String key = prCode + "_" + x.getItemCode() + "_" + x.getOriginatingUnit();
                if (!existedKeys.add(key)) {
                    // key đã tồn tại → bắn lỗi
                    throw new BusinessException("mã hàng hóa và đơn vị yêu cầu bị trùng: " + key);
                }
                x.setIntegrationKey(key);
            });
            pr = MapperUtils.map(payload, pr);
            pr.setPrCode(prCode);
            pr.setCreateBy(uid);
            pr.setCompanyId(cid);
            pr.setUpdateBy(uid);
            pr.setStatus(Constants.ENTITY_ACTIVE);
            pr.setPrState(ProcurementRequestStateEnum.NEW.getValue());
            var procurementRequest = repo.save(pr);

            var purchaseRequisition = new PurchaseRequisition();
            // mapping data from procurementRequest to purchaseRequisition
            // purchaseRequisition =
            // purchaseRequisition.convertPurchaseRequisition(procurementRequest , cid ,
            // uid);
            convertPurchaseRequisition(purchaseRequisition, pr, cid, uid);
            purchaseRequisition = purchaseRequisitionRepository.save(purchaseRequisition);
            // end

            var listProcurementRequestItemDto = payload.getListProcurementRequestItem();
            List<ProcurementRequestItem> listProcurementRequestItem = new ArrayList<>();

            for (ProcurementRequestItemDto itemDto : listProcurementRequestItemDto) {
                var item = new ProcurementRequestItem();
                item = MapperUtils.map(itemDto, item);
                item.setProcurementRequestId(procurementRequest.getId());
                item.setCreateBy(uid);
                item.setUpdateBy(uid);
                item.setCompanyId(cid);
                item.setStatus(Constants.ENTITY_ACTIVE);
                item.setOriginatingUnit(itemDto.getOriginatingUnit());
                item.setCapitalSourceCode(itemDto.getCapitalSourceCode());
                listProcurementRequestItem.add(item);
            }
            // Lĩnh vực mua sắm: lưu nguyên shoppingSectorId FE truyền trên dòng (không tra MD)
            var itemList = itemRepo.saveAll(listProcurementRequestItem);

            // mapping data from procurementRequestItem to purchaseRequisitionItem
            var listItem = new ArrayList<PurchaseRequisitionItem>();
            PurchaseRequisition finalPurchaseRequisition = purchaseRequisition;
            itemList.forEach(i -> {
                var purchaseRequisitionItem = new PurchaseRequisitionItem();
                i.setCompanyId(cid);
                purchaseRequisitionItem = purchaseRequisitionItem.convertPurchaseRequisitionItem(i,
                        finalPurchaseRequisition);
                listItem.add(purchaseRequisitionItem);
            });
            purchaseRequisitionItemRepository.saveAll(listItem);
            // end

            // ========== TÍCH HỢP FM ==========
            Long budgetSpendingId = null; // Dùng để cancel nếu cần
            // Company không nằm trong `nspace.fm-check.ebidding-service-v2.companies` thì
            // fm-service trả object rỗng cho mọi endpoint integrated-transaction/* (HTTP 200,
            // budgetSpendingDTO = null). Phải hỏi cổng trước, nếu không sẽ hiểu sai thành
            // "không tìm thấy ngân sách" và chặn luôn YCMS của tenant không dùng FM.
            boolean fmEnabled = fmGateService.isFmEnabled(cid, uid);
            try {
                if (fmEnabled) {
                    IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid,
                            payload, false);
                    BudgetTransactionResponse valid = checkValidIntegration(cid, uid, integratedTransactionRequest);
                    if (valid == null || (valid.getCountError() != null && valid.getCountError() > 0)) {
                        throw new BusinessException(
                                "Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
                    }

                    IntegratedTransactionResponse fmResponse = shareTransactionAPI.create(RequestContext.of(cid, uid),
                            integratedTransactionRequest);

                    // Kiểm tra chặt chẽ kết quả trả về từ FM
                    if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null
                            || fmResponse.getBudgetSpendingDTO().getId() == null) {
                        throw new BusinessException(
                                "Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPrCode()
                                        + ". Kiểm tra lại cấu hình kiểm soát ngân sách (fm-check) của đơn vị.");
                    }

                    budgetSpendingId = fmResponse.getBudgetSpendingDTO().getId();
                    pr.setBudgetSpendingId(budgetSpendingId);
                    procurementRequest = repo.save(pr);

                    Map<String, BudgetTransactionDTO> budgetTransactionMap = new HashMap<>();
                    if (fmResponse.getBudgetTransactionDTOs() != null) {
                        for (BudgetTransactionDTO budgetTransaction : fmResponse.getBudgetTransactionDTOs()) {
                            budgetTransactionMap.put(budgetTransaction.getIntegrationKey(), budgetTransaction);
                        }
                    }

                    for (ProcurementRequestItem detail : listProcurementRequestItem) {
                        BudgetTransactionDTO budgetTransaction = budgetTransactionMap.get(detail.getIntegrationKey());
                        if (budgetTransaction != null) {
                            detail.setBudgetTransactionId(budgetTransaction.getId());
                        } else {
                            throw new BusinessException(
                                    "Không tìm thấy ngân sách tương ứng với mã HHDV: " + detail.getIntegrationKey());
                        }
                    }
                    itemList = itemRepo.saveAll(listProcurementRequestItem);
                }

                LOGGER.info("Create Procurement Request with payload: {}, code: {}, uid: {}, cid: {}, " +
                                "entity: {}, code: {}, name: {}, locale: {}",
                        procurementRequest, prCode, uid, cid, ProcurementRequest.class.getSimpleName(),
                        "eprocure_purchase_request_v2", procurementRequest.getPrName(), "vi");

                String workflowCode;
                switch (procurementRequest.getOrderTypeId()) {
                    case "MSTT_2026":
                        workflowCode = "MSTT_2026";
                        break;
                    case "MSTHT_2026":
                        workflowCode = "MSTHT_2026";
                        break;
                    case "MSDT_2026":
                        workflowCode = "MSDT_2026";
                        break;
                    case "MSCD_2026":
                        workflowCode = "MSCD_2026";
                        break;
                    default:
                        workflowCode = "eprocure_purchase_request_v2";
                }

                procurementRequest = repo.save(procurementRequest);
                String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                        ProcurementRequest.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
                Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(procurementRequest).getMap());
                workflowService.startRequest(
                        RequestContext.of(cid, uid),
                        procurementRequest.getId(),
                        entityName,
                        entityName,
                        procurementRequest.getPrCode(),
                        variables
                );

                ProcurementRequestTask procurementRequestTask = new ProcurementRequestTask();
                procurementRequestTask.setCompanyId(cid);
                procurementRequestTask.setCreateBy(uid);
                procurementRequestTask.setProcurementRequestId(procurementRequest.getId());
                procurementRequestTaskRepo.save(procurementRequestTask);

                return pr.toDto(pr,
                        itemList.stream().map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList()),
                        null);

            } catch (Exception e) {
                // Nếu đã có budgetSpendingId (FM đã tạo thành công) → hủy giao dịch bên FM
                if (budgetSpendingId != null) {
                    shareTransactionAPI.delete(RequestContext.of(cid, uid), budgetSpendingId);
                    LOGGER.error(
                            "Cancelled integration for Procurement Request with budget spending id: {}, code: {}, uid: {}, cid: {}, "
                                    +
                                    "entity: {}, code: {}, name: {}, locale: {}",
                            budgetSpendingId, pr.getPrCode(), uid, cid, ProcurementRequest.class.getSimpleName(),
                            "eprocure_purchase_request_v2", pr.getPrName(), "vi");
                }

                // Xóa bản ghi Procurement Request nếu đã lưu
                if (pr.getId() != null) {
                    repo.delete(pr);
                    LOGGER.error(
                            "Error creating Procurement Request, deleted request with id: {}, code: {}, uid: {}, cid: {}, "
                                    +
                                    "entity: {}, code: {}, name: {}, locale: {}",
                            pr.getId(), pr.getPrCode(), uid, cid, ProcurementRequest.class.getSimpleName(),
                            "eprocure_purchase_request_v2", pr.getPrName(), "vi");
                }

                LOGGER.error("Error creating Procurement Request with payload: {}, code: {}, uid: {}, cid: {}, " +
                                "entity: {}, code: {}, name: {}, locale: {}",
                        payload, payload.getPrCode(), uid, cid, ProcurementRequest.class.getSimpleName(),
                        "eprocure_purchase_request_v2", payload.getPrName(), "vi", e);
                throw new BusinessException("Lỗi khi tạo yêu cầu mua sắm: " + e.getMessage());
            }

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Unexpected error creating Procurement Request", e);
            throw new BusinessException("Lỗi khi tạo yêu cầu mua sắm: " + e.getMessage());
        }
    }

    void convertPurchaseRequisition(PurchaseRequisition purchaseRequisition, ProcurementRequest procurementRequest,
            Long cid, String uid) {
        purchaseRequisition.setPrNumber(procurementRequest.getPrCode());
        purchaseRequisition.setDivisionRefNo(procurementRequest.getPrCode());
        purchaseRequisition.setName(procurementRequest.getPrName());
        purchaseRequisition.setPriority(procurementRequest.getPriorityId());
        purchaseRequisition.setPrType(procurementRequest.getOrderTypeId());
        purchaseRequisition.setProcurementType(procurementRequest.getPrType());
        purchaseRequisition.setCurrencyCode(procurementRequest.getCurrencyCode());
        purchaseRequisition.setCapitalSource(procurementRequest.getCapitalSourceId());
        purchaseRequisition.setRequesterUid(procurementRequest.getRequestUnitId());
        purchaseRequisition.setRequester(procurementRequest.getRequester());
        purchaseRequisition.setPurpose(procurementRequest.getNecessity());
        purchaseRequisition.setProcurementRequestId(procurementRequest.getId());
        purchaseRequisition.setRequestDate(procurementRequest.getStartDate());
        purchaseRequisition.setStatus(procurementRequest.getStatus());
        purchaseRequisition.setState(procurementRequest.getPrState());
        purchaseRequisition.setCreateBy(uid);
        purchaseRequisition.setUpdateBy(uid);
        purchaseRequisition.setCompanyId(cid);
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
            BudgetTransactionDTO budgetTransactionResponse = budgetTransactionMap
                    .get(budgetTransaction.getIntegrationKey());
            if (budgetTransactionResponse != null) {
                MapperUtils.copy(
                        budgetTransactionResponse,
                        budgetTransaction,
                        "amount", "amountBeforeTax", "taxRate", "commitmentItemCode", "unit", "integrationKey",
                        "conversionField", "description");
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
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id));
        if (pr.getPrState() == null || !pr.getPrState().equals(ProcurementRequestStateEnum.NEW.getValue())) {
            throw new BusinessException("Không thể huỷ yêu cầu tích hợp đã được phê duyệt hoặc đang xử lý");
        }
        // Tenant không bật fm-check thì YCMS được tạo mà không giữ ngân sách
        // (budgetSpendingId = null) -> vẫn phải huỷ được, chỉ bỏ qua bước gọi FM.
        IntegratedTransactionResponse fmResponse = new IntegratedTransactionResponse();
        if (fmGateService.isFmEnabled(cid, uid)) {
            if (pr.getBudgetSpendingId() == null) {
                throw new BusinessException("Yêu cầu mua sắm này không có ngân sách tương ứng, không thể hủy tích hợp");
            }

            fmResponse = shareTransactionAPI.cancel(RequestContext.of(cid, uid), pr.getBudgetSpendingId());
            if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
                throw new BusinessException("Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + id);
            }
        }
        pr.setState(ProcurementRequestStateEnum.CANCELLED.getValue());
        pr.setPrState(ProcurementRequestStateEnum.CANCELLED.getValue());
        pr.setUpdateBy(uid);
        pr.setModifiedDate(Instant.now());
        repo.save(pr);
        return fmResponse;
    }

    public String update(ProcurementRequestDto payload, Long cid, String uid) throws Exception {
        var pr = repo.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + payload.getId()));
        MapperUtils.mapIgnoreNull(payload, pr);
        // Bật tích hợp PO-GR: dữ liệu sau khi sửa vẫn phải sang được PR scm-po. YCMS đã duyệt / huỷ từ trước khi bật
        // tích hợp (chưa từng đồng bộ) sẽ không sang scm-po nữa nên không chặn sửa.
        boolean finalState = ProcurementRequestStateEnum.APPROVED.getValue().equals(pr.getPrState())
                || ProcurementRequestStateEnum.COMPLETED.getValue().equals(pr.getPrState())
                || ProcurementRequestStateEnum.CANCELLED.getValue().equals(pr.getPrState());
        if (payload.getListProcurementRequestItem() != null && (!finalState || pr.getScmPrCode() != null)) {
            scmSyncService.validateForSubmit(cid, pr.getCurrencyCode(), pr.getStartDate(),
                    pr.getContractNumber(), pr.getDefaultScmType(), pr.getDefaultScmPurchaseType(),
                    payload.getListProcurementRequestItem());
        }
        boolean fmEnabled = fmGateService.isFmEnabled(cid, uid);
        IntegratedTransactionResponse currentRequest = null;
        if (fmEnabled) {
            currentRequest = shareTransactionAPI.getById(RequestContext.of(cid, uid), pr.getBudgetSpendingId());
            if (currentRequest == null || currentRequest.getBudgetSpendingDTO() == null) {
                throw new BusinessException(
                        "Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPrCode());
            }
        }
        String prCode = pr.getPrCode();
        Set<String> existedKeys = new HashSet<>();
        payload.getListProcurementRequestItem().forEach(x -> {
//            x.setIntegrationKey(prCode + "_" + x.getItemCode());
            String key = prCode + "_" + x.getItemCode() + "_" + x.getOriginatingUnit();
            if (!existedKeys.add(key)) {
                // key đã tồn tại → bắn lỗi
                throw new BusinessException("mã hàng hóa và đơn vị yêu cầu bị trùng: " + key);
            }
            x.setIntegrationKey(key);
        });

        if (fmEnabled) {
            IntegratedTransactionRequest integratedTransactionRequest = toIntegratedTransactionRequest(cid, uid, payload,
                    false);
            integratedTransactionRequest = bindFromResToReq(currentRequest, integratedTransactionRequest);
            BudgetTransactionResponse valid = checkValidIntegration(cid, uid, integratedTransactionRequest);
            if (valid == null || (valid.getCountError() != null && valid.getCountError() > 0)) {
                throw new BusinessException(
                        "Không được tạo yêu cầu mua sắm do ngân sách không hợp lệ hoặc không đủ điều kiện kiểm soát");
            }
            IntegratedTransactionResponse fmResponse = shareTransactionAPI.update(RequestContext.of(cid, uid),
                    pr.getBudgetSpendingId(), integratedTransactionRequest);
            if (fmResponse == null || fmResponse.getBudgetSpendingDTO() == null) {
                throw new BusinessException(
                        "Không tìm thấy ngân sách tương ứng với mã yêu cầu mua sắm: " + payload.getPrCode());
            } else {
                pr.setBudgetSpendingId(fmResponse.getBudgetSpendingDTO().getId());
            }
        }

        pr.setUpdateBy(uid);
        if (payload.getProjectId() == null) {
            pr.setProjectId(null);
        }
        pr = repo.save(pr);

        // mapping data from procurementRequest to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId())
                .orElse(new PurchaseRequisition());
        convertPurchaseRequisition(purchaseRequisition, pr, cid, uid);
        purchaseRequisitionRepository.save(purchaseRequisition);
        // end

        List<ProcurementRequestItemDto> grantedDetails = grantDetails(cid, uid, pr.getId(),
                payload.getListProcurementRequestItem());

        var listItem = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId(cid,
                purchaseRequisition.getId());
        purchaseRequisitionItemRepository.deleteAll(listItem);

        // mapping data from procurementRequestItem to purchaseRequisitionItem
        var listItemNewPurchaseRequisition = new ArrayList<PurchaseRequisitionItem>();
        PurchaseRequisition finalPurchaseRequisition = purchaseRequisition;
        grantedDetails.forEach(i -> {
            var purchaseRequisitionItem = new PurchaseRequisitionItem();
            i.setCompanyId(cid);
            purchaseRequisitionItem = purchaseRequisitionItem.convertPurchaseRequisitionItem(MapperUtils.map(i,
                    ProcurementRequestItem.class), finalPurchaseRequisition);
            listItemNewPurchaseRequisition.add(purchaseRequisitionItem);
        });
        purchaseRequisitionItemRepository.saveAll(listItemNewPurchaseRequisition);

        // cap nhat giao viec
        ProcurementRequestTask procurementRequestTask = procurementRequestTaskRepo
                .findByProcurementRequestIdAndCompanyId(payload.getId(), cid);
        if (procurementRequestTask == null) {
            procurementRequestTask = new ProcurementRequestTask();
            procurementRequestTask.setCompanyId(cid);
            procurementRequestTask.setCreateBy(uid);
            procurementRequestTask.setProcurementRequestId(payload.getId());
        }
        ProcurementRequestTaskDto prtDto = payload.getProcurementRequestTaskDto();
        if (prtDto == null) {
            prtDto = new ProcurementRequestTaskDto();
        }
        MapperUtils.mapIgnoreNull(prtDto, procurementRequestTask);

        String handlerId = prtDto.getHandlerId() != null ? String.join(",", prtDto.getHandlerId()) : null;
        String supervisorId = prtDto.getSupervisorId() != null ? String.join(",", prtDto.getSupervisorId()) : null;

        procurementRequestTask.setHandlerId(handlerId);
        procurementRequestTask.setSupervisorId(supervisorId);

        procurementRequestTaskRepo.save(procurementRequestTask);

        // YCMS đã đồng bộ sang PR scm-po mà bị sửa: đồng bộ lại sau commit (listener chỉ chạy khi YCMS đang ở
        // trạng thái đã duyệt; scm-po từ chối nếu PR đã có PO dùng -> ghi FAILED để thấy hai bên lệch nhau)
        if (pr.getScmPrCode() != null) {
            eventPublisher.publishEvent(new ProcurementRequestScmApprovedEvent(cid, uid, pr.getId()));
        }
        return "Success";
    }

    public List<ProcurementRequestItemDto> grantDetails(Long cid, String uid, Long id,
            List<ProcurementRequestItemDto> details) throws Exception {
        List<ProcurementRequestItemDto> grantedDetails = new ArrayList<>();
        if (details != null || !details.isEmpty()) {
            List<ProcurementRequestItem> currentDetails = itemRepo.findByCompanyIdAndProcurementRequestIdAndStatus(cid,
                    id, Constants.ENTITY_ACTIVE);
            Map<String, ProcurementRequestItem> mapCurrentDetails = new HashMap<>();
            currentDetails.forEach(item -> {
                if (item.getId() != null) {
                    mapCurrentDetails.put(item.getItemCode(), item);
                }
            });
            List<ProcurementRequestItem> updateDetails = new ArrayList<>();
            for (ProcurementRequestItemDto detail : details) {
                if (mapCurrentDetails.get(detail.getItemCode()) != null) {
                    ProcurementRequestItem updateDetail = MapperUtils.map(detail, ProcurementRequestItem.class);
                    ProcurementRequestItem currentDetail = mapCurrentDetails.get(detail.getItemCode());
                    Long savedSector = currentDetail.getShoppingSectorId();
                    // scmPrLineId: liên kết sang dòng PR scm-po do luồng đồng bộ ghi, FE không gửi -> không ghi đè
                    EntityCloneUtils.copyChangeValue(updateDetail, currentDetail, "version", "createBy",
                            "createDate", "updateBy", "modifiedDate", "id",
                            "companyId", "status", "scmPrLineId");
                    // Lĩnh vực mua sắm: lấy giá trị FE truyền; FE không truyền thì giữ giá trị đã lưu
                    currentDetail.setShoppingSectorId(detail.getShoppingSectorId() != null
                            ? detail.getShoppingSectorId() : savedSector);
                    // Gán trực tiếp để cho phép bỏ chọn / xóa giá trị (null)
                    currentDetail.setRequestDate(detail.getRequestDate());
                    currentDetail.setPurchasePurpose(detail.getPurchasePurpose());
                    currentDetail.setModifiedDate(Instant.now());
                    currentDetail.setProcurementRequestId(id);
                    currentDetail.setUpdateBy(uid);
                    currentDetail.setStatus(Constants.ENTITY_ACTIVE);
                    currentDetail.setCompanyId(cid);
                    updateDetails.add(currentDetail);
                    mapCurrentDetails.remove(detail.getItemCode());
                } else {
                    ProcurementRequestItem insertDetail = MapperUtils.map(detail, ProcurementRequestItem.class);
                    insertDetail.setId(null);
                    insertDetail.setProcurementRequestId(id);
                    insertDetail.setCompanyId(cid);
                    insertDetail.setStatus(Constants.ENTITY_ACTIVE);
                    updateDetails.add(insertDetail);
                }
            }

            if (!mapCurrentDetails.values().isEmpty()) {
                itemRepo.deleteAll(mapCurrentDetails.values());
            }
            if (!updateDetails.isEmpty()) {
                // Lĩnh vực mua sắm: dòng mới lưu theo giá trị FE truyền (không tra MD)
                currentDetails = itemRepo.saveAll(updateDetails);

            }
            grantedDetails = MapperUtils.map(currentDetails,
                    ProcurementRequestItemDto.class);

        }
        return grantedDetails;
    }

    public String delete(Long id, Long cid) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id));
        pr.setStatus(Constants.ENTITY_INACTIVE);
        repo.save(pr);

        // mapping data from procurementRequest to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId())
                .orElse(new PurchaseRequisition());
        purchaseRequisition.setStatus(Constants.ENTITY_INACTIVE);
        purchaseRequisitionRepository.save(purchaseRequisition);
        // end

        // mapping data from procurementRequestItem to purchaseRequisitionItem
        var listProcurementRequestItem = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId(cid,
                purchaseRequisition.getId());
        listProcurementRequestItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            purchaseRequisitionItemRepository.save(item);
        });
        // end

        var listItem = itemRepo.findAllByProcurementRequestId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            itemRepo.save(item);
        });

        return "Success";
    }

    public ProcurementRequestDto getDetailByCode(Long cid, String prCode) {
        var pr = repo.findByCompanyIdAndPrCode(cid, prCode).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with code: " + prCode));
        var listItem = itemRepo.findAllByProcurementRequestId(pr.getId());

        ProcurementRequestTask prt = procurementRequestTaskRepo.findByProcurementRequestIdAndCompanyId(pr.getId(), cid);
        ProcurementRequestTaskDto prtDto = new ProcurementRequestTaskDto();
        if (prt != null) {
            prtDto = prt.toDTO(cid, null, prt);
            prtDto.setHandlerId(
                    (prt.getHandlerId() != null && !prt.getHandlerId().isEmpty())
                            ? Arrays.asList(prt.getHandlerId().split(","))
                            : Collections.emptyList());

            prtDto.setSupervisorId(
                    (prt.getSupervisorId() != null && !prt.getSupervisorId().isEmpty())
                            ? Arrays.asList(prt.getSupervisorId().split(","))
                            : Collections.emptyList());
        }
        return pr.toDto(pr,
                listItem.stream().map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList()),
                prtDto);

    }

    public List<ProcurementRequestDto> getDetailByCodes(Long cid, List<String> prCodes) {
        List<ProcurementRequest> prList = repo.findByCompanyIdAndPrCodeInAndStatus(cid, prCodes,
                Constants.ENTITY_ACTIVE);
        if (prList.isEmpty()) {
            throw new RuntimeException("Procurement Request not found");
        }
        List<Long> ids = prList.stream().map(ProcurementRequest::getId).collect(Collectors.toList());
        var listItem = itemRepo.findByCompanyIdAndStatusAndProcurementRequestIdIn(cid, Constants.ENTITY_ACTIVE, ids);

        List<ProcurementRequestTask> prtList = procurementRequestTaskRepo.findByProcurementRequestIdInAndCompanyId(
                ids, cid);
        List<ProcurementRequestTaskDto> prtDtos = new ArrayList<>();
        if (!prtList.isEmpty()) {
            for (ProcurementRequestTask prt : prtList) {
                ProcurementRequestTaskDto prtDto = prt.toDTO(cid, null, prt);
                prtDto.setHandlerId(
                        (prt.getHandlerId() != null && !prt.getHandlerId().isEmpty())
                                ? Arrays.asList(prt.getHandlerId().split(","))
                                : Collections.emptyList());

                prtDto.setSupervisorId(
                        (prt.getSupervisorId() != null && !prt.getSupervisorId().isEmpty())
                                ? Arrays.asList(prt.getSupervisorId().split(","))
                                : Collections.emptyList());
                prtDtos.add(prtDto);
            }
        }
        List<ProcurementRequestDto> result = new ArrayList<>();
        for (ProcurementRequest pr : prList) {
            List<ProcurementRequestItemDto> itemDtos = listItem.stream()
                    .filter(i -> i.getProcurementRequestId().equals(pr.getId()))
                    .map(o -> o.toDto(ProcurementRequestItemDto.class))
                    .collect(Collectors.toList());
            ProcurementRequestTaskDto prtDto = null;
            if (!prtDtos.isEmpty()) {
                prtDto = prtDtos.stream()
                        .filter(p -> p.getProcurementRequestId().equals(pr.getId()))
                        .findFirst().orElse(null);
            }
            result.add(pr.toDto(pr, itemDtos, prtDto));
        }
        return result;

    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public ProcurementRequestDto updateUsageState(Long cid, String uid, Long id, String usageState) {
        if (!ProcurementRequestUsageStateEnum.OPEN.getValue().equals(usageState)
                && !ProcurementRequestUsageStateEnum.CLOSED.getValue().equals(usageState)) {
            throw new BusinessException("Trạng thái sử dụng không hợp lệ: " + usageState);
        }
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id));
        if (!Objects.equals(pr.getCompanyId(), cid)) {
            throw new BusinessException("Yêu cầu mua sắm không thuộc đơn vị hiện tại");
        }
        pr.setUsageState(usageState);
        pr.setUpdateBy(uid);
        pr.setModifiedDate(Instant.now());
        repo.save(pr);
        return pr.toDto(pr, new ArrayList<>(), null);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ProcurementRequestPoSummaryDto getPurchaseOrderSummary(Long cid, Long id) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id));

        List<String> prCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(pr.getPrCode())) {
            prCodes.add(pr.getPrCode());
        }

        List<ProcurementRequestPoSummaryDto.PurchaseOrderOfPrDto> orders = new ArrayList<>();
        if (!prCodes.isEmpty()) {
            Map<Long, List<PurchaseOrderOfPrInterface>> grouped = purchaseOrderItemRepository
                    .findPurchaseOrdersByPrCodes(cid, prCodes).stream()
                    .collect(Collectors.groupingBy(
                            PurchaseOrderOfPrInterface::getPurchaseOrderId, 
                            LinkedHashMap::new,
                            Collectors.toList()));

            orders = grouped.values().stream()
                    .map(group -> {
                        PurchaseOrderOfPrInterface first = group.get(0);
                        List<ProcurementRequestPoSummaryDto.PurchaseOrderDetailOfPrDto> details = group.stream()
                                .map(o -> ProcurementRequestPoSummaryDto.PurchaseOrderDetailOfPrDto.builder()
                                        .itemCode(o.getItemCode())
                                        .quantity(o.getQuantity())
                                        .totalAmount(o.getTotalAmount())
                                        .currencyCode(o.getCurrencyCode())
                                        .build())
                                .collect(Collectors.toList());
                        return ProcurementRequestPoSummaryDto.PurchaseOrderOfPrDto.builder()
                                .purchaseOrderId(first.getPurchaseOrderId())
                                .purchaseOrderCode(first.getPurchaseOrderCode())
                                .purchaseOrderName(first.getPurchaseOrderName())
                                .orderDate(first.getOrderDate())
                                .state(first.getState())
                                .vendorCode(first.getVendorCode())
                                .currencyCode(first.getCurrencyCode())
                                .purchaseOrderDetails(details)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        List<ProcurementRequestPoSummaryDto.PurchaseOrderDetailOfPrDto> allDetails = orders.stream()
                .map(ProcurementRequestPoSummaryDto.PurchaseOrderOfPrDto::getPurchaseOrderDetails)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .toList();

        return ProcurementRequestPoSummaryDto.builder()
                .prCode(pr.getPrCode())
                .totalPurchaseOrder(orders.size())
                .totalQuantity(allDetails.stream()
                        .map(d -> d.getQuantity() != null ? d.getQuantity() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .totalAmount(allDetails.stream()
                        .map(d -> d.getTotalAmount() != null ? d.getTotalAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .purchaseOrders(orders)
                .build();
    }

    public ProcurementRequestDto getDetail(Long cid, Long id) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id));
        var listItem = itemRepo.findAllByProcurementRequestId(id);

        ProcurementRequestTask prt = procurementRequestTaskRepo.findByProcurementRequestIdAndCompanyId(id, cid);
        ProcurementRequestTaskDto prtDto = new ProcurementRequestTaskDto();
        if (prt != null) {
            prtDto = prt.toDTO(cid, null, prt);
            prtDto.setHandlerId(
                    (prt.getHandlerId() != null && !prt.getHandlerId().isEmpty())
                            ? Arrays.asList(prt.getHandlerId().split(","))
                            : Collections.emptyList());

            prtDto.setSupervisorId(
                    (prt.getSupervisorId() != null && !prt.getSupervisorId().isEmpty())
                            ? Arrays.asList(prt.getSupervisorId().split(","))
                            : Collections.emptyList());
        }
        ProcurementRequestDto dto = pr.toDto(pr,
                listItem.stream().map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList()),
                prtDto);
        dto.buildConfigWorkflow();
        return dto;
    }

    public List<ProcurementRequestDto> getListDetail(Long cid, List<Long> ids) {
        List<ProcurementRequest> list = repo.findByCompanyIdAndStatusAndIdIn(cid, Constants.ENTITY_ACTIVE, ids);
        if (list.isEmpty()) {
            throw new BusinessException("Không tìm thấy yêu cầu mua sắm");
        }

        List<Long> procurementRequestIds = list.stream().map(ProcurementRequest::getId).toList();
        List<ProcurementRequestItem> listItems = itemRepo.findByCompanyIdAndStatusAndProcurementRequestIdIn(cid,
                Constants.ENTITY_ACTIVE, procurementRequestIds);
        Map<Long, List<ProcurementRequestItem>> listItemMapper = new HashMap<>();
        List<ProcurementRequestDto> result = new ArrayList<>();
        if (!listItems.isEmpty()) {
            for (Long id : procurementRequestIds) {
                var listItem = listItems.stream().filter(i -> i.getProcurementRequestId().equals(id))
                        .collect(Collectors.toList());
                if (!listItem.isEmpty()) {
                    listItemMapper.put(id, listItem);
                }
            }
        }
        for (ProcurementRequest pr : list) {
            if (listItemMapper.containsKey(pr.getId())) {
                result.add(pr.toDto(pr, listItemMapper.get(pr.getId()).stream()
                        .map(o -> o.toDto(ProcurementRequestItemDto.class)).collect(Collectors.toList()), null));
            } else {
                result.add(pr.toDto(pr, new ArrayList<>(), null));
            }
        }

        return result;
    }

    public List<ProcurementRequest> getAll(Long cid) {
        return repo.findAllByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
    }

    public List<ProcurementRequest> getListWithFilter(Long cid, Integer prType) {
        return repo.listByCompanyIdAndStatusAndPrType(cid, Constants.ENTITY_ACTIVE, prType);
    }

    public List<ProcurementRequest> searchByIds(Long cid, String uid, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<ProcurementRequest> procurementRequests = repo.searchByIds(cid, ids);
        if (procurementRequests.isEmpty()) {
            return new ArrayList<>();
        }
        return procurementRequests;
    }

        public Page<ProcurementRequest> search(ProcurementRequestSearchDto searchDto, Long cid, String uid, Pageable pageable) {
        var listState = !searchDto.getPrState().isEmpty() ? searchDto.getPrState() : null;
        var createdBys = !searchDto.getCreatedBys().isEmpty() ? searchDto.getCreatedBys() : null;
        var orderTypeIds = !searchDto.getOrderTypeIds().isEmpty() ? searchDto.getOrderTypeIds() : null;

        var listCapitalSourceId = !searchDto.getCapitalSourceId().isEmpty() ? searchDto.getCapitalSourceId() : null;
        var requestUnitId = !searchDto.getRequestUnitId().isEmpty() ? searchDto.getRequestUnitId() : null;
        var priorityId = !searchDto.getPriorityId().isEmpty() ? searchDto.getPriorityId() : null;
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();
        var fromDueDate = searchDto.getFromDueDate();
        var toDueDate   = searchDto.getToDueDate();
        // Lọc lĩnh vực mua sắm theo cột shoppingSectorId đã lưu trên dòng hàng.
        List<Long> sectorIds = searchDto.getShoppingSectorIds() == null ? List.of()
                : searchDto.getShoppingSectorIds().stream().filter(Objects::nonNull).distinct().toList();
        PermissionResultDto perm = permissionService.checkPermission(cid, uid, ProcurementRequest.class.getSimpleName());
        Page<ProcurementRequest> page = repo.search(cid,
                search,
                listState,
                createdBys,
                orderTypeIds,
                listCapitalSourceId,
                fromDueDate,
                toDueDate,
                requestUnitId,
                priorityId,
                sectorIds.isEmpty() ? 0 : 1,
                sectorIds.isEmpty() ? List.of(-1L) : sectorIds,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable);
        fillPurchaseOrderStat(cid, page.getContent());
        return page;
    }

    /**
     * Nạp thống kê PO cho cả trang bằng 1 query gộp thay vì mỗi dòng 1 query.
     */
    private void fillPurchaseOrderStat(Long cid, List<ProcurementRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }
        List<String> prCodes = requests.stream()
                .map(ProcurementRequest::getPrCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (prCodes.isEmpty()) {
            return;
        }

        Map<String, PurchaseOrderStatByPrInterface> statByPrCode = purchaseOrderItemRepository
                .summarizeByPrCodes(cid, prCodes)
                .stream()
                .collect(Collectors.toMap(PurchaseOrderStatByPrInterface::getPrCode, Function.identity(), (a, b) -> a));

        for (ProcurementRequest request : requests) {
            PurchaseOrderStatByPrInterface stat = statByPrCode.get(request.getPrCode());
            request.setPoCount(stat != null && stat.getTotalPurchaseOrder() != null
                    ? stat.getTotalPurchaseOrder() : 0L);
            request.setPoTotalQuantity(stat != null && stat.getTotalQuantity() != null
                    ? stat.getTotalQuantity() : BigDecimal.ZERO);
            request.setPoTotalAmount(stat != null && stat.getTotalAmount() != null
                    ? stat.getTotalAmount() : BigDecimal.ZERO);
        }
    }
    public Map<String, Object> actionAttachment(Long cid, String uid, Map<String, Object> payload){
        Long rootId = MapUtils.getLong(payload, "rootId", 0L);
        Long processInstanceId = MapUtils.getLong(payload, "processInstanceId", 0L);
        if (CompareUtil.compare(rootId, 0L) && CompareUtil.compare(processInstanceId, 0L)) {
            throw new BusinessException("rootId hoặc processInstanceId không được để trống");
        }
        var listItem = itemRepo.findAllByProcurementRequestId(rootId);
        List<ProcurementRequestItemDto> itemDtos = listItem.stream()
                .map(o -> o.toDto(ProcurementRequestItemDto.class))
                .collect(Collectors.toList());
        ProcurementRequestTask prt = procurementRequestTaskRepo.findByProcurementRequestIdAndCompanyId(rootId, cid);
        ProcurementRequest pr = repo.findByCompanyIdAndIdOrProcessInstanceId(cid, rootId, processInstanceId).orElseThrow(() -> new EntityNotFoundException(ProcurementRequest.class, rootId));
        Map<String, Object> props = new HashMap<>();
        String prName = pr.getPrName();
        if (!StringUtils.isEmpty(prName)) {
            props.put("prName", prName);
        }
        String necessity = pr.getNecessity();
        if (!StringUtils.isEmpty(necessity)) {
            props.put("necessity", necessity);
        } else {
            props.put("necessity", "");
        }
        String requestUnitCode = pr.getRequestUnitCode();
        if (!StringUtils.isEmpty(requestUnitCode)) {
            props.put("requestUnitCode", requestUnitCode);
        }
        String currencyCode = pr.getCurrencyCode();
        if (!StringUtils.isEmpty(currencyCode)) {
            props.put("currencyName", getLocalisedTexts(currencyCode , new Locale("vi")));
        } else {
            props.put("currencyName", "");
        }
        String curencyCode = pr.getCurrencyCode();
        if (!StringUtils.isEmpty(curencyCode)) {
            props.put("currencyCode", curencyCode);
        }
        // format ngày tháng theo template
        if (pr.getStartDate() != null) {
            try {
                String startDate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        .withZone(ZoneId.systemDefault())
                        .format(pr.getStartDate());
                props.put("startDate", startDate);      // dùng string để fill word
            } catch (Exception ignored) {}
        }
        if (pr.getStartDate() != null) {
            props.put(
                    "year",
                    DateFormatter.formatDate(pr.getStartDate(), "yyyy")
            );
        }
        List<OrgDto> orgDtoList = hcmService.getAllOrg(cid, uid);
        for (OrgDto o : orgDtoList) {
            if (o.getId().toString().equals(pr.getRequestUnitId())) {
                props.put("requestUnitName", o.getName());
                break;
            }
        }
        List<Map<String, Object>> items = new ArrayList<>();
        int count = 1;
        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal totalPriceWithoutTax = BigDecimal.ZERO;// dùng BigDecimal để tránh lỗi làm tròn
        BigDecimal totalTax = BigDecimal.ZERO;
        for (ProcurementRequestItemDto item : itemDtos) {
            Map<String, Object> row = new HashMap<>();
            row.put("ordinal", +count);
            row.put("itemName", item.getItemName() != null ? item.getItemName() : "");
            row.put("itemSpec", item.getItemSpec() != null ? item.getItemSpec() : "");
            row.put("itemUnit", item.getItemUnit() != null ? item.getItemUnit() : "");
            row.put("itemQuantity", item.getItemQuantity() != null ? item.getItemQuantity() : 0);
            row.put("itemPrice", String.format("%,.0f", item.getItemPrice())); // format tiền
            row.put("tax", item.getTax());
            row.put("itemTotal", String.format("%,.0f", item.getItemTotal()));
            items.add(row);
            if (item.getItemTotal() != null) {
                BigDecimal itemTotal = item.getItemTotal();
                totalPrice = totalPrice.add(itemTotal); // Tổng có thuế

                BigDecimal taxPercent = item.getTax() != null ? item.getTax() : BigDecimal.ZERO;
                BigDecimal priceWithoutTax;

                if (taxPercent.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal divisor = BigDecimal.ONE.add(taxPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                    priceWithoutTax = itemTotal.divide(divisor, 2, RoundingMode.HALF_UP);
                } else {
                    priceWithoutTax = itemTotal;
                }

                totalPriceWithoutTax = totalPriceWithoutTax.add(priceWithoutTax);
                totalTax = totalTax.add(itemTotal.subtract(priceWithoutTax)); // = phần chênh lệch
            }


        }
        props.put("listProcurementRequestItem", items);
        props.put("priceWithoutTax", String.format("%,.0f", totalPriceWithoutTax));
        props.put("totalPrice", String.format("%,.0f", totalPrice));
        props.put("totalTax", String.format("%,.0f", totalTax));
        String totalPriceInWords = NumberToVietnameseWords.convert(totalPrice.longValue()) + " đồng";
        props.put("priceInWord", totalPriceInWords);
        Map<String, String> fundResources = bpcMdService.getFundResourcesMapFromList(pr.getCompanyId());

        String capitalSourceCode = pr.getCapitalSourceId() != null ? pr.getCapitalSourceId() : "";
        String fundCode = pr.getFundCode() != null ? pr.getFundCode() : "";


        String capitalSourceName = fundResources.getOrDefault(capitalSourceCode, "");
        String fundName = fundResources.getOrDefault(fundCode, "");

        props.put("capitalSource", capitalSourceName);
        props.put("fundName", fundName);


        return props;
    }


    /**
     * Dữ liệu điền file đính kèm "Đề nghị mua hàng hóa, dịch vụ" (MB.01/QT-MH.03).
     * - Chung: requesterName, requestUnitName, prCode
     * - transactions (vùng lặp TableStart:transactions), mỗi dòng hàng: no, itemCode, itemName, unitCode, quantity,
     *   inventory, purchasePurposeName, description, itemSpec, requestDate, itemPrice
     *   (các trường ${item.xxx} trong mẫu được điền cả dạng "item.xxx" và map lồng "item").
     */
    public Map<String, Object> actionAttachmentPurchase(Long cid, String uid, Map<String, Object> payload) {
        Long rootId = MapUtils.getLong(payload, "rootId", 0L);
        Long processInstanceId = MapUtils.getLong(payload, "processInstanceId", 0L);
        if (CompareUtil.compare(rootId, 0L) && CompareUtil.compare(processInstanceId, 0L)) {
            throw new BusinessException("rootId hoặc processInstanceId không được để trống");
        }
        ProcurementRequest pr = repo.findByCompanyIdAndIdOrProcessInstanceId(cid, rootId, processInstanceId)
                .orElseThrow(() -> new EntityNotFoundException(ProcurementRequest.class, rootId));

        Map<String, Object> props = new HashMap<>();
        props.put("prCode", Objects.toString(pr.getPrCode(), ""));
        props.put("prName", Objects.toString(pr.getPrName(), ""));
        props.put("requesterName", resolveRequesterName(cid, uid, pr.getRequester()));
        props.put("requestUnitName", resolveRequestUnitName(cid, uid, pr.getRequestUnitId()));
        props.put("startDate", formatAttachmentDate(pr.getStartDate()));
        props.put("description", Objects.toString(pr.getDescription(), ""));

        List<Map<String, Object>> transactions = new ArrayList<>();
        int no = 1;
        for (ProcurementRequestItem item : itemRepo.findAllByProcurementRequestId(pr.getId())) {
            if (item.getStatus() != null && !Objects.equals(item.getStatus(), Constants.ENTITY_ACTIVE)) {
                continue;
            }
            Map<String, Object> fields = new LinkedHashMap<>();
            fields.put("no", no++);
            fields.put("itemCode", Objects.toString(item.getItemCode(), ""));
            fields.put("itemName", Objects.toString(item.getItemName(), ""));
            fields.put("unitCode", Objects.toString(item.getItemUnit(), ""));
            fields.put("quantity", formatAttachmentNumber(item.getItemQuantity()));
            fields.put("inventory", formatAttachmentNumber(item.getStockQuantity()));
            fields.put("purchasePurposeName", purchasePurposeName(item.getPurchasePurpose()));
            fields.put("description", Objects.toString(item.getExplain(), ""));
            fields.put("itemSpec", Objects.toString(item.getItemSpec(), ""));
            fields.put("requestDate", formatAttachmentDate(item.getRequestDate()));
            fields.put("itemPrice", formatAttachmentNumber(item.getItemPrice()));
            fields.put("warehouseName", Objects.toString(item.getWarehouseName(), ""));
            fields.put("siteName", Objects.toString(item.getSiteName(), ""));

            Map<String, Object> row = new LinkedHashMap<>(fields);
            row.put("item", new LinkedHashMap<>(fields));
            fields.forEach((k, v) -> row.put("item." + k, v));
            transactions.add(row);
        }
        props.put("transactions", transactions);
        return props;
    }

    // Người đề nghị lưu theo email công việc -> lấy họ tên nhân viên, không tìm được thì trả lại giá trị gốc
    private String resolveRequesterName(Long cid, String uid, String requester) {
        if (StringUtils.isEmpty(requester)) {
            return "";
        }
        try {
            List<EmployeeDto> employees = hcmService.findEmployeeDTOByOrgIdsAndIds(cid, uid, null, null, null, requester);
            if (employees != null) {
                for (EmployeeDto e : employees) {
                    if (requester.equalsIgnoreCase(e.getWorkEmail()) || requester.equalsIgnoreCase(e.getEmail())
                            || requester.equalsIgnoreCase(e.getCode()) || requester.equals(e.getId())) {
                        return Objects.toString(e.getFullName(), requester);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("actionAttachmentPurchase: failed to load requester {} for cid={}", requester, cid, e);
        }
        return requester;
    }

    private String resolveRequestUnitName(Long cid, String uid, String requestUnitId) {
        if (StringUtils.isEmpty(requestUnitId)) {
            return "";
        }
        try {
            for (OrgDto o : hcmService.getAllOrg(cid, uid)) {
                if (o.getId() != null && o.getId().toString().equals(requestUnitId)) {
                    return Objects.toString(o.getName(), "");
                }
            }
        } catch (Exception e) {
            log.warn("actionAttachmentPurchase: failed to load org {} for cid={}", requestUnitId, cid, e);
        }
        return "";
    }

    // Mục đích mua: 1 - Mua mới, 2 - Dự phòng, 3 - Thay thế (theo FE)
    private static String purchasePurposeName(Integer purpose) {
        if (purpose == null) {
            return "";
        }
        return switch (purpose) {
            case 1 -> "Mua mới";
            case 2 -> "Dự phòng";
            case 3 -> "Thay thế";
            default -> "";
        };
    }

    private static String formatAttachmentDate(Instant date) {
        return date == null ? "" : DateTimeFormatter.ofPattern("dd/MM/yyyy")
                .withZone(ZoneId.of("Asia/Ho_Chi_Minh")).format(date);
    }

    // Số kiểu Việt Nam: nghìn ".", thập phân ","; null -> rỗng
    private static String formatAttachmentNumber(BigDecimal value) {
        if (value == null) {
            return "";
        }
        java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return new java.text.DecimalFormat("#,##0.##", symbols).format(value);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.CANCELLED.getValue(), req); // 3 phê duyệt
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    public void syncComplete(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.COMPLETED.getValue(), req); // 4 hoàn thành
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = repo.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE,
                Long.parseLong(req.get("rootId").toString())).orElse(new ProcurementRequest());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu" + req.get("rootId"));
        }
        // Tích hợp PO-GR: huỷ YCMS đã đồng bộ thì huỷ PR scm-po TRƯỚC; scm-po từ chối (PR đã có PO) thì chặn huỷ,
        // không ghi trạng thái nào bên ebidding.
        if (ProcurementRequestStateEnum.CANCELLED.getValue().equals(stage)) {
            scmSyncService.cancelInScm(cid, uid, pr);
        }
        // mapping state to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId())
                .orElse(new PurchaseRequisition());
        if (purchaseRequisition.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu mua hàng");
        } else {
            purchaseRequisition.setState(stage);
            purchaseRequisitionRepository.save(purchaseRequisition);
        }
        // end

        pr.setPrState(stage);
        // Mốc thời điểm duyệt / đổi trạng thái: job thử đồng bộ lại scm-po tính cửa sổ thử theo cột này
        pr.setModifiedDate(Instant.now());
        repo.save(pr);

        // Tích hợp PO-GR: YCMS đã duyệt -> đồng bộ sang PR scm-po sau khi giao dịch duyệt commit
        // (listener tự bỏ qua khi công ty không bật tích hợp)
        if (ProcurementRequestStateEnum.APPROVED.getValue().equals(stage)) {
            eventPublisher.publishEvent(new ProcurementRequestScmApprovedEvent(cid, uid, pr.getId()));
        }

        /*
         * if (ProcurementRequestStateEnum.CANCELLED.getValue().equals(stage)) {
         * try {
         * cancelIntegration(cid, uid, pr.getId());
         * } catch (Exception e) {
         * throw new BusinessException("Lỗi khi hủy tích hợp ngân sách: " +
         * e.getMessage());
         * }
         * return;
         * }
         */

        Integer stateFm = null;
        if (ProcurementRequestStateEnum.PENDING.getValue().equals(stage)) {
            stateFm = 2; // 2 chờ phê duyệt
        } else if (ProcurementRequestStateEnum.APPROVED.getValue().equals(stage)) {
            stateFm = 1; // 1 đã phê duyệt
        } else if (ProcurementRequestStateEnum.COMPLETED.getValue().equals(stage)) {
            stateFm = 1; // 1 hoàn thành
        } else if (ProcurementRequestStateEnum.CANCELLED.getValue().equals(stage)) {
            stateFm = 3; // 3 từ chối
            // cancelIntegration(cid, uid, pr.getId());
        } else if (ProcurementRequestStateEnum.NEW.getValue().equals(stage)) {
            stateFm = 5; // 5 mới
        } else if (ProcurementRequestStateEnum.REJECT.getValue().equals(stage)) {
            stateFm = 6; // 3 trả lai
        } else if (ProcurementRequestStateEnum.RETURNED.getValue().equals(stage)) {
            stateFm = 6; // 6 trả lại
        } else {
            throw new BusinessException("Trạng thái không hợp lệ");
        }
        // YCMS của tenant không bật fm-check không có budgetSpendingId -> không có gì để
        // đồng bộ, bỏ qua thay vì gọi FM với id null (sẽ lỗi và chặn luồng phê duyệt).
        if (!fmGateService.isFmEnabled(cid, uid) || pr.getBudgetSpendingId() == null) {
            LOGGER.info("Skip sync stage to FM (FM disabled or no budget spending): prCode: {}, prId: {}, stage: {}",
                    pr.getPrCode(), pr.getId(), stage);
            return;
        }
        try {
            if (stateFm == null) {
                throw new BusinessException("Trạng thái không hợp lệ");
            }
            LOGGER.info("Sync stage to FM: {}, prCode: {}, prId: {}, stateFm: {}", stage, pr.getPrCode(), pr.getId(),
                    stateFm);
            IntegratedTransactionResponse fmResponse = shareTransactionAPI.changeStatus(RequestContext.of(cid, uid),
                    pr.getBudgetSpendingId(), stateFm);
        } catch (Exception e) {
            LOGGER.error("Error while syncing stage: {}", e.getMessage());
            throw new BusinessException("Lỗi khi đồng bộ trạng thái: " + e.getMessage());
        }

    }

    public List<ProcurementRequestDetailDto> getReportDetail(Long cid, ReportSearchDto rq) {
        return repo.getReportDetail(
                cid,
                ObjectUtils.isEmpty(rq.getDepartmentIds()) ? List.of("-1") : rq.getDepartmentIds(),
                rq.getFromDate(),
                rq.getToDate())
                .stream()
                .map(result -> {
                    BigDecimal total = toBigDecimal(result[7]);
                    ProcurementRequestDetailDto dto = new ProcurementRequestDetailDto(
                            (String) result[0],
                            (String) result[1],
                            (String) result[2],
                            toDate(result[3]),
                            (String) result[4],
                            (String) result[5],
                            (String) result[6],
                            total);
                    BigDecimal completed = toBigDecimal(result[8]);
                    dto.setCompleted(completed);
                    dto.setNotCompleted(total.subtract(completed));
                    return dto;
                }).toList();
    }

    public ResponseEntity<?> exportReportDetail(Long cid, String uid, String jsonData, String exportType)
            throws Exception {
        ReportSearchDto request;

        try {
            // findAndRegisterModules: đăng ký JavaTimeModule để đọc được fromDate/toDate (LocalDate).
            ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
            jsonData = jsonData.replace("\n", StringUtils.EMPTY).replace(" ", StringUtils.EMPTY);
            request = objectMapper.readValue(jsonData, ReportSearchDto.class);
        } catch (Exception e) {
            // LOGGER.error(e.getMessage());
            throw new BusinessException("Error converting JSON to DTO");
        }

        List<ProcurementRequestDetailDto> result = getReportDetail(cid, request);

        List<FundDto> fundDtoList = ebiddingMdShareService.getFundAll(cid, uid);
        List<OrgDto> orgDtoList = hcmService.getAllOrg(cid, uid);

        BigDecimal sumTotal = BigDecimal.valueOf(0);
        BigDecimal sumCompleted = BigDecimal.valueOf(0);
        BigDecimal sumNotCompleted = BigDecimal.valueOf(0);

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = result
                .stream()
                .map(dto -> {
                    // Truyền data vào từng dòng
                    Map<String, Object> rowData = new LinkedHashMap<>();
                    rowData.put("stt", rowIndex.getAndIncrement());

                    for (OrgDto o : orgDtoList) {
                        if (o.getId().toString().equals(dto.getDepartmentId())) {
                            rowData.put("department", o.getName());
                            break;
                        }
                    }

                    rowData.put("prName", dto.getPrName());

                    String approvalTime = DateFormatter.toFormat(dto.getApprovalTime(), "dd/MM/yyyy");
                    rowData.put("approvalTime", approvalTime);

                    String usageTime = DateFormatter.toFormat(dto.getUsageTime(), "dd/MM/yyyy");
                    rowData.put("usageTime", usageTime);

                    BigDecimal totalValue = org.apache.commons.lang3.ObjectUtils.isNotEmpty(dto.getTotalValue())
                            ? dto.getTotalValue()
                            : BigDecimal.ZERO;
                    String valueTotalValue = ENumberUtils.formatAmount(totalValue);
                    rowData.put("totalValue", valueTotalValue);

                    BigDecimal completed = org.apache.commons.lang3.ObjectUtils.isNotEmpty(dto.getCompleted())
                            ? dto.getCompleted()
                            : BigDecimal.ZERO;
                    String valueCompleted = ENumberUtils.formatAmount(completed);
                    rowData.put("completed", valueCompleted);

                    BigDecimal notCompleted = org.apache.commons.lang3.ObjectUtils.isNotEmpty(dto.getNotCompleted())
                            ? dto.getNotCompleted()
                            : BigDecimal.ZERO;
                    String valueNotCompleted = ENumberUtils.formatAmount(notCompleted);
                    rowData.put("notCompleted", valueNotCompleted);

                    for (FundDto f : fundDtoList) {
                        if (f.getId().toString().equals(dto.getCapitalSourceId())) {
                            rowData.put("capitalSource", f.getName());
                            break;
                        }
                    }

                    rowData.put("description", dto.getDescription());

                    sumTotal.add(dto.getTotalValue());
                    sumCompleted.add(dto.getCompleted());
                    sumNotCompleted.add(dto.getNotCompleted());

                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);

                    return excelRow;
                })
                .collect(Collectors.toList());

        Map<String, Object> rowData = new LinkedHashMap<>();
        rowData.put("prName", "Tổng cộng");
        rowData.put("totalValue", ENumberUtils.formatAmount(sumTotal));
        rowData.put("completed", ENumberUtils.formatAmount(sumCompleted));
        rowData.put("notCompleted", ENumberUtils.formatAmount(sumNotCompleted));

        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);

        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetail();

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();

        MultipartFile file = null;

        return ExcelUtils.processExportData(file, listDataFieldsTemplate, excelHeaders, excelRows, exportType);
    }

    protected List<ExcelHeader> renderExcelHeaderReportDetail() {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        Map<String, Object> styleAlignLeft = new HashMap<>();
        styleAlignLeft.put("align", "left");

        Map<String, Object> styleAlignRight = new HashMap<>();
        styleAlignRight.put("align", "right");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("department", new ExcelHeaderDTO("Phòng ban/Trung tâm", styleAlignCenter));
        renderHeaderExcel.put("prName", new ExcelHeaderDTO("Yêu cầu mua sắm", styleAlignCenter));
        renderHeaderExcel.put("approvalTime", new ExcelHeaderDTO("Thời gian phê duyệt", styleAlignCenter));
        renderHeaderExcel.put("usageTime", new ExcelHeaderDTO("Thời gian phê duyệt", styleAlignCenter));
        renderHeaderExcel.put("totalValue", new ExcelHeaderDTO("Giá trị tổng", styleAlignCenter));
        renderHeaderExcel.put("completed", new ExcelHeaderDTO("Đã thực hiện", styleAlignCenter));
        renderHeaderExcel.put("notCompleted", new ExcelHeaderDTO("Chưa thực hiện", styleAlignCenter));
        renderHeaderExcel.put("capitalSource", new ExcelHeaderDTO("Nguồn vốn", styleAlignCenter));
        renderHeaderExcel.put("description", new ExcelHeaderDTO("Ghi chú/HĐ tham chiếu", styleAlignCenter));

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }

    public String sendEmailInvite(EmailSendDto dto, Long cid, String uid, Long id) {
        dto.setBody(null);
        List<ProcurementRequestItem> itemList = itemRepo.findAllByProcurementRequestId(id);
        List<ProcurementRequestItemDto> listDto = itemList.stream()
                .map(ProcurementRequestItem::toDTO)
                .collect(Collectors.toList());

        // Tạo bảng HTML từ danh sách
        StringBuilder tableContent = new StringBuilder();
        for (int i = 0; i < listDto.size(); i++) {
            ProcurementRequestItemDto item = listDto.get(i);
            tableContent.append("<tr>")
                    .append("<td>").append(i + 1).append("</td>") // STT
                    .append("<td>").append(item.getItemName() == null ? "" : item.getItemName()).append("</td>") // Mã
                                                                                                                 // SP
                    .append("<td>").append(item.getItemCode() == null ? "" : item.getItemCode()).append("</td>") // Mã
                                                                                                                 // SP
                    .append("<td>").append(item.getItemUnit() == null ? "" : item.getItemUnit()).append("</td>") // Đơn
                                                                                                                 // vị
                    .append("<td>").append(item.getItemSpec() == null ? "" : item.getItemSpec()).append("</td>") // Quy
                                                                                                                 // cách
                    .append("<td>").append(item.getItemQuantity() == null ? "" : item.getItemQuantity()).append("</td>") // Số
                                                                                                                         // lượng
                    .append("</tr>");
        }

        // HTML email với bảng dữ liệu
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html lang=\"vi\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>Bảng Yêu Cầu Mua Hàng</title>\n" +
                "    <style>\n" +
                "        table { width: 80%; border-collapse: collapse; margin: 20px 0; }\n" +
                "        th, td { border: 1px solid black; padding: 8px; text-align: left; }\n" +
                "        th { background-color: #f2f2f2; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <h2>Danh sách yêu cầu mua hàng</h2>\n" +
                "    <table>\n" +
                "        <thead>\n" +
                "            <tr>\n" +
                "                <th>#</th>\n" +
                "                <th>Tên SP</th>\n" +
                "                <th>Mã SP</th>\n" +
                "                <th>Đơn vị</th>\n" +
                "                <th>Thông số kỹ thuật</th>\n" +
                "                <th>Số lượng</th>\n" +
                "            </tr>\n" +
                "        </thead>\n" +
                "        <tbody>\n" +
                tableContent + // Gán dữ liệu bảng vào đây
                "        </tbody>\n" +
                "    </table>\n" +
                "</body>\n" +
                "</html>";

        Map<String, Object> mappers = new HashMap<>();
        mappers.put("itemContent", htmlContent); // Dùng key phù hợp với template email
        mappers.put("body", dto.getBody()); // Dùng key phù hợp với template email

        Map<String, List<String>> to = new HashMap<>();
        List<String> tos = new ArrayList<>(dto.getTos());
        // tos.addAll(Arrays.asList("sonnh@sicix.com.vn", "hoangnm@sicix.com.vn"));
        to.put(EMAILS_KEY, tos);
        to.put(CC, dto.getCc());

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.INVITE.getValue()), to,
                EventCodeEnum.INVITE.getValue());

        return "Send success";
    }

    // Hàm format tiền VNĐ
    private String formatCurrency(BigDecimal amount) {
        if (amount == null)
            return "0 VND";
        return String.format("%,.0f VND", amount);
    }

    private void sendNotificationToVendor(Long companyId, String uid,
            Map<String, Object> mappers, Set<String> actions,
            Map<String, List<String>> to, String code) {
        // send to vendor
        // Long portalCompanyId = getSystemConfig(companyId);

        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application("ebidding-service")
                .code(code)
                .locale("vi").actions(actions)
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers).to(to)
                .build();

        eventService.sendByTemplates(companyId, uid, command);
    }

    public ProcurementRequestDto findByCode(Long cid, String code) {
        ProcurementRequest result = repo.findByCompanyIdAndPrCode(cid, code).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with code: " + code)

        );
        return result.toDto(result, new ArrayList<>(), null);
    }

    /**
     * Cột ngày/giờ từ native query: Hibernate 6 trả java.time (Instant / OffsetDateTime / LocalDateTime…)
     * thay vì java.util.Date / java.sql.Timestamp như trước → không ép cứng kiểu, xử lý theo từng loại.
     */
    private Instant toDate(Object o) {
        if (o == null) return null;
        if (o instanceof Instant instant) return instant;
        if (o instanceof java.time.OffsetDateTime odt) return odt.toInstant();
        if (o instanceof java.time.ZonedDateTime zdt) return zdt.toInstant();
        if (o instanceof java.time.LocalDateTime ldt) return ldt.atZone(java.time.ZoneId.systemDefault()).toInstant();
        if (o instanceof java.time.LocalDate ld) return ld.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
        if (o instanceof java.sql.Date sqlDate) return sqlDate.toLocalDate().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
        if (o instanceof Date date) return date.toInstant();
        throw new IllegalArgumentException("Không đổi được kiểu ngày: " + o.getClass().getName());
    }

    private BigDecimal toBigDecimal(Object o) {
        return o != null ? (BigDecimal) o : BigDecimal.valueOf(0);
    }

    public ResponseEntity<?> exportTemplate(Long cid, String optional, Boolean isNotCurrency) throws Exception {

        LinkedList<ExcelHeader> listHeader = new LinkedList<>();
        Map<String, Object> styleYellow = getStyleYellow();
        Map<String, Object> styleGray = getStyleGray();

        listHeader.add(new ExcelHeader("stt",
                Constants.getLocalisedText("common-ordinal-number"), styleGray,
                getPropsWith(8 * 256)));
        listHeader.add(new ExcelHeader("item-code",
                Constants.getLocalisedText("procurement-request-item-code"),
                styleYellow,
                getPropsWith(35 * 256), // hiển thị dạng "Mã - Tên" khi chọn từ dropdown
                "User cần chọn HHDV cần mua sắm (dropdown hiển thị Mã - Tên)\nUser có thể vào Sheet \"Dữ liệu Danh mục\" để copy nhiều mã hàng hóa và dán vào cột"));

        listHeader.add(new ExcelHeader("item-name",
                Constants.getLocalisedText("procurement-request-item-name"), styleGray,
                getPropsWith(40 * 256),
                "Dữ liệu tự động fill khi chọn Mã HHDV"));
        listHeader.add(new ExcelHeader("explain",
                Constants.getLocalisedText("procurement-request-explain"), styleGray,
                getPropsWith(20 * 256),
                "Dữ liệu tự động fill khi chọn Mã HHDV"));
        // Mục đích mua sắm (sau Diễn giải HHDV) – style riêng, không có dấu * bắt buộc
        listHeader.add(new ExcelHeader("purchase-purpose",
                Constants.getLocalisedText("procurement-request-purchase-purpose"), getStyleYellow(),
                getPropsWith(20 * 256),
                "Người dùng chọn mục đích mua sắm: Mua mới / Dự phòng / Thay thế"));

        listHeader.add(new ExcelHeader("item-spec",
                Constants.getLocalisedText("procurement-request-item-spec"), styleGray,
                getPropsWith(40 * 256),
                "Dữ liệu tự động fill khi chọn Mã HHDV"));
        styleYellow.put("hasRedStar", true);
        listHeader.add(new ExcelHeader("item-unit",
                Constants.getLocalisedText("procurement-request-item-unit"), styleYellow,
                getPropsWith(15 * 256),
                "ND điền số lượng hàng hóa dịch vụ mua sắm"));
        listHeader.add(new ExcelHeader("item-quantity",
                Constants.getLocalisedText("procurement-request-item-quantity"), styleYellow,
                getPropsWith(15 * 256),
                "ND điền số lượng hàng hóa dịch vụ mua sắm"));
        listHeader.add(new ExcelHeader("item-price",
                Constants.getLocalisedText("procurement-request-item-price"), styleYellow,
                getPropsWith(20 * 256),
                "Người dùng kê khai đơn giá dự toán"));
        if (isNotCurrency.equals(Boolean.FALSE))
            listHeader.add(new ExcelHeader("item-currency",
                    Constants.getLocalisedText("procurement-request-item-currency"), styleGray,
                    getPropsWith(25 * 256)));
        // Thành tiền trước thuế = Số lượng x Đơn giá (đã bỏ cột Thuế % và Thành tiền sau thuế)
        listHeader.add(new ExcelHeader("item-total",
                Constants.getLocalisedText("procurement-request-item-total"), styleGray,
                getPropsWith(25 * 256),
                "Hệ thống tự động tính = Số lượng x Đơn giá"));
        listHeader.add(new ExcelHeader("org-code",
                Constants.getLocalisedText("procurement-request-org-code"), styleYellow,
                getPropsWith(25 * 256),
                "Người dùng chọn khoản mục phòng ban"));
        if (optional.equalsIgnoreCase(FieldUtils.OPTIONAL_BUDGET)) {
            listHeader.add(new ExcelHeader("budget",
                    Constants.getLocalisedText("procurement-request-budget"), styleYellow,
                    getPropsWith(25 * 256),
                    "Người dùng chọn khoản mục ngân sách mua sắm"));
        }

        ExcelProcurementRequestUtils utils = new ExcelProcurementRequestUtils(cid, listHeader, mdService, itemCatalogV2, optional,
                isNotCurrency);

        byte[] bytes = utils.processExportData(cid);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.builder("attachment").filename("file.xlsx").build());
        headers.setContentLength(bytes.length);

        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);

    }

    // private Map<String, Object> getStyleHeader() {
    // Map<String, Object> style = new HashMap<>();
    // style.put(StyleUtils.BOLD, true);
    // style.put(StyleUtils.BORDER_TOP, BorderStyle.THIN);
    // style.put(StyleUtils.BORDER_BOTTOM, BorderStyle.THIN);
    // style.put(StyleUtils.BORDER_LEFT, BorderStyle.THIN);
    // style.put(StyleUtils.BORDER_RIGHT, BorderStyle.THIN);
    // style.put(StyleUtils.ALIGNMENT, HorizontalAlignment.CENTER);
    // style.put(StyleUtils.VERTICAL_ALIGNMENT, VerticalAlignment.CENTER);
    // return style;
    // }

    private Map<String, Object> getStyleYellow() {
        Map<String, Object> style = new HashMap<>();
        style.put(StyleUtils.BOLD, true);
        style.put(StyleUtils.BORDER_TOP, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_BOTTOM, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_LEFT, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_RIGHT, BorderStyle.THIN);
        style.put(StyleUtils.ALIGNMENT, HorizontalAlignment.CENTER);
        style.put(StyleUtils.VERTICAL_ALIGNMENT, VerticalAlignment.CENTER);
        style.put("fillForegroundColor", IndexedColors.YELLOW.getIndex());
        style.put(StyleUtils.FILL_PATTERN, FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private Map<String, Object> getStyleGray() {
        Map<String, Object> style = new HashMap<>();
        style.put(StyleUtils.BOLD, true);
        style.put(StyleUtils.BORDER_TOP, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_BOTTOM, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_LEFT, BorderStyle.THIN);
        style.put(StyleUtils.BORDER_RIGHT, BorderStyle.THIN);
        style.put(StyleUtils.ALIGNMENT, HorizontalAlignment.CENTER);
        style.put(StyleUtils.VERTICAL_ALIGNMENT, VerticalAlignment.CENTER);
        style.put(StyleUtils.FILL_FOREGROUND_COLOR, IndexedColors.GREY_25_PERCENT.getIndex());
        style.put(StyleUtils.FILL_PATTERN, FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private Map<String, Object> getPropsWith(int width) {
        Map<String, Object> props = new ConcurrentHashMap<>();
        props.put(StyleUtils.WIDTH, width);
        return props;
    }
}
