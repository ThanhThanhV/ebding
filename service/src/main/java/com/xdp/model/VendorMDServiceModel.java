package com.xdp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.util.Date;

@Data
@Entity
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "vendor", schema = "md_service")
public class VendorMDServiceModel extends ExPersistableEntity<String> {

    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "address1")
    private String address1;

    @Column(name = "address2")
    private String address2;

    @Column(name = "code")
    private String code;

    @Column(name = "duns_code")
    private String dunsCode;

    @Column(name = "name_en_alt")
    private String nameEnAlt;

    @Column(name = "name_en_pri")
    private String nameEnPri;

    @Column(name = "name_vi_alt")
    private String nameViAlt;

    @Column(name = "name_vi_pri")
    private String nameViPri;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "rating_code")
    private String ratingCode;

    @Column(name = "tax_code")
    private String taxCode;

    @Column(name = "locale")
    private String locale;

    @Column(name = "city_code")
    private String cityCode;

    @Column(name = "country_code")
    private String countryCode;

    @Column(name = "currency_code")
    private String currencyCode;

    @Column(name = "payment_term_id")
    private Long paymentTermId;

    @Column(name = "pur_group_id")
    private Long purGroupId;

    @Column(name = "pur_org_id")
    private Long purOrgId;

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "gl_acct")
    private String glAcct;

    @Override
    public String getId() {
        return String.valueOf(id);
    }
}