package com.xdp.utils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Tham số lọc chứng từ theo lĩnh vực mua sắm, đọc cột shopping_sector_id ĐÃ LƯU trên dòng hàng (không tra MD),
 * cho query dạng
 * {@code (:sectorFilter = 0 OR exists (select 1 from <Item> i where i.<cha> = p.<khoá> and i.shoppingSectorId IN :sectorIds))}.
 * Dùng {@link #flag()} cho :sectorFilter và {@link #ids()} cho :sectorIds (không bao giờ rỗng để IN hợp lệ).
 */
public record ShoppingSectorFilter(List<Long> sectorIds) {

    public static final ShoppingSectorFilter OFF = new ShoppingSectorFilter(List.of());

    /** {@code shoppingSectorIds} null/rỗng ⇒ {@link #OFF} (không lọc). */
    public static ShoppingSectorFilter of(Collection<Long> shoppingSectorIds) {
        if (shoppingSectorIds == null) {
            return OFF;
        }
        List<Long> ids = shoppingSectorIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? OFF : new ShoppingSectorFilter(ids);
    }

    public boolean active() {
        return !sectorIds.isEmpty();
    }

    public int flag() {
        return active() ? 1 : 0;
    }

    public List<Long> ids() {
        return active() ? sectorIds : List.of(-1L);
    }
}
