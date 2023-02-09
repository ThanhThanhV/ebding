package com.xdp.service;

import com.xdp.command.EstimateAppraisalCreateUpdateCommand;
import com.xdp.dto.EstimateAppraisalDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EstimateAppraisal;
import com.xdp.repository.EstimateAppraisalRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstimateAppraisalService {
    private final EstimateAppraisalRepository estimateAppraisalRepository;

    @Transactional(readOnly = true)
    public EstimateAppraisalDto findByPrNumber(Long companyId, String actorId, String prNumber){
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndPrNumberAndStatus
                (companyId, prNumber, Constants.ENTITY_ACTIVE);
        if(estimateAppraisalOptional.isEmpty()){
            return new EstimateAppraisalDto();
        }
        return MapperUtils.map(estimateAppraisalOptional.get(), EstimateAppraisalDto.class);
    }

    @Transactional
    public EstimateAppraisal createOrUpdate(Long companyId, String actorId, EstimateAppraisalCreateUpdateCommand createUpdateCommand){
        Optional<EstimateAppraisal> estimateAppraisalOptional = estimateAppraisalRepository.findByCompanyIdAndPrNumberAndStatus
                (companyId, createUpdateCommand.getPrNumber(), Constants.ENTITY_ACTIVE);
        if(estimateAppraisalOptional.isEmpty()){
//            create
        }else{
//       update
        }
        return null;
    }

    private EstimateAppraisal create(Long companyId, String actorId, EstimateAppraisalCreateUpdateCommand createUpdateCommand){

        return null;
    }

    private EstimateAppraisal update(Long companyId, String actorId, EstimateAppraisalCreateUpdateCommand createUpdateCommand){
        return null;
    }
}
