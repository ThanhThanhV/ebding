package com.xdp.service;

import com.xdp.dto.NegoPartDto;
import com.xdp.dto.NegoPartItemDto;
import com.xdp.dto.ProcurementEstimateComparisonDto;
import com.xdp.dto.ProcurementEstimateComparisonPageDto;
import com.xdp.dto.ProcurementEstimateComparisonRequest;
import com.xdp.dto.PurchaseOrderStatByPrInterface;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.NegotiationContractReport;
import com.xdp.model.ProcurementRequest;
import com.xdp.repository.PurchaseOrderItemRepository;
import com.xdp.utils.JsonUtils;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BiddingPackageItemEnum;
import com.xdp.utils.enums.NegotiationStateEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Báo cáo so sánh giá trị dự toán và thực tế theo yêu cầu mua sắm (YCMS).
 * <ul>
 *   <li>Dự toán ban đầu: tổng thành tiền gồm thuế các dòng hàng YCMS.</li>
 *   <li>Dự toán điều chỉnh: tổng giá trị dự toán (totalAmount) các dòng hàng của YCMS trong gói thầu chưa hủy.</li>
 *   <li>Giá trị trúng thầu: "Giá đã chào bao gồm VAT" các phần trúng thầu ở biên bản đàm phán (BBDPHD); phần gồm
 *       nhiều YCMS thì chia theo tỷ lệ thành tiền dòng hàng của từng YCMS trong phần.</li>
 *   <li>Giá trị thực tế: tổng giá trị PO đã phê duyệt theo mã YCMS.</li>
 * </ul>
 * Không tự lấy giá trị thay thế: chưa có gói / chưa có kết quả đàm phán thì để null.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProcurementEstimateComparisonReportService {

    public static final String STATE_COMPLETED = "COMPLETED";
    public static final String STATE_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATE_NOT_STARTED = "NOT_STARTED";
    public static final String RESULT_OVER = "OVER";
    public static final String RESULT_SAVING = "SAVING";
    public static final String RESULT_EQUAL = "EQUAL";

    private static final int CHUNK = 1000;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @PersistenceContext
    private EntityManager em;

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;

    /**
     * Một trang dòng báo cáo + số tổng hợp trên toàn bộ kết quả. size null hoặc <= 0 thì trả toàn bộ (xuất Excel).
     * Không truyền cả từ ngày lẫn đến ngày thì mặc định từ đầu năm đến cuối năm hiện tại (giờ Việt Nam).
     */
    public ProcurementEstimateComparisonPageDto report(Long cid, ProcurementEstimateComparisonRequest rq) {
        ProcurementEstimateComparisonRequest request = rq == null ? new ProcurementEstimateComparisonRequest() : rq;
        if (request.getFromDate() == null && request.getToDate() == null) {
            int year = LocalDate.now(VN_ZONE).getYear();
            request.setFromDate(LocalDate.of(year, 1, 1).atStartOfDay(VN_ZONE).toInstant());
            request.setToDate(LocalDate.of(year + 1, 1, 1).atStartOfDay(VN_ZONE).toInstant().minusMillis(1));
        }
        List<ProcurementEstimateComparisonDto> rows = buildRows(cid, request);

        BigDecimal totalOriginal = sum(rows, ProcurementEstimateComparisonDto::getOriginalEstimate);
        BigDecimal totalDifference = sum(rows, ProcurementEstimateComparisonDto::getDifference);
        int size = request.getSize() == null || request.getSize() <= 0 ? rows.size() : request.getSize();
        int page = request.getPage() == null || request.getPage() < 0 ? 0 : request.getPage();
        int from = size == 0 ? 0 : Math.min(rows.size(), page * size);
        int to = Math.min(rows.size(), from + size);

        return ProcurementEstimateComparisonPageDto.builder()
                .content(new ArrayList<>(rows.subList(from, to)))
                .total(rows.size())
                .page(page)
                .pageSize(size)
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .totalOriginal(totalOriginal)
                .totalAdjusted(sumNullable(rows, ProcurementEstimateComparisonDto::getAdjustedEstimate))
                .totalWinning(sumNullable(rows, ProcurementEstimateComparisonDto::getWinningValue))
                .totalActual(sum(rows, ProcurementEstimateComparisonDto::getActualValue))
                .totalDifference(totalDifference)
                .totalRate(totalOriginal.signum() == 0 ? null
                        : totalDifference.multiply(HUNDRED).divide(totalOriginal, 2, RoundingMode.HALF_UP))
                .hasProvisional(rows.stream().anyMatch(r -> Boolean.TRUE.equals(r.getProvisional())
                        && r.getActualValue() != null && r.getActualValue().signum() != 0))
                .savingCount(rows.stream().filter(r -> RESULT_SAVING.equals(r.getCompareResult())).count())
                .overCount(rows.stream().filter(r -> RESULT_OVER.equals(r.getCompareResult())).count())
                .equalCount(rows.stream().filter(r -> RESULT_EQUAL.equals(r.getCompareResult())).count())
                .currencyCodes(rows.stream().map(r -> StringUtils.defaultIfBlank(r.getCurrencyCode(), "VND"))
                        .distinct().toList())
                .build();
    }

    private static BigDecimal sum(List<ProcurementEstimateComparisonDto> rows,
                                  java.util.function.Function<ProcurementEstimateComparisonDto, BigDecimal> getter) {
        return rows.stream().map(getter).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal sumNullable(List<ProcurementEstimateComparisonDto> rows,
                                          java.util.function.Function<ProcurementEstimateComparisonDto, BigDecimal> getter) {
        return rows.stream().map(getter).anyMatch(Objects::nonNull) ? sum(rows, getter) : null;
    }

    private List<ProcurementEstimateComparisonDto> buildRows(Long cid, ProcurementEstimateComparisonRequest request) {
        if (request.getFromDate() != null && request.getToDate() != null
                && request.getFromDate().isAfter(request.getToDate())) {
            throw new BusinessException("Từ ngày phải nhỏ hơn hoặc bằng đến ngày");
        }

        List<ProcurementRequest> requests = findRequests(cid, request);
        if (requests.isEmpty()) {
            return List.of();
        }
        List<Long> ids = requests.stream().map(ProcurementRequest::getId).toList();
        Set<String> codes = requests.stream().map(ProcurementRequest::getPrCode)
                .filter(StringUtils::isNotBlank).map(String::trim).collect(Collectors.toCollection(LinkedHashSet::new));

        Map<Long, BigDecimal> original = sumOriginalEstimate(cid, ids);
        List<Object[]> packageItems = findPackageItems(cid, codes);
        Map<String, BigDecimal> adjusted = sumAdjustedEstimate(packageItems, codes);
        Map<String, BigDecimal> winning = sumWinningValue(cid, packageItems, codes);
        Map<String, BigDecimal> actual = sumActualValue(cid, codes);

        Set<String> executionStates = normalize(request.getExecutionStates());
        Set<String> compareResults = normalize(request.getCompareResults());

        List<ProcurementEstimateComparisonDto> result = new ArrayList<>();
        for (ProcurementRequest pr : requests) {
            String code = StringUtils.trimToEmpty(pr.getPrCode());
            BigDecimal originalEstimate = original.getOrDefault(pr.getId(), BigDecimal.ZERO);
            BigDecimal actualValue = actual.getOrDefault(code, BigDecimal.ZERO);
            BigDecimal difference = actualValue.subtract(originalEstimate);
            int sign = difference.signum();

            boolean completed = ProcurementRequestStateEnum.COMPLETED.getValue().equals(pr.getPrState());
            boolean started = actualValue.signum() != 0 || adjusted.containsKey(code);
            String executionState = completed ? STATE_COMPLETED : started ? STATE_IN_PROGRESS : STATE_NOT_STARTED;
            String compareResult = sign > 0 ? RESULT_OVER : sign < 0 ? RESULT_SAVING : RESULT_EQUAL;

            if (!executionStates.isEmpty() && !executionStates.contains(executionState)) continue;
            if (!compareResults.isEmpty() && !compareResults.contains(compareResult)) continue;

            result.add(ProcurementEstimateComparisonDto.builder()
                    .id(pr.getId())
                    .prCode(pr.getPrCode())
                    .prName(pr.getPrName())
                    .requestUnitId(pr.getRequestUnitId())
                    .receivingDate(pr.getReceivingDate())
                    .currencyCode(pr.getCurrencyCode())
                    .prState(pr.getPrState())
                    .originalEstimate(originalEstimate)
                    .adjustedEstimate(adjusted.get(code))
                    .winningValue(winning.get(code))
                    .actualValue(actualValue)
                    .provisional(!completed)
                    .difference(difference)
                    .differenceRate(originalEstimate.signum() == 0 ? null
                            : difference.multiply(HUNDRED).divide(originalEstimate, 2, RoundingMode.HALF_UP))
                    .compareResult(compareResult)
                    .executionState(executionState)
                    .build());
        }
        return result;
    }

    /** YCMS đã phê duyệt hoặc đã hoàn thành, lọc theo phòng ban, ngày tạo, mã/tên. */
    private List<ProcurementRequest> findRequests(Long cid, ProcurementEstimateComparisonRequest rq) {
        StringBuilder jpql = new StringBuilder("select pr from ProcurementRequest pr where pr.companyId = :cid and pr.status = 1 "
                + "and pr.prState in (:states) ");
        Map<String, Object> params = new HashMap<>();
        params.put("cid", cid);
        params.put("states", List.of(ProcurementRequestStateEnum.APPROVED.getValue(),
                ProcurementRequestStateEnum.COMPLETED.getValue()));

        List<String> departments = rq.getDepartmentIds() == null ? List.of() : rq.getDepartmentIds().stream()
                .filter(StringUtils::isNotBlank).map(String::trim).distinct().toList();
        if (!departments.isEmpty()) {
            jpql.append("and pr.requestUnitId in (:departmentIds) ");
            params.put("departmentIds", departments);
        }
        if (rq.getFromDate() != null) {
            jpql.append("and pr.createDate >= :fromDate ");
            params.put("fromDate", rq.getFromDate());
        }
        if (rq.getToDate() != null) {
            jpql.append("and pr.createDate <= :toDate ");
            params.put("toDate", rq.getToDate());
        }
        if (StringUtils.isNotBlank(rq.getQuery())) {
            jpql.append("and (lower(pr.prCode) like :q or lower(pr.prName) like :q) ");
            params.put("q", "%" + rq.getQuery().trim().toLowerCase() + "%");
        }
        jpql.append("order by pr.createDate desc, pr.id desc");

        TypedQuery<ProcurementRequest> query = em.createQuery(jpql.toString(), ProcurementRequest.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    /** Dự toán ban đầu: tổng thành tiền + thuế các dòng hàng YCMS. */
    private Map<Long, BigDecimal> sumOriginalEstimate(Long cid, List<Long> ids) {
        Map<Long, BigDecimal> result = new HashMap<>();
        for (List<Long> chunk : chunks(ids)) {
            List<Object[]> rows = em.createQuery("select pri.procurementRequestId, "
                            + "sum(coalesce(pri.itemTotal, 0) + coalesce(pri.itemTotal, 0) * coalesce(pri.tax, 0) / 100) "
                            + "from ProcurementRequestItem pri where pri.companyId = :cid and pri.status = 1 "
                            + "and pri.procurementRequestId in (:ids) group by pri.procurementRequestId", Object[].class)
                    .setParameter("cid", cid)
                    .setParameter("ids", chunk)
                    .getResultList();
            rows.forEach(r -> result.put((Long) r[0], toBigDecimal(r[1])));
        }
        return result;
    }

    /**
     * Toàn bộ dòng hàng (chưa hủy) của các gói thầu chưa hủy có chứa YCMS:
     * [biddingPackageCode, partCode, prNumber, totalAmount].
     */
    private List<Object[]> findPackageItems(Long cid, Set<String> codes) {
        Set<String> packageCodes = new HashSet<>();
        for (List<String> chunk : chunks(new ArrayList<>(codes))) {
            packageCodes.addAll(em.createQuery("select distinct bpi.biddingPackageCode from BiddingPackageItem bpi "
                            + "where bpi.companyId = :cid and trim(bpi.prNumber) in (:codes)", String.class)
                    .setParameter("cid", cid)
                    .setParameter("codes", chunk)
                    .getResultList());
        }
        packageCodes.remove(null);
        List<Object[]> rows = new ArrayList<>();
        for (List<String> chunk : chunks(new ArrayList<>(packageCodes))) {
            rows.addAll(em.createQuery("select bpi.biddingPackageCode, bpi.partCode, trim(bpi.prNumber), bpi.totalAmount "
                            + "from BiddingPackageItem bpi, BiddingPackage bp "
                            + "where bp.code = bpi.biddingPackageCode and bp.companyId = bpi.companyId "
                            + "and bpi.companyId = :cid and bpi.biddingPackageCode in (:packageCodes) "
                            + "and (bpi.state is null or bpi.state <> :itemCanceled) "
                            + "and (bp.state is null or bp.state not in (:packageCanceled))", Object[].class)
                    .setParameter("cid", cid)
                    .setParameter("packageCodes", chunk)
                    .setParameter("itemCanceled", BiddingPackageItemEnum.CANCELED.getValue())
                    .setParameter("packageCanceled", List.of(BiddingPackageEnum.CANCEL.getValue(),
                            BiddingPackageEnum.CANCEL_RE_BIDDING.getValue()))
                    .getResultList());
        }
        return rows;
    }

    /** Dự toán điều chỉnh: tổng giá trị dự toán dòng hàng của YCMS trong các gói thầu. */
    private Map<String, BigDecimal> sumAdjustedEstimate(List<Object[]> packageItems, Set<String> codes) {
        Map<String, BigDecimal> result = new HashMap<>();
        for (Object[] r : packageItems) {
            String prNumber = (String) r[2];
            if (prNumber != null && codes.contains(prNumber)) {
                result.merge(prNumber, toBigDecimal(r[3]), BigDecimal::add);
            }
        }
        return result;
    }

    /**
     * Giá trị trúng thầu theo YCMS từ biên bản đàm phán (BBDPHD) còn hiệu lực, các phần accept = SUCCESS.
     * Mỗi (gói, phần) lấy biên bản mới nhất; giá của phần chia cho các YCMS theo tỷ lệ thành tiền dòng hàng.
     */
    private Map<String, BigDecimal> sumWinningValue(Long cid, List<Object[]> packageItems, Set<String> codes) {
        Map<String, BigDecimal> result = new HashMap<>();
        Set<String> packageCodes = packageItems.stream().map(r -> (String) r[0]).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (packageCodes.isEmpty()) {
            return result;
        }

        List<NegotiationContractReport> reports = new ArrayList<>();
        for (List<String> chunk : chunks(new ArrayList<>(packageCodes))) {
            reports.addAll(em.createQuery("select nr from NegotiationContractReport nr where nr.companyId = :cid "
                            + "and nr.type = 'BBDPHD' and nr.status = 1 and nr.task is null "
                            + "and nr.biddingState not in (:canceled) and nr.biddingCode in (:codes)",
                            NegotiationContractReport.class)
                    .setParameter("cid", cid)
                    .setParameter("canceled", List.of(NegotiationStateEnum.CANCELED_EOFFICE.getValue(),
                            NegotiationStateEnum.CANCELED_USER.getValue()))
                    .setParameter("codes", chunk)
                    .getResultList());
        }
        // Biên bản mới nhất trước để mỗi (gói, phần) chỉ tính một lần
        reports.sort(Comparator.comparing(NegotiationContractReport::getId, Comparator.nullsFirst(Comparator.naturalOrder()))
                .reversed());

        // Tỷ lệ dự phòng theo dòng hàng gói thầu khi dòng hàng trong biên bản không có mã YCMS
        Map<String, Map<String, BigDecimal>> packageWeights = new HashMap<>();
        for (Object[] r : packageItems) {
            if (r[2] == null) continue;
            String key = partKey((String) r[0], (String) r[1]);
            packageWeights.computeIfAbsent(key, k -> new HashMap<>()).merge((String) r[2], toBigDecimal(r[3]), BigDecimal::add);
            if (r[1] != null) packageWeights.computeIfAbsent(partKey((String) r[0], null), k -> new HashMap<>())
                    .merge((String) r[2], toBigDecimal(r[3]), BigDecimal::add);
        }

        Set<String> counted = new HashSet<>();
        for (NegotiationContractReport report : reports) {
            List<NegoPartDto> parts;
            try {
                parts = JsonUtils.fromJsonArray(report.getPart(), NegoPartDto.class);
            } catch (Exception e) {
                log.warn("Bỏ qua biên bản đàm phán {}: không đọc được phần ({})", report.getId(), e.getMessage());
                continue;
            }
            if (parts == null) continue;
            for (NegoPartDto part : parts) {
                if (part == null || !"SUCCESS".equals(part.getAccept()) || part.getGeneralTotalAmount() == null) continue;
                String key = partKey(report.getBiddingCode(), part.getPartCode());
                if (!counted.add(key)) continue;

                Map<String, BigDecimal> weights = new HashMap<>();
                if (part.getTotalPrice() != null) {
                    for (NegoPartItemDto item : part.getTotalPrice()) {
                        if (item == null || StringUtils.isBlank(item.getPrNumber())) continue;
                        weights.merge(item.getPrNumber().trim(),
                                item.getTotalAmount() == null ? BigDecimal.ZERO : BigDecimal.valueOf(item.getTotalAmount()),
                                BigDecimal::add);
                    }
                }
                if (weights.isEmpty()) {
                    weights = packageWeights.getOrDefault(key,
                            packageWeights.getOrDefault(partKey(report.getBiddingCode(), null), Map.of()));
                }
                distribute(result, BigDecimal.valueOf(part.getGeneralTotalAmount()), weights, codes);
            }
        }
        return result;
    }

    /** Chia giá của phần cho các YCMS theo tỷ lệ; chỉ một YCMS thì nhận trọn. */
    private void distribute(Map<String, BigDecimal> result, BigDecimal amount, Map<String, BigDecimal> weights,
                            Set<String> codes) {
        if (weights.isEmpty()) return;
        if (weights.size() == 1) {
            String only = weights.keySet().iterator().next();
            if (codes.contains(only)) result.merge(only, amount, BigDecimal::add);
            return;
        }
        BigDecimal total = weights.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        for (Map.Entry<String, BigDecimal> e : weights.entrySet()) {
            if (!codes.contains(e.getKey())) continue;
            BigDecimal share = total.signum() == 0
                    ? amount.divide(BigDecimal.valueOf(weights.size()), 0, RoundingMode.HALF_UP)
                    : amount.multiply(e.getValue()).divide(total, 0, RoundingMode.HALF_UP);
            result.merge(e.getKey(), share, BigDecimal::add);
        }
    }

    /** Giá trị thực tế: tổng giá trị PO đã phê duyệt theo mã YCMS. */
    private Map<String, BigDecimal> sumActualValue(Long cid, Set<String> codes) {
        Map<String, BigDecimal> result = new HashMap<>();
        for (List<String> chunk : chunks(new ArrayList<>(codes))) {
            result.putAll(purchaseOrderItemRepository.summarizeByPrCodes(cid, chunk).stream()
                    .filter(s -> s.getPrCode() != null)
                    .collect(Collectors.toMap(s -> s.getPrCode().trim(),
                            s -> s.getTotalAmount() == null ? BigDecimal.ZERO : s.getTotalAmount(),
                            BigDecimal::add)));
        }
        return result;
    }

    private static String partKey(String packageCode, String partCode) {
        return packageCode + "|" + StringUtils.defaultString(partCode, "*");
    }

    private static Set<String> normalize(List<String> values) {
        return values == null ? Set.of() : values.stream().filter(StringUtils::isNotBlank).map(String::trim)
                .collect(Collectors.toSet());
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal b) return b;
        if (value instanceof Number n) return new BigDecimal(n.toString());
        return new BigDecimal(value.toString());
    }

    private static <T> List<List<T>> chunks(List<T> values) {
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < values.size(); i += CHUNK) {
            result.add(values.subList(i, Math.min(values.size(), i + CHUNK)));
        }
        return result;
    }
}
