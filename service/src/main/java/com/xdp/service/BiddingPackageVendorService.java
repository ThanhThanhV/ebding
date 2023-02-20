package com.xdp.service;

import camundajar.impl.scala.collection.mutable.HashMap;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.*;
import com.xdp.dto.AppraisalBiddingDocumentDto;
import com.xdp.dto.BiddingDocumentDto;
import com.xdp.dto.BiddingDocumentPartDto;
import com.xdp.dto.FilterBiddingDocumentDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingDocument;
import com.xdp.model.BiddingDocumentPart;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.Document;
import com.xdp.repository.BiddingDocumentPartRepository;
import com.xdp.repository.BiddingDocumentRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BpVendorStateEnum;
import com.xdp.utils.enums.VspStateEnum;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class BiddingPackageVendorService extends BaseService<BiddingPackageVendor, String, BiddingPackageVendorRepository> implements Loggable {

    public BiddingPackageVendorService(BiddingPackageVendorRepository repository) {
        super(repository);
    }

    public Page<BiddingPackageVendor> findByBiddingPackage(Long cid, String biddingPackageCode, Pageable pageable){
        return repository.findByBiddingPackageCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE, pageable);
    }

    public BiddingPackageVendor create2(BiddingPackageVendorCreateCommand payload, String userId, Long companyId) {
        try {
            BiddingPackageVendor entity = MapperUtils.map(payload, BiddingPackageVendor.class);
            entity.setCreateBy(userId);
            entity.setUpdateBy(userId);
            entity.setCompanyId(companyId);
            return this.repository.save(entity);
        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }
    }

    public List<BiddingPackageVendor> bulkUpdateOrCreate(List<BiddingPackageVendorCreateCommand> payloads, String userId, Long companyId) {
        try {
            List<BiddingPackageVendor> vendors = new ArrayList<>();

            for (BiddingPackageVendorCreateCommand item : payloads) {
                BiddingPackageVendor vendor = this.repository.findByBiddingPackageCodeAndCode(
                        item.getBiddingPackageCode(), item.getCode()).orElse(MapperUtils.map(item, BiddingPackageVendor.class));

                vendor.setFormalName(item.getFormalName());
                vendor.setEmail(item.getEmail());
                vendor.setPhoneNumber(item.getPhoneNumber());
                vendor.setRepresentative(item.getRepresentative());
                vendor.setUpdateBy(userId);

                if (vendor.isNew()) {
                    vendor.setCompanyId(companyId);
                    vendor.setCreateBy(userId);
                }

                vendors.add(vendor);
            }
            List<BiddingPackageVendor> result = this.repository.saveAll(vendors);

            // remove left
            List<String> newIds = result.stream().map(BiddingPackageVendor::getId).collect(Collectors.toList());
            List<BiddingPackageVendor> removedItems = this.repository.findByBiddingPackageCodeAndIdNotIn(
                    payloads.get(0).getBiddingPackageCode(), newIds);
            if (!removedItems.isEmpty()) {
                this.repository.deleteAll(removedItems);
            }
            return result;

        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }
    }

    public List<BiddingPackageVendor> bulkUpdateOrCreateByBpCode(String biddingPackageCode, List<BiddingPackageVendorCommand> payloads, String userId, Long companyId) {
        List<BiddingPackageVendorCreateCommand> createPayloads = payloads.stream().map(idata -> {
            BiddingPackageVendorCreateCommand item = MapperUtils.map(idata, BiddingPackageVendorCreateCommand.class);
            item.setBiddingPackageCode(biddingPackageCode);
            return item;
        }).collect(Collectors.toList());

        return this.bulkUpdateOrCreate(createPayloads, userId, companyId);
    }

    public BiddingPackageVendor portalCreate(Long companyId, String userId, RegistryBiddingPackageCommand payload ) {
        try {
            //@@@TODO: nếu userId != null, tức user đã đăng nhập, thì tiến hành tạo vendor-user gắn với user.
            BiddingPackageVendor entity = MapperUtils.map(payload, BiddingPackageVendor.class);
            entity.setCreateBy(userId);
            entity.setUpdateBy(userId);
            entity.setCompanyId(companyId);
            entity.setUserId(userId);
            entity.setState(BpVendorStateEnum.REGISTRY.getValue());
            return this.repository.save(entity);
        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }
    }

    public List<BiddingPackageVendor> careBiddingPackage(List<BiddingPackageVendorCreateCommand> payloads, String userId, Long companyId) {
        try {
            List<BiddingPackageVendor> vendors = new ArrayList<>();

            for (BiddingPackageVendorCreateCommand item : payloads) {
                BiddingPackageVendor vendor = this.repository.findByBiddingPackageCodeAndCode(
                        item.getBiddingPackageCode(), item.getCode()).orElse(MapperUtils.map(item, BiddingPackageVendor.class));

                vendor.setFormalName(item.getFormalName());
                vendor.setEmail(item.getEmail());
                vendor.setPhoneNumber(item.getPhoneNumber());
                vendor.setRepresentative(item.getRepresentative());
                vendor.setUpdateBy(userId);

                if (vendor.isNew()) {
                    vendor.setCompanyId(companyId);
                    vendor.setCreateBy(userId);
                }

                vendors.add(vendor);
            }
            List<BiddingPackageVendor> result = this.repository.saveAll(vendors);

            // remove left
            List<String> newIds = result.stream().map(BiddingPackageVendor::getId).collect(Collectors.toList());
            List<BiddingPackageVendor> removedItems = this.repository.findByBiddingPackageCodeAndIdNotIn(
                    payloads.get(0).getBiddingPackageCode(), newIds);
            if (!removedItems.isEmpty()) {
                this.repository.deleteAll(removedItems);
            }
            return result;

        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }
    }

    public BiddingPackageVendor changeState(Long companyId, String userId, String id, BpVendorChangeStateCommand cmd) {
        Optional<BiddingPackageVendor> vendorOptional = this.repository.findById(id);
        if (vendorOptional.isEmpty()) {
            throw new BsrException(400, "find-not-found");
        }
        BiddingPackageVendor vendor = vendorOptional.get();
        // check BpVendorEnum
        vendor.setState(cmd.getState());
        return this.repository.save(vendor);
    }

    public void updateUser(String id, String userId, String vendorCode) {
        BiddingPackageVendor vendor = this.getById(id);
        if (vendorCode != null && !Objects.equals(vendor.getCode(), vendorCode)) {
            throw new BsrException(400, "vendor code is not match");
        }
        vendor.setUserId(userId);
        this.repository.save(vendor);
    }
}
