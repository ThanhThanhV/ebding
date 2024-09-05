package com.xdp.model;

import com.google.common.base.CaseFormat;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "permission_define")
@SQLDelete(sql = "UPDATE {h-schema}permission_define  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class PermissionDefine extends ExPersistableEntity<String> {
    /**
     * phần này định nghĩa dữ liệu cấu trúc phân quyền
     * === list Quyền
     * 	refType = "BiddingPackage"
     * 	refId = ""
     * 	scope = CREATE_BY_ME
     * 	actions: [R.W.F]
     *
     * 	refType = "BiddingPackage"
     * 	refId = "ANY"
     * 	scope = FOLLOW_PACKAGE
     * 	actions: [R.W.C.D.F]
     *
     *
     * === save Quyền
     * 	refType = "BiddingPackage"
     * 	refId = ""
     * 	scope = VIEW_ALL.F
     *
     *
     * Bảng phân quyền:
     * id		rfType, 		ref_locale_key		refId, 			scope         	scope_locale_key		action			parent
     * 123		ddingPackage	bding_abc			null			CREATE_BY_ME	create_by_me			F
     * 		    ddingPackage	bding_abc			ANY				VIEW_ALL	    view_all    			R,W,C,D,F		1
     * 		    ddingPackage	bding_abc							FOLLOW_PACKAGE	follow_package			R,W,C,D,		2
     * 		    ddingPackage	bding_abc							CREATE_BY_ME	create_by_me			R,W,
     * 		    ddingPackage	bding_abc							CREATE_BY_ME	create_by_me			W,C,
     */
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String refType;
    private String refLocaleKey;  // language
    private String refId; // null or ANY
    private String scope; // define --> macro PolicyScopeEnum
    private String scopeLocaleKey; // language
    private String action; // eg: R,W,C,D,F  R-read, W-write, C-create, D-delete, F-full
    private String parent; // id

    public String getRefName() {
        if (this.refLocaleKey != null) return this.refLocaleKey;
        return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, this.refType);
    }
    public String getScopeName() {
        if (this.scopeLocaleKey != null) return this.scopeLocaleKey;
        return this.scope.toLowerCase();
    }
    public List<String> getActionList() {
        if (this.action == null) return new ArrayList<>();
        return List.of(this.action.split(","));
    }
}
