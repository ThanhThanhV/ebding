package com.xdp.service;

import com.xdp.dto.VendorRatingDto;
import com.xdp.dto.externalapi.ProjectDto;
import com.xdp.dto.report_dto.contractor.VendorReportFilter;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.ProcurementRequest;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.ProcurementRequestRepo;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    final BiddingPackageVendorRepository vendorRepository;
    final ProcurementRequestRepo procurementRequestRepo;
    final MdService mdService;
    final CallMdService callMdService;

    /**
     * Báo cáo nhà thầu
     */
    public List<BiddingPackageVendor> getVendorReport(VendorReportFilter filter) {
        return vendorRepository.getVendorReport(filter);
    }

    public ResponseEntity<?> exportVendorReport(Long cid, String uid, VendorReportFilter filter) throws Exception {
        ProcurementRequest exist = procurementRequestRepo.findByPrCode(filter.getDivisionRefNos()).orElseThrow(() -> new BusinessException("procurement-request-not-found"));
        List<ProjectDto> projects = mdService.getAllProject(cid);
        List<VendorRatingDto> vendorRatings = callMdService.getAllVendorRating(cid, uid);

        Map<Long, ProjectDto> projectMap = projects.stream()
                .collect(Collectors.toMap(ProjectDto::getId, project -> project));

        Map<Long, VendorRatingDto> ratingMap = vendorRatings.stream()
                .collect(Collectors.toMap(VendorRatingDto::getId, Function.identity()));

        List<BiddingPackageVendor> vendors = vendorRepository.getVendorReport(filter);
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("export_/exportVendor.xlsx");
        if (inputStream == null) {
            throw new FileNotFoundException("File not found: print_/exportVendor.xlsx");
        }
        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = vendors
                .stream()
                .map(dto -> {
                    //Truyền data vào từng dòng
                    Map<String, Object> rowData = new LinkedHashMap<>();
                    rowData.put("stt", rowIndex.getAndIncrement());
                    rowData.put("name", dto.getFormalName());
                    rowData.put("address", dto.getAddress());
                    rowData.put("representative", dto.getRepresentative());
                    rowData.put("phoneNumber", dto.getPhoneNumber());
                    rowData.put("email", dto.getEmail());
                    rowData.put("rating", ratingMap.get(dto.getVendorRatingId()).getCode() == null ? "" : ratingMap.get(dto.getVendorRatingId()).getCode());
                    rowData.put("selectionReason", dto.getSelectionReason());
                    ExcelRow excelRow = new ExcelRow();
                    excelRow.setData(rowData);
                    return excelRow;
                })
                .collect(Collectors.toList());
        Map<String, Object> rowData = new LinkedHashMap<>();

        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);

        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetail();

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();
        listDataFieldsTemplate.put("projectName", projectMap.get(exist.getProjectId()) == null ? "" : projectMap.get(exist.getProjectId()).getName());
        listDataFieldsTemplate.put("phase", exist.getPhase());
        listDataFieldsTemplate.put("product", exist.getProduct());
        listDataFieldsTemplate.put("projectCategory", exist.getProjectCategory());
        listDataFieldsTemplate.put("goodsAndServices", "");

        return ExcelUtils.processExportData(inputStream, listDataFieldsTemplate, excelHeaders, excelRows, filter.getType());
    }

    protected List<ExcelHeader> renderExcelHeaderReportDetail() {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");

        renderHeaderExcel.put("stt", new ExcelHeaderDTO("STT", styleAlignCenter));
        renderHeaderExcel.put("name", new ExcelHeaderDTO("Tên nhà thầu", styleAlignCenter));
        renderHeaderExcel.put("address", new ExcelHeaderDTO("Điạ chỉ", styleAlignCenter));
        renderHeaderExcel.put("representative", new ExcelHeaderDTO("Người liên hệ", styleAlignCenter));
        renderHeaderExcel.put("role", new ExcelHeaderDTO("Chức vụ", styleAlignCenter));
        renderHeaderExcel.put("phoneNumber", new ExcelHeaderDTO("Số điện thoại", styleAlignCenter));
        renderHeaderExcel.put("email", new ExcelHeaderDTO("Email", styleAlignCenter));
        renderHeaderExcel.put("rating", new ExcelHeaderDTO("Đánh giá", styleAlignCenter));
        renderHeaderExcel.put("selectionReason", new ExcelHeaderDTO("Lí do lựa chọn thầu", styleAlignCenter));

        return ExcelUtils.convertToHeaders(renderHeaderExcel);
    }
}
