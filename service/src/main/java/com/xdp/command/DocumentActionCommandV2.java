package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DocumentActionCommandV2 implements Serializable {
    @NonNull
    private String refType;
    @NonNull
    private String refId;
    @NonNull
    private String requester;
    @NonNull
    private String type; //EP_123, 456
    private String requestType; //RequestHistoryType
    private String title;
    private String content;
    private String authorLevel; // cấp thẩm quyền
    private String biddingPackageCode; // mã gói thầu
    private List<HashMap<String, String>> additions;
    private String filterOption; // điều kiện lọc số công văn khi cần
    private String refOption; // điều kiện lọc bổ sung
    @NonNull
    private DocumentItemCommand document;

    private Map<String, Object> documentInfo;

    private String signMethod; // self_approval, remote --> SignMethodEnum
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Instant approvedDate; // Ngày phê duyệt
    private String promulgateNumber; // Ngày phê duyệt
}
