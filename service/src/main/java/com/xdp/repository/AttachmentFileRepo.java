package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AttachmentFile;

import java.util.List;

public interface AttachmentFileRepo extends BaseRepo<AttachmentFile, Long> {
    List<AttachmentFile> findAllByParentId(Long pid);

    List<AttachmentFile> findAllByParentIdIn(List<Long> id);

}
