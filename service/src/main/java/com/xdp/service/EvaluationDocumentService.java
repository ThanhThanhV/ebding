package com.xdp.service;

import com.xdp.command.EvaluationDocumentCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.EvaluationDocument;
import com.xdp.repository.EvaluationDocumentRepository;
import com.xdp.utils.constant.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluationDocumentService extends BaseService<EvaluationDocument, String, EvaluationDocumentRepository> implements Loggable {
    private final StateService stateService;

    public EvaluationDocumentService(EvaluationDocumentRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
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

}
