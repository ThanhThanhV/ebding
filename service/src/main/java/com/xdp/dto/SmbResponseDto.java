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


/**
 * "name": "2023/ngs/ngsc/hdsd.docx",
 * "acl": {
 * 		"DQRE\\eprocure": [
 * 			"OI|CI/W"
 * 		],
 * 		"DQRE\\eprocure1": [
 * 			"FULL"
 * 		],
 * 		"DQRE\\eprocure2": [
 * 			"OI|CI/R"
 * 		]
 *  }
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SmbResponseDto {
    private String created;
    private String name;
    private HashMap<String, HashMap<String, List<String>>> acl;
}
