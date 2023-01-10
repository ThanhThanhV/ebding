package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BiddingDocumentCreateCommand;
import com.xdp.command.BiddingDocumentUpdateCommand;
import com.xdp.dto.BiddingDocumentDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.repository.BiddingDocumentPartRepository;
import com.xdp.repository.BiddingDocumentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@Log4j2
public class BiddingDocumentService extends BaseService<BiddingDocument, String, BiddingDocumentRepository> implements Loggable {

    private final BiddingDocumentPartRepository biddingDocumentPartRepository;

    public BiddingDocumentService(BiddingDocumentRepository repository, BiddingDocumentPartRepository biddingDocumentPartRepository) {
        super(repository);
        this.biddingDocumentPartRepository = biddingDocumentPartRepository;
    }

    public BiddingDocument createBiddingDocument(Long cid, String uid, BiddingDocumentCreateCommand command){

        Optional<BiddingDocument> biddingDocumentOptional = repository.findByBiddingId(command.getBiddingId());

        if(biddingDocumentOptional.isPresent()){
            throw new BsrException(400,"bidding_document_is_existed");
        }

        BiddingDocument biddingDocument;
        BiddingDocumentPart biddingDocumentPart;

        biddingDocument = MapperUtils.map(command, BiddingDocument.class);
        biddingDocument.setCompanyId(cid);
        biddingDocument.setCode(genCode(command.getType()));

        biddingDocumentPart = MapperUtils.map(command.getBiddingDocumentPartDto(), BiddingDocumentPart.class);

        repository.save(biddingDocument);
        biddingDocumentPartRepository.save(biddingDocumentPart);

        return biddingDocument;
    }

    public BiddingDocument updateBiddingDocument(Long cid, String uid, String id, BiddingDocumentUpdateCommand command){

        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);

        if(biddingDocumentOptional.isEmpty()){
            throw new BsrException(400,"bidding_document_is_not_existed");
        }

        Optional<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        BiddingDocument biddingDocument = biddingDocumentOptional.get();
        BiddingDocumentPart biddingDocumentPart = biddingDocumentPartOptional.get();

        biddingDocument = BiddingDocument.builder()
                .effectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime())
                .effectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit())
                .warrantyTime(command.getWarrantyTime())
                .warrantyUnit(command.getWarrantyUnit())
                .serviceLocation(command.getServiceLocation())
                .bidCoverValue(command.getBidCoverValue())
                .bidEffectiveCoverTime(command.getBidEffectiveCoverTime())
                .bidEffectiveCoverUnit(command.getBidEffectiveCoverUnit())
                .conductSurvey(command.getConductSurvey())
                .alternativeTechnicalPlan(command.getAlternativeTechnicalPlan())
                .specialSubvendor(command.getSpecialSubvendor())
                .rangeWorkingForSubvendor(command.getRangeWorkingForSubvendor())
                .build();

        biddingDocumentPart = BiddingDocumentPart.builder()
                .coverValue(command.getBiddingDocumentPartDto().getCoverValue())
                .coverUnit(command.getBiddingDocumentPartDto().getCoverUnit())
                .build();


        repository.save(biddingDocument);
        biddingDocumentPartRepository.save(biddingDocumentPart);

        return biddingDocument;
    }

    public Page filterBiddingDocument(Long cid, String uid, Pageable pageable){

        return repository.findAll(pageable);
    }

    private String genCode(String type){
        if (type.equals("HSMT")){
            return "HSMT" + "1";
        }else if (type.equals("HSYC")){
            return "HSYC" + "1";
        }
        else return "";
    }
}
