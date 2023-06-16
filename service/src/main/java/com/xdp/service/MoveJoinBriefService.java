package com.xdp.service;

import com.xdp.dto.JoinBriefContentDto;
import com.xdp.dto.MoveGrandJoinBriefDto;
import com.xdp.extern.StorageSmbService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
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
     * @param uid
     * @return
     */
    public Boolean moveFileAndGrand(Long companyId, String uid, HashMap<String, Object> cmd) {

        HashMap<String, List<String>> acl = new HashMap<String, List<String>>(){{
            put("eprocure2@dqre.int", List.of(
                    Constants.ACL_PERMISSION_READ
//                    Constants.ACL_PERMISSION_WRITE,
//                    Constants.ACL_PERMISSION_FULL
            ));
            put("eprocure@dqre.int", List.of(
                    Constants.ACL_PERMISSION_READ
//                    Constants.ACL_PERMISSION_WRITE,
//                    Constants.ACL_PERMISSION_FULL
            ));
        }};

        JoinBriefContentDto file = JoinBriefContentDto.builder()
                .id("ecb39c4bd8d54353b02a38191b98b9f0")
                .name("hồ sơ mời thầu.rar")
                .dest("2023/GT-123/NGS")  // nam_dong_thau/ma_goi_thau/ten_nha_thau
                .acl(new HashMap<String, Object>(){{ put("add", acl); }})
                .build();

        MoveGrandJoinBriefDto content = MoveGrandJoinBriefDto.builder()
                .provider("bsr")
                .file(List.of(file))
                .build();

        HashMap requestContent = MapperUtils.map(content, HashMap.class);

        HashMap res = storageSmbService.postMoveFile(companyId, requestContent);

        return true;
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
     * @param uid
     * @return
     */
    public Boolean getInfo(Long companyId, String uid) {

        HashMap<String, String> file = new HashMap<>();
        file.put("id", "ecb39c4bd8d54353b02a38191b98b9f0");
        file.put("name", "hdsd.pdf");
        file.put("dest", "2023/ngs/ngsc");

        HashMap<String, List<Object>> requestContent = new HashMap<>();
        requestContent.put("file", List.of(file));

        HashMap res = storageSmbService.getInfo(companyId, requestContent);

        return true;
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
     * @param uid
     * @return
     */
    public Boolean updateGrand(Long companyId, String uid, HashMap<String, Object> cmd) {

        HashMap<String, List<String>> acl = new HashMap<String, List<String>>(){{
            put("eprocure2@dqre.int", List.of(
                    Constants.ACL_PERMISSION_READ
//                    Constants.ACL_PERMISSION_WRITE,
//                    Constants.ACL_PERMISSION_FULL
            ));
            put("eprocure@dqre.int", List.of(
                    Constants.ACL_PERMISSION_READ
//                    Constants.ACL_PERMISSION_WRITE,
//                    Constants.ACL_PERMISSION_FULL
            ));
        }};

        JoinBriefContentDto file = JoinBriefContentDto.builder()
                .id("ecb39c4bd8d54353b02a38191b98b9f0")
                .name("hồ sơ mời thầu.rar")
                .dest("2023/GT-123/NGS")  // nam_dong_thau/ma_goi_thau/ten_nha_thau
                .acl(new HashMap<String, Object>(){{ put("add", acl); }})
                .build();


        HashMap<String, List<Object>>  content = new HashMap<>(){{
            put("file", List.of(file));
        }};

        HashMap requestContent = MapperUtils.map(content, HashMap.class);

        HashMap res = storageSmbService.putUpdatePermission(companyId, requestContent);

        return true;
    }
}
