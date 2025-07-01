package com.xdp.service;

import com.xdp.command.NegotiationLetterCommand;
import com.xdp.dto.NegotiationLetterDetailDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.NegotiationContractReport;
import com.xdp.model.NegotiationLetterDetail;
import com.xdp.repository.NegotiationContractReportRepository;
import com.xdp.repository.NegotiationLetterDetailRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.NegotiationStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
public class NegotiationLetterService {

    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final NegotiationLetterDetailRepository negotiationLetterDetailRepository;

    @Transactional
    public NegotiationLetterDetailDto createNegotiationLetter(Long companyId, String actorId,
                                                              NegotiationLetterCommand command) {
        // Tạo main report đơn giản
        NegotiationContractReport report = NegotiationContractReport.builder()
                .companyId(companyId)
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .vendorSelectionType(command.getVendorSelectionType())
                .priceBidding(command.getPriceBidding())
                .vendorCode(command.getVendorCode())
                .negotiationDate(command.getNegotiationDate())
                .biddingState(NegotiationStateEnum.NEW.getValue())
                .type("CVDPHD") // Letter type
                .createBy(actorId)
                .updateBy(actorId)
                .build();

        report = negotiationContractReportRepository.save(report);

        // Tạo letter detail
        NegotiationLetterDetail detail = NegotiationLetterDetail.builder()
                .negotiationContractReportId(report.getId())
                .negotiationDate(command.getNegotiationDate())
                .negotiationLocation(command.getNegotiationLocation())
                .vendorCode(command.getVendorCode())
                .contactEmployeeId(command.getContactEmployeeId())
                .companyId(companyId)
                .build();

        detail = negotiationLetterDetailRepository.save(detail);

        return MapperUtils.map(detail, NegotiationLetterDetailDto.class);
    }

    @Transactional
    public NegotiationLetterDetailDto updateNegotiationLetter(Long companyId, String actorId,
                                                              Long reportId, NegotiationLetterCommand command) {
        // Update main report
        NegotiationContractReport report = negotiationContractReportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException("Report not found"));

        report.setVendorCode(command.getVendorCode());
        report.setNegotiationDate(command.getNegotiationDate());
        report.setUpdateBy(actorId);

        negotiationContractReportRepository.save(report);

        // Update letter detail
        Optional<NegotiationLetterDetail> detailOpt = negotiationLetterDetailRepository
                .findByNegotiationContractReportIdAndStatus(reportId, Constants.ENTITY_ACTIVE);

        NegotiationLetterDetail detail;
        if (detailOpt.isPresent()) {
            detail = detailOpt.get();
            detail.setNegotiationDate(command.getNegotiationDate());
            detail.setNegotiationLocation(command.getNegotiationLocation());
            detail.setVendorCode(command.getVendorCode());
            detail.setContactEmployeeId(command.getContactEmployeeId());
        } else {
            detail = NegotiationLetterDetail.builder()
                    .negotiationContractReportId(reportId)
                    .negotiationDate(command.getNegotiationDate())
                    .negotiationLocation(command.getNegotiationLocation())
                    .vendorCode(command.getVendorCode())
                    .contactEmployeeId(command.getContactEmployeeId())
                    .companyId(companyId)
                    .build();
        }

        detail = negotiationLetterDetailRepository.save(detail);

        return MapperUtils.map(detail, NegotiationLetterDetailDto.class);
    }

    public NegotiationLetterDetailDto getNegotiationLetter(Long companyId, Long reportId) {
        Optional<NegotiationLetterDetail> detailOpt = negotiationLetterDetailRepository
                .findByNegotiationContractReportIdAndStatus(reportId, Constants.ENTITY_ACTIVE);

        if (detailOpt.isEmpty()) {
            return null;
        }

        return MapperUtils.map(detailOpt.get(), NegotiationLetterDetailDto.class);
    }

    @Transactional
    public void deleteNegotiationLetter(Long companyId, Long reportId) {
        negotiationLetterDetailRepository.deleteByNegotiationContractReportIdAndStatus(
                reportId, Constants.ENTITY_ACTIVE);
    }
}