package com.xdp.service;

import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.CostEstimatingDetailDto;
import com.xdp.dto.CostEstimatingDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.CostEstimating;
import com.xdp.model.CostEstimatingDetail;
import com.xdp.repository.CostEstimatingDetailRepository;
import com.xdp.repository.CostEstimatingRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CostEstimatingService extends BaseService<CostEstimating, Long, CostEstimatingRepository>  {
    private final CostEstimatingDetailRepository detailRepository;
    private final BiddingPackageService biddingPackageService;
    public CostEstimatingService(CostEstimatingRepository CostEstimatingRepository,
                                 CostEstimatingDetailRepository detailRepository,
                                 BiddingPackageService biddingPackageService) {
        super(CostEstimatingRepository);
        this.detailRepository = detailRepository;
        this.biddingPackageService = biddingPackageService;
    }

    private void valid(Long cid, String uid, CostEstimatingDto dto, Integer type) {
        //valid something here if it needs
    }

    @Transactional
    public CostEstimatingDto create(Long companyId, String actorId, CostEstimatingDto command){
        valid(companyId, actorId, command, 1);
        CostEstimating costEstimating = CostEstimating.of(companyId, actorId, command);
        costEstimating = repository.save(costEstimating);
        Long id = costEstimating.getId();
        List<CostEstimatingDetail> details = new ArrayList<>();
        if(id != null) {
            details = command.getDetails().stream().map(d -> {
                CostEstimatingDetail detail = CostEstimatingDetail.of(companyId, actorId, id, d);
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }
        CostEstimatingDto res = MapperUtils.map(costEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);
    }

    @Transactional
    public CostEstimatingDto update(Long companyId, String actorId, Long id, CostEstimatingDto command) {
        valid(companyId, actorId, command, 2);
        CostEstimating currEstimating = repository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if(currEstimating.getId() == null) {
            throw new BusinessException("cost_estimating_not_found");
        }
        BeanUtils.copyProperties(command, currEstimating, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
        currEstimating.setUpdateBy(actorId);
        currEstimating.setModifiedDate(new Date());
        currEstimating = repository.save(currEstimating);
        List<CostEstimatingDetail> details = new ArrayList<>();
        List<Long> detailIds = command.getDetails().stream().map(CostEstimatingDetailDto::getId).collect(Collectors.toList());
        if(!detailIds.isEmpty()) {
            List<CostEstimatingDetail> currDetails = detailRepository.findByCompanyIdAndIdInAndStatus(companyId, detailIds, Constants.ENTITY_ACTIVE);
            if(currDetails.isEmpty()) {
                throw new BusinessException("cost_estimating_detail_not_found");
            }
            details = command.getDetails().stream().map(d -> {
                CostEstimatingDetail detail = currDetails.stream().filter(cd -> cd.getId().equals(d.getId())).findFirst().get();
                BeanUtils.copyProperties(d, detail, "companyId", "createBy", "createDate", "modifiedDate", "version", "id");
                detail.setUpdateBy(actorId);
                detail.setModifiedDate(new Date());
                return detail;
            }).collect(Collectors.toList());
            details = detailRepository.saveAll(details);
        }
        CostEstimatingDto res = MapperUtils.map(currEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);

    }


    public CostEstimatingDto detail(Long companyId, String actorId, Long id) {
        CostEstimating costEstimating = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        CostEstimatingDto res = MapperUtils.map(costEstimating, CostEstimatingDto.class);
        res.setDetails(MapperUtils.map(details, CostEstimatingDetailDto.class));
        return bindCostEstimating(companyId, res);
    }

    public List<CostEstimatingDto> list(Long companyId, String actorId) {
        List<CostEstimating> costEstimatings = repository.findByCompanyIdAndStatus(companyId, Constants.ENTITY_ACTIVE);
        List<Long> ids = costEstimatings.stream().map(CostEstimating::getId).collect(Collectors.toList());
        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(companyId, ids, Constants.ENTITY_ACTIVE);
        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
        List<CostEstimatingDto> res = costEstimatings.stream().map(e -> {
            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
            dto.setDetails(MapperUtils.map(detailMap.get(e.getId()), CostEstimatingDetailDto.class));
            return dto;
        }).collect(Collectors.toList());
        return bindCostEstimating(companyId, res);
    }

    public Page<CostEstimatingDto> filter(Long cid, String uid, Map<String, Object> payload, Pageable pageable) throws ParseException {
        String search = (String) payload.get("search") == null ? null : (String) payload.get("search");
        Integer status = (Integer) payload.get("status");
        List<String> state = ((List<String>) payload.get("state")) == null ? null : (List<String>) payload.get("state");
        List<Long> orgId = (List<Long>) payload.get("orgEstimateUserId") == null ? null : (List<Long>) payload.get("orgEstimateUserId");
        List<String> biddingPackageId = (List<String>) payload.get("biddingPackageId") == null ? null : (List<String>) payload.get("biddingPackageId");
        DateFormat simpleDateFormat= new SimpleDateFormat("yyyy-MM-dd");
        Date fromDate = payload.get("fromDate") == null ? null : simpleDateFormat.parse((String) payload.get("fromDate"));
        Date toDate = payload.get("toDate") == null ? null : simpleDateFormat.parse((String) payload.get("toDate"));

        Page<CostEstimating> costEstimatingPage = repository.search(cid, search, status, state == null || state.isEmpty() ? null : state,
                orgId == null || orgId.isEmpty() ? null : orgId,
                biddingPackageId == null || biddingPackageId.isEmpty() ? null : biddingPackageId,
                fromDate == null ? null : fromDate, toDate == null ? null : toDate, pageable);
        List<CostEstimating> costEstimatingList = costEstimatingPage.getContent();
        List<Long> ids = costEstimatingList.stream().map(CostEstimating::getId).collect(Collectors.toList());
        List<CostEstimatingDetail> details = detailRepository.findByCompanyIdAndCostEstimatingIdInAndStatus(cid, ids, Constants.ENTITY_ACTIVE);
        Map<Long, List<CostEstimatingDetail>> detailMap = details.stream().collect(Collectors.groupingBy(CostEstimatingDetail::getCostEstimatingId));
        List<CostEstimatingDto> res = costEstimatingList.stream().map(e -> {
            CostEstimatingDto dto = MapperUtils.map(e, CostEstimatingDto.class);
            dto.setDetails(MapperUtils.map(detailMap.get(e.getId()), CostEstimatingDetailDto.class));
            return dto;
        }).collect(Collectors.toList());
        return new PageImpl<>(bindCostEstimating(cid, res), pageable, costEstimatingPage.getTotalElements());
    }

    public CostEstimatingDto bindCostEstimating(Long cid, CostEstimatingDto costEstimatingDto) {
        List<CostEstimatingDto> costEstimatingDtos = new ArrayList<>();
        costEstimatingDtos.add(costEstimatingDto);
        return bindCostEstimating(cid, costEstimatingDtos).get(0);
    }

    public List<CostEstimatingDto> bindCostEstimating(Long cid, List<CostEstimatingDto> costEstimatingDtos) {
        List<CostEstimatingDto> res = costEstimatingDtos;
        List<String> biddingPackageIds = costEstimatingDtos.stream().map(CostEstimatingDto::getBiddingPackageId).collect(Collectors.toList());
        Map<String, BiddingPackageDto> biddingPackageDtoMap = new HashMap<>();

        if(!biddingPackageIds.isEmpty()) {
            List<BiddingPackageDto> biddingPackageDtos = biddingPackageService.getBiddingPackageByIds(cid, biddingPackageIds);
            biddingPackageDtoMap = biddingPackageDtos.stream().collect(Collectors.toMap(BiddingPackageDto::getId, b -> b));
        }

        if(!biddingPackageDtoMap.isEmpty()) {
            for(CostEstimatingDto c : res) {
                BiddingPackageDto biddingPackageDto = biddingPackageDtoMap.get(c.getBiddingPackageId());
                if(biddingPackageDto != null) {
                    c.setBiddingPackageCode(biddingPackageDto.getCode());
                    c.setBiddingPackageName(biddingPackageDto.getName());
                }
            }
        }

        return res;

    }

}
