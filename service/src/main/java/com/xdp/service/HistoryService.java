package com.xdp.service;

import com.xdp.dto.HistoryDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.History;
import com.xdp.repository.HistoryRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Log4j2
public class HistoryService extends BaseService<History, String, HistoryRepository> implements Loggable {
    public HistoryService(HistoryRepository repository) {
        super(repository);
    }

    public Page<HistoryDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<History> docs =  repository.findByRefTypeAndRefId(refType, refId, pageable);
        List<HistoryDto> dtos = MapperUtils.map(docs.getContent(), HistoryDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }
}
