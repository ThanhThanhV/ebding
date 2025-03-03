package com.xdp.service;

import com.xdp.command.PriceBankCreateCommand;
import com.xdp.command.PriceBankUpdateCommand;
import com.xdp.dto.PriceBankDto;
import com.xdp.dto.PriceBankFilterDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.PriceBank;
import com.xdp.repository.PriceBankRepository;
import com.xdp.utils.PageableUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceBankService {

    private final PriceBankRepository priceBankRepository;

    /**
     * Tìm kiếm trong ngân hàng giá với các điều kiện
     */
    public Page<PriceBankDto> search(Long companyId, PriceBankFilterDto filter, Pageable pageable) {
        Pageable adjustedPageable = pageable;
        if (filter.getSortType() != null) {
            switch (filter.getSortType()) {
                case 1: // Đơn giá giảm dần
                    adjustedPageable = PageableUtil.withSort(pageable, "unitPrice,desc", "createDate,desc");
                    break;
                case 2: // Đơn giá tăng dần
                    adjustedPageable = PageableUtil.withSort(pageable, "unitPrice,asc", "createDate,desc");
                    break;
                case 3: // Mốc thời gian giảm dần
                    adjustedPageable = PageableUtil.withSort(pageable, "effectiveDate,desc", "createDate,desc");
                    break;
                case 4: // Mốc thời gian tăng dần
                    adjustedPageable = PageableUtil.withSort(pageable, "effectiveDate,asc", "createDate,desc");
                    break;
                default:
                    // Giữ nguyên pageable
                    break;
            }
        }

        // Xử lý các tham số filter
        List<Integer> priceSources = filter.getPriceSources();
        List<Long> vendorIds = filter.getVendorIds();
        List<Long> itemIds = filter.getItemIds();
        List<Long> currencyIds = filter.getCurrencyIds();

        if (priceSources != null && priceSources.isEmpty()) {
            priceSources = null;
        }
        if (vendorIds != null && vendorIds.isEmpty()) {
            vendorIds = null;
        }
        if (itemIds != null && itemIds.isEmpty()) {
            itemIds = null;
        }
        if (currencyIds != null && currencyIds.isEmpty()) {
            currencyIds = null;
        }

        Date fromDate = filter.getFromDate();
        Date toDate = filter.getToDate();

        Page<PriceBank> priceBanks = priceBankRepository.search(
                companyId,
                priceSources,
                vendorIds,
                itemIds,
                currencyIds,
                fromDate,
                toDate,
                adjustedPageable);

        return priceBanks.map(this::convertToDto);
    }

    /**
     * Lấy thông tin chi tiết
     */
    public PriceBankDto getById(Long companyId, Long id) {
        PriceBank priceBank = priceBankRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + id));

        if (!priceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + id);
        }

        return convertToDto(priceBank);
    }

    /**
     * Tạo mới
     */
    @Transactional
    public PriceBankDto create(Long companyId, String userId, PriceBankCreateCommand command) {
        log.info("Tạo mới ngân hàng giá với nguồn giá: {}, hàng hóa: {}", command.getPriceSource(), command.getItemId());


        // Tạo entity từ command
        PriceBank priceBank = PriceBank.builder()
                .companyId(companyId)
                .createBy(userId)
                .createDate(new Date())
                .status(1)
                .priceSource(command.getPriceSource())
                .vendorId(command.getVendorId())
                .itemId(command.getItemId())
                .unitId(command.getUnitId())
                .unitPrice(command.getUnitPrice())
                .currencyId(command.getCurrencyId())
                .taxRate(command.getTaxRate())
                .biddingPackageId(command.getBiddingPackageId())
                .contractId(command.getContractId())
                .effectiveDate(command.getEffectiveDate())
                .notes(command.getNotes())
                .isActive(command.getIsActive() != null ? command.getIsActive() : true)
                .build();

        // Lưu vào database
        PriceBank savedPriceBank = priceBankRepository.save(priceBank);
        log.info("Đã tạo mới ngân hàng giá với ID: {}", savedPriceBank.getId());

        return convertToDto(savedPriceBank);
    }

    /**
     * Cập nhật
     */
    @Transactional
    public PriceBankDto update(Long companyId, String userId, PriceBankUpdateCommand command) {
        log.info("Cập nhật ngân hàng giá với ID: {}", command.getId());



        // Kiểm tra tồn tại
        PriceBank existingPriceBank = priceBankRepository.findById(command.getId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId()));

        if (!existingPriceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + command.getId());
        }

        // Cập nhật lại các thông tin
        existingPriceBank.setPriceSource(command.getPriceSource());
        existingPriceBank.setVendorId(command.getVendorId());
        existingPriceBank.setItemId(command.getItemId());
        existingPriceBank.setUnitId(command.getUnitId());
        existingPriceBank.setUnitPrice(command.getUnitPrice());
        existingPriceBank.setCurrencyId(command.getCurrencyId());
        existingPriceBank.setTaxRate(command.getTaxRate());
        existingPriceBank.setBiddingPackageId(command.getBiddingPackageId());
        existingPriceBank.setContractId(command.getContractId());
        existingPriceBank.setEffectiveDate(command.getEffectiveDate());
        existingPriceBank.setNotes(command.getNotes());
        existingPriceBank.setIsActive(command.getIsActive());
        existingPriceBank.setUpdateBy(userId);
        existingPriceBank.setModifiedDate(new Date());

        // Lưu vào database
        PriceBank savedPriceBank = priceBankRepository.save(existingPriceBank);
        log.info("Đã cập nhật ngân hàng giá với ID: {}", savedPriceBank.getId());

        return convertToDto(savedPriceBank);
    }

    /**
     * Xóa
     */
    @Transactional
    public void delete(Long companyId, Long id) {
        PriceBank priceBank = priceBankRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thông tin giá với ID: " + id));

        if (!priceBank.getCompanyId().equals(companyId)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + id);
        }

        priceBank.setStatus(0); // Soft delete
        priceBankRepository.save(priceBank);
        log.info("Đã xóa ngân hàng giá với ID: {}", id);
    }

    /**
     * Lấy lịch sử giá của một mặt hàng
     */
    public List<PriceBankDto> getPriceHistoryByItem(Long companyId, Long itemId) {
        List<PriceBank> priceBanks = priceBankRepository
                .findByItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(itemId, 1, companyId);

        return priceBanks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Lấy lịch sử giá của một mặt hàng từ một nhà cung cấp cụ thể
     */
    public List<PriceBankDto> getPriceHistoryByVendorAndItem(Long companyId, Long vendorId, Long itemId) {
        List<PriceBank> priceBanks = priceBankRepository
                .findByVendorIdAndItemIdAndStatusAndCompanyIdOrderByEffectiveDateDesc(vendorId, itemId, 1, companyId);

        return priceBanks.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Chuyển đổi từ Entity sang DTO
     */
    private PriceBankDto convertToDto(PriceBank priceBank) {
        if (priceBank == null) {
            return null;
        }

        PriceBankDto dto = new PriceBankDto();
        dto.setId(priceBank.getId());
        dto.setCompanyId(priceBank.getCompanyId());
        dto.setStatus(priceBank.getStatus());
        dto.setCreateBy(priceBank.getCreateBy());
        dto.setCreateDate(priceBank.getCreateDate());
        dto.setUpdateBy(priceBank.getUpdateBy());
        dto.setModifiedDate(priceBank.getModifiedDate());
        dto.setVersion(priceBank.getVersion());

        dto.setPriceSource(priceBank.getPriceSource());
        dto.setVendorId(priceBank.getVendorId());
        dto.setItemId(priceBank.getItemId());
        dto.setUnitId(priceBank.getUnitId());
        dto.setUnitPrice(priceBank.getUnitPrice());
        dto.setCurrencyId(priceBank.getCurrencyId());
        dto.setTaxRate(priceBank.getTaxRate());
        dto.setBiddingPackageId(priceBank.getBiddingPackageId());
        dto.setContractId(priceBank.getContractId());
        dto.setEffectiveDate(priceBank.getEffectiveDate());
        dto.setNotes(priceBank.getNotes());
        dto.setIsActive(priceBank.getIsActive());


        return dto;
    }


}