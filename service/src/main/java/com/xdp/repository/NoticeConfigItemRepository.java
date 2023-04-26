package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.NoticeConfig;
import com.xdp.model.NoticeConfigItem;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface NoticeConfigItemRepository extends BaseRepo<NoticeConfigItem, String> {
    List<NoticeConfigItem> findAllByCompanyIdAndNoticeConfigAndStatus(Long companyId, String noticeConfig, Integer status);
}
