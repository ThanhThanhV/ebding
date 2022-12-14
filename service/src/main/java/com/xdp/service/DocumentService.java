package com.xdp.service;

import com.xdp.dto.DocumentDto;
import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Document;
import com.xdp.model.PurchaseRequisition;
import com.xdp.repository.DocumentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Log4j2
public class DocumentService extends BaseService<Document, String, DocumentRepository> implements Loggable {
    public DocumentService(DocumentRepository repository) {
        super(repository);
    }

    public Page<DocumentDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<Document> docs =  repository.findByRefTypeAndRefIdAndStatus(refType, refId, Constants.ENTITY_ACTIVE, pageable);
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }
}
