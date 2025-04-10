package com.xdp.service;

import com.xdp.cache.service.RedisCacheManager;
import com.xdp.cache.service.XdpCacheManager;

import com.xdp.kafka.BudgetHandle;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.utils.MessageContext;
import com.xdp.utils.ENumberUtils;
import com.xdp.utils.NumToViet;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Log4j2
public class TestService  {
    private RedisCacheManager redisCacheManager;
    private XdpCacheManager xdpCacheManager;

    @Autowired
    private BudgetHandle budgetHandle;

    public TestService(
            RedisCacheManager _redisCacheManager,
            XdpCacheManager xdpCacheManager) {
        redisCacheManager = _redisCacheManager;
        this.xdpCacheManager = xdpCacheManager;
    }

    public Object round(Long cid, String uid){
        String a =  MessageContext.getMessage("vendor_state_NO_ACCOUNT", new Locale("vi", "VI"));

        List<String> res = new ArrayList<>();
        List<String> textRes = new ArrayList<>();
        List<BigDecimal> bigDecimals =
                Arrays.asList(new BigDecimal("100.12"),
                        new BigDecimal("100.50"),
                        new BigDecimal("100.55"),
                        new BigDecimal("100.44"),
                        new BigDecimal("100.45"),
                        new BigDecimal("100.46"),
                        new BigDecimal("100.75"));
        for(final BigDecimal bd : bigDecimals){
            BigDecimal afterAround = ENumberUtils.roundUp(0, bd);
            BigDecimal afterAround2 = bd.setScale(0, RoundingMode.HALF_UP);
            res.add(bd.toString() + " => " + afterAround.toPlainString() + " => " + afterAround2.toString());
            textRes.add(NumToViet.num2String(afterAround.longValue()));
        }
        return new HashMap<>(){{
            put("res", res);
            put("textRes", textRes);
        }};
    }

    public String testBudgetSyncData(EventRequest<Map<String, Object>> request){
        budgetHandle.process(request);
        return "success";
    }
}
