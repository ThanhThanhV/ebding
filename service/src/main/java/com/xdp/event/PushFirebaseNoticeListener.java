//package com.xdp.event;
//
//import com.xdp.dto.FirebaseDataNotiDTO;
//import com.xdp.dto.FirebaseDto;
//import com.xdp.event.common.InternalEventListener;
//import com.xdp.lib.utils.Loggable;
//import com.xdp.service.EventService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Lazy;
//import org.springframework.context.event.EventListener;
//import org.springframework.stereotype.Component;
//
//import java.util.Map;
//
//@Component
//@Lazy(value = false)
//@RequiredArgsConstructor
//public class PushFirebaseNoticeListener implements InternalEventListener<PushFirebaseNoticeEvent>, Loggable {
//    private final EventService eventService;
//
//
//
//    private Long cid;
//    private String uid;
//    private FirebaseDataNotiDTO dataNoti;
//    private Map<String, Object> map;
//}
