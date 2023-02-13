package com.xdp.service;

import com.xdp.command.TenderNoticeCreateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingDocument;
import com.xdp.model.TenderNotice;
import com.xdp.repository.TenderNoticeRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Log4j2
public class TenderNoticeService extends BaseService<TenderNotice, String, TenderNoticeRepository> implements Loggable {

    private final StateService stateService;

    public TenderNoticeService(TenderNoticeRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }

//    public TenderNotice create(Long cid, String uid, TenderNoticeCreateCommand) {
//
//        TenderNotice result = TenderNotice.builder()
//                .code(genCode())
//                .biddingId()
//                .biddingName()
//                .typeBidding()
//                .name()
//                .typeContract()
//                .timeContract()
//                .decisionApproved()
//                .authority()
//                .releaseDate()
//                .startSelectVendorDate()
//                .selectVendorType()
//                .selectVendorMethod()
//                .sourceFund()
//                .releasePrepareBiddingDocumentDate()
//                .releaseBiddingDocumentDate()
//                .closeBiddingDate()
//                .openBiddingDate()
//                .contact()
//                .email()
//                .phone()
//                .fax()
//                .biddingDocumentFee()
//                .biddingDocumentFeeUnit()
//                .releaseBiddingDocumentLocation()
//                .bidCoverValue()
//                .timeCoverValue()
//                .noticeForm()
//                .noticeTitle()
//                .noticeContent()
//                .build();
//
//        return new TenderNotice();
//    }


//    @Transactional
//    public AppraisalBiddingDocumentDto changeStateTenderNotice(Long cid, String uid, String id, String state) {
//        AppraisalBiddingDocumentDto result;
//        Optional<AppraisalBiddingDocument> check = repository.findByIdAndStateIn(id,
//                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED,
//                        Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST));
//        if (check.isEmpty()) {
//            throw new BsrException("400", "bidding_document_is_not_existed");
//        }
//        AppraisalBiddingDocument bidding = check.get();
//
//        boolean states = stateService.checkNextState(Constants.APPRAISAL_BIDDING_DOCUMENT, Constants.APPRAISAL_BIDDING_DOCUMENT, state);
//        if (states) {
//            bidding.setState(state);
//        } else {
//            throw new BsrException("400", "bidding_document_cannot_change_state");
//        }
//        repository.save(bidding);
//        result = MapperUtils.map(check, AppraisalBiddingDocumentDto.class);
//        result.setDecisionId(List.of(bidding.getDecisionId().split(";")));
//        result.setLegalGround(List.of(bidding.getLegalGround().split(";")));
//        result.setBiddingDocumentContent(List.of(bidding.getBiddingDocumentContent().split(";")));
//        result.setEmployee(List.of(bidding.getEmployee().split(";")));
//        return result;
//    }


    private String genCode() {
        List<BiddingDocument> check = repository.findByTypeValue();

        if (check.size() == 0) {
            return "TBMT" + "_000001";
        }
        String count[] = check.get(0).getCode().split("_");
        Integer number = Integer.valueOf(count[1]);

        int dem = 7;
        while (number > 0) {
            number /= 10;
            dem--;    // tăng biến count lên 1
        }
        String format = "%0" + dem + "d";

        return "TBMT" + String.format(format, Integer.parseInt(count[1]) + 1);
    }
}
