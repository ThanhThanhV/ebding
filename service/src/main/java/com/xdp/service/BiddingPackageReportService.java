package com.xdp.service;

import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.BiddingPackageReportDto;
import com.xdp.lib.tenant.TenantNotFoundException;
import com.xdp.repository.BiddingPackageItemRepository;
import com.xdp.repository.ProcurementRequestRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BiddingPackageReportService {

    private final BiddingPackageService biddingPackageService;
    private final ProcurementRequestRepo procurementRequestRepo;
    private final BiddingPackageItemRepository biddingPackageItemRepository;

    /**
     * @param departmentIds     phòng ban = đơn vị yêu cầu (requestUnitId) của YCMS trong gói
     * @param shoppingSectorIds lĩnh vực mua sắm đã lưu trên dòng hàng của gói
     * @param fromDate          từ ngày tạo gói (trọn ngày, giờ Việt Nam)
     * @param toDate            đến ngày tạo gói (trọn ngày, giờ Việt Nam)
     */
    public Page<BiddingPackageReportDto> report(Long companyId, String userId, String query,
                                                List<String> departmentIds, List<Long> shoppingSectorIds,
                                                Instant fromDate, Instant toDate, Pageable pageable)
            throws TenantNotFoundException {
        // Tái dùng nguyên luồng lọc + phân quyền của GET /bidding-package (từ/đến ngày = ngày tạo gói)
        Page<BiddingPackageDto> packages = biddingPackageService.newFilter(companyId, userId, query,
                null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, toDate, fromDate,
                1, null, null, null, null, null, false, null, shoppingSectorIds, departmentIds, pageable);

        List<BiddingPackageDto> pkgs = packages.getContent();
        List<List<String>> codesByPackage = new ArrayList<>(pkgs.size());
        Set<String> allCodes = new LinkedHashSet<>();
        for (BiddingPackageDto bp : pkgs) {
            List<String> codes = splitCodes(bp.getPrNumbers());
            codesByPackage.add(codes);
            allCodes.addAll(codes);
        }

        Map<String, PrSum> prByCode = new HashMap<>();
        if (!allCodes.isEmpty()) {
            for (Object[] row : procurementRequestRepo.sumItemTotalByPrCodes(companyId, new ArrayList<>(allCodes))) {
                PrSum s = new PrSum(
                        row[0] == null ? null : ((Number) row[0]).longValue(),
                        (String) row[2],
                        toBigDecimal(row[3]));
                prByCode.putIfAbsent((String) row[1], s);
            }
        }

        // Lĩnh vực mua sắm đã lưu trên dòng hàng (không tra MD) — 1 truy vấn cho cả trang
        Map<String, List<Long>> sectorsByPackage = new HashMap<>();
        List<String> packageCodes = pkgs.stream().map(BiddingPackageDto::getCode).filter(Objects::nonNull).distinct().toList();
        if (!packageCodes.isEmpty()) {
            for (Object[] row : biddingPackageItemRepository.findSectorIdsByPackageCodes(companyId, packageCodes)) {
                sectorsByPackage.computeIfAbsent((String) row[0], k -> new ArrayList<>()).add((Long) row[1]);
            }
        }

        List<BiddingPackageReportDto> content = new ArrayList<>(pkgs.size());
        for (int idx = 0; idx < pkgs.size(); idx++) {
            BiddingPackageDto bp = pkgs.get(idx);
            List<String> codes = codesByPackage.get(idx);
            List<BiddingPackageReportDto.PrRef> prs = new ArrayList<>(codes.size());
            BigDecimal total = BigDecimal.ZERO;
            for (String code : codes) {
                PrSum s = prByCode.get(code);
                if (s == null) {
                    prs.add(new BiddingPackageReportDto.PrRef(null, code, null));
                } else {
                    prs.add(new BiddingPackageReportDto.PrRef(s.id(), code, s.requestUnitId()));
                    total = total.add(s.total());
                }
            }
            content.add(BiddingPackageReportDto.builder()
                    .id(bp.getId())
                    .code(bp.getCode())
                    .name(bp.getName())
                    .biddingType(bp.getBiddingType())
                    .fundResource(bp.getFundResource())
                    .currencyCode(bp.getCurrencyCode())
                    .prs(prs)
                    .shoppingSectorIds(sectorsByPackage.getOrDefault(bp.getCode(), List.of()))
                    .totalAmount(total)
                    .build());
        }

        return new PageImpl<>(content, pageable, packages.getTotalElements());
    }

    private static List<String> splitCodes(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }

    private static BigDecimal toBigDecimal(Object o) {
        if (o == null) {
            return BigDecimal.ZERO;
        }
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    private record PrSum(Long id, String requestUnitId, BigDecimal total) {
    }
}
