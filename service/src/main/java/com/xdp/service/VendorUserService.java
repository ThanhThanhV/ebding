package com.xdp.service;

import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.VendorUser;
import com.xdp.repository.VendorUserRepository;
import org.springframework.stereotype.Service;

@Service
public class VendorUserService extends BaseService<VendorUser, String, VendorUserRepository> implements Loggable {
    public VendorUserService(VendorUserRepository repository) {
        super(repository);
    }
}
