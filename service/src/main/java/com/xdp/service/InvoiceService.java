package com.xdp.service;

import com.xdp.dto.InvoiceDto;
import com.xdp.dto.InvoiceItemDto;
import com.xdp.dto.InvoiceSearchDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Invoice;
import com.xdp.model.InvoiceItem;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.repository.InvoiceItemRepository;
import com.xdp.repository.InvoiceRepository;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    public InvoiceDto create(InvoiceDto payload, String userId, Long companyId) throws Exception {

        boolean exists = invoiceRepository.existsByInvoiceCodeAndCompanyId(payload.getInvoiceCode(), companyId);
        if (exists) {
            throw new Exception("Invoice Code already exists");
        }
        var invoice = new Invoice();
        invoice = MapperUtils.map(payload, invoice);
        invoice.setStatus(Constants.ENTITY_ACTIVE);
        invoice.setCreateBy(userId);
        invoice.setCompanyId(companyId);
        invoice.setUpdateBy(userId);
        var entity = invoiceRepository.save(invoice);

        var invoiceItemDtoList = payload.getInvoiceItemListDto();
        List<InvoiceItem> listInvoiceItem = new ArrayList<>();

        invoiceItemDtoList.forEach(item -> {
            var invoiceItem = new InvoiceItem();
            MapperUtils.map(item, invoiceItem);

            invoiceItem.setInvoiceId(entity.getId());
            invoiceItem.setCreateBy(userId);
            invoiceItem.setUpdateBy(userId);
            invoiceItem.setCompanyId(companyId);
            invoiceItem.setStatus(Constants.ENTITY_ACTIVE);
            listInvoiceItem.add(invoiceItem);
        });

        invoiceItemRepository.saveAll(listInvoiceItem);

        return entity.toDto(entity,listInvoiceItem);
    }

    public InvoiceDto getDetail(Long id, Long companyId) {
        Invoice entity = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));

        List<InvoiceItem> listItem = invoiceItemRepository.findAllByInvoiceId(entity.getId());
        return entity.toDto(entity,listItem);
    }

    public String update(InvoiceDto payload, String userId, Long companyId) {
        var invoice = invoiceRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Invoice not found with id: " + payload.getId())
        );
        MapperUtils.mapIgnoreNull(payload , invoice);
        invoice.setUpdateBy(userId);

        invoiceRepository.save(invoice);

        var listItemOld = invoiceItemRepository.findAllByInvoiceId(invoice.getId());
        var listInvoiceItem = payload.getInvoiceItemListDto();

        List<InvoiceItem> listItemNew = new ArrayList<>();

        listItemOld.forEach(item -> {
            var found = listInvoiceItem.stream().anyMatch(i -> i.getId().equals(item.getId()));
            if(!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                invoiceItemRepository.save(item);
            }
        });

        listInvoiceItem.forEach(item -> {
            if(item.getId() == null) {
                item.setInvoiceId(invoice.getId());
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else {
                var iItem = invoiceItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Invoice Item not found with id: " + item.getId())
                );
                iItem.setInvoiceItemName(item.getInvoiceItemName());
                iItem.setUnitOfMeasurement(item.getUnitOfMeasurement());
                iItem.setQuantity(item.getQuantity());
                iItem.setItemPrice(item.getItemPrice());
                iItem.setTaxPercent(item.getTaxPercent());
                iItem.setTotalAmount(item.getTotalAmount());
                iItem.setUpdateBy(userId);
                invoiceItemRepository.save(iItem);
            }
        });

        invoiceItemRepository.saveAll(listItemNew);
        return "Success";

    }

    public String delete(Long id ) {
        var pr = invoiceRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        pr.setStatus(Constants.ENTITY_INACTIVE);
        invoiceRepository.save(pr);

        var listItem = invoiceItemRepository.findAllByInvoiceId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
            invoiceItemRepository.save(item);
        });

        return "Success";
    }

    public Page<Invoice> search(InvoiceSearchDto searchDto, Long cid , Pageable pageable) {
//        var planCode = searchDto.getPlanCode() == null ? "#" : searchDto.getPlanCode();
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();

        return invoiceRepository.search(cid ,
                search ,
                pageable
        );
    }

    public List<Invoice> getAll(Long cid) {
        return invoiceRepository.findAllByCompanyId(cid);
    }

    public List<Invoice> findAllByVendorId(String vendorId, Long companyId){
        return invoiceRepository.findAllByVendorIdAndCompanyId(vendorId,companyId);
    }
}
