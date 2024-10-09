package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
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
@Log4j2
public class SmbBiddingInfoCommand implements Serializable {
    @NotNull
    private String provider;
    private String buyer;
    private String biddingPackageCode;
    private Date closePackageDate;
    private Date openPackageDate;
    private Date movedDate;
    private String rootPath; // mã số thuế
    private Integer successTotal = 0; // số file thành công
    private Integer failedTotal = 0; // số file lỗi
    private List<VendorCommand> vendors;
    private HashMap<String, HashMap<String, List<String>>> acl;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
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
    @Log4j2
    public static class FileCommand implements Serializable{
        @NotNull
        private String docId;
        private String fileId;
        private String name;
//        private String folderPath;
        private String copiedStatus;
        private Date copiedDate;
        private String manualUrl;
    }
}
