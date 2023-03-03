package com.xdp.service;

import com.xdp.dto.BidsBaseInfoDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidsBaseInfo;
import com.xdp.repository.BidsBaseInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BidsBaseInfoService implements Loggable {
    private final BidsBaseInfoRepository bidsBaseInfoRepository;

    @Transactional(readOnly = true)
    public List<BidsBaseInfoDto> filterByBidsOpenReport(Long companyId, String bidsOpenReportId){
        List<BidsBaseInfo> bidsBaseInfos = bidsBaseInfoRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(bidsBaseInfos, BidsBaseInfoDto.class);
    }
}
