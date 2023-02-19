package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackageVendor;
import org.springframework.stereotype.Service;

@Service
public class PortalService extends BasePortalService implements Loggable {

    private final BiddingPackageVendorService biddingPackageVendorService;

    public PortalService(RedisCacheManager _redisCacheManager, BiddingPackageVendorService _biddingPackageVendorService) {
        super(_redisCacheManager);
        this.biddingPackageVendorService = _biddingPackageVendorService;
    }

    public BiddingPackageVendor registryBiddingPackage(Long cid, String uid, RegistryBiddingPackageCommand cmd) {
        Long companyId = switchCompany(cid);
        return biddingPackageVendorService.portalCreate(companyId, uid, cmd);
    }
}
