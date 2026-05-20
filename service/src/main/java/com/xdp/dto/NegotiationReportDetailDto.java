package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NegotiationReportDetailDto {
    private String id;
    private String partCode; //phần công việc 1 2
    private String accept;
    private String relateContent; //nội dung liên quan 1
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private String negotiationVendorName;
    private Instant negotiationDate; //1 2
    private String contact; //1
    private String selectionPlanId; // phạm vi công việc
    private String reportContent; // nội dung biên bản
    private String totalPrice; // Nội dung Kiến nghị
    private String mailStatus; // trạng thái gửi mail
    private String executedContract;
    private String warrantyPeriod;
    private String totalSale ;
    private String reportNumber;
    private List<NegoPartDto> parts;


    public List<ReportCotentDto> getReportContent() {
        try {
            if (this.reportContent == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.reportContent, ReportCotentDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public TeamDto getContact() {
        try {
            if (this.contact == null) {
                return null;
            }
            return new Gson().fromJson(this.contact, TeamDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<TotalPriceDto> getTotalPrice() {
        try {
            if (this.totalPrice == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.totalPrice, TotalPriceDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NegotiationVendorDto> getNegotiationVendor() {
        try {
            if (this.negotiationVendor == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiationVendor, NegotiationVendorDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public NegotiationVendorDto getNegotiationVendorName() {
        try {
            if (this.negotiationVendorName == null) {
                return null;
            }
            return new Gson().fromJson(this.negotiationVendorName, NegotiationVendorDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NegotiationBuyerDto> getNegotiationBuyer() {
        try {
            if (this.negotiationBuyer == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiationBuyer, NegotiationBuyerDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
