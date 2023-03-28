package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "negotiation_contract_report")
public class NegotiationContractReport extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingCode;
    private String type; // loại công văn đàm phán, biên bản đàm phán hợp đồng, báo cáo kết quả đàm phán 1 2
    private String partCode; //phần công việc 1 2
    private String relateContent; //nội dung liên quan 1
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Date negotiationDate; //1 2
    private String contact; //1
    private String selectionPlanId; // phạm vi công việc
    private String reportContent; // nội dung biên bản
    private String expertTeam; // tổ chuyên gia --> lưu json
    private String decision; // cơ sở pháp lý --> lưu json
    private String negotiationDecision; // số công văn đàm phán --> lưu json
    private String clarifyContent; // nội dung thương thảo làm rõ
    private String clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    private String situationReport; // Báo cáo tình huống
    private String requestComment; // Ý kiến trong kiến nghị
    private String requestContent; // Nội dung Kiến nghị
    private String negoRequest; // Kiến nghị --> lưu json
    private String budgetAdjust; // điều chỉnh dự toán --> lưu json
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    private String budgetAdjustDecision; // số quyết định dự toán --> lưu json
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh
    private String teamSign; // thống nhất kí tên --> lưu json

}
