package com.xdp.event;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.extern.DecideService;
import com.xdp.extern.EofficeService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.Document;
import com.xdp.repository.DocumentRepository;
import com.xdp.service.*;
import com.xdp.utils.enums.SmbActionEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.vertx.core.http.impl.HttpClientConnection.log;

@EnableAsync
@Configuration
@Log4j2
public class AsyncCommonListener {
    @Autowired
    ApplicationEventPublisher publisher;

    @Async
    @EventListener
    public void handleEOffice(AsyncCommonEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener : " + event.getClass().getSimpleName());
    }

    @Async
    @EventListener
    public void downFileFromEO(AsyncDownFileFromEOEvent event) throws Exception {
        log.info("downFileFromEO Listener : " + event.getClass().getSimpleName());
        // down
        ReceiveEOfficeItemCommand file = MapperUtils.map(event.data, ReceiveEOfficeItemCommand.class);
        DownFileFromEODto downFileFromEODto = DownFileFromEODto.builder()
                .url(file.getFileUrl())
                .name(file.getFileName())
                .application("ebidding-service")
                .refType("Document")
                .refId(file.getId())
                .build();
        HashMap data = new ObjectMapper().convertValue(downFileFromEODto, HashMap.class);
//        HashMap res = StaticContextAccessor.getBean(EofficeService.class).postDownLoad(event.companyId, data);
        HashMap res = new HashMap();
        // if download is failed to check loop, anh sleep to next step
        if (res.containsKey("file")) {
            Document document = StaticContextAccessor.getBean(DocumentRepository.class).findById(file.getId()).orElse(null);
            if (document != null) {
                document.setApprovalFileId((String) MapperUtils.map(res.get("file"), HashMap.class).get("id"));
                StaticContextAccessor.getBean(DocumentRepository.class).save(document);
            }

        } else {
            if (event.loop > 0) {
                Thread.sleep(10000);
                publisher.publishEvent(new AsyncDownFileFromEOEvent(this, event.companyId, event.loop - 1, "downfromEO", file));
            }
        }
    }

    @Async
    @EventListener
    public void handleEOffice(AsyncCreateDecisionEvent event) throws Exception {
        System.out.println("AsyncCreateDecisionEvent Listener : " + event.getClass().getSimpleName());
        DecideCreateDto data = MapperUtils.map(event.data, DecideCreateDto.class);
        StaticContextAccessor.getBean(DecideService.class).postCreateDecideAfterSignOff(event.companyId, data);
    }

    @Async
    @EventListener
    public void integratePO(AsyncIntegratePOEvent event) throws Exception {
        System.out.println("AsyncIntegratePOEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap data = MapperUtils.map(event.data, HashMap.class);
            Long cid = Long.valueOf((String) data.get("cid"));
            String uid = String.valueOf(data.get("uid"));
            Long id = Long.valueOf((String) data.get("id"));
            StaticContextAccessor.getBean(SingleContractService.class).integratePO(cid, uid, id);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void syncAdjustAmount(AsyncAdjustAmountEvent event) throws Exception {
        System.out.println("AsyncAdjustAmountEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap data = MapperUtils.map(event.data, HashMap.class);
            Long cid = Long.valueOf((String) data.get("cid"));
            Set<String> partCodes = MapperUtils.map(data.get("partCodes"), HashSet.class);
            String biddingPackageCode = (String) data.get("biddingPackageCode");
            String vendorCode = (String) data.get("vendorCode");

            StaticContextAccessor.getBean(BiddingPackageService.class).syncAdjustAmount(cid, biddingPackageCode, vendorCode, partCodes);

        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void grantBids(AsyncGrantBidsEvent event) throws Exception {
        System.out.println("AsyncGrantBidsEvent Listener : " + event.getClass().getSimpleName());
        try {
            Long cid = event.companyId;

            HashMap<String, Object> data = MapperUtils.map(event.data, HashMap.class);
            String biddingPackageCode = (String) data.get("biddingPackageCode");

            HashMap res = new HashMap<>();

            if (event.eventKey.equals(SmbActionEnum.UPDATE_GRANT_FOLDER.getValue())) {
                SmbFolderCommand cmd = MapperUtils.map(data.get("smbContent"), SmbFolderCommand.class);
                res = StaticContextAccessor.getBean(MoveJoinBriefService.class).folderAction(event.eventKey, cid, cmd, biddingPackageCode);
            }
            else { // grantFile
                SmbFileCommand cmd = MapperUtils.map(data.get("smbContent"), SmbFileCommand.class);
                res = StaticContextAccessor.getBean(MoveJoinBriefService.class).fileAction(event.eventKey, cid, cmd, biddingPackageCode);
            }

            if (res.isEmpty()) {
                if (event.loop > 0) {
                    Thread.sleep(10000);
                    publisher.publishEvent(new AsyncGrantBidsEvent(this, event.companyId, event.loop - 1, event.eventKey, event.data));
                }
            }

        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void selfSignOff(AsyncSelfSignOffEvent event) throws Exception {
        System.out.println("AsyncSelfSignOffEvent Listener : " + event.getClass().getSimpleName());
        try {
            ReceiveEOfficeCommand data = MapperUtils.map(event.data, ReceiveEOfficeCommand.class);
            Long cid = event.companyId;
            String uid = "system";
            StaticContextAccessor.getBean(DocumentService.class).receiveEOffice(cid, uid, data);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void verifyVendor(AsyncVerifyVendorEvent event) throws Exception {
        System.out.println("AsyncVerifyVendorEvent Listener : " + event.getClass().getSimpleName());
        try {
            // nếu chưa có vendorCode --> check taxIdentificationNumber
            BiddingPackageVendor biddingPackageVendor = MapperUtils.map(event.data, BiddingPackageVendor.class);
            StaticContextAccessor.getBean(BiddingPackageVendorService.class).mappingVendor(event.companyId, biddingPackageVendor);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void updateBuyerForPR(AsyncUpdateBuyerForPREvent event) throws Exception {
        System.out.println("AsyncUpdateBuyerForPREvent Listener : " + event.getClass().getSimpleName());
        try {
            StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateBuyerForPR(event.companyId, event.data);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void sendMailDeploymentMember(AsyncSendMailDeploymentMemberEvent event) throws Exception {
        System.out.println("AsyncSendMailDeploymentMemberEvent Listener : " + event.getClass().getSimpleName());
        try {
            PolicyAndDeployNoticeDto data = MapperUtils.map(event.data, PolicyAndDeployNoticeDto.class);
            StaticContextAccessor.getBean(PolicyAndDeployService.class).sendNotification(event.companyId, data);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void revertPr(AsyncRevertPrEvent event) throws Exception {
        System.out.println("AsyncRevertPrEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, Object> cmd = MapperUtils.map(event.data, HashMap.class);
            List<String> prNumbers = (List<String>) cmd.get("prNumbers");
            String biddingPackageCode = (String) cmd.get("biddingPackageCode");
            StaticContextAccessor.getBean(PurchaseRequisitionService.class).revert(event.companyId, biddingPackageCode, prNumbers);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void moveAndGrantFileToServer(AsyncMoveBidsEvent event) throws Exception {
        System.out.println("AsyncMoveBidsEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, Object> cmd = MapperUtils.map(event.data, HashMap.class);
            String biddingPackageCode = (String) cmd.get("biddingPackageCode");
            StaticContextAccessor.getBean(BiddingPackageService.class).moveAndGrantBidsByPackage(event.companyId, "system", biddingPackageCode);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void permissionGrant(AsyncPermissionEvent event) throws Exception {
        System.out.println("AsyncPermissionEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, Object> cmd = MapperUtils.map(event.data, HashMap.class);
            StaticContextAccessor.getBean(PermissionService.class).switchPermissionGrant(event.companyId, event.eventKey, cmd);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void addMapperToTemplate(AddMapperToTemplateEvent event) throws Exception {
        System.out.println("AddMapperToTemplateEvent Listener : " + event.getClass().getSimpleName());
        try {
            EmailConfigCreateCommand cmd = MapperUtils.map(event.data, EmailConfigCreateCommand.class);
            StaticContextAccessor.getBean(EmailConfigService.class).updateOrCreate(event.companyId, "system", cmd);
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void createCheckList(AsyncCreateCheckListEvent event) throws Exception {
        System.out.println("AsyncCreateCheckListEvent Listener : " + event.getClass().getSimpleName());
        try {
            CheckListCreateCommand cmd = MapperUtils.map(event.data, CheckListCreateCommand.class);
            StaticContextAccessor.getBean(CheckListService.class).create(event.companyId, "system", cmd);
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void updateCheckList(AsyncUpdateCheckListEvent event) throws Exception {
        System.out.println("AsyncUpdateCheckListEvent Listener : " + event.getClass().getSimpleName());
        try {
            CheckListCompleteCommand cmd = MapperUtils.map(event.data, CheckListCompleteCommand.class);
            StaticContextAccessor.getBean(CheckListService.class).updateItem(event.companyId, cmd.getUserId(), cmd);
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void completeCheckList(AsyncCompleteCheckListEvent event) throws Exception {
        System.out.println("AsyncCompleteCheckListEvent Listener : " + event.getClass().getSimpleName());
        try {
            CheckListCompleteCommand cmd = MapperUtils.map(event.data, CheckListCompleteCommand.class);
            StaticContextAccessor.getBean(CheckListService.class).checkingItem(event.companyId, cmd.getUserId(), cmd);
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void completeAndCreateCheckList(AsyncCompleteAndCreateCheckListEvent event) throws Exception {
        System.out.println("AsyncCompleteAndCreateCheckListEvent Listener : " + event.getClass().getSimpleName());
        try {
            CheckListCompleteAndCreateCommand cmd = MapperUtils.map(event.data, CheckListCompleteAndCreateCommand.class);
            StaticContextAccessor.getBean(CheckListService.class).checkingItemAndCreateNextTask(event.companyId,
                    cmd.getCompleteCommand().getUserId(), cmd.getCompleteCommand(), cmd.getCreateCommand());
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }
    @Async
    @EventListener
    public void pushFirebaseNotice(PushFirebaseNoticeEvent event) {
        System.out.println("AsyncCompleteAndCreateCheckListEvent Listener : " + event.getClass().getSimpleName());
        try {
            //tạm thời ko push firebase
//            FirebaseDto cmd = MapperUtils.map(event.data, FirebaseDto.class);
//            StaticContextAccessor.getBean(EventService.class).prepareNotice(cmd.getCid(), cmd.getUid(), cmd.getDataNoti(), cmd.getMap());
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void changeBuyer(AsyncChangeBuyerEvent event) throws Exception {
        System.out.println("AsyncChangeBuyerEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, String> cmd = MapperUtils.map(event.data, HashMap.class);
            StaticContextAccessor.getBean(BiddingPackageService.class).changeBuyer(event.companyId,
                    cmd.get("biddingPackageCode"), cmd.get("email"));
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void moveBidsByProviderToServer(AsyncMoveBidsByProviderEvent event) throws Exception {
        System.out.println("AsyncMoveBidsByProviderEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, Object> cmd = MapperUtils.map(event.data, HashMap.class);
            String biddingPackageCode = (String) cmd.get("biddingPackageCode");

            SmbFileCommand smbFileCommandByProvider = MapperUtils.map(cmd.get("movingSmbFileCommand"), SmbFileCommand.class);

            HashMap result = StaticContextAccessor.getBean(MoveJoinBriefService.class).moveFileAndGrant(
                    event.companyId, smbFileCommandByProvider, biddingPackageCode);

            log.debug(result.toString());
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }

    @Async
    @EventListener
    public void remindJob(AsyncRemindJobEvent event) throws Exception {
        System.out.println("AsyncRemindJobEvent Listener : " + event.getClass().getSimpleName());
        try {
            RemindJobDto cmd = MapperUtils.map(event.data, RemindJobDto.class);

            Object result = StaticContextAccessor.getBean(CheckListService.class).executeRemindJob(event.companyId, cmd);

            log.debug(result.toString());
        }
        catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }
}
