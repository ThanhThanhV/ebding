package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BiddingPackageCancelCommand;
import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageDto {
    private String id;
    private String code;
    private String name;
    //    hinh thuc lua chon nha thau
    private String biddingType;
    //    phuong thuc lua chon nha thau
    private String vendorSelectionMethod;
    private String biddingPackageType;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private BigDecimal estimatedCost;
    private String estimatedCostInWord;
    //    goi thau duoc chia thanh nhieu goi
    private Integer packageNumber;
    private BigDecimal taxAmount;
    private String state;
    //    danh sach don hang
    private String prNumbers;
    private String currencyCode;
    private Integer executionTerm;
    private String executionTimeUnit;
    private Integer warrantyTerm;
    private String warrantyTimeUnit;
    private Integer deliverTerm;
    private String deliverTimeUnit;
    private String fundResource;
    private String contractType;
    private Date closeTime;
    private Date openTime;
    private Date newCloseTime;
    private Date newOpenTime;
    private Integer validityBids;
    private String validityBidsTimeUnit;
    private Integer modifiedValidityBids;
    private String modifiedValidityBidsTimeUnit;
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT/HSYC
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long bidEffectiveCoverTime; // hiệu lực của đảm bảo, bảo lãnh
    private String bidEffectiveCoverUnit;
    private String divisionRefNos;
    private String buyerUnit;
    private String reply;
    private String biddingForm;
    private Long extensionNumber;
    private String evaluate;
    private Integer documentSentVendor;
    private String email;
    private String buyer;
    private String buyerFullName;
    private Date portalOnPublishDate;
    private Date biddingDocumentPublish;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private List<String> partCodeList;
    private Object vendorSelectionPlan;

    private String partCodes;
    private String currentPartCodes;
    private String cancelReason;
    private String task;

    public List<String> getPartCodes() {
        try {
            if (this.partCodes == null) {
                return null;
            }
            return StringFormat.parsToList(this.partCodes, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getCurrentPartCodes() {
        try {
            if (this.currentPartCodes == null) {
                return null;
            }
            return StringFormat.parsToList(this.currentPartCodes, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<BiddingPackageCancelCommand> getCancelReason(){
            try {
                if (this.cancelReason == null) {
                    return null;
                }
                return Arrays.asList(new Gson().fromJson(this.cancelReason, BiddingPackageCancelCommand[].class));
            } catch (Exception ex) {
                log.error(ex.getMessage());
                return null;
            }
        }

    public List<BpCancelProps> getTask() {
        try {
            List<BpCancelProps> result = new ArrayList<>();
            if (!StringUtils.isEmpty(this.task)) {
                List<String> tasks = Arrays.stream(this.task.split(",")).collect(Collectors.toList());
                for (int i = 0; i < tasks.size(); i++) {
                    BpCancelProps item = BpCancelProps.builder()
                            .number(i + 1)
                            .task(tasks.get(i))
                            .build();
                    result.add(item);
                }
            }
            return result;

        } catch (Exception ex) {
            log.error(ex.getMessage());
            return new ArrayList<>();
        }
    }
}
