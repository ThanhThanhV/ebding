package com.xdp.service.erp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Chỉ mục dòng gói mua sắm -> dòng PR scm-po (scm_pr_line_id), dựng từ
 * {@code BiddingPackageItemRepository.findScmPrLinesByPackage}.
 *
 * <p>Chỉ trả id khi khớp DUY NHẤT; khớp nhiều dòng (cùng mã hàng của nhiều YCMS mà không phân biệt được) thì
 * trả null — không bao giờ đoán.
 */
public final class ScmPrLineIndex {

    /** refType ghi vào contract_item khi refId là id dòng PR scm-po. */
    public static final String REF_TYPE = "SCM_PR_LINE";

    public record Line(String packageItemId, String prCode, String itemCode, Long scmPrLineId) {
    }

    private final List<Line> lines;
    private final Map<String, Long> byPackageItem = new HashMap<>();
    private final Map<String, List<Long>> byPrAndItem = new HashMap<>();
    private final Map<String, List<Long>> byItem = new HashMap<>();

    private ScmPrLineIndex(List<Line> lines) {
        this.lines = lines;
        for (Line l : lines) {
            if (l.scmPrLineId() == null) {
                continue;
            }
            byPackageItem.put(l.packageItemId(), l.scmPrLineId());
            byPrAndItem.computeIfAbsent(key(l.prCode(), l.itemCode()), k -> new ArrayList<>()).add(l.scmPrLineId());
            byItem.computeIfAbsent(norm(l.itemCode()), k -> new ArrayList<>()).add(l.scmPrLineId());
        }
    }

    public static ScmPrLineIndex of(List<Object[]> rows) {
        List<Line> lines = new ArrayList<>();
        if (rows != null) {
            for (Object[] r : rows) {
                lines.add(new Line(str(r[0]), str(r[1]), str(r[2]), r[3] == null ? null : Long.valueOf(String.valueOf(r[3]))));
            }
        }
        return new ScmPrLineIndex(lines);
    }

    public List<Line> lines() {
        return lines;
    }

    public Long byPackageItem(String packageItemId) {
        return packageItemId == null ? null : byPackageItem.get(packageItemId);
    }

    /** Theo mã YCMS + mã hàng; không có mã YCMS thì theo mã hàng. Chỉ trả khi duy nhất. */
    public Long byPrAndItem(String prCode, String itemCode) {
        if (prCode != null && !prCode.isBlank()) {
            return unique(byPrAndItem.get(key(prCode, itemCode)));
        }
        return unique(byItem.get(norm(itemCode)));
    }

    private static Long unique(List<Long> ids) {
        if (ids == null) {
            return null;
        }
        List<Long> distinct = ids.stream().filter(Objects::nonNull).distinct().toList();
        return distinct.size() == 1 ? distinct.get(0) : null;
    }

    private static String key(String prCode, String itemCode) {
        return norm(prCode) + "|" + norm(itemCode);
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim();
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
