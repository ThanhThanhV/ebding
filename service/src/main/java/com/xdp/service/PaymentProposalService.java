package com.xdp.service;

import com.xdp.dto.AppraisalDto;
import com.xdp.dto.AppraisalPurchasePlanContentDto;
import com.xdp.dto.AppraisalPurchasePlanDecisionDto;
import com.xdp.ebiddinglib.utils.enums.AppraisalPurchasePlanContentEnum;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import com.xdp.workflow.sdk.service.WorkflowService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentProposalService extends BaseService<PaymentProposalModel, Long, PaymentProposalRepository> {

    private final WorkflowService workflowService;
    private final PaymentProposalRepository paymentProposalRepository;

    public PaymentProposalService(PaymentProposalRepository paymentProposalRepository,
                                  WorkflowService workflowService) {
        super(paymentProposalRepository);
        this.workflowService = workflowService;
        this.paymentProposalRepository = paymentProposalRepository;
    }

    @Transactional
    public PaymentProposalModel create(Long companyId, String actorId, PaymentProposalModel payload) {
        PaymentProposalModel paymentProposalModel = repository.save(payload);
        return paymentProposalModel;
    }

    public List<PaymentProposalModel> list(Long companyId, String actorId) {
        List<PaymentProposalModel> paymentProposalModels = repository.findAll();

        return paymentProposalModels;
    }

    public List<PaymentProposalModel> listCondition(Long companyId, String requestCode, String create_dt_from, String create_dt_to) {
        List<PaymentProposalModel> paymentProposalModels = repository.findByCondition(companyId, requestCode, create_dt_from, create_dt_to);

        return paymentProposalModels;
    }


    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
//        dataProcessAutoCallRepo.save(dataProcess);
    }

    public String delete(String uid, Long id) {
        Optional<PaymentProposalModel> paymentProposalModelOptional = repository.findById(id);
        PaymentProposalModel paymentProposalModel;
        if (paymentProposalModelOptional.isEmpty()) {
            throw new BusinessException("");
        } else {
            paymentProposalModel = paymentProposalModelOptional.get();
        }
        paymentProposalModel.setStatus(Constants.ENTITY_INACTIVE);
        paymentProposalModel.setUpdateBy(uid);
        paymentProposalModel.setModifiedDate(new Date());
        repository.save(paymentProposalModel);


        return "Success";
    }

}
