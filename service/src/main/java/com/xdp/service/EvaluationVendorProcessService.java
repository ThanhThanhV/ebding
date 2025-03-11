package com.xdp.service;

import com.xdp.repository.EvaluationVendorProcessRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EvaluationVendorProcessService {
    private final EvaluationVendorProcessRepo repo;

}
