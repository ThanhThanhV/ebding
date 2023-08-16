package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.dto.TenderNoticeListDto;
import com.xdp.lib.utils.Loggable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.List;

@Service
public class MobileService extends BasePortalService implements Loggable {
    private final TenderNoticeService tenderNoticeService;
    private final SingleContractService singleContractService;
    private final PurchaseRequisitionService purchaseRequisitionService;

    public MobileService(RedisCacheManager _redisCacheManager,
                         TenderNoticeService tenderNoticeService, SingleContractService singleContractService, PurchaseRequisitionService purchaseRequisitionService) {
        super(_redisCacheManager);
        this.tenderNoticeService = tenderNoticeService;
        this.singleContractService = singleContractService;
        this.purchaseRequisitionService = purchaseRequisitionService;
    }

    public Page filterTenderNotice(Long cid, String uid, FilterTenderNoticeDto filter, String letter, Pageable pageable) {
        return tenderNoticeService.filterTenderNotice(cid, uid, filter, letter, pageable);
    }

    public TenderNoticeListDto tenderNoticeGetById(Long cid, String uid, String id) {
        return tenderNoticeService.getById(cid, uid, id);
    }

    public Page findAllSingleContract(Long cid, String uid, SingleContractFilterCommand command, Pageable pageable) {
        return singleContractService.findAll(cid, uid, command, pageable);
    }

    public Page<PurchaseRequisitionDto> filterPR(Long companyId, String uid, String query, List<String> priority, List<String> requesterUnit,
                                                 List<String> prType, List<String> requester, List<String> state, String from, String to,
                                                 List<String> costEstimateProcessing,
                                                 Pageable pageable) throws ParseException {
        return purchaseRequisitionService.filter(companyId, uid, query, priority,
                requesterUnit, prType, requester, state, from, to, costEstimateProcessing, pageable);
    }

    public PurchaseRequisitionDto findOnePR(Long companyId, String userId, String id) {
        return purchaseRequisitionService.findOne(companyId, userId, id);
    }
}
