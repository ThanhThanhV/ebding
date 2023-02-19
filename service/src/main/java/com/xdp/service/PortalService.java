package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.dto.HistoryDto;
import com.xdp.dto.PortalTenderNoticeDto;
import com.xdp.dto.PortalTenderNoticeDtoInterface;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.History;
import com.xdp.model.TenderNotice;
import com.xdp.repository.TenderNoticeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PortalService extends BasePortalService implements Loggable {

    private final BiddingPackageVendorService biddingPackageVendorService;
    private final TenderNoticeRepository tenderNoticeRepository;

    public PortalService(RedisCacheManager _redisCacheManager,
                         BiddingPackageVendorService _biddingPackageVendorService,
                         TenderNoticeRepository _tenderNoticeRepository) {
        super(_redisCacheManager);
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.tenderNoticeRepository = _tenderNoticeRepository;
    }

    public BiddingPackageVendor registryBiddingPackage(Long cid, String uid, RegistryBiddingPackageCommand cmd) {
        Long companyId = switchCompany(cid);
        return biddingPackageVendorService.portalCreate(companyId, uid, cmd);
    }

    public Page<PortalTenderNoticeDto> getBiddingPackage(Long cid, String uid, Pageable pageable) {
        Long companyId = switchCompany(cid);

        Page<PortalTenderNoticeDtoInterface> tenderNotices =  tenderNoticeRepository.getBiddingPackageByUser(uid, pageable);
        List<PortalTenderNoticeDto> dtos = MapperUtils.map(tenderNotices.getContent(), PortalTenderNoticeDto.class);
        return new PageImpl<>(dtos, pageable, tenderNotices.getTotalElements());
    }
}
