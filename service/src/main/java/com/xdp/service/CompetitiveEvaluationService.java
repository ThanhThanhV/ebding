package com.xdp.service;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.lib.exception.BusinessException;
import com.xdp.model.*;
import com.xdp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompetitiveEvaluationService {

    private final CompetitiveEvaluationRepository repository;
    private final CompetitiveEvaluationItemRepository itemRepository;
    private final CompetitiveEvaluationCriteriaRepository criteriaRepository;
    private final CompetitiveEvaluationResultRepository resultRepository;
    private final CompetitiveEvaluationSelectionRepository selectionRepository;

    public Page<CompetitiveEvaluation> filter(Long cid, String query, String biddingPackageCode, Pageable pageable) {
        String q = (query == null || query.isBlank()) ? null : query.trim().toLowerCase();
        String bp = (biddingPackageCode == null || biddingPackageCode.isBlank()) ? null : biddingPackageCode.trim();
        return repository.filter(cid, q, bp, pageable);
    }

    public CompetitiveEvaluationDto findOne(Long cid, Long id) {
        CompetitiveEvaluation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá id: " + id));
        return toDto(cid, entity);
    }

    @Transactional
    public CompetitiveEvaluationDto create(Long cid, String uid, CompetitiveEvaluationDto dto) {
        if (repository.existsByCodeAndCompanyId(dto.getCode(), cid)) {
            throw new BusinessException("Mã đánh giá đã tồn tại: " + dto.getCode());
        }
        CompetitiveEvaluation entity = CompetitiveEvaluation.builder()
                .companyId(cid)
                .createBy(uid)
                .createDate(new Date())
                .updateBy(uid)
                .modifiedDate(new Date())
                .status(1)
                .code(dto.getCode())
                .name(dto.getName())
                .biddingPackageCode(dto.getBiddingPackageCode())
                .biddingPackageName(dto.getBiddingPackageName())
                .state("INIT")
                .build();
        entity = repository.save(entity);
        saveChildren(cid, uid, entity.getId(), dto);
        return toDto(cid, entity);
    }

    @Transactional
    public CompetitiveEvaluationDto update(Long cid, String uid, Long id, CompetitiveEvaluationDto dto) {
        CompetitiveEvaluation entity = repository.findByIdAndCompanyId(id, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá id: " + id));
        entity.setName(dto.getName());
        entity.setBiddingPackageCode(dto.getBiddingPackageCode());
        entity.setBiddingPackageName(dto.getBiddingPackageName());
        entity.setUpdateBy(uid);
        entity.setModifiedDate(new Date());
        repository.save(entity);

        itemRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        criteriaRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        resultRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        selectionRepository.deleteAllByEvaluationIdAndCompanyId(id, cid);
        saveChildren(cid, uid, id, dto);
        return toDto(cid, entity);
    }

    private void saveChildren(Long cid, String uid, Long evalId, CompetitiveEvaluationDto dto) {
        // priceItems: List<Map> — keys: maHangHoaDichVu, tenHangHoaDichVu, giaDuToanThamChieu, <vendorCode>→price
        if (dto.getPriceItems() != null) {
            List<CompetitiveEvaluationItem> items = new ArrayList<>();
            for (Map<String, Object> row : dto.getPriceItems()) {
                String maHang = (String) row.get("maHangHoaDichVu");
                String tenHang = (String) row.get("tenHangHoaDichVu");
                BigDecimal thamChieu = row.get("giaDuToanThamChieu") != null
                        ? new BigDecimal(row.get("giaDuToanThamChieu").toString()) : null;
                // Các key còn lại là vendorCode
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("maHangHoaDichVu") || e.getKey().equals("tenHangHoaDichVu")
                            || e.getKey().equals("giaDuToanThamChieu")) continue;
                    BigDecimal price = e.getValue() != null ? new BigDecimal(e.getValue().toString()) : null;
                    items.add(CompetitiveEvaluationItem.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).maHangHoaDichVu(maHang).tenHangHoaDichVu(tenHang)
                            .giaDuToanThamChieu(thamChieu).vendorCode(e.getKey()).price(price).build());
                }
            }
            itemRepository.saveAll(items);
        }

        // criteriaResults: List<Map> — keys: loaiTieuChiDanhGia, <vendorCode>→result
        if (dto.getCriteriaResults() != null) {
            List<CompetitiveEvaluationCriteria> criterias = new ArrayList<>();
            for (Map<String, Object> row : dto.getCriteriaResults()) {
                String loai = (String) row.get("loaiTieuChiDanhGia");
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("loaiTieuChiDanhGia")) continue;
                    criterias.add(CompetitiveEvaluationCriteria.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).loaiTieuChiDanhGia(loai)
                            .vendorCode(e.getKey()).result(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            criteriaRepository.saveAll(criterias);
        }

        // evaluationResults: List<Map> — keys: category, <vendorCode>→value
        if (dto.getEvaluationResults() != null) {
            List<CompetitiveEvaluationResult> results = new ArrayList<>();
            for (Map<String, Object> row : dto.getEvaluationResults()) {
                String category = (String) row.get("category");
                for (Map.Entry<String, Object> e : row.entrySet()) {
                    if (e.getKey().equals("category")) continue;
                    results.add(CompetitiveEvaluationResult.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).category(category)
                            .vendorCode(e.getKey()).value(e.getValue() != null ? e.getValue().toString() : null).build());
                }
            }
            resultRepository.saveAll(results);
        }

        // supplierSelectionItems
        if (dto.getSupplierSelectionItems() != null) {
            List<CompetitiveEvaluationSelection> selections = dto.getSupplierSelectionItems().stream()
                    .map(s -> CompetitiveEvaluationSelection.builder()
                            .companyId(cid).createBy(uid).createDate(new Date())
                            .updateBy(uid).modifiedDate(new Date()).status(1)
                            .evaluationId(evalId).maHangHoa(s.getMaHangHoa()).tenHangHoa(s.getTenHangHoa())
                            .soLuong(s.getSoLuong()).nhaCungCap(s.getNhaCungCap()).build())
                    .collect(Collectors.toList());
            selectionRepository.saveAll(selections);
        }
    }

    private CompetitiveEvaluationDto toDto(Long cid, CompetitiveEvaluation entity) {
        List<CompetitiveEvaluationItem> dbItems = itemRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationCriteria> dbCriterias = criteriaRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationResult> dbResults = resultRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);
        List<CompetitiveEvaluationSelection> dbSelections = selectionRepository.findAllByEvaluationIdAndCompanyId(entity.getId(), cid);

        // Collect unique vendors from items
        Set<String> vendorCodes = dbItems.stream().map(CompetitiveEvaluationItem::getVendorCode).collect(Collectors.toCollection(LinkedHashSet::new));
        List<CompetitiveEvaluationDto.VendorRef> vendors = vendorCodes.stream()
                .map(vc -> new CompetitiveEvaluationDto.VendorRef(vc, vc))
                .collect(Collectors.toList());

        // Build priceItems: group by mã hàng
        Map<String, Map<String, Object>> priceMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationItem item : dbItems) {
            priceMap.computeIfAbsent(item.getMaHangHoaDichVu(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("maHangHoaDichVu", item.getMaHangHoaDichVu());
                row.put("tenHangHoaDichVu", item.getTenHangHoaDichVu());
                row.put("giaDuToanThamChieu", item.getGiaDuToanThamChieu());
                return row;
            }).put(item.getVendorCode(), item.getPrice());
        }

        // Build criteriaResults: group by loai
        Map<String, Map<String, Object>> criteriaMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationCriteria c : dbCriterias) {
            criteriaMap.computeIfAbsent(c.getLoaiTieuChiDanhGia(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("loaiTieuChiDanhGia", c.getLoaiTieuChiDanhGia());
                return row;
            }).put(c.getVendorCode(), c.getResult());
        }

        // Build evaluationResults: group by category
        Map<String, Map<String, Object>> resultMap = new LinkedHashMap<>();
        for (CompetitiveEvaluationResult r : dbResults) {
            resultMap.computeIfAbsent(r.getCategory(), k -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("category", r.getCategory());
                return row;
            }).put(r.getVendorCode(), r.getValue());
        }

        List<CompetitiveEvaluationDto.SelectionItem> selections = dbSelections.stream()
                .map(s -> new CompetitiveEvaluationDto.SelectionItem(s.getMaHangHoa(), s.getTenHangHoa(), s.getSoLuong(), s.getNhaCungCap()))
                .collect(Collectors.toList());

        return CompetitiveEvaluationDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .biddingPackageCode(entity.getBiddingPackageCode())
                .biddingPackageName(entity.getBiddingPackageName())
                .state(entity.getState())
                .vendors(vendors)
                .priceItems(new ArrayList<>(priceMap.values()))
                .criteriaResults(new ArrayList<>(criteriaMap.values()))
                .evaluationResults(new ArrayList<>(resultMap.values()))
                .supplierSelectionItems(selections)
                .build();
    }
}
