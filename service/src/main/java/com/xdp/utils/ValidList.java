package com.xdp.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Danh sách dùng trong command/body. Là chính một {@link ArrayList} nên:
 *  - JSON là MẢNG trực tiếp (FE gửi "decisions":[...], body update_or_create là [...]);
 *  - @NotEmpty/@Size kiểm tra được (Bean Validation hỗ trợ Collection), @Valid trên field cascade từng phần tử.
 * Trước đây là bean bọc {"list":[...]} → Jackson không đọc được mảng ("Cannot deserialize ValidList from Array")
 * và @NotEmpty báo "No validator could be found ... ValidList".
 * Giữ getList()/setList() cho code cũ đang gọi.
 */
public class ValidList<E> extends ArrayList<E> {

    public ValidList() {
        super();
    }

    public ValidList(Collection<? extends E> items) {
        super(items != null ? items : List.of());
    }

    /** Tương thích code cũ: trả về chính danh sách này. */
    public List<E> getList() {
        return this;
    }

    public void setList(List<E> items) {
        clear();
        if (items != null) addAll(items);
    }
}
