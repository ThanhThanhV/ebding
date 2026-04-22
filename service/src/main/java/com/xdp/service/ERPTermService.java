package com.xdp.service;

import com.xdp.lib.service.BaseService;
import com.xdp.model.ERPTermModel;
import com.xdp.model.VendorMDServiceModel;
import com.xdp.repository.ERPTermRepository;
import com.xdp.repository.VendorMDServiceRepository;
import com.xdp.repository.VendorUserRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
public class ERPTermService extends BaseService<ERPTermModel, String, ERPTermRepository>  {

    @Autowired
    VendorUserRepository vendorUserRepository;

    public ERPTermService(ERPTermRepository repository) {
        super(repository, ERPTermModel.class);
    }

    public List<ERPTermModel> getByCompanyId(Long cid) {
        return repository.findByCompanyId(cid);
    }
}
