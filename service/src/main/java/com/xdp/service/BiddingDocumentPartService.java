package com.xdp.service;

import com.xdp.lib.service.BaseService;

import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.repository.BiddingDocumentPartRepository;
import com.xdp.repository.BiddingDocumentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class BiddingDocumentPartService extends BaseService<BiddingDocumentPart, String, BiddingDocumentPartRepository>  {
    public BiddingDocumentPartService(BiddingDocumentPartRepository repository) {
        super(repository);
    }


}
