package com.xdp.service;


import com.xdp.command.BpPartCreateUpdateCommand;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackagePart;
import com.xdp.repository.BpPartRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BpPartService implements Loggable {
    private final BpPartRepository bpPartRepository;
}
