package com.xdp.utils.constant;

import com.xdp.lib.utils.BusinessState;
import lombok.Getter;

public enum BusinessCode implements BusinessState {
    // mã - loại lỗi - message thông báo
    signing_failed("5000", "business_exception", "signing_failed"),
    session_eoffice_not_match("5000", "business_exception", "session_eoffice_not_match"),
    only_support_sign_with_file_type_is_pdf("5000", "business_exception", "only_support_sign_with_file_type_is_pdf"),
    cannot_create_tender_notice("5000", "business_exception", "cannot_create_tender_notice"),
    request_error("5000", "business_exception", "request_error"),
    not_found("400", "business_exception", "not_found"),
    vsp_part_quotation_empty("5000", "business_exception", "vsp_part_quotation_empty"),
    bidding_do_not_have_vendor_selection("5000", "business_exception", "bidding_do_not_have_vendor_selection"),
    vendor_selection_plan_part_not_empty("5000", "business_exception", "vendor_selection_plan_part_not_empty"),
    vendor_selection_plan_not_found("5000", "business_exception", "vendor_selection_plan_not_found"),
    vsp_state_invalid("5000", "business_exception", "vsp_state_invalid"),
    cannot_create_tender_notice_new("5000", "business_exception", "cannot_create_tender_notice_new"),
    cannot_create_quotation_notice_new("5000", "business_exception", "cannot_create_quotation_notice_new"),
    cannot_update_tender_notice_new("5000", "business_exception", "cannot_update_tender_notice_new"),
    cannot_update_tender_notice("5000", "business_exception", "cannot_update_tender_notice"),
    cannot_create_tender_notice_cancel("5000", "business_exception", "cannot_create_tender_notice_cancel"),
    not_found_tender_notice("5000", "business_exception", "not_found_tender_notice"),
    bidding_type_is_empty("5000", "business_exception", "bidding_type_is_empty"),
    bidding_type_is_not_null("5000", "business_exception", "bidding_type_is_not_null"),
    not_found_notice_template("5000", "business_exception", "not_found_notice_template"),
    cannot_create_template("5000", "business_exception", "cannot_create_template"),
    cannot_update_notice_template("5000", "business_exception", "cannot_update_notice_template"),
    state_is_not_existed("5000", "business_exception", "state_is_not_existed"),
    state_is_invalid("5000", "business_exception", "state_is_invalid"),
    state_is_existed("5000", "business_exception", "state_is_existed"),
    order_type_or_contract_type_not_valid("5000", "business_exception", "order_type_or_contract_type_not_valid"),
    cannot_sync_because_po_not_approved("5000", "business_exception", "cannot_sync_because_po_not_approved"),
    cannot_create_because_contract_number_existed("5000", "business_exception", "cannot_create_because_contract_number_existed"),
    bo_request_report_not_found("5000", "business_exception", "bo_request_report_not_found"),
    policy_deploy_cannot_change_state("5000", "business_exception", "policy_deploy_cannot_change_state"),
    notice_template_not_found("5000", "business_exception", "notice_template_not_found"),
    cannot_add_or_adjust("5000", "business_exception", "cannot_add_or_adjust"),
    team_was_created("5000", "business_exception", "team_was_created"),
    final_evaluation_is_not_existed("5000", "business_exception", "final_evaluation_is_not_existed"),
    final_evaluation_cannot_change_state("5000", "business_exception", "final_evaluation_cannot_change_state"),
    negotiation_cannot_change_state("5000", "business_exception", "cannot_change_state"),
    cannot_create_deployment_team_type_expertise_estimates("5000", "business_exception", "cannot_create_deployment_team_type_expertise_estimates"),
    bidding_package_not_found("5000", "business_exception", "bidding_package_not_found"),
    bidding_package_state_invalid("5000", "business_exception", "bidding_package_state_invalid"),
    bidding_package_state_invalid_for_cancel("5000", "business_exception", "bidding_package_state_invalid_for_cancel"),
    next_state_not_invalid("5000", "business_exception", "next_state_not_invalid"),
    evaluation_method_is_not_valid("5000", "business_exception", "evaluation_method_is_not_valid"),
    evaluation_type_is_not_valid("5000", "business_exception", "evaluation_type_is_not_valid"),
    cannot_evaluation_because_vendor_list_not_match("5000", "business_exception", "cannot_evaluation_because_vendor_list_not_match"),
    bidding_donot_have_evaluation_with_version("5000", "business_exception", "bidding_donot_have_evaluation_with_version"),
    bidding_donot_have_evaluation("5000", "business_exception", "bidding_donot_have_evaluation"),
    cannot_change_state("5000", "business_exception", "cannot_change_state"),
    refType_not_found("5000", "business_exception", "refType_not_found"),
    cannot_delete_clarify_bidding_document("5000", "business_exception", "cannot_delete_clarify_bidding_document"),
    bidding_document_is_not_existed("5000", "business_exception", "bidding_document_is_not_existed"),
    bidding_document_cannot_change_state("5000", "business_exception", "bidding_document_cannot_change_state"),
    only_allow_copy_last_cancel_entity("5000", "business_exception", "only_allow_copy_last_cancel_entity"),
    cannot_create_report_same_type("5000", "business_exception", "cannot_create_report_same_type"),
    cannot_find_history_evaluation("5000", "business_exception", "cannot_find_history_evaluation"),
    vendor_is_not_sent_letter("5000", "business_exception", "vendor_is_not_sent_letter"),
    data_error("5000", "business_exception", "data_error"),
    cannot_create_update_bidding_package_letter("5000", "business_exception", "cannot_create_update_bidding_package_letter"),
    new_price_per_item_is_empty("5000", "business_exception", "new_price_per_item_is_empty"),
    selection_vendor_method_existed("5000", "business_exception", "selection_vendor_method_existed"),
    bidding_package_not_have_bidding_method("5000", "business_exception", "bidding_package_not_have_bidding_method"),
    bidding_package_not_have_evaluation_method("5000", "business_exception", "bidding_package_not_have_evaluation_method"),
    bidding_document_is_existed("5000", "business_exception", "bidding_document_is_existed"),
    package_not_part_for_cancel("5000", "business_exception", "package_not_part_for_cancel"),
    part_not_exist_in_package_or_duplicate_cancel("5000", "business_exception", "part_not_exist_in_package_or_duplicate_cancel"),
    decision_note_state_not_available_or_duplicated("5000", "business_exception", "decision_note_state_not_available_or_duplicated"),
    appraisal_bidding_document_can_not_update("5000", "business_exception", "appraisal_bidding_document_can_not_update"),
    appraisal_bidding_document_is_not_exist("5000", "business_exception", "appraisal_bidding_document_is_not_exist"),
    signing_validate_failed("5000", "business_exception", "signing_validate_failed"),
    invalid_input("5000", "business_exception", "invalid_input"),
    role_sample_not_config("5000", "business_exception", "role_sample_not_config"),
    role_config_not_found("5000", "business_exception", "role_config_not_found"),
    employee_not_found("5000", "business_exception", "employee_not_found"),
    close_time_bidding_unavailable("5000", "business_exception", "close_time_bidding_unavailable"),
    close_time_bidding_over("5000", "business_exception", "close_time_bidding_over"),
    file_is_empty("5000", "business_exception", "file_is_empty"),
    reoffer_time_bidding_unavailable("5000", "business_exception", "reoffer_time_bidding_unavailable"),
    reoffer_time_bidding_over("5000", "business_exception", "reoffer_time_bidding_over"),
    not_sync("5000", "business_exception", "not_sync"),
    state_of_bidding_package_not_available("5000", "business_exception", "state_of_bidding_package_not_available"),
    currency_config_empty("5000", "business_exception", "currency_config_empty"),
    evaluation_form_not_null("5000", "business_exception", "evaluation_form_not_null"),
    process_approve("5000", "business_exception", "bidding_document_process_approve"),

    ;

    @Getter
    String code;
    @Getter
    String title;
    @Getter
    String msg;

    private BusinessCode(String code, String title, String msg) {
        this.code = code;
        this.msg = msg;
        this.title = title;
    }
}
