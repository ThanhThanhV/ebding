package com.xdp.service;

import com.xdp.dto.ProcurementRequestDetailDto;
import com.xdp.dto.ProcurementRequestDto;
import com.xdp.dto.ProcurementRequestSearchDto;
import com.xdp.dto.ReportSearchDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.ProcurementRequestItemRepo;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.repository.PurchaseRequisitionItemRepository;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.NegotiationStateEnum;
import com.xdp.utils.enums.ProcurementRequestEnum;
import com.xdp.utils.enums.ProcurementRequestStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import jakarta.validation.Constraint;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProcurementRequestService {
    private final ProcurementRequestRepo repo;
    private final ProcurementRequestItemRepo itemRepo;
    private final WorkflowService workflowService;
    private final PurchaseRequisitionRepository purchaseRequisitionRepository;
    private final PurchaseRequisitionItemRepository purchaseRequisitionItemRepository;

    public void valid(Long cid, ProcurementRequestDto payload) {
        if (payload.getPrType() == null) {
            throw new BusinessException("Loại yêu cầu mua sắm không được để trống");
        }
//        else if (!payload.getPrType().equals(ProcurementRequestEnum.Normal.getValue())
//                && !payload.getPrType().equals(ProcurementRequestEnum.Bidding.getValue())
//                && !payload.getPrType().equals(ProcurementRequestEnum.Special.getValue())) {
//            throw new BusinessException("Loại yêu cầu mua sắm không hợp lệ");
//        }
        if (payload.getCurrencyCode() == null) {
            throw new BusinessException("Loại tiền tệ không được để trống");
        }
    }

    public ProcurementRequestDto create(ProcurementRequestDto payload, String uid, Long cid) {
        valid(cid, payload);
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        calendar.set(currentYear, Calendar.JANUARY, 1);
        Date startDate = calendar.getTime();
        calendar.set(currentYear, Calendar.DECEMBER, 31);
        Date endDate = calendar.getTime();
        long count = repo.countByCreateDateBetween(startDate, endDate) + 1;
        String prCode = String.format("PR-%d-%03d", currentYear, count);

        var pr = new ProcurementRequest();
        pr = MapperUtils.map(payload, pr);
        pr.setPrCode(prCode);
        pr.setCreateBy(uid);
        pr.setCompanyId(cid);
        pr.setUpdateBy(uid);
        pr.setStatus(Constants.ENTITY_ACTIVE);
        pr.setPrState(ProcurementRequestStateEnum.NEW.getValue());
        var procurementRequest = repo.save(pr);


        var purchaseRequisition = new PurchaseRequisition();
        // mapping data from procurementRequest to purchaseRequisition
//        purchaseRequisition = purchaseRequisition.convertPurchaseRequisition(procurementRequest , cid , uid);
        convertPurchaseRequisition(purchaseRequisition, pr, cid, uid);
        purchaseRequisition = purchaseRequisitionRepository.save(purchaseRequisition);
        // end

        var listProcurementRequestItem = payload.getListProcurementRequestItem();
        listProcurementRequestItem.forEach(item -> {
            item.setProcurementRequestId(procurementRequest.getId());
            item.setCreateBy(uid);
            item.setUpdateBy(uid);
            item.setCompanyId(cid);
            item.setStatus(Constants.ENTITY_ACTIVE);
        });

        var item = itemRepo.saveAll(listProcurementRequestItem);

        // mapping data from procurementRequestItem to purchaseRequisitionItem
        var listItem = new ArrayList<PurchaseRequisitionItem>();
        PurchaseRequisition finalPurchaseRequisition = purchaseRequisition;
        item.forEach(i -> {
            var purchaseRequisitionItem = new PurchaseRequisitionItem();
            purchaseRequisitionItem = purchaseRequisitionItem.convertPurchaseRequisitionItem(i, finalPurchaseRequisition);
            listItem.add(purchaseRequisitionItem);
        });
        purchaseRequisitionItemRepository.saveAll(listItem);
        // end


        ProcurementRequest ncr = (ProcurementRequest) workflowService.startRequest(procurementRequest, cid, uid, ProcurementRequest.class.getSimpleName(), "eprocure_purchase_request", procurementRequest.getPrName(), "vi");
        repo.save(ncr);
        return pr.toDto(pr, item);
    }

    void convertPurchaseRequisition(PurchaseRequisition purchaseRequisition, ProcurementRequest procurementRequest, Long cid, String uid) {
        purchaseRequisition.setPrNumber(procurementRequest.getPrCode());
        purchaseRequisition.setDivisionRefNo(procurementRequest.getPrCode());
        purchaseRequisition.setName(procurementRequest.getPrName());
        purchaseRequisition.setPriority(procurementRequest.getPriorityId());
        purchaseRequisition.setPrType(procurementRequest.getOrderTypeId());
        purchaseRequisition.setProcurementType(procurementRequest.getPrType());
        purchaseRequisition.setCurrencyCode(procurementRequest.getCurrencyCode());
        purchaseRequisition.setCapitalSource(procurementRequest.getCapitalSourceId());
        purchaseRequisition.setRequesterUid(procurementRequest.getRequestUnitId());
        purchaseRequisition.setRequester(procurementRequest.getRequester());
        purchaseRequisition.setPurpose(procurementRequest.getNecessity());
        purchaseRequisition.setProcurementRequestId(procurementRequest.getId());
        purchaseRequisition.setRequestDate(procurementRequest.getStartDate());
        purchaseRequisition.setStatus(procurementRequest.getStatus());
        purchaseRequisition.setState(procurementRequest.getPrState());
        purchaseRequisition.setCreateBy(uid);
        purchaseRequisition.setUpdateBy(uid);
        purchaseRequisition.setCompanyId(cid);
    }

    public String update(ProcurementRequestDto payload, Long cid, String uid) {
        var pr = repo.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + payload.getId())
        );
        MapperUtils.mapIgnoreNull(payload, pr);
        pr.setUpdateBy(uid);

        pr = repo.save(pr);

        // mapping data from procurementRequest to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId()).orElse(new PurchaseRequisition());
        convertPurchaseRequisition(purchaseRequisition, pr, cid, uid);
        purchaseRequisitionRepository.save(purchaseRequisition);
        // end

        List<ProcurementRequestItem> listItemNew = new ArrayList<>();

        var listItemOld = itemRepo.findAllByProcurementRequestId(pr.getId());
        var listProcurementRequestItem = payload.getListProcurementRequestItem();

        listItemOld.forEach(item -> {
            if (item.getId() != null) {
                var found = listProcurementRequestItem.stream().anyMatch(i -> i.getId().equals(item.getId()));
                if (!found) {
                    item.setStatus(Constants.ENTITY_INACTIVE);
                    itemRepo.save(item);
                }
            }
        });

        ProcurementRequest finalPr = pr;
        listProcurementRequestItem.forEach(item -> {
            if (item.getId() == null) {
                item.setProcurementRequestId(finalPr.getId());
                item.setCreateBy(uid);
                item.setUpdateBy(uid);
                item.setCompanyId(cid);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else {
                var prItem = itemRepo.findById(item.getId());
                MapperUtils.mapIgnoreNull(item, prItem);
                prItem.get().setUpdateBy(uid);
                itemRepo.save(prItem.get());
            }
        });

        var arrItem = itemRepo.saveAll(listItemNew);

        var listItem = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId(cid, purchaseRequisition.getId());
        purchaseRequisitionItemRepository.deleteAll(listItem);

        // mapping data from procurementRequestItem to purchaseRequisitionItem
        var listItemNewPurchaseRequisition = new ArrayList<PurchaseRequisitionItem>();
        PurchaseRequisition finalPurchaseRequisition = purchaseRequisition;
        arrItem.forEach(i -> {
            var purchaseRequisitionItem = new PurchaseRequisitionItem();
            purchaseRequisitionItem = purchaseRequisitionItem.convertPurchaseRequisitionItem(i, finalPurchaseRequisition);
            listItemNewPurchaseRequisition.add(purchaseRequisitionItem);
        });
        purchaseRequisitionItemRepository.saveAll(listItemNewPurchaseRequisition);
        // end

        return "Success";
    }

    public String delete(Long id, Long cid) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        pr.setStatus(Constants.ENTITY_INACTIVE);
        repo.save(pr);

        // mapping data from procurementRequest to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId()).orElse(new PurchaseRequisition());
        purchaseRequisition.setStatus(Constants.ENTITY_INACTIVE);
        purchaseRequisitionRepository.save(purchaseRequisition);
        // end

        // mapping data from procurementRequestItem to purchaseRequisitionItem
        var listProcurementRequestItem = purchaseRequisitionItemRepository.findByCompanyIdAndPurchaseRequisitionId(cid, purchaseRequisition.getId());
        listProcurementRequestItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            purchaseRequisitionItemRepository.save(item);
        });
        // end

        var listItem = itemRepo.findAllByProcurementRequestId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            itemRepo.save(item);
        });

        return "Success";
    }

    public ProcurementRequestDto getDetail(Long cid, Long id) {
        var pr = repo.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        var listItem = itemRepo.findAllByProcurementRequestId(id);

        return pr.toDto(pr, listItem);
    }

    public List<ProcurementRequestDto> getListDetail(Long cid, List<Long> ids) {
        List<ProcurementRequest> list = repo.findByCompanyIdAndStatusAndIdIn(cid, Constants.ENTITY_ACTIVE, ids);
        if (list.isEmpty()) {
            throw new BusinessException("Không tìm thấy yêu cầu mua sắm");
        }

        List<Long> procurementRequestIds = list.stream().map(ProcurementRequest::getId).toList();
        List<ProcurementRequestItem> listItems = itemRepo.findByCompanyIdAndStatusAndProcurementRequestIdIn(cid, Constants.ENTITY_ACTIVE, procurementRequestIds);
        Map<Long, List<ProcurementRequestItem>> listItemMapper = new HashMap<>();
        List<ProcurementRequestDto> result = new ArrayList<>();
        if (!listItems.isEmpty()) {
            for (Long id : procurementRequestIds) {
                var listItem = listItems.stream().filter(i -> i.getProcurementRequestId().equals(id)).collect(Collectors.toList());
                if (!listItem.isEmpty()) {
                    listItemMapper.put(id, listItem);
                }
            }
        }
        for (ProcurementRequest pr : list) {
            if (listItemMapper.containsKey(pr.getId())) {
                result.add(pr.toDto(pr, listItemMapper.get(pr.getId())));
            } else {
                result.add(pr.toDto(pr, new ArrayList<>()));
            }
        }

        return result;
    }

    public List<ProcurementRequest> getAll(Long cid) {
        return repo.findAllByCompanyIdAndStatus(cid, Constants.ENTITY_ACTIVE);
    }

    public List<ProcurementRequest> getListWithFilter(Long cid, Integer prType) {
        return repo.listByCompanyIdAndStatusAndPrType(cid, Constants.ENTITY_ACTIVE, prType);
    }

    public Page<ProcurementRequest> search(ProcurementRequestSearchDto searchDto, Long cid, Pageable pageable) {
        var listState = !searchDto.getPrState().isEmpty() ? searchDto.getPrState() : null;
        var listCapitalSourceId = !searchDto.getCapitalSourceId().isEmpty() ? searchDto.getCapitalSourceId() : null;
        var requestUnitId = !searchDto.getRequestUnitId().isEmpty() ? searchDto.getRequestUnitId() : null;
        var priorityId = !searchDto.getPriorityId().isEmpty() ? searchDto.getPriorityId() : null;
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();

        return repo.search(cid,
                search,
                listState,
                listCapitalSourceId,
                requestUnitId,
                priorityId,
                pageable
        );
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.CANCELED, req); // 3 phê duyệt
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementRequestStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repo.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new ProcurementRequest());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        // mapping state to purchaseRequisition
        var purchaseRequisition = purchaseRequisitionRepository.findByProcurementRequestId(pr.getId()).orElse(new PurchaseRequisition());
        if (purchaseRequisition.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu mua hàng");
        } else {
            purchaseRequisition.setState(stage);
            purchaseRequisitionRepository.save(purchaseRequisition);
        }
        // end

        pr.setPrState(stage);
        repo.save(pr);
    }


    public List<ProcurementRequestDetailDto> getReportDetail(Long cid, ReportSearchDto rq) {
        Map<String, BigDecimal> resultMap = repo.getAllCompleted().stream()
                .collect(Collectors.toMap(
                        map -> (String) map.get("prCode"),
                        map -> (BigDecimal) map.get("totalItemCost")
                ));
        return repo.getReportDetail(
                        cid,
                        ObjectUtils.isEmpty(rq.getDepartmentIds()) ? null : rq.getDepartmentIds(),
                        rq.getFromDate(),
                        rq.getToDate()
                )
                .stream()
                .map(result -> {
                    if (result.getTotalValue() != null) {
                        BigDecimal completed = BigDecimal.valueOf(0);
                        if (resultMap.containsKey(result.getPrCode())) {
                            completed = resultMap.get(result.getPrCode());
                            result.setCompleted(completed);
                        }
                        BigDecimal notCompleted = result.getTotalValue().subtract(completed);
                        result.setNotCompleted(notCompleted);
                    }
                    return result;
                }).toList();
    }
}
