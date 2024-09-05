package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.StringFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang.StringUtils;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "share")
@SQLDelete(sql = "UPDATE {h-schema}share  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class Share extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String application;
    private String refType; // entity
    private String refId; // entity's id
    private String biddingPackageCode; // for bidding
    private String grantType; // User/Group
    private String grantId; // id of grant email/hoặc uid
    private String access; // OWNER/R/W/D/FU --> ;OWNER;R;W;D;F; --> Constants.SHARE_ACCESS_..
    private String isPublic; // TRUE / FALSE

    public List<String> addAccess(List<String> permissions) {
        Set<String> _access = new HashSet<>(permissions);;
        this.access = StringFormat.convertToString(new ArrayList<>(_access), ";");

        return new ArrayList<>(_access);
    }

    public List<String> getAccessList() {
        if (this.access == null) {
            return new ArrayList<>();
        }
        return StringFormat.parsToList(this.access, ";");
    }
}
