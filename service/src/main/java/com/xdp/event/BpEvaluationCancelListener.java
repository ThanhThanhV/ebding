package com.xdp.event;

import com.xdp.command.DaReportStateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.dto.BpEvaluationCancelDto;
import com.xdp.event.common.InternalEventListener;
import com.xdp.lib.utils.Loggable;
import com.xdp.service.*;
import com.xdp.utils.enums.BiddingDecisionNoteStateEnum;
import com.xdp.utils.enums.HsStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Lazy(value = false)
@RequiredArgsConstructor
public class BpEvaluationCancelListener  implements InternalEventListener<BpEvaluationCancelEvent>, Loggable {
    private final BiddingPackageApprovalService biddingPackageApprovalService;
    private final DocumentAppraisalReportService documentAppraisalReportService;
    private final BiddingReportService biddingReportService;
    private final NegotiationContractReportService negotiationContractReportService;
    private final EvaluationDocumentService evaluationDocumentService;
    private final SingleContractService singleContractService;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final HandleSituationLetterService handleSituationLetterService;
    private final BpPartService bpPartService;
    private final BidsOpenReportService bidsOpenReportService;

    @Override
    @EventListener
    public void onEvent(BpEvaluationCancelEvent event) {
        BpEvaluationCancelDto data = event.getData();
        Long companyId = event.getCompanyId();
        String actorId = data.getActorId();
        String biddingPackageCode = data.getBiddingPackageCode();
        String task = data.getTask();
        String vendorSelectionMethod = data.getVendorSelectionMethod();
        String bpState = data.getBpState();

//        update state of bidding package approval => cap nhat trang thai to trinh, phe duyet ket qua danh gia ky thuat,
//        lua chon nha thau
        biddingPackageApprovalService.cancelByBiddingPackage(companyId, data.getActorId(), biddingPackageCode,
                HsStateCommand.builder().nextState(HsStateEnum.CANCELED.getValue()).build(), task);

//        cap nhat trang thai bao cao tham dinh ho so ky thuat, ket qua lua chon nha thau
        documentAppraisalReportService.cancelByBiddingPackage(companyId, actorId, biddingPackageCode,
                DaReportStateCommand.builder().nextState(BiddingDecisionNoteStateEnum.CANCELED.getValue()).build(), task);

//        cập nhật Báo cáo đánh giá HSDX/HSDT, Báo cáo đánh giá hsdxkt
        biddingReportService.cancelByBiddingPackage(companyId, actorId, biddingPackageCode,
                vendorSelectionMethod, task);

//        cap nhat trang thai cua bien ban dam phan, bao cao ket qua dam phan
        negotiationContractReportService.cancelByBiddingPackage(companyId, actorId, biddingPackageCode, task);

//        cap nhat trang thai danh Danh gia tong hop,
        evaluationDocumentService.cancelEvaluation(companyId, actorId, biddingPackageCode, task);

//        cap nhat trang thai hop dong thanh huy
        singleContractService.cancel(companyId, actorId, biddingPackageCode, task);

//        cap nhat trang thai danh gia nha thau
        biddingPackageVendorService.changeEvaluationStateByCancelBiddingPackage(companyId, biddingPackageCode);

//        cap nhat trang thai xu ly tinh huong thanh huy
        handleSituationLetterService.changeStateAfterCancelBiddingPackage(companyId, biddingPackageCode, task);

//        cap nhat trang thai phan theo trang thai goi thau
        bpPartService.changeStateByBiddingPackage(companyId, biddingPackageCode, bpState);

//        huy bien ban mo ho so de xuat tai chinh
        bidsOpenReportService.cancelFinancialOpenReport(companyId, biddingPackageCode, task);
    }
}
