package com.xdp.service;

import com.xdp.dto.DocumentDto;
import com.xdp.dto.RequestHistoryDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.Document;
import com.xdp.model.RequestHistory;
import com.xdp.repository.RequestHistoryRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
public class RequestHistoryService extends BaseService<RequestHistory, String, RequestHistoryRepository> implements Loggable {
    public RequestHistoryService(RequestHistoryRepository repository) {
        super(repository);
    }

    public Page<RequestHistoryDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<RequestHistory> docs = repository.findByRefTypeAndRefIdAndStatus(refType, refId, Constants.ENTITY_ACTIVE, pageable);

        List<RequestHistoryDto> dtos = MapperUtils.map(docs.getContent(), RequestHistoryDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }
}
