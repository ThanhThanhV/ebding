package com.xdp.service;

import com.xdp.dto.ContractDto;
import com.xdp.dto.ContractPaymentItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Contract;
import com.xdp.model.ContractPaymentItem;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.ContractPaymentItemRepo;
import com.xdp.repository.ContractRepo;
import com.xdp.utils.constant.CommonState;
import com.xdp.workflow.sdk.service.WorkflowService;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;

@Service
@AllArgsConstructor
public class ContractService {

    public final ContractRepo contractRepo;
    public final ContractPaymentItemRepo contractPaymentItemRepo;
    public final BiddingPackageRepository biddingPackageRepository;
    private final WorkflowService workflowService;

    @Transactional
    public ContractDto create(Long cid, String uid, ContractDto request) {
        Contract contract = contractRepo.save(Contract.of(cid, uid, request));
        contract = (Contract) workflowService.startRequest(contract, cid, uid, Contract.class.getSimpleName(), "procurement_contract", contract.getContractName(), "vi");

        Long contractId = contract.getId();

        List<ContractPaymentItem> contractPaymentItems = new ArrayList<>();
        for (ContractPaymentItemDto dto : request.getContractPaymentItemDtos()) {
            ContractPaymentItem contractPaymentItem = ContractPaymentItem.of(cid, uid, dto);
            contractPaymentItem.setContractId(contractId);
            contractPaymentItems.add(contractPaymentItem);
        }

        contractPaymentItemRepo.saveAll(contractPaymentItems);

        //cap nhat truong trong goi thau
//        BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndCompanyId(request.getBiddingPackageCode(), cid)
//                .orElseThrow(()-> new BusinessException("not found biddingPackage"));
//
//        biddingPackage.setContractType(contract.getContractType());
//        biddingPackage.setDurationOfContract(contract.getContractDuration());
//        biddingPackage.setWarrantyPeriod(contract.getWarrantyPeriod());
//        biddingPackage.setDeliverTerm(contract.getDeliverTerm());
//
//        biddingPackageRepository.save(biddingPackage);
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

        // 5. Trả về kết quả
        return Contract.toDTO(cid, uid, existingContract);
    }

    public Page<Contract> search(Long cid, String uid, Map<String, Object> payload, Pageable pageable) {
        List<String> biddingPackageIds = getListOrNull(payload, "biddingPackageIds");
        String contractNumber = payload.get("contractNumber") != null ? (String) payload.get("contractNumber") : null;
        String state = payload.get("state") != null ? (String) payload.get("state") : null;
        List<String> vendorIds = getListOrNull(payload, "vendorIds");
        String search = (String) payload.getOrDefault("search", null);

        return contractRepo.search(cid, search, state, biddingPackageIds, vendorIds, contractNumber, pageable);
    }

    private List<String> getListOrNull(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        // Kiểm tra xem giá trị có phải là List không và có rỗng không
        if (value instanceof List<?> list && !list.isEmpty()) {
            return (List<String>) list;
        }
        return null; // Trả về null nếu không có key hoặc mảng rỗng
    }

    public ContractDto findOne(Long cid, String uid, Long id) {

        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new BusinessException("Not found with id: " + id));

        List<ContractPaymentItemDto> contractPaymentItemDtos = new ArrayList<>();
        List<ContractPaymentItem> contractPaymentItems = contractPaymentItemRepo.findAllByContractIdAndCompanyId(id, cid);
        for (ContractPaymentItem contractPaymentItem : contractPaymentItems) {
            contractPaymentItemDtos.add(ContractPaymentItem.toDTO(contractPaymentItem));
        }

        ContractDto contractDto = Contract.toDTO(cid, uid, contract);
        contractDto.setContractPaymentItemDtos(contractPaymentItemDtos);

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
        Contract pr = contractRepo.findByCompanyIdAndStatusAndProcessInstanceId(cid, ACTIVE_STATUS, Long.parseLong(req.get("processInstanceId").toString())).orElse(new Contract());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        contractRepo.save(pr);
    }

}
