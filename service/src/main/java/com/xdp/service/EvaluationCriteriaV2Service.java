package com.xdp.service;


import com.xdp.command.EvaluationCriteriaV2Command;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.EvaluationCriteriaV2;

import com.xdp.repository.EvaluationCriteriaV2Repository;
import com.xdp.repository.EvaluationTypeV2Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluationCriteriaV2Service {
    private final EvaluationCriteriaV2Repository evaluationCriteriaV2Repository;
    private final EvaluationTypeV2Repository evaluationTypeV2Repository;

    public String update(Long cid, String uid, String evaluationTypeId, List<EvaluationCriteriaV2Command> commands){
        evaluationTypeV2Repository.findById(evaluationTypeId)
                .orElseThrow(()->new BusinessException("evaluation_type_not_found"));

       evaluationCriteriaV2Repository.deleteAllByCompanyIdAndEvaluationTypeV2Id(cid, evaluationTypeId);
       List<EvaluationCriteriaV2> inserts = new ArrayList<>();
       if(!commands.isEmpty()){
           commands.forEach(cmd->{
               EvaluationCriteriaV2  insert = new EvaluationCriteriaV2();
               insert.setCompanyId(cid);
               insert.setCreateBy(uid);
               insert.setUpdateBy(uid);
               insert.setCode(cmd.getCode());
               insert.setName(cmd.getName());
               insert.setDescription(cmd.getDescription());
               insert.setRequestDetail(cmd.getRequestDetail());
               insert.setPercent(cmd.getPercentScore());
               insert.setEvaluationTypeV2Id(evaluationTypeId);
               inserts.add(insert);
           });
           evaluationCriteriaV2Repository.saveAll(inserts);
       }
        return "success";
    }
}
