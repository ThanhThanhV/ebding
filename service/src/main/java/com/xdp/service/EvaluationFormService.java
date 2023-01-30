package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.dto.BiddingDocumentDto;
import com.xdp.dto.BiddingDocumentPartDto;
import com.xdp.dto.FilterBiddingDocumentDto;
import com.xdp.dto.FilterEvaluationFormDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.model.EvaluationForm;
import com.xdp.repository.EvaluationFormRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
@Log4j2
public class EvaluationFormService extends BaseService<EvaluationForm, String, EvaluationFormRepository> implements Loggable {

    private final StateService stateService;

    public EvaluationFormService(EvaluationFormRepository repository, StateService stateService) {
        super(repository);
        this.stateService = stateService;
    }


    public Page filterEvaluationForm(Long cid, String uid, FilterEvaluationFormDto filter, String letter, Pageable pageable) {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date start;
        Date end;
        try {
            if (filter.getStart() == null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse("1980-12-12");
            } else {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getStart()));
            }
            if (filter.getEnd() == null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse("4000-12-12");
            } else {
                end = new SimpleDateFormat("yyyy-MM-dd").parse(formatter.format(filter.getEnd()));
            }
        } catch (ParseException ex) {
            throw new BusinessException(ex.getMessage());
        }
        if (filter.getState().size() == 0) {
            filter.setState(null);
        }
        if (filter.getCreateBy().size() == 0) {
            filter.setCreateBy(null);
        }
        if (filter.getBiddingCode().size() == 0){
            filter.setBiddingCode(null);
        }


        Page list = repository.filterAndFind(
                letter, start, end,
                filter.getBiddingCode(), filter.getCreateBy(),
                filter.getState(), pageable);
        return list;
    }

    public EvaluationForm getOneEvaluationForm(Long cid, String uid, String id){
        EvaluationForm result;

        Optional<EvaluationForm> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()){
            throw new BsrException(400,"bidding_document_is_not_existed");
        }
        result = biddingDocumentOptional.get();
        return result;
    }

}
