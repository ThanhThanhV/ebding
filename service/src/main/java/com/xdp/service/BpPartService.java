package com.xdp.service;


import com.xdp.lib.utils.Loggable;
import com.xdp.repository.BpPartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BpPartService implements Loggable {
    private final BpPartRepository bpPartRepository;
}
