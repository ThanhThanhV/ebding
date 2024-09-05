package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingDecisionNoteCommand implements Serializable {
    @NotNull
    private String type;
//    private String state;
    @NotNull
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;

    @Valid
    private ValidList<DecisionCommand> decisions; // quyết định
//    @NotNull
    private String propose; // kiến nghị
//    @NotNull
    private String reason; // lý do
    private List<String> partNumbers; // phần bị hủy
    private String evaluationResult; // kết quả đánh giá
    private String suggest; // đề xuất
    private String basedOn; // căn cứ
    @Valid
    private ValidList<ChangeContentCommand> changeContent; // danh sách thay đổi

    public Boolean isCancelFull() {
        if (partNumbers.contains("ALL") || partNumbers.contains("all")) {
            return true;
        }
        return false;
    }
}
