package com.xdp.service;

import com.xdp.command.CreateUserCommand;
import com.xdp.command.PortalCreateUserCommand;
import com.xdp.command.VendorUserUpdatePassword;
import com.xdp.dto.PortalUserCreateDto;
import com.xdp.dto.StateHistoryCreateDto;
import com.xdp.extern.HttpRequestService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.StateHistory;
import com.xdp.model.VendorUser;
import com.xdp.repository.StateHistoryRepository;
import com.xdp.repository.VendorUserRepository;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.ValidationCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.Date;

@Service
@Log4j2
public class StateHistoryService extends BaseService<StateHistory, String, StateHistoryRepository> implements Loggable {

    public StateHistoryService(StateHistoryRepository repository) {
        super(repository);
    }

    public StateHistory updateOrCreate(Long cid, String uid, StateHistoryCreateDto dto) {
        try {
            StateHistory stateHistory = repository.findByCompanyIdAndRefTypeAndRefIdAndState(
                    cid, dto.getRefType(), dto.getRefId(), dto.getState()).orElse(MapperUtils.map(dto, StateHistory.class));
            if (stateHistory.isNew()) {
                stateHistory.setCompanyId(cid);
                stateHistory.setType("CHANGE_STATE");
                if (stateHistory.getExecutedAt() == null) stateHistory.setExecutedAt(new Timestamp((new Date()).getTime()));
                if (stateHistory.getExecutedPerson() == null) stateHistory.setExecutedPerson(uid);
                stateHistory = repository.save(stateHistory);
            }
            return stateHistory;
        }
        catch (Exception ex) {
            throw new BusinessException(BusinessCode.request_error);
        }
    }
}
