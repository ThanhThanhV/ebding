package com.xdp.service;

import com.xdp.dto.InvoiceDto;
import com.xdp.dto.PaymentInforDto;
import com.xdp.dto.PaymentInforSearchDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackage;
import com.xdp.model.Invoice;
import com.xdp.model.PaymentInfor;
import com.xdp.model.PurchaseOrder;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.InvoiceRepository;
import com.xdp.repository.PaymentInfoRepository;
import com.xdp.repository.PurchaseOrderRepository;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PaymentInforService {

    private final PaymentInfoRepository paymentInfoRepository;
    private final InvoiceRepository invoiceRepository;
    private final PermissionService permissionService;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final BiddingPackageRepository biddingPackageRepository;

    public PaymentInforDto create(PaymentInforDto payload, String userId, Long companyId) throws Exception {

        boolean exists = paymentInfoRepository.existsByPaymentInfoCodeAndCompanyId(payload.getPaymentInfoCode(), companyId);
        if (exists) {
            throw new Exception("Mã thanh toán đã tồn tại");
        }
//        boolean vendorExists = paymentInfoRepository.existsByVendorIdAndCompanyId(payload.getVendorId(), companyId);
//        if (vendorExists) {
//            throw new Exception("Vendor id already exists: " + payload.getVendorId());
//        }
        var paymentInfo = new PaymentInfor();
        paymentInfo = MapperUtils.map(payload, paymentInfo);
        paymentInfo.setStatus(Constants.ENTITY_ACTIVE);
        paymentInfo.setCreateBy(userId);
        paymentInfo.setCompanyId(companyId);
        paymentInfo.setUpdateBy(userId);
        var entity = paymentInfoRepository.save(paymentInfo);

        //update Invoice
        var listInvoiceDto = payload.getInvoiceDtoList();
        List<Invoice> listInvoice = new ArrayList<>();
        listInvoiceDto.forEach(item -> {
                var prItem = invoiceRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Invoice Item not found with id: " + item.getId())
                );
                MapperUtils.mapIgnoreNull(item, prItem);
                prItem.setPaymentInforId(entity.getId());
                prItem.setUpdateBy(userId);
                listInvoice.add(prItem);
        });
        var listInvoiceSave = invoiceRepository.saveAll(listInvoice);


        return entity.toDto(entity,listInvoiceDto);
    }

    public PaymentInforDto getDetail(Long id, Long companyId, String uid) {
        PaymentInfor entity = paymentInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("payment infor not found with id: " + id));
        PermissionResultDto perm = permissionService.checkPermission(companyId, uid, PaymentInfor.class.getSimpleName());
        List<String> listBiddingPackage = Collections.emptyList();
        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()){
            listBiddingPackage = biddingPackageRepository.findIdsByCodesAndStateAndCompanyId(companyId, perm.getBiddingPackages(),"APPROVED");
        }
        List<String> purchaseOrderList = Collections.emptyList();
        if (listBiddingPackage != null && !listBiddingPackage.isEmpty()) {
            purchaseOrderList  = purchaseOrderRepository.findPurchaseOrderCodesByCompanyIdAndIdAndReferenceItemIds(
                    companyId,
                    entity.getId(),
                    listBiddingPackage
            );
        }
        List<Invoice>  listInvoice  = invoiceRepository.findAllByCompanyIdAndPaymentInforId( companyId, entity.getId(), "APPROVED", perm.getAllowItems(), perm.getFull(), perm.getFollow(), purchaseOrderList );

//        List<String> purchaseOrderList = purchaseOrderRepository.findPurchaseOrderCodesByCompanyIdAndIdAndReferenceItemIds(companyId,entity.getId(),  listBiddingPackage );
//        List<Invoice> listInvoice = invoiceRepository.findAllByPaymentInforId(entity.getId());
        List<InvoiceDto> listInvoiceDto = listInvoice.stream()
                .map(invoice -> invoice.toDto(invoice, null))  // Chuyển đổi từ Invoice sang InvoiceDto
                .collect(Collectors.toList());
        return entity.toDto(entity,listInvoiceDto);
    }

    public String update(PaymentInforDto payload, String userId, Long companyId) {
        var paymentInfor = paymentInfoRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("Invoice not found with id: " + payload.getId())
        );
        if (payload.getPaymentInfoCode() != null) {
            boolean exists = paymentInfoRepository.existsByPaymentInfoCodeAndIdNot(
                    payload.getPaymentInfoCode(), payload.getId());
            if (exists) {
                throw new RuntimeException("Invoice code already exists: " + payload.getPaymentInfoCode());
            }
        }

        MapperUtils.mapIgnoreNull(payload , paymentInfor);
        paymentInfor.setUpdateBy(userId);

        paymentInfoRepository.save(paymentInfor);

        var invoiceList = payload.getInvoiceDtoList();
        List<Invoice> listInvoice = new ArrayList<>();

        invoiceList.forEach(item -> {
            var iItem = invoiceRepository.findById(item.getId()).orElseThrow(
                    () -> new RuntimeException("Invoice not found with id: " + item.getId())
            );
            MapperUtils.mapIgnoreNull(item, iItem);
            iItem.setUpdateBy(userId);
            listInvoice.add(iItem);
        });
        invoiceRepository.saveAll(listInvoice);
        return "Success";
    }

    public String delete(Long id ) {
        var pi = paymentInfoRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Payment infor not found with id: " + id)
        );
        pi.setStatus(Constants.ENTITY_INACTIVE);
        paymentInfoRepository.save(pi);

        return "Success";
    }

    public Page search(PaymentInforSearchDto searchDto, Long cid , String uid, Pageable pageable) {
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();
        var vendorId = !searchDto.getVendorId().isEmpty() ? searchDto.getVendorId() : null;
        var createdByIds = !searchDto.getCreatedByIds().isEmpty() ? searchDto.getCreatedByIds() : null;
        var orderType = !searchDto.getOrderType().isEmpty() ? searchDto.getOrderType() : null;
        PermissionResultDto perm = permissionService.checkPermission(cid, uid, PaymentInfor.class.getSimpleName());
        List<String> invoiceCodes = Collections.emptyList();

        if (perm.getBiddingPackages() != null && !perm.getBiddingPackages().isEmpty()) {
            invoiceCodes = invoiceRepository.findInvoiceCodesByBiddingPackageCodes(cid, perm.getBiddingPackages());
        }

        if (invoiceCodes == null) {
            invoiceCodes = Collections.emptyList();
        }
        List<PaymentInfor> list = paymentInfoRepository.search(cid ,
                search ,
                vendorId,
                createdByIds,
                orderType,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(), invoiceCodes);
        List<PaymentInforDto> listDto = new ArrayList<>();
        for(PaymentInfor paymentInfor : list){

//            List<Invoice> listInvoice = invoiceRepository.findAllByPaymentInforId(paymentInfor.getId());
            List<Invoice> listInvoice = invoiceRepository.findAllByPaymentInforIdAndState(paymentInfor.getId(), "APPROVED");
            List<InvoiceDto> listInvoiceDto = listInvoice.stream()
                    .map(invoice -> invoice.toDto(invoice, null))  // Chuyển đổi từ Invoice sang InvoiceDto
                    .collect(Collectors.toList());

            listDto.add(paymentInfor.toDto(paymentInfor,listInvoiceDto));
        }

        return new PageImpl<>(listDto, pageable, Long.valueOf(1));
    }

    public List<PaymentInfor> getAll(Long cid) {
        return paymentInfoRepository.findAllByCompanyId(cid);
    }
}
