package com.xdp.dto;

import com.xdp.model.ProcurementRequest;
import com.xdp.model.ProcurementRequestItem;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestDto {
    private Long id;
    private String prCode;
    private String prName;
    private Long procurementPlanId;
    private String prState;
    private Integer prType;
    private String priorityId;
    private String orderTypeId;
    private String capitalSourceId;
    private Date startDate;
    private Date endDate;
    private String requestUnitId;
    private String requester;
    private String necessity;
    private String workScope;
    private Long processInstanceId;
    private String state;
    private String currencyCode;
    private Long fundId;
    private String description;

    //don vi phat sinh yeu cau
    private Long initiatingUnitId;
    //phap nhan ky hop dong mua sam
    private String signingVendorId;
    private Long projectId;

    private List<ProcurementRequestItem> listProcurementRequestItem;
    private ProcurementRequestTaskDto procurementRequestTaskDto;
}
