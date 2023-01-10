package com.xdp.service;

import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.repository.BiddingDocumentPartRepository;
import com.xdp.repository.BiddingDocumentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;


@Service
@Log4j2
public class BiddingDocumentPartService extends BaseService<BiddingDocumentPart, String, BiddingDocumentPartRepository> implements Loggable {
    public BiddingDocumentPartService(BiddingDocumentPartRepository repository) {
        super(repository);
    }


}
