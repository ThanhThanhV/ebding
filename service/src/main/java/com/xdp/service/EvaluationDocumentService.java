package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.command.EvaluationDocumentDetailCommand;
import com.xdp.command.EvaluationDocumentDetailCreateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.EvaluationDocument;
import com.xdp.model.EvaluationDocumentDetail;
import com.xdp.repository.EvaluationDocumentDetailRepository;
import com.xdp.repository.EvaluationDocumentRepository;
import com.xdp.utils.constant.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EvaluationDocumentService extends BaseService<EvaluationDocument, String, EvaluationDocumentRepository> implements Loggable {
    private final StateService stateService;
    private final EvaluationDocumentDetailRepository evaluationDocumentDetailRepository;

    public EvaluationDocumentService(EvaluationDocumentRepository repository, StateService stateService, EvaluationDocumentDetailRepository evaluationDocumentDetailRepository) {
        super(repository);
        this.stateService = stateService;
        this.evaluationDocumentDetailRepository = evaluationDocumentDetailRepository;
    }

    @Transactional
    public List createOrUpdate(Long cid, String uid, List<EvaluationDocumentCommand> command) {
        List<EvaluationDocument> result = new ArrayList<>();
        for (EvaluationDocumentCommand i : command) {
            EvaluationDocument item = EvaluationDocument.builder()
                    .employeeId(i.getEmployeeId())
                    .vendorCode(i.getVendorCode())
                    .evaluationType(i.getEvaluationType())
                    .build();
            result.add(item);
        }

        return repository.saveAll(result);
    }

    @Transactional
    public List getEvaluationTech(Long cid, String uid, EvaluationDocumentCommand command) {
        List<EvaluationDocument> list = repository.findByVendorCodeAndEmployeeIdAndStatus(command.getVendorCode(), command.getEmployeeId(), Constants.ENTITY_ACTIVE);
        if (list.size() == 0) {
            // hàm gọi bộ tiêu chí đánh giá theo phương thức lựa chọn nhà thầu
            List<EvaluationDocumentCommand> listEvaluationTech = new ArrayList<>();
            return createOrUpdate(cid, uid, listEvaluationTech);
        } else {
            return list;
        }
    }

    @Transactional
    public List createOrUpdate(Long cid, String uid, EvaluationDocumentDetailCreateCommand command, String evaluationDocumentId) {
        List<EvaluationDocumentDetail> result = new ArrayList<>();

        Optional<EvaluationDocument> check = repository.findByIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (check.isEmpty()) {
            throw new BsrException(400, "cannot-found");
        }
        // lưu lại comment

        //kiểm tra xem có các tiêu chí k
        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
        if (listEvaluation.size() == 0) {
            //nếu chưa có thì tạo mới
            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
                        .evaluationDocumentId(evaluationDocumentId)
                        .pass(i.getPass())
                        .score(i.getScore())
                        .note(i.getNote())
                        .build();
                result.add(evaluationDocumentDetail);
            }
        } else {
            // nếu đã có thì thực hiện cập nhật lại thông tin
            for (EvaluationDocumentDetailCommand i : command.getDetails()) {
                for (EvaluationDocumentDetail j : listEvaluation) {
                    if (i.getId() != null && i.getId().equals(j.getId())) {
                        j.setNote(i.getNote());
                        j.setPass(i.getPass());
                        j.setScore(i.getScore());
                    }
                }

            }
            check.get().setComment(command.getComment());
            repository.save(check.get());
            return evaluationDocumentDetailRepository.saveAll(listEvaluation);
        }


        return evaluationDocumentDetailRepository.saveAll(result);
    }

//    @Transactional
//    public List getEvaluationTech(Long cid, String uid, String id) {
//        List<EvaluationDocumentDetail> listEvaluation = evaluationDocumentDetailRepository.findByEvaluationDocumentIdAndStatus(evaluationDocumentId, Constants.ENTITY_ACTIVE);
//        if (listEvaluation.size() == 0) {
//            //nếu chưa có thì tạo mới
//
//        }
//        else {
//            return listEvaluation;
//        }
//    }

}
