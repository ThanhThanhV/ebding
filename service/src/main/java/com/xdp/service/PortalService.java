package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PortalTenderNoticeDto;
import com.xdp.dto.PortalTenderNoticeDtoInterface;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.Document;
import com.xdp.model.VendorUser;
import com.xdp.repository.TenderNoticeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PortalService extends BasePortalService implements Loggable {

    private final BiddingPackageVendorService biddingPackageVendorService;
    private final VendorUserService vendorUserService;
    private final TenderNoticeRepository tenderNoticeRepository;

    public PortalService(RedisCacheManager _redisCacheManager,
                         BiddingPackageVendorService _biddingPackageVendorService,
                         VendorUserService _vendorUserService, TenderNoticeRepository _tenderNoticeRepository) {
        super(_redisCacheManager);
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.vendorUserService = _vendorUserService;
        this.tenderNoticeRepository = _tenderNoticeRepository;
    }

    public BiddingPackageVendor registryBiddingPackage(Long cid, String uid, RegistryBiddingPackageCommand cmd) {
        Long companyId = switchCompany(cid);
        return biddingPackageVendorService.registryBiddingPackage(companyId, uid, cmd);
    }

    public Page<PortalTenderNoticeDto> getBiddingPackage(Long cid, String uid, String query, List<String> state, Pageable pageable) {
        Long companyId = switchCompany(cid);

        if (state == null || state.isEmpty()) {
            state = null;
        }

        Page<PortalTenderNoticeDtoInterface> tenderNotices =
                tenderNoticeRepository.getBiddingPackageByUser(uid, query, state, pageable);
        List<PortalTenderNoticeDto> dtos = MapperUtils.map(tenderNotices.getContent(), PortalTenderNoticeDto.class);
        return new PageImpl<>(dtos, pageable, tenderNotices.getTotalElements());
    }

    public VendorUser getVendorByUser(Long cid, String uid, String portalUserId) {
        Long companyId = switchCompany(cid);

        return vendorUserService.getByUser(companyId, uid, portalUserId);
    }

//    public Page<DocumentDto> getDocuments(Long cid, String uid, String refType, String refId, Pageable pageable) {
//        Page<Document> docs;
//
//        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
//        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
//    }
}
