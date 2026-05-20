package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;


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
 *                         "FULL"
 *                     ]
 *                 }
 *             }
 *         }
 *     ]
 * }
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SmbFileCommand implements Serializable {
    @NotNull
    private String provider;
    @NotNull
    private List<FileCommand> file;

    /**
     *      {
     *             "id": "ecb39c4bd8d54353b02a38191b98b9f0",
     *             "name": "hdsd.docx",
     *             "dest": "2023/ngs/ngsc",
     *             "acl": {
     *                 "add": {
     *                     "eprocure2@dqre.int": [
     *                         "R"
     *                     ]
     *                 },
     *                 "delete": {
     *                     "eprocure@dqre.int": [
     *                         "R"
     *                     ]
     *                 }
     *             }
     *         }
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class FileCommand implements Serializable{
        @NotNull
        private String id;
        @NotNull
        private String name;
//        @NotNull
        private String dest;
        private HashMap<String, HashMap<String, List<String>>> acl;
    }
}
