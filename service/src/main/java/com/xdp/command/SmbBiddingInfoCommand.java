package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;


/**
 * Gói thầu: [mã], tên đầy đủ
 * Buyer: name, email
 * Ngày thực hiện move
 * Tổng số file thành công
 * Tổng số file thất bại
 *
 * 1. Công ty: ABC (3 file)
 * 	Mã: 1244
 * 	Tên file:
 * 	Đường dẫn:
 * 	Trạng thái Copied: thành công
 * 	Ngày thực hiện: ...
 * 	-------------------------
 * 	Mã: 1244
 * 	Tên file:
 * 	Đường dẫn:
 * 	Trạng thái Copied: thành công
 * 	Ngày thực hiện: ...
 *
 * 2. Công ty: ABC (1 file)
 * 	Mã: 1244
 * 	Tên file:
 * 	Đường dẫn:
 * 	Trạng thái Copied: thành công
 * 	Ngày thực hiện: ...
 * 	--------------------------
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SmbBiddingInfoCommand implements Serializable {
    @NotNull
    private String provider;
    private String buyer;
    private String biddingPackageCode;
    private Instant closePackageDate;
    private Instant openPackageDate;
    private Instant movedDate;
    private String rootPath; // mã số thuế
    private Integer successTotal = 0; // số file thành công
    private Integer failedTotal = 0; // số file lỗi
    private List<VendorCommand> vendors;
    private HashMap<String, HashMap<String, List<String>>> acl;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class VendorCommand implements Serializable{
        @NotNull
        private String shortName;
        @NotNull
        private String formalName;
        private String userId;
        private String taxCode; // mã số thuế
        private String folderPath; // mã số thuế
        private List<FileCommand> files;
    }
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class FileCommand implements Serializable{
        @NotNull
        private String docId;
        private String fileId;
        private String name;
//        private String folderPath;
        private String copiedStatus;
        private Instant copiedDate;
        private String manualUrl;
    }
}
