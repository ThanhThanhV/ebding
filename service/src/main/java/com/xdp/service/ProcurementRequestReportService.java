package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.repository.BudgetReportProjection;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.repository.ProcurementSummaryProjection;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ProcurementRequestReportService {

    private final ProcurementRequestRepo procurementRequestRepo;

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