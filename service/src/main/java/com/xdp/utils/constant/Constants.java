package com.xdp.utils.constant;

import com.xdp.lib.utils.MessageContext;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class Constants extends com.xdp.lib.utils.Constants {

    public static final String APPLICATION = "ebidding-service";
    public static final Integer ACTIVE_STATUS = 1;
    public static final Integer INACTIVE_STATUS = 0;
    public static final String CODE_VND = "VND";
    public static final String CODE_USD = "USD";

    public static final String ACTIVE = "active";
    public static final String STOP = "stop";
    public static final String UPDATE = "update";

    public static final Integer TEMPLATE_GROUP_ACTIVE = 1;
    public static final Integer TEMPLATE_GROUP_INACTIVE = 2;
    public static final Integer TEMPLATE_PAST = 3;
    public static final Integer TEMPLATE_NOW = 2;
    public static final Integer TEMPLATE_FUTURE = 1;

    // for type of document
    public static final String DOCTYPE_LINK = "link";
    public static final String DOCTYPE_ATTACHMENT = "attachment";
    public static final String DOCTYPE_FILE = "file";

    public static final String ACTION_ADD = "add";
    public static final String ACTION_UPDATE = "update";
    public static final String ACTION_DELETE = "delete";

    public static final String CHECKED_DOCUMENT = "x";

    public static final String BAD_REQUEST = "400";
    public static final String NOT_FOUND = "404";
    public static final String NEW = "NEW";
    public static final String INIT = "INIT";
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELED = "CANCELED";
    public static final String REJECT = "REJECT";
    public static final String REJECTED = "REJECTED";
    public static final String CANCELED_EPROCURE = "CANCELED_EPROCURE";
    public static final String CANCELED_EOFFICE = "CANCELED_EOFFICE";
    public static final String RETRIEVE = "RETRIEVE";
    public static final String ADD = "ADD";
    public static final String ADJUST = "ADJUST";

    public static final String POLICY_AND_DEPLOY = "deploy-and-policy";

    public static final String DEPLOYMENT_TEAM = "deployment-team";

    public static final String POLICY_DEPLOY_AND_TEAM = "deployment-team";
    public static final String BIDDING_DOCUMENT = "bidding_document";

    public static final String APPRAISAL_BIDDING_DOCUMENT = "appraisal_bidding_document";
    public static final String EVALUATION_DOCUMENT = "evaluation_document";
    public static final String NEGOTIATION = "negotiation_contract_report";
    public static final String CLARIFY_DOCUMENT = "clarify_document";
    public static final String HSMT = "HSMT";
    public static final String HSYC = "HSYC";
    public static final String HSDT = "HSDT";
    public static final String NEW_BIDDING_DOCUMENT = "NEW";
    public static final String PENDING_BIDDING_DOCUMENT = "PENDING";
    public static final String APPROVED_BIDDING_DOCUMENT = "APPROVED";
    public static final String CONFIRMED_BIDDING_DOCUMENT = "CONFIRMED";
    public static final String CANCELED_BIDDING_DOCUMENT = "CANCELED";
    public static final String REJECT_BIDDING_DOCUMENT = "REJECT";
    public static final String ADJUST_BIDDING_DOCUMENT = "ADJUST";
    public static final String CANCELED_EOFFICE_BIDDING_DOCUMENT = "CANCELED_EOFFICE";
    public static final String RETRIEVE_BIDDING_DOCUMENT = "RETRIEVE";

    public static final String NAME = "Chủ trương tổ triển khai 0";

    public static final String DIRECT_ACTION = "direct";
    public static final String INDIRECT_ACTION = "indirect";

    public static final String BIDDING_PACKAGE = "bidding_package";
    public static final String VENDOR_SELECTION_PLAN = "vendor_selection_plan";
    public static final String LUMP_SUM_CONTRACT_CODE = "1";
    public static final String UNIT_RATE_CONTRACT_CODE = "2";
    public static final String FIXED_PRICE_CONTRACT_CODE = "3";
    public static final String FRAMEWORK_CONTRACT_CODE = "4";
    public static final String DELETED_OBJECT = "x";
    public static final String DEFAULT_PART = "1";
    public static final String PATTERN_FORMAT_DATE = "yyyy-MM-dd'T'HH:mm:ss";
    public static final BigDecimal MIN_ESTIMATE_APPRAISAL_AMOUNT = BigDecimal.valueOf(Long.parseLong("5000000000"));
    public static final String TENDER_INVITATION_LETTER = "TENDER_INVITATION_LETTER";
    public static final String TENDER_NOTICE = "TENDER_NOTICE";
    public static final String EXTENSION_LETTER = "EXTENSION_LETTER";
    public static final String PRICE_OFFER_LETTER = "PRICE_OFFER_LETTER";
    public static final String ADJUST_INVITATION_DOCUMENT = "ADJUST_INVITATION_DOCUMENT";
    public static final String CVMT = "CVMT";
    public static final String CVGH = "CVGH";
    public static final String CVCG = "CVCG";
    public static final String TEAM_TYPE_EXPERTISE_ESTIMATES = "TEAM_TYPE_EXPERTISE_ESTIMATES";
    public static final String REMOVED_ESTIMATE_TEAM = "REMOVED";
    public static final String SYSTEM_CONFIG_COMPANY = "SYSTEM_CONFIG";
    public static final String SYSTEM_CONFIG_ROLE = "PERMISSION_ROLE";
    public static final String BIDDING_PACKAGE_LETTER = "bidding_package_letter";
    public static final String BIDS_OPEN_LETTER = "bids_open_report";
    public static final String BID_OPEN_REQUEST_REPORT = "bid_open_request_report";
    public static final String SINGLE_CONTRACT = "single_contract";
    public static final String ORDER_TYPE = "order_type";
    public static final Long INIT_EXTENSION_NUMBER = Long.valueOf("0");
    public static final String TO = "to";
    public static final String CC = "cc";
    public static final String BCC = "bcc";
    public static final String EMAILS_KEY = "emails";
    public static final String CC_EMAILS_KEY = "cc_emails";
    public static final String BCC_EMAILS_KEY = "bcc_emails";
    public static final String PART_LEVEL = "part";
    public static final String FINANCE_TYPE = "TC";
    public static final String FINANCE_EVALUATION = "DGTC";
    public static final String QUOTED = "QUOTED";
    public static final String ACL_PERMISSION_READ = "R";
    public static final String ACL_PERMISSION_READ_EXECUTE = "RX";
    public static final String ACL_PERMISSION_WRITE = "W";
    public static final String ACL_PERMISSION_EXECUTE = "X";
    public static final String ACL_PERMISSION_FULL = "FULL";
    public static final String ACL_ACTION_ADD = "add";
    public static final String ACL_ACTION_DELETE = "delete";
    public static final String SMB_PROVIDER = "bsr";
    public static final String PERMISSION_READ = "R";
    public static final String PERMISSION_WRITE = "W";
    public static final String PERMISSION_FULL = "F";
    public static final String PERMISSION_DELETE = "D";
    public static final String PERMISSION_CREATE = "C";
    public static final List<String> EMAIL_KEY_LIST = List.of(TO, CC, BCC, EMAILS_KEY, CC_EMAILS_KEY, BCC_EMAILS_KEY);
    public static final String SHARE_ACCESS_READ = "R";
    public static final String SHARE_ACCESS_WRITE = "W";
    public static final String SHARE_ACCESS_FULL = "F";
    public static final String SHARE_ACCESS_DELETE = "D";
    public static final String SHARE_ACCESS_OWNER = "OWNER";
    public static final String SHARE_GRANT_USER = "User";
    public static final String SHARE_GRANT_GROUP = "Group";
    public static final String ROLE_FOLLOW_BIDDING_PACKAGE = "permission_by_bidding_package";
    public static final String FORCE_UPDATE = "FORCE_UPDATE";
    public static final String NORMAL_UPDATE = "NORMAL_UPDATE";
    public static final String REQUIRE_ALL = "ALL";
    public static final String REQUIRE_ANY = "ANY";
    public static final String CHANGE_BUYER = "CHANGE_BUYER";

    public static final String ONLINE = "ONLINE";

    public static final String MANUAL = "MANUAL";

    public static final String AWAITING_CONTRACTOR_SIGNATURE = "AWAITING_CONTRACTOR_SIGNATURE";
    public static final String CONTRACTOR_RETURNED = "CONTRACTOR_RETURNED";
    public static final String CONTRACTOR_SIGNED = "CONTRACTOR_SIGNED";
    public static final String CREATE_COST_ESTIMATING_FROM_BP = "CREATE_COST_ESTIMATING_FROM_BP";

    public static final String REJECTED_VENDOR = "REJECTED_VENDOR";
    public static final String DRAFT = "DRAFT";
    public static final String APPROVED_RESULT_TECH = "APPROVED_RESULT_TECH";

    public static final String PURCHASE_REGULAR = "PURCHASE_REGULAR";
    public static final String PROCESS = "PROCESS";
    public static final String LIQUIDATION = "LIQUIDATION";

    public final static String SIZE_KEY = "size";
    public final static Integer DEFAULT_FONT_SIZE = 12;
    public final static String DEFAULT_FONT_NAME = "Times New Roman";
    public final static String ALIGN_KEY = "align";
    public final static String ALIGN_LEFT_KEY = "left";
    public final static String ALIGN_RIGHT_KEY = "right";
    public final static String ALIGN_CENTER_KEY = "center";
    public final static String ALIGN_JUSTIFY_KEY = "justify";
    public final static String FONT_STYLE_KEY = "fontStyle";
    public final static String BOLD_STYLE_KEY = "B";
    public final static String ITALIC_STYLE_KEY = "I";
    public final static String UNDERLINE_STYLE_KEY = "U";
    public final static String FONT_COLOR_KEY = "color";
    public final static String BACKGROUND_COLOR_KEY = "backgroundColor";

    public static String getLocalisedText(String code) {
        return MessageContext.getMessage(code);
    }
    public static String getLocalisedTexts(String code, Locale locale) {
        return MessageContext.getMessage(code, null, locale);
    }

    @Getter
    public enum Entity {
        adjust_invitation_document("adjust_invitation_document"),
        appraisal_bidding_document("appraisal_bidding_document"),
        aprraisal_vendor_selection_plan("aprraisal_vendor_selection_plan"),
        bidding_decision_note("bidding_decision_note"),
        bidding_document("bidding_document"),
        bidding_evaluation("bidding_evaluation"),
        bidding_evaluation_result_summary("bidding_evaluation_result_summary"),
        bidding_package_approval_item("bidding_package_approval_item"),
        bidding_package_approval("bidding_package_approval"),
        bidding_package_letter("bidding_package_letter"),
        bidding_report("bidding_report"),
        bid_open_request_report("bid_open_request_report"),
        bids_open_report("bids_open_report"),
        clarify_bidding_document("clarify_bidding_document"),
        competitive_evaluation("competitive_evaluation"),
        competitive_quotation("competitive_quotation"),
        contract("contract"),
        cost_estimating("cost_estimating"),
        delivery_order("delivery_order"),
        document_appraisal_report("document_appraisal_report"),
        evaluation_document_process("evaluation_document_process"),
        evaluation_vendor_process("evaluation_vendor_process"),
        handle_situation_letter("handle_situation_letter"),
        invoice("invoice"),
        negotiation_contract_report("negotiation_contract_report"),
        payment_proposal_request("payment_proposal_request"),
        policy_and_deploy("policy_and_deploy"),
        price_standard("price_standard"),
        procurement_plan("procurement_plan"),
        procurement_request("procurement_request"),
        purchase_order("purchase_order"),
        single_contract("single_contract"),
        supplier_pre_qualification_form("supplier_pre_qualification_form"),
        supplier_quotation("supplier_quotation"),
        supplier_selection_result("supplier_selection_result"),
        vendor_selection_plan("vendor_selection_plan");

        private final String value;

        Entity(String value) {
            this.value = value;
        }

        public static Entity fromValue(String value) {
            for (Entity entity : Entity.values()) {
                if (entity.getValue().equalsIgnoreCase(value)) {
                    return entity;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Entity cho giá trị: " + value);
        }
    }
}
