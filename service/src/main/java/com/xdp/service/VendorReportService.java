package com.xdp.service;

import com.xdp.dto.BusinessSectorDto;
import com.xdp.dto.VendorDto;
import com.xdp.dto.VendorRatingDto;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.utils.DateTimeUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorReportService {
    private final CallMdService mdService;

    public VendorDto findOne(Long cid, String uid, String id) {
        Map<String, VendorDto> mapVendorDto = mdService.getAllVendor(cid).stream()
                .collect(Collectors.toMap(VendorDto::getId, v -> v));

        return mapVendorDto.get(id);
    }

    public Page<VendorDto> filter(Long cid, String uid, Map<String, Object> search, Pageable pageable) {

        List<VendorDto> listVendorDto = mdService.getAllVendor(cid);

        String query = (search.get("query") == null) ? null : (String) search.get("query");
        Integer status = (search.get("status") == null) ? Integer.valueOf(-1) : (Integer) search.get("status");
        Boolean isBlacklisted = (search.get("isBlacklisted") == null) ? null : (Boolean) search.get("isBlacklisted");
        Long vendorRatingId = (search.get("vendorRatingId") == null) ? null : (Long) search.get("vendorRatingId");
        List<Long> businessArea = (search.get("businessArea") == null) ? null : (List<Long>) search.get("businessArea");
        Boolean isInternal = (search.get("isInternal") == null) ? null : (Boolean) search.get("isInternal");

        if(status.equals(0)) {
            status = Integer.valueOf(2);
        }
        Integer finalStatus = status;
//        List<VendorDto> filteredList = listVendorDto.stream()
//                .filter(v ->
//                        (query != null && (v.getFormalName().contains(query) ||
//                        v.getCode().contains(query) || v.getTaxIdentificationNumber().contains(query))) ||
//                        (finalStatus != null && (finalStatus.equals(-1) || v.getStatus().equals(finalStatus))) &&
//                        (isBlacklisted != null && v.getIsBlacklisted() != null && v.getIsBlacklisted().equals(isBlacklisted)) &&
//                        (vendorRatingId != null && v.getVendorRatingId().equals(vendorRatingId)) &&
//                        (businessArea != null && v.getBusinessArea().stream().anyMatch(businessArea::contains)) &&
//                        (isInternal != null && v.getIsInternal() != null && v.getIsInternal().equals(isInternal))
//                )
//                .collect(Collectors.toList());
        List<VendorDto> filteredList = listVendorDto.stream()
                .filter(v -> {
                    boolean matches = true;

                    if (query != null && !query.isBlank()) {
                        matches &= v.getFormalName().contains(query) ||
                                v.getCode().contains(query) ||
                                v.getTaxIdentificationNumber().contains(query);
                    }

                    if (finalStatus != null) {
                        matches &= finalStatus.equals(-1) || v.getStatus().equals(finalStatus);
                    }

                    if (isBlacklisted != null) {
                        matches &= v.getIsBlacklisted() != null && v.getIsBlacklisted().equals(isBlacklisted);
                    }

                    if (vendorRatingId != null) {
                        matches &= v.getVendorRatingId() != null && v.getVendorRatingId().equals(vendorRatingId);
                    }

                    if (businessArea != null) {
                        matches &= v.getBusinessArea() != null && v.getBusinessArea().stream().anyMatch(businessArea::contains);
                    }

                    if (isInternal != null) {
                        matches &= v.getIsInternal() != null && v.getIsInternal().equals(isInternal);
                    }

                    return matches;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(filteredList, pageable, filteredList.size());
    }

    public ResponseEntity<?> exportData(Long cid, String uid, Map<String, Object> search, MultipartFile file) throws Exception {
        Pageable pageable = Pageable.unpaged();

        List<VendorDto> data = filter(cid, uid, search, pageable).getContent();

        Map<String, Object> listDataFieldsTemplate = new LinkedHashMap<>();

        Map<Long, Object> mapBussinessSector = mdService.getAllBusinessSector(cid, uid).stream()
                .collect(Collectors.toMap(BusinessSectorDto::getId, b -> b));

        Map<Long, Object> mapVendorRating = mdService.getAllVendorRating(cid, uid).stream()
                .collect(Collectors.toMap(VendorRatingDto::getId, v -> v));

        AtomicInteger rowIndex = new AtomicInteger(1);

        AtomicReference<Double> lengthFormalName = new AtomicReference<>(com.xdp.document.utils.Constants.DEFAULT_COLUMN_WIDTH);
        AtomicReference<Double> lengthShortName = new AtomicReference<>(com.xdp.document.utils.Constants.DEFAULT_COLUMN_WIDTH);
        AtomicReference<Double> lengthEmail = new AtomicReference<>(com.xdp.document.utils.Constants.DEFAULT_COLUMN_WIDTH);
        AtomicReference<Double> lengthBusinessAreas = new AtomicReference<>(com.xdp.document.utils.Constants.DEFAULT_COLUMN_WIDTH);

        List<ExcelRow> listRow = data.stream()
                .map(dto -> {
                    Map<String, Object> rowData = new LinkedHashMap<>();

                    rowData.put("stt", rowIndex.getAndIncrement());
                    rowData.put("vendor-code", dto.getCode());
                    rowData.put("vendor-formal-name", dto.getFormalName());
                    lengthFormalName.updateAndGet(n -> Math.max(n, dto.getFormalName().length()));

                    String shortName = (dto.getShortName() == null) ? "" : dto.getShortName();
                    rowData.put("vendor-short-name", shortName);
                    lengthShortName.updateAndGet(n -> Math.max(n, shortName.length()));

                    rowData.put("vendor-tax-identification-number", dto.getTaxIdentificationNumber());

                    String phoneNumber = (dto.getPhoneNumber() == null) ? "" : dto.getPhoneNumber();
                    rowData.put("vendor-phone-number", phoneNumber);

                    String email = (dto.getEmail() == null) ? "" : dto.getEmail();
                    rowData.put("vendor-email", email);
                    lengthEmail.updateAndGet(n -> Math.max(n, email.length()));

                    String address = (dto.getAddress() == null) ? "" : dto.getAddress();
                    rowData.put("vendor-address", address);

                    StringBuilder sb = new StringBuilder();
                    List<Long> ids = dto.getBusinessArea();
                    if(ids != null) {
                        for(Long id : ids) {
//                            sb.append(mapBussinessSector.get(id)).append(", ");
                            BusinessSectorDto b = (BusinessSectorDto) mapBussinessSector.get(id);
                            if(b != null) {
                                sb.append(b.getCode() == null ? "" : b.getCode()).append(" - ").append(b.getName() == null ? "" : b.getName()).append(", ");
                            }
                        }
                        if (!sb.isEmpty()) {
                            sb.delete(sb.length() - 2, sb.length());
                        }
                    }

                    rowData.put("vendor-business-areas", sb.toString());
                    lengthBusinessAreas.updateAndGet(n -> Math.max(n, sb.length()));

                    String legalRepresentative = (dto.getLegalRepresentative() == null) ? "" : dto.getLegalRepresentative();
                    rowData.put("vendor-legal-representative", legalRepresentative);

                    String position = (dto.getPosition() == null) ? "" : dto.getPosition();
                    rowData.put("vendor-position", dto.getPosition());

                    StringBuilder vendorRating = new StringBuilder();
                    if(dto.getVendorRatingId() != null) {
                        VendorRatingDto v = (VendorRatingDto) mapVendorRating.get(dto.getVendorRatingId());
                        if (v != null) {
                            vendorRating.append(v.getCode() == null ? "" : v.getCode()).append(" - ").append(v.getName() == null ? "" : v.getName());
                        } else {
                            vendorRating.append("");
                        }
                    } else {
                        vendorRating.append("");
                    }
                    rowData.put("vendor-rating", vendorRating.toString());
                    rowData.put("status", (dto.getStatus() == Constants.ENTITY_ACTIVE) ? Constants.getLocalisedText("active") : Constants.getLocalisedText("in-active"));

                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);

                    return excelRow;
                }).toList();


        // Style Width Header
        Map<String, Object> styleWidthRow = new LinkedHashMap<>();
        lengthFormalName.set(lengthFormalName.get() / 2);
        styleWidthRow.put("vendor-formal-name", lengthFormalName.get());

        styleWidthRow.put("vendor-short-name", lengthShortName.get());
        styleWidthRow.put("vendor-email", lengthEmail.get());

        lengthBusinessAreas.set(lengthBusinessAreas.get() / 2);
        if(lengthBusinessAreas.get() > 255) {
            lengthBusinessAreas.set(lengthBusinessAreas.get() / 4);
        }
        styleWidthRow.put("vendor-address", lengthBusinessAreas.get());
        styleWidthRow.put("vendor-business-areas", lengthBusinessAreas.get());

        List<ExcelHeader> listHeader = renderVendorExport(styleWidthRow);


        listDataFieldsTemplate.put("reportName", Constants.getLocalisedText("vendor-rp"));
        listDataFieldsTemplate.put("createDate", DateTimeUtils.getDateTimeNow());

        return ExcelUtils.processExportData(file, listDataFieldsTemplate, listHeader, listRow, (String) search.get("type"));
    }

    public List<ExcelHeader> renderVendorExport(Map<String, Object> styleWidthRow) {

        Map<String, ExcelHeaderDTO> listHeader = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put(com.xdp.document.utils.Constants.ALIGN_KEY, com.xdp.document.utils.Constants.ALIGN_CENTER_KEY);
        styleAlignCenter.put("widthRow", styleWidthRow);

        Map<String, Object> styleAlignLeft = new HashMap<>();
        styleAlignLeft.put(com.xdp.document.utils.Constants.ALIGN_KEY, com.xdp.document.utils.Constants.ALIGN_LEFT_KEY);
        styleAlignLeft.put("widthRow", styleWidthRow);

        listHeader.put("stt", new ExcelHeaderDTO(Constants.getLocalisedText("stt"), styleAlignCenter));
        listHeader.put("vendor-code", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-code"), styleAlignLeft));
        listHeader.put("vendor-formal-name", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-formal-name"), styleAlignLeft));
        listHeader.put("vendor-short-name", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-short-name"), styleAlignLeft));
        listHeader.put("vendor-tax-identification-number", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-tax-identification-number"), styleAlignLeft));
        listHeader.put("vendor-phone-number", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-phone-number"), styleAlignLeft));
        listHeader.put("vendor-email", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-email"), styleAlignLeft));
        listHeader.put("vendor-address", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-address"), styleAlignLeft));
        listHeader.put("vendor-business-areas", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-business-areas"), styleAlignLeft));
        listHeader.put("vendor-legal-representative", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-legal-representative"), styleAlignLeft));
        listHeader.put("vendor-position", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-position"), styleAlignLeft));
        listHeader.put("vendor-rating", new ExcelHeaderDTO(Constants.getLocalisedText("vendor-supplier-type"), styleAlignLeft));
        listHeader.put("status", new ExcelHeaderDTO( Constants.getLocalisedText("status"), styleAlignCenter));

        return ExcelUtils.convertToHeaders(listHeader);
    }

}