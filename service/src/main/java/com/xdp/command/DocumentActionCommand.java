package com.xdp.command;

import lombok.*;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentActionCommand implements Serializable {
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
    private List<DocumentItemCommand> documents;
}
