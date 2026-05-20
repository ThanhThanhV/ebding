package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
