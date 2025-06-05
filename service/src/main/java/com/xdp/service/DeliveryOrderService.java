package com.xdp.service;

import com.xdp.command.DeliveryOrderCommand;
import com.xdp.command.DeliveryOrderItemCommand;
import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.dto.DeliveryOrderDto;
import com.xdp.dto.DeliveryOrderItemDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.DeliveryOrder;
import com.xdp.model.DeliveryOrderItem;
import com.xdp.repository.DeliveryOrderItemRepository;
import com.xdp.repository.DeliveryOrderRepository;
import com.xdp.utils.enums.DeliveryOrderStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class DeliveryOrderService {
    DeliveryOrderRepository deliveryOrderRepository;
    DeliveryOrderItemRepository deliveryOrderItemRepository;

    public String genCode() {
        Year year = Year.now(); // Lấy năm hiện tại (VD: 2025)
        long count = deliveryOrderRepository.count() + 1; // Đếm số đơn đã có, +1 cho đơn sắp tạo

        String newCode;
        boolean codeExists;
        do {
            String formattedNumber = String.format("%04d", count); // Format về 4 chữ số, VD: 1 -> 0001
            newCode = "GR-EP-" + year + "-" + formattedNumber;
            // Kiểm tra xem code này đã tồn tại chưa
            codeExists = deliveryOrderRepository.existsByCode(newCode);

            if (codeExists) {
                count++; // Tăng count để tạo code mới
            }

        } while (codeExists); // Lặp lại cho đến khi tìm được code chưa tồn tại

        return newCode;
    }

    @Transactional
    public Long create(Long cid, String uid, DeliveryOrderCommand command) {
        command.setCode(genCode());
        command.setDeliveryOrderStatus((short) 1);
        DeliveryOrder insert = DeliveryOrder.of(cid, uid, command);
        insert = deliveryOrderRepository.save(insert);
        insertDeliveryOrderItem(cid, uid, insert.getId(), command.getDeliveryOrderItems());
        return insert.getId();
    }

    @Transactional
    public Long update(Long cid, String uid, DeliveryOrderCommand command) {
        DeliveryOrder exits = deliveryOrderRepository.findById(command.getId())
                .orElseThrow(() -> new BusinessException("delivery_order_not_exits"));
        BeanUtils.copyProperties(command, exits, "createdAt", "createdBy");
        exits.setUpdateBy(uid);
        deliveryOrderRepository.save(exits);
        deliveryOrderItemRepository.deleteAllByDeliveryOrderIdAndCompanyId(exits.getId(), cid);
        insertDeliveryOrderItem(cid, uid, exits.getId(), command.getDeliveryOrderItems());
        return exits.getId();
    }

    public void insertDeliveryOrderItem(Long cid, String uid, Long deliveryId, List<DeliveryOrderItemCommand> commands) {
        List<DeliveryOrderItem> orderItemInserts = new ArrayList<DeliveryOrderItem>();
        if (commands != null && !commands.isEmpty()) {
            for (DeliveryOrderItemCommand ele : commands) {
                DeliveryOrderItem orderItemInsert = DeliveryOrderItem.of(cid, uid, ele);
                orderItemInsert.setDeliveryOrderId(deliveryId);
                orderItemInserts.add(orderItemInsert);
            }
            deliveryOrderItemRepository.saveAll(orderItemInserts);
        }
    }

    public Page<DeliveryOrderDto> search(Long cid, DeliveryOrderFilter filter, Pageable pageable) {
        List<DeliveryOrderStatus> deliveryOrderStatuses = (filter.getDeliveryOrderStatuses() == null || filter.getDeliveryOrderStatuses().isEmpty())
                ? null
                : filter.getDeliveryOrderStatuses().stream().map(DeliveryOrderStatus::fromCodeToValue).toList();
        return deliveryOrderRepository.filter(cid, filter, deliveryOrderStatuses, pageable).map(DeliveryOrder::toDto);
    }

    public DeliveryOrderDto getDetail(Long cid, Long deliveryOrderId) {
        DeliveryOrder deliveryOrder = deliveryOrderRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new BusinessException("delivery_order_not_exits"));

        DeliveryOrderDto deliveryOrderDto = DeliveryOrder.toDto(deliveryOrder);

        List<DeliveryOrderItem> itemsByDeliveryOrder = deliveryOrderItemRepository.findByDeliveryOrderId(deliveryOrderId);

        List<DeliveryOrderItemDto> itemsDtoByDeliveryOrder = new ArrayList<>();
        itemsByDeliveryOrder.forEach(ele -> {
            DeliveryOrderItemDto itemDto = DeliveryOrderItem.toDto(ele);
            itemsDtoByDeliveryOrder.add(itemDto);
        });
        deliveryOrderDto.setDeliveryOrderItems(itemsDtoByDeliveryOrder);
        return deliveryOrderDto;
    }
}
