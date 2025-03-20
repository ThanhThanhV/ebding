package com.xdp.service;

import com.xdp.dto.PriceStandardDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.PriceBank;
import com.xdp.model.PriceSource;
import com.xdp.model.PriceStandard;
import com.xdp.model.PriceStandardDetail;
import com.xdp.repository.PriceBankRepository;
import com.xdp.repository.PriceSourceRepository;
import com.xdp.repository.PriceStandardDetailRepository;
import com.xdp.repository.PriceStandardRepository;
import com.xdp.utils.constant.StateConstant;
import com.xdp.workflow.sdk.service.WorkflowService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;
import static com.xdp.utils.constant.Constants.INACTIVE_STATUS;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceStandardService {

    private final WorkflowService workflowService;
    private final PriceStandardRepository repo;
    private final PriceStandardDetailRepository repoDetail;
    private final MdService mdService;
    private final PriceBankRepository repoBank;
    private final PriceSourceRepository repoSource;


    public Page<PriceStandardDto> search(Long cid, Pageable pageable) {
        return repo.findByCompanyId(cid, pageable).map(priceStandard -> {
            PriceStandardDto priceStandardDto = PriceStandard.toDto(priceStandard);
            List<Integer> priceSources = repoSource.findByPriceStandardIdAndStatus(priceStandard.getId(), 1)
                    .stream()
                    .map(PriceSource::getKey).toList();
            priceStandardDto.setPriceSource(priceSources);
            return priceStandardDto;
        });
    }


    public List<PriceStandardDto> getAll(Long cid) {
        return repo.findAllByCompanyId(cid).parallelStream().map(priceStandard -> {
            PriceStandardDto priceStandardDto = PriceStandard.toDto(priceStandard);
            List<Integer> priceSources = repoSource.findByPriceStandardIdAndStatus(priceStandard.getId(), 1)
                    .stream()
                    .map(PriceSource::getKey).toList();
            priceStandardDto.setPriceSource(priceSources);
            return priceStandardDto;
        }).toList();
    }

    public PriceStandardDto getDetail(Long cid, Long id) {
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("not-found-id: " + id));
        List<Integer> priceSources = repoSource.findByPriceStandardIdAndStatus(priceStandard.getId(), 1)
                .stream()
                .map(PriceSource::getKey).toList();
        PriceStandardDto result = PriceStandard.toDto(priceStandard);
        result.setPriceSource(priceSources);
        return result;
    }

    @Transactional
    public PriceStandardDto create(Long cid, String uid, PriceStandardDto request) {
        PriceStandard priceStandard = PriceStandard.of(cid, uid, request);
        priceStandard.setState(StateConstant.APPROVED);
        priceStandard.setStatus(ACTIVE_STATUS);
        priceStandard = repo.save(priceStandard);

        PriceStandard finalPriceStandard = priceStandard;
        request.getPriceSource().forEach(priceSource -> {
            repoSource.save(PriceSource.builder()
                    .key(priceSource)
                    .status(1)
                    .priceStandardId(finalPriceStandard.getId())
                    .build());
        });

        // create state
//      priceStandard = (PriceStandard) workflowService.startRequest(priceStandard, cid, uid, PriceStandard.class.getSimpleName(), "eprocure_price_standard_v2", priceStandard.getName(), "vi");
        List<PriceBank> priceBanks = repoBank.findByPriceSources(request.getPriceSource());
        // lấy ra bản ghi đã được duyệt gần nhất
        PriceStandard latestApproved = repo.findLatestApproved(StateConstant.APPROVED).stream().findFirst().orElse(null);
        Map<Long, PriceStandardDetail> latestApprovedDetailsMap;
        if (!Objects.isNull(latestApproved)) {
            latestApprovedDetailsMap = repoDetail.findByPriceStandardId(latestApproved.getId()).stream()
                    .collect(Collectors.toMap(PriceStandardDetail::getItemId, detail -> detail));
        } else {
            latestApprovedDetailsMap = new HashMap<>();
        }

        List<PriceStandardDetail> priceStandardDetails = mdService.getAllItems(cid)
                .parallelStream()
                .map(item -> {
                    // Tìm giá theo điều kiện từ repoBank
                    List<PriceBank> priceBanksValues = priceBanks.parallelStream()
                            .filter(priceBank ->
                                    {
                                        assert priceBank.getId() != null;
                                        return priceBank.getId().equals(item.getId()) &&
                                                (request.getStartDate() == null || priceBank.getEffectiveDate().compareTo(request.getStartDate()) >= 0) &&
                                                (request.getEndDate() == null || priceBank.getEffectiveDate().compareTo(request.getEndDate()) <= 0);
                                    }
                            )
                            .toList();
                    // Tính trung bình cộng của unitPrice trong priceBanksValues
                    BigDecimal currentPrice = BigDecimal.ZERO;
                    BigDecimal priceDifference = BigDecimal.ZERO;
                    if (!priceBanksValues.isEmpty()) {
                        priceBanksValues.stream()
                                .map(PriceBank::getUnitPrice)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(priceBanksValues.size()), 2, RoundingMode.HALF_UP);
                        if (latestApprovedDetailsMap.containsKey(item.getId())) {
                            BigDecimal currentPriceLastApproved = latestApprovedDetailsMap.get(item.getId()).getCurrentPrice();
                            priceDifference = currentPrice.subtract(currentPriceLastApproved);
                        }
                    } else {
                        // trường hợp ko tìm thấy ngân hàng giá nào hiện tại thì map giá trị của kỳ trường đuợc duyệt gần nhất vào hiện tại
                        if (latestApprovedDetailsMap.containsKey(item.getId())) {
                            currentPrice = latestApprovedDetailsMap.get(item.getId()).getCurrentPrice();
                        }
                    }

                    return PriceStandardDetail.builder()
                            .priceStandardId(finalPriceStandard.getId())  // Đảm bảo finalPriceStandard hợp lệ
                            .createBy(uid)
                            .updateBy(uid)
                            .companyId(cid)
                            .itemId(item.getId())
                            .currentPrice(currentPrice)
                            .priceDifference(priceDifference)
                            .itemGroupId(item.getItemGroupId())
                            .convertUnitId(item.getUnitId())
                            .build();
                })
                .collect(Collectors.toList());
        repoDetail.saveAll(priceStandardDetails);

        return PriceStandard.toDto(priceStandard);
    }

    @Transactional
    public PriceStandardDto update(Long id, Long cid, String uid, PriceStandardDto request) {
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("not-found-id: " + id));

// Cập nhật thông tin
        priceStandard.setUpdateBy(uid);
        priceStandard.setName(request.getName());
        priceStandard.setPricingCondition(request.getPricingCondition());
        priceStandard.setCurrencyId(request.getCurrencyId());
        priceStandard.setStartDate(request.getStartDate());
        priceStandard.setEndDate(request.getEndDate());
        priceStandard = repo.save(priceStandard);

        // Lấy danh sách dữ liệu hiện có trong DB
        List<PriceSource> dataInDB = repoSource.findByPriceStandardIdAndStatus(priceStandard.getId(), 1);

        // Chuyển đổi danh sách trong DB thành Map để dễ truy cập
        Map<Integer, PriceSource> dbPriceSourceMap = dataInDB.stream()
                .collect(Collectors.toMap(PriceSource::getKey, priceSource -> priceSource));
        // Danh sách để lưu giá trị mới hoặc cập nhật
        List<PriceSource> toSave = new ArrayList<>();

        // Duyệt qua danh sách gửi lên để kiểm tra thêm/sửa
        for (Integer priceSourceKey : request.getPriceSource()) {
            if (!dbPriceSourceMap.containsKey(priceSourceKey)) {
                // Nếu không có trong DB, thêm mới
                toSave.add(PriceSource.builder()
                        .key(priceSourceKey)
                        .priceStandardId(priceStandard.getId())
                        .build());
            }
            // Xóa khỏi danh sách những key đã xử
            dbPriceSourceMap.remove(priceSourceKey);
        }

        // Đánh dấu các bản ghi còn lại là không hoạt động (status = 0)
        if (!dbPriceSourceMap.isEmpty()) {
            dbPriceSourceMap.values().forEach(priceSource -> priceSource.setStatus(0));
            repoSource.saveAll(dbPriceSourceMap.values());  // Cập nhật trạng thái vào DB
        }

        // Lưu thêm mới
        if (!toSave.isEmpty()) {
            repoSource.saveAll(toSave);
        }

        List<PriceBank> priceBanks = repoBank.findByPriceSources(request.getPriceSource());
        // lấy ra bản ghi đã được duyệt gần nhất
        PriceStandard latestApproved = repo.findLatestApproved(StateConstant.APPROVED).stream().findFirst().orElse(null);

        Map<Long, PriceStandardDetail> latestApprovedDetailsMap;
        if (!Objects.isNull(latestApproved)) {
            latestApprovedDetailsMap = repoDetail.findByPriceStandardId(latestApproved.getId()).stream()
                    .collect(Collectors.toMap(PriceStandardDetail::getItemId, detail -> detail));
        } else {
            latestApprovedDetailsMap = new HashMap<>();
        }

        // Get update details
        Map<Long, PriceStandardDetail> mapUpdateDetails = repoDetail.findByPriceStandardId(priceStandard.getId()).stream()
                .collect(Collectors.toMap(PriceStandardDetail::getItemId, detail -> detail));


        PriceStandard finalPriceStandard = priceStandard;
        List<PriceStandardDetail> priceStandardDetails = mdService.getAllItems(cid)
                .parallelStream()
                .map(item -> {
                    // Tìm giá theo điều kiện từ repoBank
                    List<PriceBank> priceBanksValues = priceBanks.parallelStream()
                            .filter(priceBank ->
                                    {
                                        assert priceBank.getId() != null;
                                        return priceBank.getId().equals(item.getId()) &&
                                                (request.getStartDate() == null || priceBank.getEffectiveDate().compareTo(request.getStartDate()) >= 0) &&
                                                (request.getEndDate() == null || priceBank.getEffectiveDate().compareTo(request.getEndDate()) <= 0);
                                    }
                            )
                            .toList();
                    // Tính trung bình cộng của unitPrice trong priceBanksValues
                    BigDecimal currentPrice = BigDecimal.ZERO;
                    BigDecimal priceDifference = BigDecimal.ZERO;
                    if (!priceBanksValues.isEmpty()) {
                        priceBanksValues.stream()
                                .map(PriceBank::getUnitPrice)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(priceBanksValues.size()), 2, RoundingMode.HALF_UP);
                        if (latestApprovedDetailsMap.containsKey(item.getId())) {
                            BigDecimal currentPriceLastApproved = latestApprovedDetailsMap.get(item.getId()).getCurrentPrice();
                            priceDifference = currentPrice.subtract(currentPriceLastApproved);
                        }
                    } else {
                        // trường hợp ko tìm thấy ngân hàng giá nào hiện tại thì map giá trị của kỳ trường đuợc duyệt gần nhất vào hiện tại
                        if (latestApprovedDetailsMap.containsKey(item.getId())) {
                            currentPrice = latestApprovedDetailsMap.get(item.getId()).getCurrentPrice();
                        }
                    }

                    // update
                    if (mapUpdateDetails.containsKey(item.getId())) {
                        PriceStandardDetail priceStandardDetail = mapUpdateDetails.get(item.getId());
                        priceStandardDetail.setUpdateBy(uid);
                        priceStandardDetail.setModifiedDate(new Date());
                        priceStandardDetail.setCurrentPrice(currentPrice);
                        priceStandardDetail.setPriceDifference(priceDifference);
                        return priceStandardDetail;
                    }

                    // create
                    return PriceStandardDetail.builder()
                            .priceStandardId(finalPriceStandard.getId())  // Đảm bảo finalPriceStandard hợp lệ
                            .createBy(uid)
                            .updateBy(uid)
                            .companyId(cid)
                            .itemId(item.getId())
                            .currentPrice(currentPrice)
                            .priceDifference(priceDifference)
                            .itemGroupId(item.getItemGroupId())
                            .convertUnitId(item.getUnitId())
                            .build();
                })
                .collect(Collectors.toList());
        repoDetail.saveAll(priceStandardDetails);
        return PriceStandard.toDto(priceStandard);
    }

    @Transactional
    public void delete(Long cid, Long id) {
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("" + id));
        if (!priceStandard.getCompanyId().equals(priceStandard)) {
            throw new BusinessException("Không tìm thấy thông tin giá với ID: " + id);
        }
        priceStandard.setStatus(0); // Soft delete
        repo.save(priceStandard);
        log.info("Đã xóa ngân hàng giá với ID: {}", id);
    }

    public List<PriceStandardDetail> priceStandardDetail(Long cid, Long priceStandardId) {
        return repoDetail.findByPriceStandardId(priceStandardId);
    }

    @Transactional
    public PriceStandardDto changeState(Long cid, String uid, String state, Long id) {
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("" + id));

        if (state.equals(StateConstant.APPROVED)) {
            List<PriceStandard> priceStandards = repo.findAllByState(StateConstant.APPROVED);
            priceStandards.forEach(p -> {
                p.setStatus(INACTIVE_STATUS);
            });
            priceStandard.setState(state);
            repo.saveAll(priceStandards);
        }
        return PriceStandard.toDto(repo.save(priceStandard));
    }
}