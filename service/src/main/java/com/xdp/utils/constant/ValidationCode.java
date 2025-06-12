package com.xdp.utils.constant;

import com.xdp.lib.utils.BusinessState;

public enum ValidationCode implements BusinessState {
    // mã - loại lỗi - message thông báo
    document_not_found("5500","validate_input","document_not_found"),
    signing_failed("5500","validate_input","signing_failed"),
    validate_error("5500","validate_input","validate_error"),
    policy_deploy_is_existed("5500","validate_input","policy_deploy_is_existed"),
    task_force_is_existed("5500","validate_input","task_force_is_existed"),
    create_user_failed_or_existed("5500","validate_input","create_user_failed_or_existed"),
    not_found("5500","validate_input","not_found"),
    vendor_selection_plan_part_not_empty("5500","validate_input","vendor_selection_plan_part_not_empty"),
    vsp_part_not_empty("5500","validate_input","vsp_part_not_empty"),
    cannot_update_because_bidding_package_not_existed("5500","validate_input","cannot_update_because_bidding_package_not_existed"),
    policy_deploy_is_not_existed("5500","validate_input","policy_deploy_is_not_existed"),
    exist_pr_not_expertise_estimates_team("5500","validate_input","exist_pr_not_expertise_estimates_team"),
    cannot_delete_team("5500","validate_input","cannot_delete_team"),
    evaluation_form_not_found("5500","validate_input","evaluation_form_not_found"),
    evaluation_type_not_valid("5500","validate_input","evaluation_type_not_valid"),
    cannot_create_email_content("5500","validate_input","cannot_create_email_content"),
    document_is_decoded_or_have_not_secret("5500","validate_input","document_is_decoded_or_have_not_secret"),
    dose_not_vendor_selection_plan_or_negotiation_contract_report("5500","validate_input","dose_not_vendor_selection_plan_or_negotiation_contract_report"),
    dose_not_vendor_selection_plan_or_pr_must_estimate_appraisal("5500","validate_input","dose_not_vendor_selection_plan_or_pr_must_estimate_appraisal"),
    pr_urgent_dose_not_bidding_document("5500","validate_input","pr_urgent_dose_not_bidding_document"),
    pr_must_estimation_appraisal("5500","validate_input","pr_must_estimation_appraisal"),
    dose_not_vendor_selection_plan("5500","validate_input","dose_not_vendor_selection_plan"),
    dose_not_vendor_selection_plan_or_bidding_document_or_bidding_letter("5500","validate_input","dose_not_vendor_selection_plan_or_bidding_document_or_bidding_letter"),
    dose_not_vendor_selection_plan_or_bidding_document("5500","validate_input","dose_not_vendor_selection_plan_or_bidding_document"),
    vendor_selection_plan_must_statement_and_decide("5500","validate_input","vendor_selection_plan_must_statement_and_decide"),
    decision_data_error("5500","validate_input","decision_data_error"),
    clarify_vendor_is_not_exist("5000", "business_exception", "clarify_vendor_is_not_exist"),
    email_existed("5000", "business_exception", "email_existed"),
    vendor_is_registed_by_this_email("5000", "business_exception", "vendor_is_registed_by_this_email"),
    vendor_is_registed_over_close_time("5000", "business_exception", "vendor_is_registed_over_close_time"),
    vendor_is_created_account_by_this_email_please_login("5000", "business_exception", "vendor_is_created_account_by_this_email_please_login"),
    vendor_is_empty("5000", "business_exception", "vendor_is_empty"),
    situation_state_error("5000", "business_exception", "situation_state_error"),
    tax_identification_number_is_empty("5000", "business_exception", "tax_identification_number_is_empty"),
    vendor_code_is_not_match("5000", "business_exception", "vendor_code_is_not_match"),
    only_allow_active_one_same_condition("5000", "business_exception", "only_allow_active_one_same_condition"),
    not_yet_choice_document_to_sign("5500","validate_input","not_yet_choice_document_to_sign"),
    involve_empty("5500","validate_input","involve_empty"),
    state_not_found("5500","validate_input","state_not_found"),
    entity_exited("5500","validate_input","entity_exited"),
    please_attach_document("5500","validate_input","please_attach_document"),
    not_allow_change_email_when_has_account("5500","validate_input","not_allow_change_email_when_has_account"),
    vendor_selection_plan_has_confirmed_or_approved("5500","validate_input","vendor_selection_plan_has_confirmed_or_approved"),
    only_allow_for_submit_type_is_express_delivery("5500","validate_input","only_allow_for_submit_type_is_express_delivery"),
    system_config_is_empty("5500","validate_input","system_config_is_empty"),
    can_not_create_document("5500","validate_input","can_not_create_document"),
    can_not_create_attachment("5500","validate_input","can_not_create_attachment"),
    invalid_input("5500","validate_input","invalid_input"),
    ;
    String code;
    String title;
    String msg;

    private ValidationCode(String code, String title, String msg) {
        this.code = code;
        this.msg = msg;
        this.title = title;
    }
    public String getCode() {
        return this.code;
    }
    @Override
    public String getTitle() {
        return title;
    }
    @Override
    public String getMsg() {
        return msg;
    }
}
