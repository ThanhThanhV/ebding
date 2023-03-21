//package com.xdp.service;
//
//import com.xdp.command.EvaluationDocumentDetailCommand;
//import com.xdp.command.EvaluationDocumentDetailCreateCommand;
//import com.xdp.lib.service.BaseService;
//import com.xdp.lib.utils.Loggable;
//import com.xdp.model.EvaluationDocumentDetail;
//import com.xdp.repository.EvaluationDocumentDetailRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Service
//public class EvaluationDocumentDetailService extends BaseService<EvaluationDocumentDetail, String, EvaluationDocumentDetailRepository> implements Loggable {
//    private final StateService stateService;
//
//    private final EvaluationDocumentDetailRepository evaluationDocumentDetailRepository;
//
//    public EvaluationDocumentDetailService(EvaluationDocumentDetailRepository repository, StateService stateService, EvaluationDocumentDetailRepository evaluationDocumentDetailRepository) {
//        super(repository);
//        this.stateService = stateService;
//        this.evaluationDocumentDetailRepository = evaluationDocumentDetailRepository;
//    }
//
//    @Transactional
//    public List createOrUpdate(Long cid, String uid, EvaluationDocumentDetailCreateCommand command) {
//        List<EvaluationDocumentDetail> result = new ArrayList<>();
//
//        evaluationDocumentDetailRepository.findByCompanyIdAndIdAndStatus()
//
//        for (EvaluationDocumentDetailCommand i : command.getDetails()){
//            EvaluationDocumentDetail evaluationDocumentDetail = EvaluationDocumentDetail.builder()
//                    .evaluationDocumentId()
//                    .pass(i.getPass())
//                    .score(i.getScore())
//                    .note(i.getNote())
//                    .build();
//            result.add(evaluationDocumentDetail);
//        }
//        return repository.saveAll(result);
//    }
//
////    @Transactional
////    public List getEvaluationTech(Long cid, String uid, String id) {
////
////    }
//
//}
