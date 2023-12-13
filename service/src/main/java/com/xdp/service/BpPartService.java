package com.xdp.service;


import com.xdp.command.BpPartCreateUpdateCommand;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackagePart;
import com.xdp.repository.BpPartRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BpPartService implements Loggable {
    private final BpPartRepository bpPartRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public void create(Long companyId, String biddingPackageCode, List<BpPartCreateUpdateCommand> commands){
        List<BiddingPackagePart> parts = bpPartRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        if(parts.isEmpty()){
            List<BiddingPackagePart> biddingPackageParts = new ArrayList<>();
            for(BpPartCreateUpdateCommand item : commands){
                BiddingPackagePart part  = BiddingPackagePart.builder()
                        .companyId(companyId)
                        .biddingPackageCode(biddingPackageCode)
                        .partCode(item.getPartCode())
                        .state(item.getState())
                        .build();
                biddingPackageParts.add(part);
            }
            bpPartRepository.saveAll(biddingPackageParts);
        }
    }

    @Transactional
    public Object baseChangeState(Long companyId, String biddingPackageCode, List<BpPartCreateUpdateCommand> commands,
                                List<String> states) {

        List<BiddingPackagePart> biddingPackageParts = bpPartRepository.getByCompanyIdAndBiddingPackageCodeAndStates(
                companyId, biddingPackageCode, states);

        for(BiddingPackagePart item : biddingPackageParts){
            for(BpPartCreateUpdateCommand command : commands){
                if(CompareUtil.compare(item.getPartCode(), command.getPartCode())){
                    item.setState(command.getState());

                    HashMap<String, Object> changeCmd = new HashMap<>() {{
                        put("refType", BiddingPackagePart.class.getSimpleName());
                        put("refId", item.getId());
                        put("state", item.getState());
                        put("executedPerson", item.getCreateBy());
                        put("executedAt", new Timestamp((new Date()).getTime()));
                    }};
                    applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));
                }
            }
        }
        bpPartRepository.saveAll(biddingPackageParts);

        return biddingPackageParts;
    }

    @Transactional
    public Object changeState(Long companyId, String biddingPackageCode, List<BpPartCreateUpdateCommand> commands){
        return baseChangeState(companyId, biddingPackageCode, commands, null);
    }

    @Transactional
    public Object changeStateByStates(Long companyId, String biddingPackageCode, List<String> states, String nexState){
        List<BiddingPackagePart> biddingPackageParts = bpPartRepository.getByCompanyIdAndBiddingPackageCodeAndStates(
                companyId, biddingPackageCode, states);

        for(BiddingPackagePart item : biddingPackageParts){
            item.setState(nexState);

            HashMap<String, Object> changeCmd = new HashMap<>() {{
                put("refType", BiddingPackagePart.class.getSimpleName());
                put("refId", item.getId());
                put("state", item.getState());
                put("executedPerson", item.getCreateBy());
                put("executedAt", new Timestamp((new Date()).getTime()));
            }};
            applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));
        }
        bpPartRepository.saveAll(biddingPackageParts);

        return biddingPackageParts;
    }

    @Transactional
    public void changeStateByBiddingPackage(Long companyId, String biddingPackageCode, String state){
        List<BiddingPackagePart> biddingPackageParts = bpPartRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        for(BiddingPackagePart item : biddingPackageParts){
            item.setState(state);
        }
        bpPartRepository.saveAll(biddingPackageParts);
    }

    //@Transactional(readOnly = true)
    public List<BiddingPackagePart> findByBiddingPackage(Long companyId, String biddingPackageCode){
        List<BiddingPackagePart> parts = bpPartRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        return parts;
    }

    public List<BiddingPackagePart> findByCompanyIdAndStateIn(Long cid, String uid){
        return bpPartRepository.findByCompanyIdAndStateIn(cid, Set.of("COMPLETE_RE_OFFER_DOC", "INVITE_NEGOTIATE"));
    }

    public List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStateIn(Long cid, String uid, String biddingPackageCode){
        return bpPartRepository.findByCompanyIdAndBiddingPackageCodeAndStateIn(cid, biddingPackageCode, Set.of("COMPLETE_RE_OFFER_DOC", "INVITE_NEGOTIATE"));
    }
}
