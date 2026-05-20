package com.xdp.service;

import com.xdp.command.ObjectAssignCommand;
import com.xdp.dto.ObjectAssignDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ObjectAssign;
import com.xdp.repository.ObjectAssignRepository;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ObjectAssignService  {

    private final ObjectAssignRepository objectAssignRepository;

    public Page<ObjectAssignDto> list(Long cid, String uid, Pageable pageable) {
        Page<ObjectAssign> objectAssigns = objectAssignRepository.findByCompanyId(cid, pageable);

        List<ObjectAssignDto> content = MapperUtils.map(objectAssigns.getContent(), ObjectAssignDto.class);

        return new PageImpl<>(content, pageable, objectAssigns.getTotalElements());
    }

    public ObjectAssign create(Long cid, String uid, byte[] payload) {
        JsonObject data = Buffer.buffer(payload).toJsonObject();
        ObjectAssign entity = (ObjectAssign) data.mapTo(ObjectAssign.class);
        entity.setCreateBy(uid);
        entity.setUpdateBy(uid);
        entity.setCompanyId(cid);
        return objectAssignRepository.save(entity);
    }

    public ObjectAssign create(Long cid, String uid, ObjectAssignCommand payload) {
        ObjectAssign entity = MapperUtils.map(payload, ObjectAssign.class);
        entity.setCreateBy(uid);
        entity.setUpdateBy(uid);
        entity.setCompanyId(cid);
        return objectAssignRepository.save(entity);
    }

    public ObjectAssign createOrUpdate(Long cid, String uid, byte[] payload) {
        JsonObject data = Buffer.buffer(payload).toJsonObject();
        ObjectAssign form = (ObjectAssign) data.mapTo(ObjectAssign.class);
        ObjectAssign entity;
        if (form.getUserId() != null){
            entity = objectAssignRepository.findByCompanyIdAndRefTypeAndRefIdAndUserId(cid,
                    form.getRefType(), form.getRefId(), form.getUserId()).orElse(form);
            entity.setUserName(form.getUserName());
        }
        else {
            entity = objectAssignRepository.findByCompanyIdAndRefTypeAndRefIdAndUserName(cid,
                    form.getRefType(), form.getRefId(), form.getUserName()).orElse(form);
        }

        if (entity.isNew()) {
            entity.setCreateBy(uid);
            entity.setCompanyId(cid);
        }
        entity.setUpdateBy(uid);
        return objectAssignRepository.save(entity);
    }

    public List<ObjectAssign> filter(Long cid, String uid, String refType, String refId) {
        return objectAssignRepository.getByCompanyIdAndRefTypeAndRefIdAndUserId(cid, refType, refId, uid);
    }

    public List<String> getRefIdByUser(Long cid, String uid, String refType, String user) {
        try {
            InternetAddress emailAddr = new InternetAddress(user);
            emailAddr.validate();
            return objectAssignRepository.findByCompanyIdAndRefTypeAndUserName(cid, refType, user);
        } catch (AddressException e) {
            return objectAssignRepository.findByCompanyIdAndRefTypeAndUserId(cid, refType, user);
        }
    }
}
