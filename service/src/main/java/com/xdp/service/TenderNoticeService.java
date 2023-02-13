package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.TenderNoticeCreateCommand;
import com.xdp.command.TenderNoticeUpdateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingDocument;
import com.xdp.model.TenderNotice;
import com.xdp.repository.TenderNoticeRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Service
@Log4j2
public class TenderNoticeService extends BaseService<TenderNotice, String, TenderNoticeRepository> implements Loggable {

    private final StateService stateService;

    public TenderNoticeService(TenderNoticeRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }

    public TenderNotice create(Long cid, String uid, TenderNoticeCreateCommand command) {
        Optional<TenderNotice> check = repository.findByBiddingIdAndStatusIn(command.getBiddingId(), Set.of(Constants.ENTITY_ACTIVE, Constants.STATE_COMPLETED));

        if (check.isPresent()){
            throw new BsrException(400,"cannot_create_tender_notice");
        }
        TenderNotice result = TenderNotice.builder()
                .companyId(cid)
                .createBy(uid)
                .code(genCode())
                .biddingId(command.getBiddingId())
                .biddingName(command.getBiddingName())
                .typeBidding(command.getTypeBidding())
                .name(command.getName())
                .typeContract(command.getTypeContract())
                .timeContract(command.getTimeContract())
                .decisionApproved(command.getDecisionApproved())
                .authority(command.getAuthority())
                .releaseDate(command.getReleaseDate())
                .startSelectVendorDate(command.getStartSelectVendorDate())
                .selectVendorType(command.getSelectVendorType())
                .selectVendorMethod(command.getSelectVendorMethod())
                .sourceFund(command.getSourceFund())
                .releasePrepareBiddingDocumentDate(command.getReleasePrepareBiddingDocumentDate())
                .releaseBiddingDocumentDate(command.getReleaseBiddingDocumentDate())
                .closeBiddingDate(command.getCloseBiddingDate())
                .openBiddingDate(command.getOpenBiddingDate())
                .contact(command.getContact())
                .email(command.getEmail())
                .phone(command.getPhone())
                .fax(command.getFax())
                .biddingDocumentFee(command.getBiddingDocumentFee())
                .biddingDocumentFeeUnit(command.getBiddingDocumentFeeUnit())
                .releaseBiddingDocumentLocation(command.getReleaseBiddingDocumentLocation())
                .bidCoverValue(command.getBidCoverValue())
                .timeCoverValue(command.getTimeCoverValue())
                .noticeForm(command.getNoticeForm())
                .noticeTitle(command.getNoticeTitle())
                .noticeContent(command.getNoticeContent())
                .status(Constants.ENTITY_ACTIVE)
                .build();
        return repository.save(result);
    }

    public TenderNotice update(Long cid, String uid, String id, TenderNoticeUpdateCommand command) {
        Optional<TenderNotice> check = repository.findByBiddingIdAndStatusIn(command.getBiddingId(), Set.of(Constants.ENTITY_ACTIVE));

        if (check.isPresent()){
            throw new BsrException(400,"cannot_create_tender_notice");
        }
        Optional<TenderNotice> optional = repository.findById(id);
        TenderNotice result = optional.get();
        result.setBiddingId(command.getBiddingId());
        result.setTypeBidding(command.getTypeBidding());
        result.setName(command.getName());
        result.setReleaseBiddingDocumentDate(command.getReleaseBiddingDocumentDate());
        result.setCloseBiddingDate(command.getCloseBiddingDate());
        result.setOpenBiddingDate(command.getOpenBiddingDate());
        result.setContact(command.getContact());
        result.setFax(command.getFax());
        result.setBiddingDocumentFee(command.getBiddingDocumentFee());
        result.setBiddingDocumentFeeUnit(command.getBiddingDocumentFeeUnit());
        result.setReleaseBiddingDocumentLocation(command.getReleaseBiddingDocumentLocation());
        result.setNoticeForm(command.getNoticeForm());
        result.setNoticeTitle(command.getNoticeTitle());
        result.setNoticeContent(command.getNoticeContent());
        result.setUpdateBy(uid);
        return repository.save(result);
    }

    public TenderNotice getById(Long cid, String uid, String id) {

        Optional<TenderNotice> optional = repository.findById(id);
        return optional.get();
    }

    public void deleteById(Long cid, String uid, String id) {
        Optional<TenderNotice> optional = repository.findById(id);
        optional.get().setStatus(3);
        repository.save(optional.get());
    }

    private String genCode() {
        List<TenderNotice> check = repository.findByTypeValue();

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
