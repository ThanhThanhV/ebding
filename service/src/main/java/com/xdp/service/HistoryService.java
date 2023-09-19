package com.xdp.service;

import camundajar.impl.com.google.gson.Gson;
import camundajar.impl.scala.util.parsing.json.JSONObject;
import com.xdp.dto.HistoryDto;
import com.xdp.ebiddinglib.services.dto.ObjectChangeDto;
import com.xdp.ebiddinglib.utils.enums.ObjectDiff;
import com.xdp.extern.EofficeService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.History;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.HistoryRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Log4j2
public class HistoryService extends BaseService<History, String, HistoryRepository> implements Loggable {
    public HistoryService(HistoryRepository repository) {
        super(repository);
    }

    public Page<HistoryDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<History> histories =  repository.findByRefTypeAndRefId(refType, refId, pageable);
        List<HistoryDto> dtos = MapperUtils.map(histories.getContent(), HistoryDto.class);
        return new PageImpl<>(dtos, pageable, histories.getTotalElements());
    }

    public <E extends PersistableEntity> void auditLog(Long companyId, String userId, String action, E entity) {
        log.info("===========> auditLog");
        HashMap<String, Class<?>> map = new HashMap<>(){{
            put("BiddingPackage", BiddingPackageRepository.class);
        }};
        if (map.containsKey(entity.getClass().getSimpleName()) ) {
            PersistableEntity oldEntity = StaticContextAccessor.getBean(BiddingPackageRepository.class).findById((String) entity.getId()).orElseThrow(null);
            List<ObjectChangeDto> diffs = ObjectDiff.compare(oldEntity, entity);

            if (diffs == null) return;

            /*Gson gson = new Gson();
            History history = History.builder()
                    .content(gson.toJson(diffs))
                    .refType(entity.getClass().getSimpleName())
                    .refId((String) entity.getId())
                    .action(action)
                    .createBy(userId)
                    .build();
            repository.save(history);*/
        }
    }
}
