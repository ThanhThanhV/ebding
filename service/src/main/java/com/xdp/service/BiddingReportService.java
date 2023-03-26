package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.BiddingReportCommand;
import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BidsOpenReportStateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.dto.*;
import com.xdp.event.BidsOpenReportCreateUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.enums.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.SerializationUtils;

import java.text.ParseException;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class BiddingReportService extends BaseService<BiddingReport, String, BiddingReportRepository> implements Loggable {

    public BiddingReportService(BiddingReportRepository repository) {
        super(repository);
    }

    @Transactional(readOnly = true)
    public Page<BiddingReportListDto> filter(Long companyId, String userId, Pageable pageable) throws ParseException {
        Page<BiddingReport> paged;
        List<BiddingReportListDto> dto;
        paged = repository.filter(companyId, null, null, null, null, null, null, pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingReportListDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    @Transactional
    public BiddingReportDto create(Long companyId, String actorId, BiddingReportCommand command) throws Exception {

        BiddingReport biddingReport = MapperUtils.map(command, BiddingReport.class);
        biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingReport.setLetters(new Gson().toJson(command.getLetters()));
        biddingReport.setState(BiddingReportStateEnum.NEW.getValue());
        biddingReport.setCompanyId(companyId);
        biddingReport.setCreateBy(actorId);
        biddingReport.setUpdateBy(actorId);
        biddingReport = repository.save(biddingReport);

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto update(Long companyId, String actorId, String id, BiddingReportCommand command) {
//        BiddingReport newBiddingReport = MapperUtils.map(command, BiddingReport.class);
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

//        MapperUtils.copy(biddingReport, newBiddingReport, "biddingPackageCode", "biddingPackageName");

        biddingReport.setDecisions(new Gson().toJson(command.getDecisions()));
        biddingReport.setLetters(new Gson().toJson(command.getLetters()));
        biddingReport.setEmitDate(command.getEmitDate());
        biddingReport.setPropose(command.getPropose());
        biddingReport.setReason(command.getReason());

        biddingReport = repository.save(biddingReport);

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BiddingReportDto detail(Long companyId, String actorId, String id) {
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        return MapperUtils.map(biddingReport, BiddingReportDto.class);
    }

    @Transactional
    public BidsOpenReport changeState(Long companyId, String actorId, String id, BidsOpenReportStateCommand command) {

        return null;
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        // nothing
        BiddingReport biddingReport = repository.findById(id).orElseThrow(() -> new BsrException(400, "not-found"));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BidsOpenReportStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BidsOpenReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BidsOpenReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BidsOpenReportStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BidsOpenReportStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BidsOpenReportStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
//            BidsOpenReportStateCommand eaState = BidsOpenReportStateCommand.builder().nextState(nexState).build();
//            changeState(companyId, null, bidsOpenReport.getId(), eaState);

        }
    }
}
