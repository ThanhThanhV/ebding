package com.xdp.utils.enums;

import lombok.Getter;

import java.util.List;

@Getter
public enum BiddingPackageEnum {
    NEW("NEW"),
    COST_ESTIMATED("COST_ESTIMATED"),
    TRANSFERRING_ASSIGNMENT("TRANSFERRING_ASSIGNMENT"),
    TRANSFERRED_ASSIGNMENT("TRANSFERRED_ASSIGNMENT"),
    VENDOR_SELECTION_PLAN("VENDOR_SELECTION_PLAN"),
    INVITATION_BIDDING("INVITATION_BIDDING"),
    CLOSE_BIDDING("CLOSE_BIDDING"),
    REQUEST_OPEN_BIDDING("REQUEST_OPEN_BIDDING"),
    OPEN_BIDDING("OPEN_BIDDING"),
    REVIEW_BIDS("REVIEW_BIDS"),
    COMPLETE_BIDS("COMPLETE_BIDS"),
    OPEN_TECHNICAL_PROPOSAL("OPEN_TECHNICAL_PROPOSAL"),
    REVIEW_TECHNICAL_PROPOSAL("REVIEW_TECHNICAL_PROPOSAL"),
    REPORT_TECHNICAL_PROPOSAL("REPORT_TECHNICAL_PROPOSAL"),
    APPRAISAL_TECHNICAL("APPRAISAL_TECHNICAL"),
    REPORT_FINANCE_PROPOSAL("REPORT_FINANCE_PROPOSAL"),
    COMPLETE_TECHNICAL_PROPOSAL("COMPLETE_TECHNICAL_PROPOSAL"),
    OPEN_FINANCIAL_PROPOSAL("OPEN_FINANCIAL_PROPOSAL"),
    REVIEW_FINANCIAL_PROPOSAL("REVIEW_FINANCIAL_PROPOSAL"),
    COMPLETE_FINANCIAL_PROPOSAL("COMPLETE_FINANCIAL_PROPOSAL"),
    NEGOTIATE_CONTRACTOR_SELECTION("NEGOTIATE_CONTRACTOR_SELECTION"),
    CANCEL("CANCEL"),
    EXTEND("EXTEND"),
    VENDOR_SELECTION("VENDOR_SELECTION"),
    INVITE_RE_OFFER("INVITE_RE_OFFER"),
    EVALUATE_RE_OFFER("EVALUATE_RE_OFFER"),
    VENDOR_SELECTION_COMPLETE("VENDOR_SELECTION_COMPLETE"),
    HANDLE_SITUATION("HANDLE_SITUATION"),
    APPROVED_RESULT_TECH("APPROVED_RESULT_TECH"),
    CANCEL_RE_BIDDING("CANCEL_RE_BIDDING"),
    PENDING_RESULT_TECH("PENDING_RESULT_TECH"),
    SHORT_NEW("SHORT_NEW"), //dung cho goi thau rut gon,
                                // trang thai BiddingPackageShortenState khi tao moi goi thau
    PUBLISHED("PUBLISHED"), //dung cho goi thau rut gon,
                                // trang thai BiddingPackageShortenState them cong van moi chao thau

    INVITE_NEGOTIATE("INVITE_NEGOTIATE");
    private final String value;
    BiddingPackageEnum(String value){
        this.value = value;
    }

    public static List<String> getStateCanHardCanceled() {
        return List.of(
                NEW.getValue(),
                TRANSFERRING_ASSIGNMENT.getValue(),
                TRANSFERRED_ASSIGNMENT.getValue(),
                VENDOR_SELECTION_PLAN.getValue()
        );
    }

    public static List<String> getStateReminderCloseBidding() {
        return List.of(
                INVITATION_BIDDING.getValue(),
                EXTEND.getValue()
        );
    }

    public static List<String> getStateReminderReOfferInPart() {
        return List.of(
                HANDLE_SITUATION.getValue()
        );
    }
}
