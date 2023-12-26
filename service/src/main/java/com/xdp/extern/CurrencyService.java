package com.xdp.extern;

import com.xdp.cache.service.LocalCache;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.dto.CurrencyDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Log4j2
@RequiredArgsConstructor
public class CurrencyService implements Loggable {
    public final static String CURRENCY_CACHE_PREFIX = "currency";
    public final static String CURRENCY_CACHE_KEY = "currency_all";

    @Value("${nspace.service.bsrMasterData.URL}")
    public String remoteURL;
    @Value("${nspace.service.bsrMasterData.key:nothing}")
    public String remoteKey;
    @Value("${nspace.service.bsrMasterData.headers}")
    public String remoteHeader;
    @Value("${nspace.cache.expireAfter}")
    public String expireAfter;

    private final HttpRequestService httpRequestService;

    private String supperUserId = "system";

    private LocalCache<String, List<HashMap>> cacheCurrencys;

    @PostConstruct
    public void init() {
        JsonObject headers = new JsonObject(this.remoteHeader);
        supperUserId = headers.getString("uid");

        cacheCurrencys = new LocalCache(30L, expireAfter);
    }

    public List<HashMap> getAll(Long companyId) {
        String uri = remoteURL + "/currency/all";
        Object data = httpRequestService.getRequest(remoteKey, companyId, supperUserId, uri);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data), HashMap.class);
        } else return null;
    }

    public CurrencyDto getByCode(Long companyId, String code) {
        List<HashMap> currencies = cacheCurrencys.get(CURRENCY_CACHE_KEY);

        if (currencies == null) {
            try {
                currencies = getAll(companyId);
                if (currencies != null) {
                    cacheCurrencys.put(CURRENCY_CACHE_KEY, currencies);
                }
                else throw new BusinessException(BusinessCode.currency_config_empty);
            } catch (Exception ex) {
                throw new BusinessException(BusinessCode.currency_config_empty);
            }
        }

        for(HashMap currencyData: currencies) {
            CurrencyDto currencyDto = MapperUtils.map(currencyData, CurrencyDto.class);
            if (currencyDto.getCode().equals(code)) return currencyDto;
        }

        throw new BusinessException(BusinessCode.currency_config_empty);
    }

    public BigDecimal roundUpByCode(Long companyId, String code, BigDecimal orgCost) {
        CurrencyDto currencyDto = getByCode(companyId, code);

        BigDecimal cost = orgCost.setScale(currencyDto.getRoundLevel(), RoundingMode.HALF_UP);
        //double salary4 = salary3.doubleValue();

        return cost;
    }

}
