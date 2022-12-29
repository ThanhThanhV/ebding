package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.DocumentActionCommand;
import com.xdp.command.DocumentCreateCommand;
import com.xdp.dto.DocumentDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Document;
import com.xdp.repository.DocumentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;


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

    @Transactional
    public void mergeDocument(List<DocumentCreateCommand> createCommands) {
        DocumentCreateCommand firstCreateCommand = createCommands.get(0);
//        delete old documents
        deleteDocument(firstCreateCommand.getContentType(), firstCreateCommand.getRefId(), firstCreateCommand.getRefType());

        List<Document> documents = createCommands.stream().map(command -> Document.builder()
                .companyId(command.getCompanyId())
                .application(command.getApplication())
                .name(command.getName())
                .contentType(command.getContentType())
                .contentId(command.getContentId())
                .refId(command.getRefId())
                .refType(command.getRefType())
                .build())
                .collect(Collectors.toList());
        repository.saveAll(documents);
    }

    private void deleteDocument(String contentType, String refId, String refType){
        List<Document> documents = repository.findByRefTypeAndRefIdAndContentType(refType, refId, contentType);
        if(documents.size() > 0){
            repository.deleteAll(documents);
        }
    }

    /**
     * send to E-Office
     * @param documentAction
     * @return
     */
    public HashMap<String, String> sign(DocumentActionCommand documentAction) {
        HashMap<String, String> result = new HashMap<>();

        List<String> documentIds = documentAction.getDocuments().stream().map(
                item -> item.getDocumentId()).collect(Collectors.toList());

        List<Document> documents = repository.findByRefTypeAndRefIdAndIdIn(
                documentAction.getRefType(), documentAction.getRefId(), documentIds);

        if (documents.size() == 0) {
            throw new BsrException(400, "");
        }

        return result;
    }
}

