package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.utils.constant.Constants;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class SwitchTenantService {

//    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
//    public String tenantVendor;
//
//    private final TenantManager tm;
//
//    public SwitchTenantService(TenantManager tm) {
//        this.tm = tm;
//    }
//
//    public void switchTenant(String tenant) {
//        for(Object t: tm.getTenantList()) {
//            if (t.toString().equals(tenantVendor)) {
//                tm.getCurrentTenant().set(tenantVendor);
//                break;
//            }
//        }
//    }

}

