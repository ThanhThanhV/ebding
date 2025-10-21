package com.xdp.utils;

import com.xdp.lib.utils.BusinessState;
import lombok.Getter;

import java.math.RoundingMode;
import java.util.Set;

public class AppConstants extends com.xdp.lib.utils.Constants {

    public static final String DB_SCHEMA = "fm_service";

    // Status Workflow
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_PENDING = 2;
    public static final int STATUS_REJECTED = 3;
    public static final int STATUS_CANCELLED = 4;
    public static final int STATUS_NEW = 5;
    public static final int STATUS_RE_OPEN = 6;
    public static final Set<Integer> LIST_STATUS_WORKFLOW = Set.of(
            STATUS_APPROVED,
            STATUS_PENDING,
            STATUS_REJECTED,
            STATUS_CANCELLED,
            STATUS_NEW,
            STATUS_RE_OPEN
    );
    // Status Business
    public static final Integer STATUS_ACTIVE = 1;
    public static final int STATUS_INACTIVE = 0;

    public static final String VALUE_DEFAULT = "default";
    public static final String VALUE_EMPTY = "";

    public static final int DECIMAL_SCALE = 2;
    public static final RoundingMode DECIMAL_ROUNDING_HALF_UP = RoundingMode.HALF_UP;

    public static final String SYMBOL_SLASH = "/";
    public static final String SYMBOL_COLON = ":";

    @Getter
    public enum MDCategoryType {
        dimension("dimension"), // Chieu
        level("level"), // Co cau to chuc
        account("account"); // Khoan muc

        private final String value;

        MDCategoryType(String value) {
            this.value = value;
        }

        public static MDCategoryType fromValue(String value) {
            for (MDCategoryType mdCategoryType : MDCategoryType.values()) {
                if (mdCategoryType.getValue().equalsIgnoreCase(value)) {
                    return mdCategoryType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy MD Category Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum BudgetType {
        new_issuance("new_issuance"), // Cap moi
        supplementary("supplementary"), // Bo sung
        withdrawal("withdrawal"), // Thu hoi
        transfer("transfer"); // Dieu chuyen

        private final String value;

        BudgetType(String value) {
            this.value = value;
        }

        public static BudgetType fromValue(String value) {
            for (BudgetType budgetType : BudgetType.values()) {
                if (budgetType.getValue().equalsIgnoreCase(value)) {
                    return budgetType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Budget Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum TransferType {
        increase("increase"), // Tang
        diminish("diminish"); // Giam

        private final String value;

        TransferType(String value) {
            this.value = value;
        }

        public static TransferType fromValue(String value) {
            for (TransferType transferType : TransferType.values()) {
                if (transferType.getValue().equalsIgnoreCase(value)) {
                    return transferType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Transfer Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum MessageType {
        duplicate("duplicate"), // Trung lap
        warning("warning"), // Canh bao
        error("error"), // Loi
        not_action("not_action"); // Bo qua

        private final String value;

        MessageType(String value) {
            this.value = value;
        }

        public static MessageType fromValue(String value) {
            for (MessageType messageType : MessageType.values()) {
                if (messageType.getValue().equalsIgnoreCase(value)) {
                    return messageType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Message Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum ControlActionType {
        block("block"), // Chan giao dich
        warning("warning"), // Canh bao vuot giao dich
        not_action("not_action"); // Khong kiem soat

        private final String value;

        ControlActionType(String value) {
            this.value = value;
        }

        public static ControlActionType fromValue(String value) {
            for (ControlActionType controlActionType : ControlActionType.values()) {
                if (controlActionType.getValue().equalsIgnoreCase(value)) {
                    return controlActionType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Control Action Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum MethodType {
        proportion("proportion"); // Ty le
        // amount("amount"); // So tien

        private final String value;

        MethodType(String value) {
            this.value = value;
        }

        public static MethodType fromValue(String value) {
            for (MethodType methodType : MethodType.values()) {
                if (methodType.getValue().equalsIgnoreCase(value)) {
                    return methodType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Method Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum EntityType {
        // He thong FM
        budget("budget"), // Lap ngan sach
        budget_spending("budget_spending"); // Tieu dung ngan sach

        private final String value;

        EntityType(String value) {
            this.value = value;
        }

        public static EntityType fromValue(String value) {
            for (EntityType entityType : EntityType.values()) {
                if (entityType.getValue().equalsIgnoreCase(value)) {
                    return entityType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Entity Type cho giá trị: " + value);
        }
    }


    @Getter
    public enum BusinessObjectType {
        fund_code("fund_code"), // Nguon ngan sach
        fund_center_code("fund_center_code"), // Trung tam ngan sach
        commitment_item_code("commitment_item_code"), // Khoan muc ngan sach
        fundCode("fundCode"), // Nguon ngan sach
        fundCenterCode("fundCenterCode"), // Trung tam ngan sach
        commitmentItemCode("commitmentItemCode"); // Khoan muc ngan sach

        private final String value;

        BusinessObjectType(String value) {
            this.value = value;
        }

        public static BusinessObjectType fromValue(String value) {
            for (BusinessObjectType businessObjectType : BusinessObjectType.values()) {
                if (businessObjectType.getValue().equalsIgnoreCase(value)) {
                    return businessObjectType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Business Object Type cho giá trị: " + value);
        }
    }


    @Getter
    public enum ToleranceProfileType {
        default_system("default_system"), // Mac dinh he thong
        custom("custom"); // Tuy chinh

        private final String value;

        ToleranceProfileType(String value) {
            this.value = value;
        }

        public static ToleranceProfileType fromValue(String value) {
            for (ToleranceProfileType toleranceProfileType : ToleranceProfileType.values()) {
                if (toleranceProfileType.getValue().equalsIgnoreCase(value)) {
                    return toleranceProfileType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Tolerance Profile Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum PeriodType {
        month("month"), // Thang
        quarter("quarter"), // Quy
        year("year"); // Nam

        private final String value;

        PeriodType(String value) {
            this.value = value;
        }

        public static PeriodType fromValue(String value) {
            for (PeriodType periodType : PeriodType.values()) {
                if (periodType.getValue().equalsIgnoreCase(value)) {
                    return periodType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Period Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum TransactionType {
        commitment("commitment"), // Cam ket
        reality("reality"); // Thuc te

        private final String value;

        TransactionType(String value) {
            this.value = value;
        }

        public static TransactionType fromValue(String value) {
            for (TransactionType transactionType : TransactionType.values()) {
                if (transactionType.getValue().equalsIgnoreCase(value)) {
                    return transactionType;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Transaction Type cho giá trị: " + value);
        }
    }

    @Getter
    public enum TransactionSolution {
        keep("keep"), // Giu lai
        refund("refund"); // Hoan tra

        private final String value;

        TransactionSolution(String value) {
            this.value = value;
        }

        public static TransactionSolution fromValue(String value) {
            for (TransactionSolution transactionSolution : TransactionSolution.values()) {
                if (transactionSolution.getValue().equalsIgnoreCase(value)) {
                    return transactionSolution;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Transaction Solution cho giá trị: " + value);
        }
    }

    @Getter
    public enum CompletedStatus {
        open("open"), // Mo
        close("close"); // Dong

        private final String value;

        CompletedStatus(String value) {
            this.value = value;
        }

        public static CompletedStatus fromValue(String value) {
            for (CompletedStatus completedStatus : CompletedStatus.values()) {
                if (completedStatus.getValue().equalsIgnoreCase(value)) {
                    return completedStatus;
                }
            }
            throw new IllegalArgumentException("Không tìm thấy Completed Status cho giá trị: " + value);
        }
    }

    @Getter
    public enum EventHandler {
        modify, budget_request, budget_response, budget, releaseVersionDuration
    }

    @Getter
    public enum Action {
        create, update, finish
    }

    @Getter
    public enum State {
        INIT, PENDING, IN_PROGRESS, DEFERRED, REVIEWING, REPROCESS, COMPLETED, CANCELED, ALL
    }

    @Getter
    public enum ValidationCode implements BusinessState {
        // Common Data
        data_not_found("0001", "common.data.not_found", "common.data.not_found"),
        data_call_not_found("0002", "common.data.call.not_found", "common.data.call.not_found"),
        data_save_error("0003", "common.data.save.error", "common.data.save.error"),
        data_approved("0004", "common.data.approved", "common.data.approved"),
        // Not Change
        not_change_application("1001", "common.validate.not_change.application", "common.validate.not_change.application"),
        not_change_module("1002", "common.validate.not_change.module", "common.validate.not_change.module"),
        not_change_code("1003", "common.validate.not_change.code", "common.validate.not_change.code"),
        not_change_type("1004", "common.validate.not_change.type", "common.validate.not_change.type"),
        not_change_category_type("1005", "common.validate.not_change.category_type", "common.validate.not_change.category_type"),
        not_change_record("1006", "common.validate.not_change.record", "common.validate.not_change.record"),
        not_change_task_type("1007", "common.validate.not_change.task_type", "common.validate.not_change.task_type"),
        not_change_data("1008", "common.validate.not_change.data", "common.validate.not_change.data"),
        not_change_status("1009", "common.validate.not_change.status", "common.validate.not_change.status"),
        not_change_document_code("1009", "common.validate.not_change.document_code", "common.validate.not_change.document_code"),
        // Not Bank
        not_blank_application("1101", "common.validate.not_blank.application", "common.validate.not_blank.application"),
        not_blank_module("1102", "common.validate.not_blank.module", "common.validate.not_blank.module"),
        not_blank_code("1103", "common.validate.not_blank.code", "common.validate.not_blank.code"),
        not_blank_name("1104", "common.validate.not_blank.name", "common.validate.not_blank.name"),
        not_blank_type("1105", "common.validate.not_blank.type", "common.validate.not_blank.type"),
        not_blank_source("1106", "common.validate.not_blank.source", "common.validate.not_blank.source"),
        not_blank_description("1107", "common.validate.not_blank.description", "common.validate.not_blank.description"),
        not_blank_category_type("1108", "common.validate.not_blank.category_type", "common.validate.not_blank.category_type"),
        not_blank_entity("1109", "common.validate.not_blank.entity", "common.validate.not_blank.entity"),
        not_blank_entity_type("1110", "common.validate.not_blank.entity_type", "common.validate.not_blank.entity_type"),
        not_blank_company_id("1111", "common.validate.not_blank.company_id", "common.validate.not_blank.company_id"),
        not_blank_org_id("1112", "common.validate.not_blank.org_id", "common.validate.not_blank.org_id"),
        not_blank_emp_id("1113", "common.validate.not_blank.emp_id", "common.validate.not_blank.emp_id"),
        not_blank_ref_id("1114", "common.validate.not_blank.ref_id", "common.validate.not_blank.ref_id"),
        not_blank_ref_type("1115", "common.validate.not_blank.ref_type", "common.validate.not_blank.ref_type"),
        not_blank_group_id("1116", "common.validate.not_blank.group_id", "common.validate.not_blank.group_id"),
        not_blank_request_id("1117", "common.validate.not_blank.request_id", "common.validate.not_blank.request_id"),
        not_blank_observer_id("1118", "common.validate.not_blank.observer_id", "common.validate.not_blank.observer_id"),
        not_blank_responsible_id("1119", "common.validate.not_blank.responsible_id", "common.validate.not_blank.responsible_id"),
        not_blank_date("1120", "common.validate.not_blank.date", "common.validate.not_blank.date"),
        not_blank_start_date("1121", "common.validate.not_blank.start_date", "common.validate.not_blank.start_date"),
        not_blank_end_date("1122", "common.validate.not_blank.end_date", "common.validate.not_blank.end_date"),
        not_blank_deadline("1123", "common.validate.not_blank.deadline", "common.validate.not_blank.deadline"),
        not_blank_solution("1124", "common.validate.not_blank.solution", "common.validate.not_blank.solution"),
        not_blank_document_code("1125", "common.validate.not_blank.document_code", "common.validate.not_blank.document_code"),
        not_blank_transaction_type("1126", "common.validate.not_blank.transaction_type", "common.validate.not_blank.transaction_type"),
        not_blank_transaction_date("1127", "common.validate.not_blank.transaction_date", "common.validate.not_blank.transaction_date"),
        // Not Found
        not_found_type("1201", "common.validate.not_found.type", "common.validate.not_found.type"),
        not_found_type_category("1202", "common.validate.not_found.type.category", "common.validate.not_found.type.category"),
        not_found_entity_type("1203", "common.validate.not_found.entity_type", "common.validate.not_found.entity_type"),
        not_found_ref_type("1204", "common.validate.not_found.ref_type", "common.validate.not_found.ref_type"),
        not_found_task_type("1205", "common.validate.not_found.task_type", "common.validate.not_found.task_type"),
        not_found_data("1206", "common.validate.not_found.data", "common.validate.not_found.data"),
        not_found_company("1207", "common.validate.not_found.company", "common.validate.not_found.company"),
        not_found_org("1208", "common.validate.not_found.org", "common.validate.not_found.org"),
        not_found_employee("1209", "common.validate.not_found.employee", "common.validate.not_found.employee"),
        not_found_status("1210", "common.validate.not_found.status", "common.validate.not_found.status"),
        not_found_state("1211", "common.validate.not_found.state", "common.validate.not_found.state"),
        not_found_application("1212", "common.validate.not_found.application", "common.validate.not_found.application"),
        not_found_source("1213", "common.validate.not_found.source", "common.validate.not_found.source"),
        not_found_solution("1214", "common.validate.not_found.solution", "common.validate.not_found.solution"),
        not_found_config_generate_code("1215", "common.validate.not_found.config.generate_code", "common.validate.not_found.config.generate_code"),
        not_found_data_save("1216", "common.validate.not_found.data.save", "common.validate.not_found.data.save"),
        not_found_integration_config("1216", "common.validate.not_found.integration_config", "common.validate.not_found.integration_config"),
        // Not Support
        not_support_status("1301", "common.validate.not_support.status", "common.validate.not_support.status"),
        not_support_state("1302", "common.validate.not_support.state", "common.validate.not_support.state"),
        // Not Same
        not_same_ref_type("1401", "common.validate.not_same.ref_type", "common.validate.not_same.ref_type"),
        // Not Format
        not_format_ref_type("1501", "common.validate.not_format.ref_type", "common.validate.not_format.ref_type"),
        // Exists
        exists_code("1601", "common.validate.exists.code", "common.validate.exists.code"),
        exists_data("1602", "common.validate.exists.data", "common.validate.exists.data"),
        // Request
        request_invalid("1701", "common.validate.request.invalid", "common.validate.request.invalid"),
        request_required("1702", "common.validate.request.required", "common.validate.request.required"),
        request_in_workflow_or_finish("1703", "common.validate.request.workflow_or_finish", "common.validate.request.workflow_or_finish"),
        // Check
        check_parent_not_active("1801", "common.validate.check.parent.not_active", "common.validate.check.parent.not_active"),
        check_parent_not_type("1801", "common.validate.check.parent.not_type", "common.validate.check.parent.not_type"),
        // Duplicate
        duplicate_status("1901", "common.validate.duplicate.status", "common.validate.duplicate.status"),
        duplicate_emp_id("1902", "common.validate.duplicate.emp_id", "common.validate.duplicate.emp_id"),
        duplicate_identify("1903", "common.validate.duplicate.identify", "common.validate.duplicate.identify"),
        // Delete
        delete_allow_status_new("2001", "common.validate.delete.allow_status.new", "common.validate.delete.allow_status.new"),
        delete_have_relationship("2002", "common.validate.delete.have_relationship", "common.validate.delete.have_relationship"),
        delete_not_found_data("2003", "common.validate.delete.not_found.data", "common.validate.delete.not_found.data"),
        // Workflow
        workflow_config_not_found("2101", "workflow_config.validate.not_found", "workflow_config.validate.not_found"),
        workflow_config_not_blank_code("2102", "workflow_config.validate.not_blank.code", "workflow_config.validate.not_blank.code"),
        workflow_config_not_blank_type("2103", "workflow_config.validate.not_blank.type", "workflow_config.validate.not_blank.type"),
        ;

        final String code;
        final String title;
        final String msg;

        ValidationCode(String code, String title, String msg) {
            this.code = code;
            this.msg = msg;
            this.title = title;
        }
    }

}
