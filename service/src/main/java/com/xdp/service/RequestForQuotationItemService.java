package com.xdp.service;

import com.xdp.repository.RequestForQuotationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RequestForQuotationItemService {
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;


}
