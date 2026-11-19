package com.xdp.service;

import com.xdp.command.SupplierSelectResultCommand;
import com.xdp.dto.SupplierSelectionResultItemDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.ProcurementRequest;
import com.xdp.model.SupplierSelectionResult;
import com.xdp.model.SupplierSelectionResultItem;
import com.xdp.model.SupplierSelectionResultItemDetail;
import com.xdp.repository.SupplierSelectionResultItemDetailRepo;
import com.xdp.repository.SupplierSelectionResultItemRepo;
import com.xdp.repository.SupplierSelectionResultRepo;
import com.xdp.utils.constant.CommonState;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;

@AllArgsConstructor
@Service
public class SupplierSelectionResultService {
    private final SupplierSelectionResultRepo resultRepo;
    private final SupplierSelectionResultItemRepo resultItemRepo;
    private final SupplierSelectionResultItemDetailRepo resultItemDetailRepo;
    private final GenCodeService genCodeService;
    private final WorkflowService workflowService;


    public Page<SupplierSelectResultCommand> search(Long companyId, Map<String, Object> request, Pageable pageable) {
        String search = (String) request.get("search");
        String state = (String) request.get("state");
        String packageCode = (String) request.get("biddingPackageCode");
//        String vendorCode = (String) request.get("vendorCode");
        String vendorCode = null;

        Specification<SupplierSelectionResult> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Điều kiện bắt buộc: companyId
            predicates.add(cb.equal(root.get("companyId"), companyId));
            // Điều kiện search (tìm theo vendorCode hoặc selectionMethod)
            if (StringUtils.hasText(search)) {
                Predicate vendorCodeLike = cb.like(cb.lower(root.get("vendorCode")), "%" + search.toLowerCase() + "%");
                Predicate selectionMethodLike = cb.like(cb.lower(root.get("selectionMethod")), "%" + search.toLowerCase() + "%");
                predicates.add(cb.or(vendorCodeLike, selectionMethodLike));
            }
            // Điều kiện packageCode
            if (StringUtils.hasText(packageCode)) {
                predicates.add(cb.equal(root.get("biddingPackageCode"), packageCode));
            }
            // Điều kiện vendorId
            if (StringUtils.hasText(vendorCode)) {
                predicates.add(cb.equal(root.get("vendorCode"), vendorCode));
            }
            // Điều kiện vendorId
            if (StringUtils.hasText(state)) {
                predicates.add(cb.equal(root.get("state"), state));
            }
            // Kết hợp các điều kiện bằng "AND"
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        // Thực hiện tìm kiếm và trả về kết quả trang
        Page<SupplierSelectionResult> resultPage = resultRepo.findAll(spec, pageable);


        Map<Long, List<SupplierSelectionResultItemDetail>> resultItemDetailsMap =
                resultItemDetailRepo.findAllByCompanyIdAndBiddingPackageCode(companyId, packageCode).stream()
                        .collect(Collectors.groupingBy(SupplierSelectionResultItemDetail::getResultItemId));

        Map<Long, List<SupplierSelectionResultItem>> itemsMap = resultItemRepo.findAllByCompanyId(companyId).stream()
                .collect(Collectors.groupingBy(SupplierSelectionResultItem::getSupplierSelectionResultId));


        // Map kết quả sang DTO để trả về
        Page<SupplierSelectResultCommand> commandPage = resultPage.map(result -> {
            SupplierSelectResultCommand command = new SupplierSelectResultCommand();
            command.setId(result.getId());
            command.setCode(result.getCode());
            command.setCreateDate(result.getCreateDate());
            command.setState(result.getState());
            command.setProcessInstanceId(result.getProcessInstanceId());
            command.setBiddingPackageCode(result.getBiddingPackageCode());
            command.setVendorCode(result.getVendorCode());
            command.setSelectionMethod(result.getSelectionMethod());
            // Lấy các item thuộc kết quả
            List<SupplierSelectionResultItem> items = itemsMap.get(result.getId());
            if (ObjectUtils.isEmpty(items)) {
                return command;
            }
            List<SupplierSelectionResultItemDto> itemDtos = items.parallelStream().map(item -> {
                SupplierSelectionResultItemDto itemDto = new SupplierSelectionResultItemDto();
                itemDto.setId(item.getId());
                itemDto.setItemName(item.getItemName());
                itemDto.setSpecifications(item.getSpecifications());
                itemDto.setItemCode(item.getItemCode());
                itemDto.setBiddingPackageCode(item.getBiddingPackageCode());
                itemDto.setQuantity(item.getQuantity());
                // Lấy chi tiết nhà cung cấp cho item
                List<SupplierSelectionResultItemDetail> details = resultItemDetailsMap.get(item.getId());
                itemDto.setSuppliers(details);
                return itemDto;
            }).collect(Collectors.toList());
            command.setItems(itemDtos);
            return command;
        });

        return commandPage;
    }

    private void validate(SupplierSelectResultCommand command) {
        if (ObjectUtils.isEmpty(command.getBiddingPackageCode())) {
            throw new BusinessException("Mã gói thầu không được để trống!");
        }

        if (ObjectUtils.isEmpty(command.getItems())) {
            throw new BusinessException("Danh sách hàng hóa dịch vụ không được để trống!");
        }

        boolean notExistSupplier = true;
        for (SupplierSelectionResultItemDto item : command.getItems()) {
            if (!ObjectUtils.isEmpty(item.getSuppliers())) {
                notExistSupplier = false;
                break; // exit early once found
            }
        }
        if (notExistSupplier) {
            throw new BusinessException("Nhà cung cấp không được để trống");
        }

    }

    @Transactional
    public SupplierSelectResultCommand create(Long companyId, String userId, SupplierSelectResultCommand command) {

        validate(command);
        // Sinh mã qua cấu hình sinh mã của md (gen-code-config), không dùng config-service.
        String code = genCodeService.generateCode(companyId, userId, GenCodeService.EntityType.supplier_selection_result);


        boolean exists = resultRepo.existsByCompanyIdAndBiddingPackageCode(companyId, command.getBiddingPackageCode());
        if (exists) {
            throw new IllegalArgumentException("Mã gói thầu đã tồn tại!");
        }

        SupplierSelectionResult newSelectionResult = SupplierSelectionResult.builder()
                .biddingPackageCode(command.getBiddingPackageCode())
                .vendorCode(command.getVendorCode())
                .companyId(companyId)
                .createBy(userId)
                .code(code)
                .selectionMethod(command.getSelectionMethod())
                .build();

        newSelectionResult = resultRepo.save(newSelectionResult);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                SupplierSelectionResult.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(newSelectionResult).getMap());
        workflowService.startRequest(RequestContext.of(companyId, userId), newSelectionResult.getId(), entityName, null, entityName, variables);

        SupplierSelectionResult finalNewSelectionResult = newSelectionResult;
        command.getItems().stream().forEach(item -> {
            SupplierSelectionResultItem newItem = SupplierSelectionResultItem.builder()
                    .itemCode(item.getItemCode())
                    .biddingPackageCode(finalNewSelectionResult.getBiddingPackageCode())
                    .companyId(companyId)
                    .itemName(item.getItemName())
                    .specifications(item.getSpecifications())
                    .createBy(userId)
                    .supplierSelectionResultId(finalNewSelectionResult.getId())
                    .quantity(item.getQuantity())
                    .build();
            newItem = resultItemRepo.save(newItem);
            List<SupplierSelectionResultItemDetail> itemDetailList = new ArrayList<>();
            if (!ObjectUtils.isEmpty(item.getSuppliers())) {
                SupplierSelectionResultItem finalNewItem = newItem;
                itemDetailList = item.getSuppliers().stream().map(detail -> {
                    return SupplierSelectionResultItemDetail.builder()
                            .itemCode(detail.getItemCode())
                            .biddingPackageCode(finalNewItem.getBiddingPackageCode())
                            .resultItemId(finalNewItem.getId())
                            .companyId(companyId)
                            .createBy(userId)
                            .materialPrice(detail.getMaterialPrice())
                            .materialTax(detail.getMaterialTax())
                            .constructionPrice(detail.getConstructionPrice())
                            .constructionTax(detail.getConstructionTax())
                            .quantityAllocated(detail.getQuantityAllocated())
                            .valueAllocated(detail.getValueAllocated())
                            .vendorCode(detail.getVendorCode())
                            .vendorName(detail.getVendorName())
                            .build();
                }).collect(Collectors.toList());
            }
            resultItemDetailRepo.saveAll(itemDetailList);
        });
        command.setId(newSelectionResult.getId());
        return command;
    }

    @Transactional
    public SupplierSelectResultCommand update(Long companyId, String userId, Long id, @Valid SupplierSelectResultCommand command) {
        validate(command);
        SupplierSelectionResult existingResult = resultRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kết quả lựa chọn nhà cung cấp!"));

        // Cập nhật thông tin chính của gói thầu
        existingResult.setVendorCode(command.getVendorCode());
        existingResult.setSelectionMethod(command.getSelectionMethod());
        existingResult.setBiddingPackageCode(command.getBiddingPackageCode());
        resultRepo.save(existingResult);

        // --- Update các item ---
        List<Long> incomingItemIds = new ArrayList<>();
        command.getItems().forEach(item -> {
            SupplierSelectionResultItem itemEntity;

            if (item.getId() != null) {
                // Update
                itemEntity = resultItemRepo.findById(item.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy item với id = " + item.getId()));
                itemEntity.setItemCode(item.getItemCode());
                itemEntity.setItemName(item.getItemName());
                itemEntity.setCompanyId(companyId);
                itemEntity.setSpecifications(item.getSpecifications());
                itemEntity.setBiddingPackageCode(existingResult.getBiddingPackageCode());
                itemEntity.setQuantity(item.getQuantity());
            } else {
                // Create
                itemEntity = SupplierSelectionResultItem.builder()
                        .itemCode(item.getItemCode())
                        .biddingPackageCode(existingResult.getBiddingPackageCode())
                        .itemName(item.getItemName())
                        .companyId(companyId)
                        .specifications(item.getSpecifications())
                        .supplierSelectionResultId(existingResult.getId())
                        .quantity(item.getQuantity())
                        .build();
            }

            itemEntity = resultItemRepo.save(itemEntity);
            incomingItemIds.add(itemEntity.getId());

            // --- Update ItemDetails ---
            List<String> incomingDetailIds = new ArrayList<>();
            if (!ObjectUtils.isEmpty(item.getSuppliers())) {
                for (var detail : item.getSuppliers()) {
                    SupplierSelectionResultItemDetail detailEntity;
                    if (detail.getId() != null) {
                        detailEntity = resultItemDetailRepo.findById(detail.getId())
                                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy detail với id = " + detail.getId()));
                        detailEntity.setItemCode(detail.getItemCode());
                        detailEntity.setBiddingPackageCode(itemEntity.getBiddingPackageCode());
                        detailEntity.setQuantityAllocated(detail.getQuantityAllocated());
                        detailEntity.setValueAllocated(detail.getValueAllocated());
                        detailEntity.setVendorCode(detail.getVendorCode());
                        detailEntity.setCompanyId(companyId);
                        detailEntity.setVendorName(detail.getVendorName());
                    } else {
                        detailEntity = SupplierSelectionResultItemDetail.builder()
                                .itemCode(detail.getItemCode())
                                .biddingPackageCode(itemEntity.getBiddingPackageCode())
                                .resultItemId(itemEntity.getId())
                                .companyId(companyId)
                                .constructionPrice(detail.getConstructionPrice())
                                .constructionTax(detail.getConstructionTax())
                                .materialPrice(detail.getMaterialPrice())
                                .materialTax(detail.getMaterialTax())
                                .quantityAllocated(detail.getQuantityAllocated())
                                .valueAllocated(detail.getValueAllocated())
                                .vendorCode(detail.getVendorCode())
                                .vendorName(detail.getVendorName())
                                .build();
                    }

                    detailEntity = resultItemDetailRepo.save(detailEntity);
                    incomingDetailIds.add(detailEntity.getId());
                }

                // XÓA các item detail cũ không còn trong request
                List<SupplierSelectionResultItemDetail> existingDetails = resultItemDetailRepo.findAllByResultItemId(itemEntity.getId());
                for (var oldDetail : existingDetails) {
                    if (!incomingDetailIds.contains(oldDetail.getId())) {
                        resultItemDetailRepo.deleteById(oldDetail.getId());
                    }
                }
            }
        });

        // XÓA các item cũ không còn trong request
        List<SupplierSelectionResultItem> existingItems = resultItemRepo.findAllBySupplierSelectionResultId(existingResult.getId());
        for (var oldItem : existingItems) {
            if (!incomingItemIds.contains(oldItem.getId())) {
                resultItemDetailRepo.deleteAllByResultItemId(oldItem.getId()); // xóa detail trước
                resultItemRepo.deleteById(oldItem.getId()); // xóa item
            }
        }

        command.setId(existingResult.getId());
        return command;
    }


    public SupplierSelectResultCommand detail(Long companyId, String userId, String packageCode) {
        // Lấy kết quả lựa chọn theo companyId + mã gói thầu
        SupplierSelectionResult result = resultRepo.findByCompanyIdAndBiddingPackageCode(companyId, packageCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kết quả lựa chọn với mã gói thầu: " + packageCode));

        // Tạo command và set dữ liệu
        SupplierSelectResultCommand command = new SupplierSelectResultCommand();
        command.setId(result.getId());
        command.setCode(result.getCode());
        command.setProcessInstanceId(result.getProcessInstanceId());
        command.setBiddingPackageCode(result.getBiddingPackageCode());
        command.setVendorCode(result.getVendorCode());
        command.setSelectionMethod(result.getSelectionMethod());

        // Lấy các item thuộc kết quả
        List<SupplierSelectionResultItem> items = resultItemRepo.findAllBySupplierSelectionResultId(result.getId());

        List<SupplierSelectionResultItemDto> itemDtos = items.parallelStream().map(item -> {
            SupplierSelectionResultItemDto itemDto = new SupplierSelectionResultItemDto();
            itemDto.setId(item.getId());
            itemDto.setItemName(item.getItemName());
            itemDto.setSpecifications(item.getSpecifications());
            itemDto.setItemCode(item.getItemCode());
            itemDto.setBiddingPackageCode(item.getBiddingPackageCode());
            itemDto.setQuantity(item.getQuantity());
            // Lấy chi tiết nhà cung cấp cho item
            List<SupplierSelectionResultItemDetail> details = resultItemDetailRepo.findAllByResultItemId(item.getId());
            itemDto.setSuppliers(details);
            return itemDto;
        }).collect(Collectors.toList());

        command.setItems(itemDtos);
        command.buildConfigWorkflow();
        return command;
    }

    public SupplierSelectResultCommand detailById(Long companyId, String userId, Long id) {
        // Lấy kết quả lựa chọn theo companyId + mã gói thầu
        SupplierSelectionResult result = resultRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kết quả lựa chọn với mã với id: " + id));

        // Tạo command và set dữ liệu
        SupplierSelectResultCommand command = new SupplierSelectResultCommand();
        command.setId(result.getId());
        command.setCode(result.getCode());
        command.setProcessInstanceId(result.getProcessInstanceId());
        command.setBiddingPackageCode(result.getBiddingPackageCode());
        command.setVendorCode(result.getVendorCode());
        command.setSelectionMethod(result.getSelectionMethod());

        // Lấy các item thuộc kết quả
        List<SupplierSelectionResultItem> items = resultItemRepo.findAllBySupplierSelectionResultId(result.getId());

        List<SupplierSelectionResultItemDto> itemDtos = items.parallelStream().map(item -> {
            SupplierSelectionResultItemDto itemDto = new SupplierSelectionResultItemDto();
            itemDto.setId(item.getId());
            itemDto.setItemName(item.getItemName());
            itemDto.setSpecifications(item.getSpecifications());
            itemDto.setItemCode(item.getItemCode());
            itemDto.setBiddingPackageCode(item.getBiddingPackageCode());
            itemDto.setQuantity(item.getQuantity());
            // Lấy chi tiết nhà cung cấp cho item
            List<SupplierSelectionResultItemDetail> details = resultItemDetailRepo.findAllByResultItemId(item.getId());
            itemDto.setSuppliers(details);
            return itemDto;
        }).collect(Collectors.toList());

        command.setItems(itemDtos);
        return command;
    }


    public List<String> getSuppliers(Long companyId, String userId, String packageCode) {
        SupplierSelectionResult selectionResult = resultRepo.findByCompanyIdAndBiddingPackageCode(companyId, packageCode).orElse(null);
        if (selectionResult != null) {
            if (!CommonState.APPROVED.getCode().equals(selectionResult.getState())) {
                throw new BusinessException("Gói thầu chưa được phê duyệt trong kết quả lựa chọn nhà cung cấp");
            }
        } else {
            return Collections.emptyList();
        }
        List<SupplierSelectionResultItemDetail> details = resultItemDetailRepo.findAllByCompanyIdAndBiddingPackageCode(companyId, packageCode);
        return details.stream()
                .map(SupplierSelectionResultItemDetail::getVendorCode) // extract vendorCode
                .filter(Objects::nonNull) // optional: skip nulls
                .distinct() // remove duplicates
                .collect(Collectors.toList());
    }

    public List<SupplierSelectionResult> getAll(Long companyId, String userId) {
        return resultRepo.findByCompanyId(companyId);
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
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        SupplierSelectionResult pr = resultRepo.findByCompanyIdAndStatusAndId(cid, ACTIVE_STATUS, Long.parseLong(req.get("rootId").toString())).orElse(new SupplierSelectionResult());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        resultRepo.save(pr);
    }
}
