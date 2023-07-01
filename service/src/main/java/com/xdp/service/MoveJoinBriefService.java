package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.google.gson.Gson;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.dto.JoinBriefContentDto;
import com.xdp.dto.MoveGrandJoinBriefDto;
import com.xdp.dto.SmbResponseDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.model.Document;
import com.xdp.model.RequestHistory;
import com.xdp.repository.RequestHistoryRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.RequestHistoryStateEnum;
import com.xdp.utils.enums.RequestHistoryTypeEnum;
import com.xdp.utils.enums.SmbActionEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.redisson.misc.Hash;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class MoveJoinBriefService implements Loggable {
    private final StorageSmbService storageSmbService;
    private final RequestHistoryRepository requestHistoryRepository;

    /**
     * {
     *     "provider": "bsr",
     *     "file": [
     *         {
     *             "id": "ecb39c4bd8d54353b02a38191b98b9f0",
     *             "name": "hdsd.pdf",
     *             "dest": "2023/ngs/ngsc",
     *             "acl": {
     *                 "add": {
     *                     "eprocure2@dqre.int": [
     *                         "R",
     *                         "W"
     *                     ]
     *                 }
     *             }
     *         }
     *     ]
     * }
     * @param companyId
     * @return
     */
    public HashMap moveFileAndGrand(Long companyId, SmbFileCommand cmd, String biddingPackageCode) {
        HashMap<String, HashMap<String, SmbResponseDto>> res = new HashMap<>();
        RequestHistory requestHistory = RequestHistory.builder()
                .id(StringGeneratorUtils.getUUID())
                .companyId(companyId)
                .requester("system")
//                .refId(documentAction.getRefId())
                .refType(Document.class.getSimpleName())
                .biddingPackageCode(biddingPackageCode) // mã gói thầu
                .title(SmbActionEnum.MOVE_FILE.getValue())
                .type(RequestHistoryTypeEnum.MOVE_FILE.getValue())
                .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                .requestContent(new Gson().toJson(cmd))
                .build();

        try {
            res = storageSmbService.postMoveFile(companyId, cmd);
            requestHistory.setResponseContent(new Gson().toJson(res));
            requestHistory.setState(RequestHistoryStateEnum.COMPLETED.getValue());
        }
        catch (Exception ex) {
            requestHistory.setResponseContent(ex.getMessage());
            requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
        }
        requestHistoryRepository.save(requestHistory);

        return new HashMap<>();
    }

    /**
     * {
     *     "file": [
     *         {
     *             "id": "ecb39c4bd8d54353b02a38191b98b9f0",
     *             "name": "hdsd.docx",
     *             "dest": "2023/ngs/ngsc"
     *         }
     *     ]
     * }
     * @param companyId
     * @return
     */
    public HashMap getInfo(Long companyId, SmbFileCommand cmd) {
        HashMap<String, SmbResponseDto> res = storageSmbService.getInfo(companyId, cmd);

        return res;
    }

    /**
     * {
     *     "file": [
     *         {
     *             "id": "ecb39c4bd8d54353b02a38191b98b9f0",
     *             "name": "hdsd.docx",
     *             "dest": "2023/ngs/ngsc",
     *             "acl": {
     *                 "add": {
     *                     "eprocure2@dqre.int": [
     *                         "R"
     *                     ],
     *                     "eprocure@dqre.int": [
     *                         "R", "W"
     *                     ]
     *                 },
     *                 "delete": {
     *                     "eprocure2@dqre.int": [
     *                         "W"
     *                     ]
     *                 }
     *             }
     *         }
     *     ]
     * }
     * @param companyId
     * @return
     */
    public HashMap updateFileGrand(Long companyId, SmbFileCommand cmd, String biddingPackageCode) {
        HashMap<String, SmbResponseDto> res = new HashMap<>();
        RequestHistory requestHistory = RequestHistory.builder()
                .id(StringGeneratorUtils.getUUID())
                .companyId(companyId)
                .requester("system")
//                .refId(documentAction.getRefId())
                .refType(Document.class.getSimpleName())
                .biddingPackageCode(biddingPackageCode) // mã gói thầu
                .title(SmbActionEnum.UPDATE_GRAND_FILE.getValue())
                .type(RequestHistoryTypeEnum.GRAND_ACL.getValue())
                .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                .requestContent(new Gson().toJson(cmd))
                .build();

        try {
            res = storageSmbService.putUpdateFilePermission(companyId, cmd);
            requestHistory.setResponseContent(new Gson().toJson(res));
            requestHistory.setState(RequestHistoryStateEnum.COMPLETED.getValue());
        }
        catch (Exception ex) {
            requestHistory.setResponseContent(ex.getMessage());
            requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
        }
        requestHistoryRepository.save(requestHistory);

        return res;
    }

    public HashMap updateFolderGrand(Long companyId, SmbFolderCommand cmd, String biddingPackageCode) {
        HashMap<String, SmbResponseDto> res = new HashMap<>();

        RequestHistory requestHistory = RequestHistory.builder()
                .id(StringGeneratorUtils.getUUID())
                .companyId(companyId)
                .requester("system")
//                .refId(documentAction.getRefId())
                .refType(Document.class.getSimpleName())
                .biddingPackageCode(biddingPackageCode) // mã gói thầu
                .title(SmbActionEnum.UPDATE_GRAND_FOLDER.getValue())
                .type(RequestHistoryTypeEnum.GRAND_ACL.getValue())
                .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                .requestContent(new Gson().toJson(cmd))
                .build();

        try {
            res = storageSmbService.putUpdateFolderPermission(companyId, cmd);
            requestHistory.setResponseContent(new Gson().toJson(res));
            requestHistory.setState(RequestHistoryStateEnum.COMPLETED.getValue());
//            return res;
        }
        catch (Exception ex) {
            requestHistory.setResponseContent(ex.getMessage());
            requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
        }
        requestHistoryRepository.save(requestHistory);

        return res;
    }

    public HashMap folderAction(String type, Long companyId, SmbFolderCommand cmd, String biddingPackageCode) {
        if (type.equals(SmbActionEnum.UPDATE_GRAND_FOLDER.getValue())) {
            return updateFolderGrand(companyId, cmd, biddingPackageCode);
        }
        return new HashMap<>();
    }

    public HashMap fileAction(String type, Long companyId, SmbFileCommand cmd, String biddingPackageCode) {
        HashMap res = new HashMap<>();
        if (type.equals(SmbActionEnum.UPDATE_GRAND_FILE.getValue())) {
            res = updateFileGrand(companyId, cmd, biddingPackageCode);
        }
        else if (type.equals(SmbActionEnum.MOVE_FILE.getValue())) {
            SmbFileCommand smbNoAcl = MapperUtils.map(cmd, SmbFileCommand.class);
            smbNoAcl.getFile().forEach(file -> {file.setAcl(new HashMap<>());});
            //step 1: move file without acl
            moveFileAndGrand(companyId, smbNoAcl, biddingPackageCode);
            //step 2: update acl
            res = updateFileGrand(companyId, cmd, biddingPackageCode);
        }
        else if (type.equals(SmbActionEnum.DETAIL_FILE.getValue())) {
            res = getInfo(companyId, cmd);
        }
        else {
            Log.warn("Smb fileAction " + type);
        }
        return res;
    }
}
