package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.Budget;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.BudgetReportProjection;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.repository.ProcurementSummaryProjection;
import com.xdp.utils.ENumberUtils;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderChildDTO;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ProcurementRequestReportService {

    private final ProcurementRequestRepo procurementRequestRepo;
    private final BudgetService budgetService;
    private final HcmService hcmService;

    public List<ProcurementRequestReportResponse> generateProcurementSummaryReport(
            Long companyId,
            ProcurementRequestReportRequest request
    ) {
        // Validate input
        validateRequest(request);

        // Lấy dữ liệu từ DB
        List<ProcurementSummaryProjection> summaryData = procurementRequestRepo.getProcurementSummaryData(
                companyId,
                request.getDepartmentIds(),
                request.getFromYear(),
                request.getToYear(),
                ProcurementRequestStateEnum.APPROVED.getValue(),
                BiddingPackageEnum.VENDOR_SELECTION_COMPLETE.getValue()
        );

        // Group data theo department
        Map<String, List<ProcurementSummaryProjection>> groupedByDept = summaryData.stream()
                .collect(Collectors.groupingBy(ProcurementSummaryProjection::getDepartment));

        // Generate list of all years in range
        List<Integer> allYears = IntStream.rangeClosed(request.getFromYear(), request.getToYear())
                .boxed()
                .collect(Collectors.toList());

        // Convert thành response với đầy đủ các năm
        return request.getDepartmentIds().stream()
                .map(dept -> {
                    List<YearReport> yearReports = allYears.stream()
                            .map(year -> {
                                // Tìm data cho department và year tương ứng
                                ProcurementSummaryProjection data = groupedByDept
                                        .getOrDefault(dept, new ArrayList<>())
                                        .stream()
                                        .filter(d -> d.getYear().equals(year))
                                        .findFirst()
                                        .orElse(null);

                                // Nếu không có data thì trả về report với giá trị 0
                                return YearReport.builder()
                                        .year(year)
                                        .totalValue(data != null ? data.getTotalValue() : BigDecimal.ZERO)
                                        .completed(data != null ? data.getCompletedValue() : BigDecimal.ZERO)
                                        .notCompleted(data != null ? data.getNotCompletedValue() : BigDecimal.ZERO)
                                        .build();
                            })
                            .collect(Collectors.toList());

                    return ProcurementRequestReportResponse.builder()
                            .departmentId(dept)
                            .years(yearReports)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public ResponseEntity<?> exportProcurementSummary(Long cid, String uid, String jsonData, String exportType) throws Exception {
        ProcurementRequestReportRequest request;

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonData = jsonData.replace("\n", StringUtils.EMPTY).replace(" ", StringUtils.EMPTY);
            request = objectMapper.readValue(jsonData, ProcurementRequestReportRequest.class);
        } catch (Exception e) {
//            LOGGER.error(e.getMessage());
            throw new BusinessException("Error converting JSON to DTO");
        }

        List<ProcurementRequestReportResponse> result = generateProcurementSummaryReport(cid, request);

        List<OrgDto> orgDtoList = hcmService.getAllOrg(cid, uid);

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = result
                .stream()
                .map(dto -> {
//                    Truyền data vào từng dòng
                    Map<String, Object> rowData = new LinkedHashMap<>();
                    rowData.put("stt", rowIndex.getAndIncrement());

                    for(OrgDto o : orgDtoList) {
                        if(o.getId().toString().equals(dto.getDepartmentId())) {
                            rowData.put("department", o.getName());
                            break;
                        }
                    }

                    for (YearReport y : dto.getYears()) {

                        BigDecimal totalValue = ObjectUtils.isNotEmpty(y.getTotalValue()) ? y.getTotalValue() : BigDecimal.ZERO;
                        String valueTotalValue = ENumberUtils.formatAmount(totalValue);
                        String key1 = "totalValue-" + y.getYear().toString();
                        rowData.put(key1, valueTotalValue);

                        BigDecimal completed = ObjectUtils.isNotEmpty(y.getCompleted()) ? y.getCompleted() : BigDecimal.ZERO;
                        String valueCompleted = ENumberUtils.formatAmount(completed);
                        String key2 = "completed-" + y.getYear().toString();
                        rowData.put(key2, valueCompleted);

                        BigDecimal notCompleted = ObjectUtils.isNotEmpty(y.getNotCompleted()) ? y.getNotCompleted() : BigDecimal.ZERO;
                        String valueNotCompleted = ENumberUtils.formatAmount(notCompleted);
                        String key3 = "notCompleted-" + y.getYear().toString();
                        rowData.put(key3, valueNotCompleted);
                    }

                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);

                    return excelRow;
                })
                .collect(Collectors.toList());

        List<ExcelHeader> excelHeaders = renderExcelHeaderProcurementSummaryReport(request);

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();

        MultipartFile file = null;

        return ExcelUtils.processExportData(file, listDataFieldsTemplate, excelHeaders, excelRows, exportType);
    }

    protected List<ExcelHeader> renderExcelHeaderProcurementSummaryReport(ProcurementRequestReportRequest request) {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        Map<String, Object> styleAlignLeft = new HashMap<>();
        styleAlignLeft.put("align", "left");

        Map<String, Object> styleAlignRight = new HashMap<>();
        styleAlignRight.put("align", "right");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("department", new ExcelHeaderDTO("Phòng ban/Trung tâm", styleAlignCenter));
        for (Integer i = request.getFromYear(); i <= request.getToYear(); i++) {
            ExcelHeaderDTO yearHeader = new ExcelHeaderDTO(String.valueOf(i), styleAlignCenter);

            List<ExcelHeaderChildDTO> headerChildren = new ArrayList<>();
            String key1 = "totalValue-" + i;
            String key2 = "completed-" + i;
            String key3 = "notCompleted-" + i;

            headerChildren.add(new ExcelHeaderChildDTO(key1, "Tổng giá trị", styleAlignCenter));
            headerChildren.add(new ExcelHeaderChildDTO(key2, "Đã thực hiện", styleAlignCenter));
            headerChildren.add(new ExcelHeaderChildDTO(key3, "Chưa thực hiện", styleAlignCenter));

            yearHeader.setChildren(headerChildren);

            renderHeaderExcel.put("year" + i, yearHeader);
        }

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }

    public List<BudgetReportResponse> getBudgetUtilizationReport(
            Long companyId,
            String departmentId,
            Integer year
    ) {
        List<BudgetReportProjection> reportData = new ArrayList<>();
//        List<BudgetReportProjection> reportData = procurementRequestRepo.getBudgetUtilizationData(
//                companyId,
//                departmentId,
//                year,
//                ProcurementRequestStateEnum.APPROVED.getValue()
//        );

        Map<String, List<BudgetReportProjection>> groupedByAccount = reportData.stream()
                .collect(Collectors.groupingBy(BudgetReportProjection::getAccountId));

        return groupedByAccount.entrySet().stream()
                .map(entry -> {
                    String accountId = entry.getKey();
                    List<BudgetReportProjection> accountData = entry.getValue();
                    List<BudgetReportYearDto> allReports = new ArrayList<>();

                    // 1. Tạo báo cáo năm
                    BigDecimal totalYearAmount = accountData.stream()
                            .map(BudgetReportProjection::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    allReports.add(BudgetReportYearDto.builder()
                            .year(String.valueOf(year))
                            .plannedBudget("0")
                            .usedAmount(totalYearAmount)
                            .remainingAmount(BigDecimal.ZERO)
                            .build());

                    // 2. Tạo báo cáo theo tháng
                    for (BudgetReportProjection data : accountData) {
                        String monthKey = String.format("%02d/%d", data.getMonth(), year);
                        allReports.add(BudgetReportYearDto.builder()
                                .year(monthKey)
                                .plannedBudget("0")
                                .usedAmount(data.getTotalAmount())
                                .remainingAmount(BigDecimal.ZERO)
                                .build());
                    }

                    // 3. Tạo báo cáo theo quý
                    Map<String, BigDecimal> quarterlyAmounts = accountData.stream()
                            .collect(Collectors.groupingBy(
                                    data -> String.format("%s/%d", data.getQuarter(), year),
                                    Collectors.reducing(BigDecimal.ZERO,
                                            BudgetReportProjection::getTotalAmount,
                                            BigDecimal::add)
                            ));

                    quarterlyAmounts.forEach((quarter, amount) -> {
                        allReports.add(BudgetReportYearDto.builder()
                                .year(quarter)
                                .plannedBudget("0")
                                .usedAmount(amount)
                                .remainingAmount(BigDecimal.ZERO)
                                .build());
                    });

                    return BudgetReportResponse.builder()
                            .accountId(accountId)
                            .years(allReports)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public ResponseEntity<?> exportBudgetUtilization(Long companyId, String userId, String jsonData, String exportType) throws Exception {
        BudgetReportRequest request;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonData = jsonData.replace("\n", StringUtils.EMPTY).replace(" ", StringUtils.EMPTY);
            request = objectMapper.readValue(jsonData, BudgetReportRequest.class);
        } catch (Exception e) {
//            LOGGER.error(e.getMessage());
            throw new BusinessException("Error converting JSON to DTO");
        }

        List<BudgetReportResponse> result = getBudgetUtilizationReport(companyId, request.getDepartmentId(), request.getYear());

        List<Budget> budgetList = budgetService.getAll(companyId, userId);

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = result
                .stream()
                .map(dto -> {
//                    Truyền data vào từng dòng
                    Map<String, Object> rowData = new LinkedHashMap<>();
                    rowData.put("stt", rowIndex.getAndIncrement());

                    for(Budget b : budgetList) {
                        if(b.getId().toString().equals(dto.getAccountId())){
                            rowData.put("capitalSource", b.getTransactionTime());
                            break;
                        }
                    }

                    for (BudgetReportYearDto budgetReportYearDto : dto.getYears()) {

                        rowData.put("planned-" + budgetReportYearDto.getYear(), budgetReportYearDto.getPlannedBudget());

                        BigDecimal usedAmount = ObjectUtils.isNotEmpty(budgetReportYearDto.getUsedAmount()) ? budgetReportYearDto.getUsedAmount() : BigDecimal.ZERO;
                        String valueUsedAmount= ENumberUtils.formatAmount(usedAmount);
                        String key2 = "used-amount-" + budgetReportYearDto.getYear();
                        rowData.put(key2, valueUsedAmount);

                        BigDecimal remainAmount = ObjectUtils.isNotEmpty(budgetReportYearDto.getRemainingAmount()) ? budgetReportYearDto.getRemainingAmount() : BigDecimal.ZERO;
                        String valueRemainAmount= ENumberUtils.formatAmount(remainAmount);
                        String key3 = "remain-amount-" + budgetReportYearDto.getYear();
                        rowData.put(key3, valueRemainAmount);
                    }

                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);

                    return excelRow;
                })
                .collect(Collectors.toList());

        List<ExcelHeader> excelHeaders = renderExcelHeaderBudgetUtilizationReport(result.get(0));

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();

        MultipartFile file = null;

        return ExcelUtils.processExportData(file, listDataFieldsTemplate, excelHeaders, excelRows, exportType);
    }

    private List<ExcelHeader> renderExcelHeaderBudgetUtilizationReport(BudgetReportResponse headerRow) {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        Map<String, Object> styleAlignLeft = new HashMap<>();
        styleAlignLeft.put("align", "left");

        Map<String, Object> styleAlignRight = new HashMap<>();
        styleAlignRight.put("align", "right");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("khoan-muc", new ExcelHeaderDTO("Khoản mục", styleAlignCenter));

        for(BudgetReportYearDto year : headerRow.getYears()) {
            ExcelHeaderDTO headerDTO = new ExcelHeaderDTO(year.getYear(), styleAlignCenter);

            List<ExcelHeaderChildDTO> excelHeaderChildDTOS = new ArrayList<>();

            excelHeaderChildDTOS.add(new ExcelHeaderChildDTO("planned-" + year.getYear(), "Ngân sách kế hoạch", styleAlignCenter));
            excelHeaderChildDTOS.add(new ExcelHeaderChildDTO("used-amount-" + year.getYear(), "Số đã sử dụng", styleAlignCenter));
            excelHeaderChildDTOS.add(new ExcelHeaderChildDTO("remain-amount-" + year.getYear(), "Số còn lại", styleAlignCenter));

            headerDTO.setChildren(excelHeaderChildDTOS);

            renderHeaderExcel.put("header-" + year.getYear(), headerDTO);
        }

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }

    private void validateRequest(ProcurementRequestReportRequest request) {
        if (request.getFromYear() == null || request.getToYear() == null) {
            throw new BusinessException("Năm bắt đầu và kết thúc không được để trống");
        }

        if (request.getToYear() - request.getFromYear() > 5) {
            throw new BusinessException("Khoảng thời gian không được vượt quá 5 năm");
        }

        if (request.getDepartmentIds() == null || request.getDepartmentIds().isEmpty()) {
            throw new BusinessException("Phải chọn ít nhất một phòng ban");
        }
    }
}