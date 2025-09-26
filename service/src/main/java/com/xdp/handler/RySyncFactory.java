package com.xdp.handler;

import com.xdp.md.sdk.handler.SyncToAppFactory;
import org.springframework.stereotype.Service;

@Service
public class RySyncFactory extends SyncToAppFactory {

    public RySyncFactory(ReSyncHandlerMd handler) {
        super(handler);
    }
}
