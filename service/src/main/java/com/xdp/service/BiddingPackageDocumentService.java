package com.xdp.service;

import com.xdp.dto.BiddingPackageDocumentDto;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageDocument;
import com.xdp.repository.BiddingPackageDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BiddingPackageDocumentService implements Loggable {
    private final BiddingPackageDocumentRepository biddingPackageDocumentRepository;

    //@Transactional(readOnly = true)
    public Page<BiddingPackageDocumentDto> findByBiddingPackage(Long companyId, String biddingPackageCode, Pageable pageable){
        Page<BiddingPackageDocument> page = biddingPackageDocumentRepository.findByCompanyIdAndBiddingPackageCode
                (companyId, biddingPackageCode, pageable);
        List<BiddingPackageDocumentDto> biddingPackageDocumentDtos = MapperUtils.map(page.getContent(), BiddingPackageDocumentDto.class);
        return new PageImpl<>(biddingPackageDocumentDtos, pageable, page.getTotalElements());
    }
}
