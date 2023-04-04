package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.AcCreateUpdateCommand;
import com.xdp.command.AcDetailCreateUpdateCommand;
import com.xdp.dto.AppraisalContentDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.AppraisalContent;
import com.xdp.model.AppraisalContentDetail;
import com.xdp.repository.AppraisalContentRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Log4j2
@RequiredArgsConstructor
public class AppraisalContentService implements Loggable {
    private final AppraisalContentRepository appraisalContentRepository;
    private final AppraisalContentDetailService appraisalContentDetailService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<AppraisalContentDto> findByDocumentAppraisalReport(Long companyId, String documentAppraisalReportId){
        List<AppraisalContent> appraisalContents = appraisalContentRepository.findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
                (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        Map<String, List<AppraisalContentDetail>> map = appraisalContentDetailService.findByAppraisalContents
                (companyId, documentAppraisalReportId);
        List<AppraisalContentDto> dtos = MapperUtils.map(appraisalContents, AppraisalContentDto.class);
        for(AppraisalContentDto item : dtos){
            for(Map.Entry<String, List<AppraisalContentDetail>> entry : map.entrySet()){
                if(CompareUtil.compare(item.getCategoryCode(), entry.getKey())){
                    item.setAppraisalContentDetails(entry.getValue());
                }
            }
        }
        return dtos;
    }

    @Transactional
    public List<AppraisalContent> createOrUpdate(Long companyId, String actorId, String documentAppraisalReportId,
                                                 List<AcCreateUpdateCommand> commands, String action) throws JsonProcessingException {
        List<AppraisalContent> appraisalContents;
        if (Constants.CMD_CREATE.equals(action)) {
            appraisalContents = create(companyId, actorId, documentAppraisalReportId, commands);
        } else {
            appraisalContents = update(companyId, actorId, documentAppraisalReportId, commands);
        }

        Map<String, List<AcDetailCreateUpdateCommand>> map = new HashMap<>();

        if(commands == null || commands.isEmpty()){
            throw new BusinessException("appraisal_content_empty");
        }

        for(AcCreateUpdateCommand item : commands){
            if(!map.containsKey(item.getCategoryCode())){
                map.put(item.getCategoryCode(), new ArrayList<>());
            }
            map.get(item.getCategoryCode()).addAll(item.getAppraisalContentDetails());
        }

//        create appraisal content detail
        appraisalContentDetailService.createOrUpdate(companyId, actorId, documentAppraisalReportId, map);
        return appraisalContents;
    }

    private List<AppraisalContent> create(Long companyId, String actorId, String documentAppraisalReportId,
                                          List<AcCreateUpdateCommand> command) throws JsonProcessingException {
        List<AppraisalContent> appraisalContents = build(companyId, actorId, documentAppraisalReportId, command);
        return appraisalContentRepository.saveAll(appraisalContents);
    }

    private List<AppraisalContent> build(Long companyId, String actorId, String documentAppraisalReportId,
                                         List<AcCreateUpdateCommand> commands) throws JsonProcessingException {
        List<AppraisalContent> appraisalContents = new ArrayList<>();
        for (AcCreateUpdateCommand item : commands) {
            AppraisalContent content = AppraisalContent.builder()
                    .companyId(companyId)
                    .documentAppraisalReportId(documentAppraisalReportId)
                    .categoryCode(item.getCategoryCode())
                    .appraisalComment(item.getAppraisalComment())
                    .createBy(actorId)
                    .build();
            appraisalContents.add(content);
        }
        return appraisalContents;
    }

    private List<AppraisalContent> update(Long companyId, String actorId, String documentAppraisalReportId,
                                          List<AcCreateUpdateCommand> commands) throws JsonProcessingException {
        List<AppraisalContent> appraisalContents = appraisalContentRepository.findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
                (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());
        for (AppraisalContent item : appraisalContents) {
            for (AcCreateUpdateCommand command : commands) {
                if (CompareUtil.compare(item.getCategoryCode(), command.getCategoryCode())) {
                    item.setAppraisalComment(command.getAppraisalComment());
                    item.setModifiedDate(now);
                    item.setUpdateBy(actorId);
                }
            }
        }
        return appraisalContentRepository.saveAll(appraisalContents);
    }
}
