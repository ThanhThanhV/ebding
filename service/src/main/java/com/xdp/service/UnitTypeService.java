package com.xdp.service;

import com.xdp.lib.service.BaseService;
import com.xdp.model.CurrencyModel;
import com.xdp.model.ERPTermModel;
import com.xdp.repository.ERPTermRepository;
import com.xdp.repository.UnitTypeRepository;
import com.xdp.repository.VendorUserRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
public class UnitTypeService extends BaseService<CurrencyModel, String, UnitTypeRepository>  {

    @Autowired
    UnitTypeRepository unitTypeRepository;

    public UnitTypeService(UnitTypeRepository repository) {
        super(repository, CurrencyModel.class);
    }

    public List<CurrencyModel> getUnitList() {
        return repository.findAllBy();
    }
}
