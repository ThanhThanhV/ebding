package com.xdp.dto;

import com.xdp.ebiddinglib.utils.enums.*;
import com.xdp.lib.utils.MessageContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingEnumDto {
    private String code;
    private String name;

    public static HashMap<String, List<BiddingEnumDto>> convert(String pops) {
        HashMap<String, HashMap<String, String>> enumList = new HashMap<String,HashMap<String, String>>();
        HashMap<String, List<BiddingEnumDto>> res = new HashMap<String, List<BiddingEnumDto>>();
        enumList.put("bidding_type", BiddingTypeEnum.getList());
        enumList.put("bidding_func", BiddingFuncEnum.getList());
        enumList.put("bidding_regular_func", BiddingRegularFuncEnum.getList());
        enumList.put("bidding_job", BiddingJobEnum.getList());
        enumList.put("document_type", DocumentTypeEnum.getList());
        enumList.put("authority_level", AuthorityLevelEnum.getList());
        enumList.put("language", LanguageEnum.getList());
        enumList.put("vendor_selection_method", VendorSelectionMethodEnum.getList());
        enumList.put("pr_type", PRTypeEnum.getList());
        enumList.put("time_unit", TimeUnitEnum.getList());
        enumList.put("contract_type", ContractTypeEnum.getList());
        enumList.put("team_type", TeamTypeEnum.getList());
        enumList.put("bidding_package_type", BiddingPackageTypeEnum.getList());
        enumList.put("technical_evaluation_method", TechnicalEvaluationMethodEnum.getList());
        enumList.put("financial_evaluation_method", FinancialEvaluationMethodEnum.getList());
        enumList.put("notice_function_code", NoticeFuncCodeEnum.getList());
        enumList.put("group_mail", GroupMailEnum.getList());
        enumList.put("template_mail", MailTemplateEnum.getList());
        enumList.put("purchase_order", BiddingTypeEnum.getList());
        enumList.put("bidding_type", BiddingTypeEnum.getList());

        List<String> enums = new ArrayList<String>(Arrays.asList(pops.split(",")));

        for (Map.Entry<String, HashMap<String, String>> item : enumList.entrySet()) {
            if (enums.contains("all") || enums.contains(item.getKey())) {
                List<BiddingEnumDto> dto = new ArrayList<>();
                item.getValue().forEach((k, v) -> dto.add(BiddingEnumDto.builder()
                        .code(k)
                        .name(MessageContext.getMessage(v, LocaleContextHolder.getLocale()))
                        .build()));
                res.put(item.getKey(), dto);
            }
        }

        return res;
    }
}
