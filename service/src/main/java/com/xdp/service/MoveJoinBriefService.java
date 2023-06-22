package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.dto.JoinBriefContentDto;
import com.xdp.dto.MoveGrandJoinBriefDto;
import com.xdp.dto.SmbResponseDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.utils.constant.Constants;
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
    public HashMap moveFileAndGrand(Long companyId, SmbFileCommand cmd) {
        HashMap<String, HashMap<String, SmbResponseDto>> res = storageSmbService.postMoveFile(companyId, cmd);

        return res;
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
    public HashMap updateFileGrand(Long companyId, SmbFileCommand cmd) {
        HashMap<String, SmbResponseDto> res = storageSmbService.putUpdateFilePermission(companyId, cmd);

        return res;
    }

    public HashMap updateFolderGrand(Long companyId, SmbFolderCommand cmd) {
        HashMap<String, SmbResponseDto> res = storageSmbService.putUpdateFolderPermission(companyId, cmd);

        return res;
    }

    public void folderAction(String type, Long companyId, SmbFolderCommand cmd) {
        if (type.equals(SmbActionEnum.UPDATE_GRAND_FOLDER.getValue())) {
            updateFolderGrand(companyId, cmd);
        }
    }

    public void fileAction(String type, Long companyId, SmbFileCommand cmd) {
        if (type.equals(SmbActionEnum.UPDATE_GRAND_FILE.getValue())) {
            updateFileGrand(companyId, cmd);
        }
        else if (type.equals(SmbActionEnum.MOVE_FILE.getValue())) {
            moveFileAndGrand(companyId, cmd);
        }
        else if (type.equals(SmbActionEnum.DETAIL_FILE.getValue())) {
            getInfo(companyId, cmd);
        }
        else {
            Log.warn("Smb fileAction " + type);
        }
    }
}
