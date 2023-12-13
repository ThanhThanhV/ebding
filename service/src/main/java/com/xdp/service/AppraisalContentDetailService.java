package com.xdp.service;

import com.xdp.command.AcDetailCreateUpdateCommand;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.AppraisalContentDetail;
import com.xdp.repository.AppraisalContentDetailRepository;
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
public class AppraisalContentDetailService implements Loggable {
    private final AppraisalContentDetailRepository appraisalContentDetailRepository;

    //@Transactional(readOnly = true)
    public Map<String, List<AppraisalContentDetail>> findByAppraisalContents(Long companyId, String documentAppraisalReportId){
        List<AppraisalContentDetail> appraisalContentDetails =
                appraisalContentDetailRepository.findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        Map<String, List<AppraisalContentDetail>> map = new HashMap<>();
        if(appraisalContentDetails.isEmpty()){
            throw new BusinessException("appraisal_content_detail_empty");
        }
        for(AppraisalContentDetail item : appraisalContentDetails){
            if(!map.containsKey(item.getCategoryCode())){
                map.put(item.getCategoryCode(), new ArrayList<>());
            }
            map.get(item.getCategoryCode()).add(item);
        }
        return map;
    }

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String documentAppraisalReportId,
                                                         Map<String, List<AcDetailCreateUpdateCommand>> map) {
        removeAll(companyId, documentAppraisalReportId);
        create(companyId, actorId, documentAppraisalReportId, map);
    }

    private List<AppraisalContentDetail> create(Long companyId, String actorId, String documentAppraisalReportId,
                                                  Map<String, List<AcDetailCreateUpdateCommand>> map) {
//        TODO set value by category code
        Date now = Date.from(Instant.now());
        List<AppraisalContentDetail> appraisalContentDetails = new ArrayList<>();
        if(map.isEmpty()){
            return appraisalContentDetails;
        }
        try{
            for (Map.Entry<String, List<AcDetailCreateUpdateCommand>> entry : map.entrySet()) {
                for (AcDetailCreateUpdateCommand item : entry.getValue()) {
                    AppraisalContentDetail appraisalContentDetail = AppraisalContentDetail.builder()
                            .companyId(companyId)
                            .documentAppraisalReportId(documentAppraisalReportId)
                            .categoryCode(item.getCategoryCode())
                            .number(item.getNumber())
                            .parentNumber(item.getParentNumber())
                            .requireContent(item.getRequireContent())
                            .actualProcessTime(item.getActualProcessTime())
                            .mediaMethod(item.getMediaMethod())
                            .mediaRefNo(item.getMediaRefNo())
                            .result(item.getResult())
                            .note(item.getNote())
                            .createDate(now)
                            .createBy(actorId)
                            .build();
                    appraisalContentDetails.add(appraisalContentDetail);
                }
            }
            return appraisalContentDetailRepository.saveAll(appraisalContentDetails);
        }catch (Exception exception){
            throw new BusinessException("error in create appraisal content detail: '%s'", exception);
        }
    }

    private void removeAll(Long companyId, String documentAppraisalReportId) {
        List<AppraisalContentDetail> appraisalContentDetails =
                appraisalContentDetailRepository.findAllByCompanyIdAndDocumentAppraisalReportIdAndStatus
                        (companyId, documentAppraisalReportId, Constants.ENTITY_ACTIVE);
        if (appraisalContentDetails.size() > 0) {
            appraisalContentDetailRepository.deleteAll(appraisalContentDetails);
        }
    }
}
