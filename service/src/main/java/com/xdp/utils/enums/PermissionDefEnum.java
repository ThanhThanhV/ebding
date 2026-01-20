package com.xdp.utils.enums;

import com.xdp.ebiddinglib.utils.enums.DocumentTypeEnum;
import com.xdp.model.PermissionDefine;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public enum PermissionDefEnum {
    VENDOR_SELECTION_PLAN("VendorSelectionPlan", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    TENDER_NOTICE("TenderNotice", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    SINGLE_CONTRACT("SingleContract", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
//    PURCHASE_REQUISITION("PurchaseRequisition", "ANY", "VIEW_ALL,ASSIGNEE_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    NEGOTIATION_CONTRACT_REPORT("NegotiationContractReport", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    EVALUATION_FORM("EvaluationForm", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    DOCUMENT_APPRAISAL_REPORT("DocumentAppraisalReport", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    BIDDING_REPORT("BiddingReport", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    BIDDING_PACKAGE_LETTER("BiddingPackageLetter", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    BIDDING_DOCUMENT("BiddingDocument", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    BIDDING_PACKAGE("BiddingPackage", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    PROCUREMENT_REQUEST("ProcurementRequest", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_ORGANIZATION", "R,W"),
    PAYMENT_INFOR("PaymentInfor", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
//    BIDDING_EVALUATION("BiddingEvaluation", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    PURCHASE_ORDER("PurchaseOrder", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    DELIVERY_ORDER("DeliveryOrder", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W"),
    INVOICE("Invoice", "ANY", "VIEW_ALL,CREATE_BY_ME,FOLLOW_PACKAGE,FOLLOW_ORGANIZATION", "R,W");

    private final String refType;
    private final String refId;
    private final String scope;
    private final String action;
    PermissionDefEnum(String refType, String refId, String scope, String action){
        this.refType = refType;
        this.refId = refId;
        this.scope = scope;
        this.action = action;
    }

    public List<String> getScopes() {
        return new ArrayList<String>(Arrays.asList(scope.split(",")));
    }
    public List<String> getActions() {
        return new ArrayList<String>(Arrays.asList(action.split(",")));
    }

    public static List<PermissionDefine> getList() {
        List<PermissionDefine> res = new ArrayList<>();
        for(PermissionDefEnum s : values()){
            res.add(
                    PermissionDefine.builder()
                            .refType(s.getRefType())
                            .refId(s.getRefId())
                            .scope(s.getScope())
                            .action(s.getAction())
                            .build()
            );
        }

        return res;
    }
}
