package com.xdp.service;

import com.xdp.dto.ContractDto;
import com.xdp.dto.ContractItemDto;
import com.xdp.dto.ContractPaymentItemDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.specification.ContractSpecification;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.CommonState;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;

@Service
@AllArgsConstructor
@Slf4j
public class ContractService {

    public final ContractRepo contractRepo;
    public final ContractPaymentItemRepo contractPaymentItemRepo;
    public final ContractItemRepo contractItemRepo;
    public final BiddingPackageRepository biddingPackageRepository;
    public final BiddingReportRepository biddingReportRepository;
    private final WorkflowService workflowService;
    private final PermissionService permissionService;

    @Transactional
    public ContractDto create(Long cid, String uid, ContractDto request) {
        String biddingPackageId = null;
        String biddingPackageCode = null;
        if (BiddingTypeEnum.SHORT_TENDER.name().equals(request.getReferenceObjectType()) && request.getReferenceObjectId() != null) {
            BiddingPackage biddingPackage = biddingPackageRepository.findById(request.getReferenceObjectId()).orElse(null);
            if (biddingPackage != null) {
                biddingPackageId = biddingPackage.getId();
                biddingPackageCode = biddingPackage.getCode();
            }
        } else if (request.getReferenceObjectType() != null && request.getReferenceObjectId() != null) {
            BiddingReport biddingReport = biddingReportRepository.findById(Long.valueOf(request.getReferenceObjectId())).orElse(null);
            if (biddingReport != null) {
                biddingPackageId = biddingReport.getBiddingPackageId();
                biddingPackageCode = biddingReport.getBiddingPackageCode();
            }
        } else {
            // Mua sắm trực tiếp / Chào hàng cạnh tranh: biddingPackageCode passed directly from FE
            biddingPackageCode = request.getBiddingPackageCode();
        }
        request.setBiddingPackageId(biddingPackageId);
        request.setBiddingPackageCode(biddingPackageCode);
        Contract contract = contractRepo.save(Contract.of(cid, uid, request));

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                Contract.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(contract).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), contract.getId(), entityName, entityName, contract.getContractNumber(), variables);
        contract.setState("INIT");
        Long contractId = contract.getId();

        List<ContractPaymentItem> contractPaymentItems = new ArrayList<>();
        for (ContractPaymentItemDto dto : request.getContractPaymentItemDtos()) {
            ContractPaymentItem contractPaymentItem = ContractPaymentItem.of(cid, uid, dto);
            contractPaymentItem.setContractId(contractId);
            contractPaymentItems.add(contractPaymentItem);
        }
        contractPaymentItemRepo.saveAll(contractPaymentItems);

        List<ContractItem> contractItems = request.getContractItems()
                .stream()
                .map(contractItemDto -> {
                    ContractItem contractItem = ContractItem.of(cid, uid, contractItemDto);
                    contractItem.setContractId(contractId);
                    return contractItem;
                }).toList();
        contractItemRepo.saveAll(contractItems);

        return Contract.toDTO(cid, uid, contract);
    }

    @Transactional
    public ContractDto update(Long cid, String uid, Long contractId, ContractDto request) {
        // 1. Lấy contract hiện có
        Contract existingContract = contractRepo.findById(contractId)
                .orElseThrow(() -> new EntityNotFoundException("Contract not found"));

        // 2. Cập nhật thông tin contract chính
        MapperUtils.mapIgnoreNull(request, existingContract);
        contractRepo.save(existingContract);

        // 4. Tương tự với ContractPaymentItems
        List<ContractPaymentItem> existingPayments = contractPaymentItemRepo.findAllByContractIdAndCompanyId(contractId, cid);
        Map<Long, ContractPaymentItem> paymentMap = existingPayments.stream()
                .collect(Collectors.toMap(ContractPaymentItem::getId, item -> item));

        List<ContractPaymentItem> paymentsToSave = new ArrayList<>();
        Set<Long> incomingPaymentIds = new HashSet<>();

        for (ContractPaymentItemDto dto : request.getContractPaymentItemDtos()) {
            if (dto.getId() != null && paymentMap.containsKey(dto.getId())) {
                ContractPaymentItem item = paymentMap.get(dto.getId());
                MapperUtils.mapIgnoreNull(dto, item);
                paymentsToSave.add(item);
                incomingPaymentIds.add(dto.getId());
            } else {
                ContractPaymentItem newItem = ContractPaymentItem.of(cid, uid, dto);
                newItem.setContractId(contractId);
                paymentsToSave.add(newItem);
            }
        }

        List<ContractPaymentItem> paymentsToDelete = existingPayments.stream()
                .filter(item -> !incomingPaymentIds.contains(item.getId()))
                .collect(Collectors.toList());

        contractPaymentItemRepo.deleteAll(paymentsToDelete);
        contractPaymentItemRepo.saveAll(paymentsToSave);

        // 4. Tương tự với ContractPaymentItems
        List<ContractItem> existingItems = contractItemRepo.findAllByContractIdAndCompanyId(contractId, cid);
        Map<Long, ContractItem> itemMap = existingItems.stream()
                .collect(Collectors.toMap(ContractItem::getId, item -> item));

        List<ContractItem> itemsToSave = new ArrayList<>();
        Set<Long> itemsIds = new HashSet<>();

        for (ContractItemDto dto : request.getContractItems()) {
            if (dto.getId() != null && itemMap.containsKey(dto.getId())) {
                ContractItem item = itemMap.get(dto.getId());
                MapperUtils.mapIgnoreNull(dto, item);
                itemsToSave.add(item);
                itemsIds.add(dto.getId());
            } else {
                ContractItem newItem = new ContractItem();
                MapperUtils.mapIgnoreNull(dto, newItem);
                newItem.setContractId(contractId);
                itemsToSave.add(newItem);
            }
        }

        List<ContractItem> contractItemsToDelete = existingItems.stream()
                .filter(item -> !itemsIds.contains(item.getId()))
                .collect(Collectors.toList());

        contractItemRepo.deleteAll(contractItemsToDelete);
        contractItemRepo.saveAll(itemsToSave);

        // 5. Trả về kết quả
        return Contract.toDTO(cid, uid, existingContract);
    }


    public Page<Contract> search(Long cid, String uid, Map<String, Object> payload, Pageable pageable) {
        String contractNumber = payload.get("contractNumber") != null ? (String) payload.get("contractNumber") : null;
        List<String> state = getListOrNull(payload, "state");
        List<String> vendorIds = getListOrNull(payload, "vendorIds");
        String search = (String) payload.getOrDefault("search", null);

        // Xử lý empty string thành null
        if (contractNumber != null && contractNumber.trim().isEmpty()) {
            contractNumber = null;
        }
        if (search != null && search.trim().isEmpty()) {
            search = null;
        }
        PermissionResultDto perm = permissionService.checkPermission(cid, uid, SingleContract.class.getSimpleName());
        // Sử dụng Specification để build dynamic query
        Specification<Contract> spec = ContractSpecification.buildSpecification(
                cid, search, state, vendorIds, contractNumber, perm.getFull(), perm.getAllowItems(), perm.getFollow(), perm.getBiddingPackages()
        );

        return contractRepo.findAll(spec, pageable);
    }

    private List<String> getListOrNull(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        if (value instanceof List<?> list && !list.isEmpty()) {
            return list.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .filter(s -> !s.trim().isEmpty())
                    .collect(Collectors.toList());
        }
        return null;
    }

    public ContractDto findOne(Long cid, String uid, Long id) {

        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new BusinessException("Not found with id: " + id));

        List<ContractPaymentItemDto> contractPaymentItemDtos = new ArrayList<>();
        List<ContractPaymentItem> contractPaymentItems = contractPaymentItemRepo.findAllByContractIdAndCompanyId(id, cid);
        for (ContractPaymentItem contractPaymentItem : contractPaymentItems) {
            contractPaymentItemDtos.add(ContractPaymentItem.toDTO(contractPaymentItem));
        }
        List<ContractItemDto> contractItemDtos = new ArrayList<>();
        List<ContractItem> contractItems = contractItemRepo.findAllByContractIdAndCompanyId(id, cid);
        for (ContractItem contractItem : contractItems) {
            contractItemDtos.add(ContractItem.toDTO(contractItem));
        }
        ContractDto contractDto = Contract.toDTO(cid, uid, contract);
        contractDto.setContractItems(contractItemDtos);
        contractDto.setContractPaymentItemDtos(contractPaymentItemDtos);
        contractDto.buildConfigWorkflow();
        return contractDto;
    }

    public List<Contract> getAll(Long cid, String uid) {
        return contractRepo.findAllByCompanyId(cid);
    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.AWAITING_APPROVAL.getCode(), req); //
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.REJECT.getCode(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.APPROVED.getCode(), req); // 3 phê duyệt
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.INIT.getCode(), req); // 3 phê duyệt
    }

    @Transactional
    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        Contract pr = contractRepo.findByCompanyIdAndStatusAndId(cid, ACTIVE_STATUS, Long.parseLong(req.get("processInstanceId").toString())).orElse(new Contract());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        contractRepo.save(pr);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req ) {
        syncStage(cid, uid, "CANCELED", req);
    }

    public void validate(ContractDto payload){
        if (!payload.getReferenceObjectType().equalsIgnoreCase("NONE_SUPPLIER_SELECTION") &&
                (payload.getReferenceObjectId() == null ||
                        (payload.getReferenceObjectId() != null && payload.getReferenceObjectId().isEmpty()))){
            throw new BusinessException("Bản ghi tham chiếu không được để trống");
        }
    }

}
