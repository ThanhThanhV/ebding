package com.xdp.service;

import com.xdp.command.NegotiationLetterCommand;
import com.xdp.dto.NegotiationLetterDetailDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.HandleSituationLetter;
import com.xdp.model.NegotiationContractReport;
import com.xdp.model.NegotiationLetterDetail;
import com.xdp.repository.NegotiationContractReportRepository;
import com.xdp.repository.NegotiationLetterDetailRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.NegotiationStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NegotiationLetterService {

    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final NegotiationLetterDetailRepository negotiationLetterDetailRepository;
    private final WorkflowService workflowService;

    @Transactional
    public NegotiationLetterCommand createNegotiationLetter(Long companyId, String actorId,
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
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                NegotiationContractReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(report).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), report.getId(), entityName, entityName, report.getBiddingName(), variables);

        // Tạo letter detail
        NegotiationLetterDetail detail = NegotiationLetterDetail.builder()
                .negotiationContractReportId(report.getId())
                .negotiationDate(command.getNegotiationDate())
                .negotiationLocation(command.getNegotiationLocation())
                .vendorCode(command.getVendorCode())
                .contactEmployeeId(command.getContactEmployeeId())
                .companyId(companyId)
                .contactPhone(command.getContactPhone())
                .build();

        detail = negotiationLetterDetailRepository.save(detail);
        command.setId(report.getId());
        command.setDetailId(detail.getId());
        return command;
    }

    @Transactional
    public NegotiationLetterCommand updateNegotiationLetter(Long companyId, String actorId,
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
            detail.setContactPhone(command.getContactPhone());
        } else {
            detail = NegotiationLetterDetail.builder()
                    .negotiationContractReportId(reportId)
                    .negotiationDate(command.getNegotiationDate())
                    .negotiationLocation(command.getNegotiationLocation())
                    .vendorCode(command.getVendorCode())
                    .contactEmployeeId(command.getContactEmployeeId())
                    .companyId(companyId)
                    .contactPhone(command.getContactPhone())
                    .build();
        }

        detail = negotiationLetterDetailRepository.save(detail);
        command.setId(report.getId());
        command.setDetailId(detail.getId());

        return command;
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