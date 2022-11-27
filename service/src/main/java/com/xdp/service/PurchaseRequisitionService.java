package com.xdp.service;

import com.xdp.command.PurchaseRequisitionCriteria;
import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PurchaseRequisition;
import com.xdp.repository.PurchaseRequisitionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionService implements Loggable {
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public Page<PurchaseRequisitionDto> filter(Long companyId, String userId, PurchaseRequisitionCriteria queryCriteria,
                                               Pageable pageable){
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if(!StringUtils.isEmpty(queryCriteria.getQuery())){
            criteria = criteria.and(Criteria.where("code").like("%" + queryCriteria.getQuery() + "%"))
                    .or(Criteria.where("name").like("%" + queryCriteria.getQuery() + "%"))
                    .or(Criteria.where("prNumber").like("%" + queryCriteria.getQuery() + "%"));
        }
        if(!StringUtils.isEmpty(queryCriteria.getPriority())){
            criteria = criteria.and(Criteria.where("priority").is(queryCriteria.getPriority()));
        }
        if(!StringUtils.isEmpty(queryCriteria.getPrType())){
            criteria = criteria.and(Criteria.where("prType").is(queryCriteria.getPrType()));
        }
        if(!StringUtils.isEmpty(queryCriteria.getRequester())){
            criteria = criteria.and(Criteria.where("requester").is(queryCriteria.getRequester()));
        }
        if(!StringUtils.isEmpty(queryCriteria.getRequesterUnit())){
            criteria = criteria.and(Criteria.where("requesterUnit").is(queryCriteria.getState()));
        }
        if(!StringUtils.isEmpty(queryCriteria.getState())){
            criteria = criteria.and(Criteria.where("state").is(queryCriteria.getState()));
        }
        if(queryCriteria.getFrom() != null){
            criteria = criteria.and(Criteria.where("requestDate").greaterThanOrEquals(queryCriteria.getFrom()));
        }
        if(queryCriteria.getTo() != null){
            criteria = criteria.and(Criteria.where("requestDate").lessThanOrEquals(queryCriteria.getTo()));
        }
        Query query = Query.query(criteria);
        int count = jdbcTemplate.queryForObject(String.valueOf(query), Integer.class);
        List<PurchaseRequisition> list = jdbcTemplate.queryForList(String.valueOf(query.with(pageable)), PurchaseRequisition.class);
        List<PurchaseRequisitionDto> dtos = MapperUtils.map(list, PurchaseRequisitionDto.class);
        return new PageImpl<>(dtos, pageable, count);
    }
}
