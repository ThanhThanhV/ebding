package com.xdp.service;

import com.xdp.command.ShareCreateCommand;
import com.xdp.command.ShareCreatesCommand;
import com.xdp.dto.ShareDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Share;
import com.xdp.repository.ShareRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;

@Service
@Log4j2
public class ShareService extends BaseService<Share, String, ShareRepository> implements Loggable {

    public ShareService(ShareRepository repository, ShareRepository shareRepository) {
        super(repository);
    }

//    @Transactional
    public ShareDto updateOrCreate(Long companyId, String userId, ShareCreateCommand cmd) {

        Share share = repository.findByCompanyIdAndRefTypeAndRefIdAndGrantTypeAndGrantIdAndStatus(
                companyId, cmd.getRefType(), cmd.getRefId(), cmd.getGrantType(), cmd.getGrantId(), Constants.ENTITY_ACTIVE)
                .orElse(MapperUtils.map(cmd, Share.class));

        if (share.isNew()) {
            share.setCompanyId(companyId);
            share.setCreateBy(userId);
            share.setCreateDate(new Timestamp((new Date()).getTime()));
        }
        share.setUpdateBy(userId);
        share.setBiddingPackageCode(cmd.getBiddingPackageCode());

        if (cmd.getAccess() != null) share.addAccess(cmd.getAccess());
        if (cmd.getIsPublic() != null) share.setIsPublic(cmd.getIsPublic());

        share = this.repository.save(share);

        return MapperUtils.map(share, ShareDto.class);
    }

//    @Transactional
    public List<ShareDto> grantData(Long companyId, String userId, ShareCreatesCommand data) {
        List<ShareDto> shareDtos = new ArrayList<>();
        data.getGrantIds().forEach(grantId -> {
            ShareCreateCommand cmd = ShareCreateCommand.builder()
                    .refType(data.getRefType())
                    .refId(data.getRefId())
                    .biddingPackageCode(data.getBiddingPackageCode())
                    .grantType(data.getGrantType())
                    .grantId(grantId)
                    .access(data.getAccess())
                    .build();
            shareDtos.add(updateOrCreate(companyId, userId, cmd));
        });

        return shareDtos;
    }
}
