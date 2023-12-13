package com.xdp.service;

import com.xdp.command.BpApprovalVendorCommand;
import com.xdp.command.BpVendorReportCommand;
import com.xdp.dto.BpApprovalVendorReportDto;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BpApprovalVendor;
import com.xdp.model.BpApprovalVendorReport;
import com.xdp.repository.BpApprovalVendorReportRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BpApprovalVendorReportService implements Loggable {
    private final BpApprovalVendorReportRepository bpApprovalVendorReportRepository;
    private final BpApprovalVendorService bpApprovalVendorService;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String bpApprovalId,
                               List<BpVendorReportCommand> commands,
                               String action) {
        if (commands == null || commands.isEmpty()) {
            return;
        }
        if (Constants.CMD_CREATE.equals(action)) {
            create(companyId, actorId, bpApprovalId, commands);
        } else {
            update(companyId, actorId, bpApprovalId, commands);
        }
    }

    //@Transactional(readOnly = true)
    public List<BpApprovalVendorReportDto> filterByBpApproval(Long companyId, String bpApprovalId){
        List<BpApprovalVendorReport> reports = bpApprovalVendorReportRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, bpApprovalId, Constants.ENTITY_ACTIVE);
        List<BpApprovalVendorReportDto> dto = MapperUtils.map(reports, BpApprovalVendorReportDto.class);
        List<BpApprovalVendor> vendors = bpApprovalVendorService.findByBpApproval(companyId, bpApprovalId);
        Map<String, List<BpApprovalVendor>> map = new HashMap<>();
        for(BpApprovalVendor item : vendors){
            if(!map.containsKey(item.getPartCode())){
                map.put(item.getPartCode(), new ArrayList<>());
            }
            map.get(item.getPartCode()).add(item);
        }
        for(BpApprovalVendorReportDto item : dto){
            for(Map.Entry<String, List<BpApprovalVendor>> entry : map.entrySet()){
                if(CompareUtil.compare(entry.getKey(), item.getPartCode())){
                    item.setVendors(entry.getValue());
                }
            }
        }
        return dto;
    }

    private void create(Long companyId, String actorId, String bpApprovalId,
                        List<BpVendorReportCommand> commands) {
        List<BpApprovalVendorReport> result = new ArrayList<>();
        Date now = Date.from(Instant.now());
        List<BpApprovalVendorCommand> vendorCommands = new ArrayList<>();
        for (BpVendorReportCommand item : commands) {
            BpApprovalVendorReport vendorReport = BpApprovalVendorReport.builder()
                    .partCode(item.getPartCode())
                    .companyId(companyId)
                    .remark(item.getRemark())
                    .summary(item.getSummary())
                    .extensionTerms(item.getExtensionTerms())
                    .paymentTerms(item.getPaymentTerms())
                    .biddingPackageApprovalId(bpApprovalId)
                    .createBy(actorId)
                    .createDate(now)
                    .build();
            vendorCommands.addAll(item.getVendors());
            result.add(vendorReport);
        }
        bpApprovalVendorReportRepository.saveAll(result);

        bpApprovalVendorService.createOrUpdate(companyId, actorId, bpApprovalId, vendorCommands, Constants.CMD_CREATE);
    }

    private void update(Long companyId, String actorId, String bpApprovalId,
                        List<BpVendorReportCommand> commands) {
        List<BpApprovalVendorReport> result = new ArrayList<>();
        List<BpApprovalVendorReport> reports = bpApprovalVendorReportRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, bpApprovalId, Constants.ENTITY_ACTIVE);
        List<BpApprovalVendorCommand> vendorCommands = new ArrayList<>();
        for(BpVendorReportCommand item : commands){
            vendorCommands.addAll(item.getVendors());
        }
        for (BpApprovalVendorReport vendorReport : reports) {
            for (BpVendorReportCommand item : commands) {
                if (CompareUtil.compare(vendorReport.getPartCode(), item.getPartCode())) {
                    vendorReport.setRemark(item.getRemark());
                    vendorReport.setSummary(item.getSummary());
                    vendorReport.setExtensionTerms(item.getExtensionTerms());
                    vendorReport.setPaymentTerms(item.getPaymentTerms());
                    result.add(vendorReport);
                }
            }
        }
        bpApprovalVendorReportRepository.saveAll(result);

        bpApprovalVendorService.createOrUpdate(companyId, actorId, bpApprovalId, vendorCommands, Constants.UPDATE);
    }
}
