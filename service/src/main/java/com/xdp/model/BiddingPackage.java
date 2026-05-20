package com.xdp.model;


import com.xdp.event.AuditTrailListener;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.StringFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@EntityListeners({AuditTrailListener.class})
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackage extends ExPersistableEntity<String> {
    @Id

        @GeneratedValue
    @UuidGenerator
    private String id;

    //    mã gói thầu
    private String code;

    //    tên gói thầu
    @Column(columnDefinition = "varchar(4000)")
    private String name;

    //    hình thức lựa chọn nhà thầu
    @Column(columnDefinition = "varchar(255)")
    private String biddingType;

    //    phương thức lựa chọn nhà thầu
    private String biddingMethod;

    @Column(columnDefinition = "varchar(255)")
    private String vendorSelectionMethod;

    //    loai goi thau = loai don hang => loại gói thầu = loại đơn hàng
    @Column(columnDefinition = "varchar(255)")
    private String biddingPackageType;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    //    giá trị gói thầu bằng chữ
    @Column(columnDefinition = "varchar(1000)")
    private String totalAmountInWord;

    //    giá dự toán của gói thầu
    private BigDecimal estimatedCost;

    //    giá dự toán của gói thầu bằng chữ
    @Column(columnDefinition = "varchar(1000)")
    private String estimatedCostInWord;

    //    goi thau duoc chia thanh nhieu goi
    private Integer packageNumber;

    //    số tiền thuế
    private BigDecimal taxAmount;

    //    trạng thái
    private String state;

    //    danh sach ma don hang
    @Column(columnDefinition = "varchar(4000)")
    private String prNumbers;

    //    mã loại tiền tệ
    private String currencyCode;

    //   thoi gian thuc hien goi thau => BỎ
    private Integer executionTerm;

    //    don vi thoi gian thuc hien hop dong => BỎ
    @Column(columnDefinition = "varchar(255)")
    private String executionTimeUnit;

    //    thoi han bao hanh => BỎ
    private Integer warrantyTerm;

    //    don vi thoi gian cua thoi han bao hanh => BỎ
    @Column(columnDefinition = "varchar(255)")
    private String warrantyTimeUnit;

    //    thoi han giao hang => BO
    private Instant deliverTerm;

    //    don vi thoi gian của  thoi han giao hang => BO
    @Column(columnDefinition = "varchar(255)")
    private String deliverTimeUnit;

    //    thoi han giao hang
    @Column(columnDefinition = "varchar(255)")
    private String deliveryTerm;

    //    thoi han bao hanh
    private String warrantyPeriod;

    //    thời gian thực hiện hợp đồng
    @Column(columnDefinition = "varchar(500)")
    private String durationOfContract;

    //    nguồn vốn
    @Column(columnDefinition = "varchar(2000)")
    private String fundResource;

    //    loại hợp đồng
    @Column(columnDefinition = "varchar(255)")
    private String contractType;

    //    thời gian đóng thầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closeTime;

    //    thời gian mở thầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant openTime;

    //    thời gian đóng thầu mới
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant newCloseTime;

    //    thời gian mở thầu mới
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant newOpenTime;

    //    thời gian mở thầu mới
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant filterCloseTime;

    //    thời gian hết hạn chào lại giá
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant reOfferExpirationTime;

    private Integer validityBids;

    private String validityBidsTimeUnit;

    private Integer modifiedValidityBids;

    private String modifiedValidityBidsTimeUnit;

    //    số đơn hàng = số văn thư, lấy từ đơn hàng
    @Column(columnDefinition = "varchar(4000)")
    private String divisionRefNos;

    //    đơn vị mua hàng
    @Column(columnDefinition = "varchar(255)")
    private String buyerUnit;

    //    nhóm mua hàng
    @Column(columnDefinition = "varchar(255)")
    private String buyerGroup;

    //    lí do
    @Column(columnDefinition = "varchar(255)")
    private String reason;

    //    so lan gia han
    private Long extensionNumber;

    //    thoi diem dang tin len Portal
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant biddingDocumentReleaseDate;

    // loai goi thau: vat tu - supply, dich vu -service
    @Column(columnDefinition = "varchar(255)")
    private String biddingForm;

    // so luong nha thau da nop ho so du thau => số lượng nhà thầu đã nộp hồ sơ dự thầu
    private Long documentSentVendor;

    // truong de xac dinh dieu kien mo thau, xin mo thau, xin gia hạn
    //    ALLOW_OPEN cho phep mo thau
    //    ALLOW_EXTEND cho phep xin gia hạn
    //    ALLOW_REQUEST_OPEN cho phep lap bao cao xin mo thau
    private String evaluate;

    //    ma nhan vien buyer
    //    email cua buyer
    @Column(columnDefinition = "varchar(255)")
    private String email;
    private String buyer;
    @Column(columnDefinition = "varchar(255)")
    private String buyerFullName;

    //    thoi diem dang tin len Portal
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant portalOnPublishDate;

    //    thoi diem phat hanh HSYC/HSMT
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant biddingDocumentPublish;

    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT/HSYC
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT

    private Long bidEffectiveCoverTime; // hiệu lực của đảm bảo, bảo lãnh
    private String bidEffectiveCoverUnit;

    // chia phần và thành phần hủy
    private String partCodes; // toàn bộ phần: lưu dạng ;1;2;3;4;
    private String currentPartCodes; // số phần còn lại ;1;2;3;4;

    // luu li do huy danh gia
    @Column(columnDefinition = "varchar(4000)")
    private String cancelReason;

    @Column(columnDefinition = "varchar(4000)")
    private String task;
    private String overCostEstimate;

    @Column(columnDefinition = "varchar(500)")
    private String folderPath;
    private Long grantGroupId; // nhóm quyền

    @Transient
    private Long priority;

    // tham chiếu tới gói thầu gốc khi gia hạn
    private String refOtherBiddingPackageCode;

    private BigDecimal logisticCost; // chi phí logistic
    private BigDecimal contingencyCost; // chi phí dự phòng
    private BigDecimal exchangeRate = BigDecimal.valueOf(1); // tỉ giá

    //dung de check rieng luong cho goi thau rut gon
    private String biddingPackageShortenState;

    //su dung de phan biet goi thau va mua sam thong thuong
    //BIDDING_PACKAGE: goi thau
    //PURCHASE_REGULAR: mua sam thong thuong
    private String type;

    // Điều khoản chỉ định thầu tham chiếu
    //Trong AOP hoặc chỉ đạo của BOD, code: 1
    //Yêu cầu khẩn cấp code: 2
    //Tenderlist có HĐNT, code: 3
    // Đơn hàng <=100 triệu, code: 4
    //Gói thầu tư vấn <=200 triệu, code: 5
    //Gói thầu dự án <= 2 tỷ"), code: 6
    //Gói thầu hoạt động <=300 triệu, code: 7
    private Integer tenderDesignationClause;

    // thông tin tổ triển khai
    private String deploymentTeamIds; // dữ liêu dạng mảng lưu kiểu string -tổ triển khai (thông tin tổ triển khai)
    private String description; // miêu tả  (thông tin tổ triển khai)
    private String executionTime; // ngày thực hiện (thông tin tổ triển khai)


    @Override
    public String getAuditPrimaryKey() {
        return (String) this.getCode();
    }

    public String getPath() {

        if (folderPath != null) {
            return folderPath;
        }

        if (closeTime == null || code == null) {
            return null;
        }

        return "%d/%s".formatted(
                closeTime.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).getYear(),
                code
        );
    }

    public Instant getLastOpenDate() {
        return this.getNewOpenTime() != null ? this.getNewOpenTime() : this.getOpenTime();
    }

    public Instant getLastCloseDate() {
        return this.getNewCloseTime() != null ? this.getNewCloseTime() : this.getCloseTime();
    }

    public String getPriority() {
        AtomicReference<String> _priority = new AtomicReference<>("NORMAL");
        try {
            List<String> prNumberList = Stream.of(prNumbers.split(",")).collect(Collectors.toList());
            List<PurchaseRequisition> purchaseRequisitions = StaticContextAccessor.getBean(PurchaseRequisitionRepository.class)
                    .findByCompanyIdAndPrNumberIn(getCompanyId(), new HashSet<>(prNumberList));

            if (purchaseRequisitions.isEmpty()) return _priority.get();
            purchaseRequisitions.forEach(item -> {
                if (item.getPriority().equals("URGENT")) {
                    _priority.set("URGENT");
                    return;
                }
                if (item.getPriority().equals("EMERGENCY")) {
                    _priority.set("EMERGENCY");
                    return;
                }
            });

        } catch (Exception exception) {
            return _priority.get();
        }
        return _priority.get();
    }

    public List<String> getListOfPartCodes(String _partCodes) {
        try {
            if (_partCodes == null) {
                return null;
            }
            return StringFormat.parsToList(_partCodes, ";");
        } catch (Exception ex) {
            return null;
        }
    }
}
