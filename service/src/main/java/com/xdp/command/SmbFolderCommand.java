package com.xdp.command;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

/**
 * {
 *     "folder": [
 *         {
 *             "dest": "2023/ngs/ngsc",
 *             "acl": {
 *                 "add": {
 *                     "eprocure2@dqre.int": [
 *                         "R"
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
public class SmbFolderCommand implements Serializable {
    private String provider;
    private List<FolderCommand> folder;

    /**
     *      {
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
    public static class FolderCommand implements Serializable{
        private String dest;
        private HashMap<String, HashMap<String, List<String>>> acl;
    }
}
