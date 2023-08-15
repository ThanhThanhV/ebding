package com.xdp.service;

import com.xdp.command.HsDetailCreateUpdateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.command.HsVendorCommand;
import com.xdp.dto.HandleSituationVendorDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.HandleSituationVendor;
import com.xdp.repository.HandleSituationVendorRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.HsCategoryEnum;
import com.xdp.utils.enums.HsMethodEnum;
import com.xdp.utils.enums.HsStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class HandleSituationVendorService implements Loggable {
    private final HandleSituationVendorRepository handleSituationVendorRepository;

    @Transactional
    public void createdOrUpdate(Long companyId, String actorId, String handleSituationLetterId,
                                List<HsDetailCreateUpdateCommand> hsCommands, Boolean update) {
        // lấy thông tin groupVersion cũ nếu update
        String groupVersion = removeAll(companyId, handleSituationLetterId);

        create(companyId, actorId, handleSituationLetterId, hsCommands, update, groupVersion);
    }

    @Transactional(readOnly = true)
    public Map<String, List<HandleSituationVendor>> findByHsLetter(Long companyId, String handleSituationLetterId) {
        List<HandleSituationVendor> vendors = handleSituationVendorRepository.findByCompanyIdAndHandleSituationLetterIdAndStatusAndCategoryCode
                (companyId, handleSituationLetterId, Constants.ENTITY_ACTIVE, HsCategoryEnum.PROPOSE.getValue());
        Map<String, List<HandleSituationVendor>> map = new HashMap<>();
        for (HandleSituationVendor item : vendors) {
            if (!map.containsKey(item.getPartCode())) {
                map.put(item.getPartCode(), new ArrayList<>());
            }
            map.get(item.getPartCode()).add(item);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public Map<String, Map<String, List<HandleSituationVendor>>> findByHsLetterV2(Long companyId, List<String> handleSituationLetterIds,
                                                                                  Boolean negotiateInvitation) {
        List<HandleSituationVendor> vendors = handleSituationVendorRepository.findByLetterIdsAndCategory
                (handleSituationLetterIds, HsCategoryEnum.PROPOSE.getValue(), Constants.ENTITY_ACTIVE, negotiateInvitation);
        Map<String, Map<String, List<HandleSituationVendor>>> map = new HashMap<>();
        for (HandleSituationVendor item : vendors) {
            if (!map.containsKey(item.getHandleSituationLetterId())) {
                map.put(item.getHandleSituationLetterId(), new HashMap<>());
            }
            if (!map.get(item.getHandleSituationLetterId()).containsKey(item.getPartCode())) {
                map.get(item.getHandleSituationLetterId()).put(item.getPartCode(), new ArrayList<>());
            }
            map.get(item.getHandleSituationLetterId()).get(item.getPartCode()).add(item);
        }
        return map;
    }

    private void create(Long companyId, String actorId, String handleSituationLetterId,
                        List<HsDetailCreateUpdateCommand> hsCommands, Boolean update, String groupVersionOld) {
        Date now = Date.from(Instant.now());
        List<HandleSituationVendor> vendors = new ArrayList<>();

        List<HsDetailCreateUpdateCommand> validHsCommands = hsCommands.stream()
                .filter(item -> HsCategoryEnum.PROPOSE.getValue().equals(item.getCategoryCode()))
                .collect(Collectors.toList());

        String groupVersion = "";
        if (update) {
            groupVersion = groupVersionOld;
        } else
            groupVersion = generateGroup();
        for (HsDetailCreateUpdateCommand command : validHsCommands) {
            if(HsMethodEnum.INVITE_NEGOTIATE.getValue().equals(command.getHandleSituationMethod())
                    || HsMethodEnum.RE_OFFER.getValue().equals(command.getHandleSituationMethod())){
                if(command.getVendors() == null || command.getVendors().isEmpty()){
                    throw new BusinessException("list_vendor_empty");
                }
                for (HsVendorCommand item : command.getVendors()) {
                    HandleSituationVendor vendor = HandleSituationVendor.builder()
                            .companyId(companyId)
                            .handleSituationLetterId(handleSituationLetterId)
                            .categoryCode(command.getCategoryCode())
                            .partCode(item.getPartCode())
                            .vendorCode(item.getVendorCode())
                            .vendorName(item.getVendorName())
                            .email(item.getEmail())
                            .rank(item.getRank())
                            .bidAmount(item.getBidAmount())
                            .negotiateInvitation(item.getNegotiateInvitation())
                            .groupVersion(groupVersion)
                            .createBy(actorId)
                            .createDate(now)
                            .build();
                    vendors.add(vendor);
                }
                handleSituationVendorRepository.saveAll(vendors);
            }
        }
    }

    private String generateGroup() {
        return UUID.randomUUID().toString();
    }

    private String removeAll(Long companyId, String handleSituationLetterId) {
        List<HandleSituationVendor> vendors =
                handleSituationVendorRepository.findByCompanyIdAndHandleSituationLetterIdAndStatusAndCategoryCode
                        (companyId, handleSituationLetterId, Constants.ENTITY_ACTIVE, HsCategoryEnum.PROPOSE.getValue());
        String groupVersion = "";
        if (vendors.size() > 0) {
            groupVersion = vendors.get(0).getGroupVersion();
            handleSituationVendorRepository.deleteAll(vendors);
        }
        return groupVersion;
    }

    public HandleSituationVendorDto updateSendState(Long companyId, String uid, String id, String state) {
        HandleSituationVendor handleSituationVendor = handleSituationVendorRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        if (handleSituationVendor.getState() == null) {
            handleSituationVendor.setState(state);
            handleSituationVendorRepository.save(handleSituationVendor);

            if (state.equals(HsStateEnum.SENT.getValue())) {
                HsStateCommand nextState = HsStateCommand.builder().nextState(HsStateEnum.SENT.getValue()).build();
                StaticContextAccessor.getBean(HandleSituationLetterService.class).changeState(companyId, uid,
                        handleSituationVendor.getHandleSituationLetterId(), nextState);
            }
        }
        return MapperUtils.map(handleSituationVendor, HandleSituationVendorDto.class);
    }
}
