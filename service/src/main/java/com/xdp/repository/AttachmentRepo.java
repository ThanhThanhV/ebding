package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Attachment;

import java.util.List;

public interface AttachmentRepo extends BaseRepo<Attachment, String> {
    List<Attachment> findByRefId(Long refId);
}
