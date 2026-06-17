package com.xdp.service;

import com.xdp.dto.*;
import com.xdp.dto.externalapi.ExternalCurrencyDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.process.ExcelHeader;
import com.xdp.process.ExcelRow;
import com.xdp.repository.PriceBankRepository;
import com.xdp.repository.PriceSourceRepository;
import com.xdp.repository.PriceStandardDetailRepository;
import com.xdp.repository.PriceStandardRepository;
import com.xdp.utils.CurrencyConverter;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.constant.StateConstant;
import com.xdp.utils.excel_helper.ExcelUtils;
import com.xdp.utils.excel_helper.dto.ExcelHeaderDTO;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.*;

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
    private final PriceBankRepository priceBankRepository;
    // Giả sử bạn lấy tỷ giá mới nhất từ API hoặc đặt cố định
    private static final BigDecimal USD_TO_VND_RATE = BigDecimal.valueOf(25370); // Tỷ giá mua chuyển khoản
    private static final BigDecimal VND_TO_USD_RATE = BigDecimal.ONE.divide(USD_TO_VND_RATE, 6, RoundingMode.HALF_UP);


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
        result.buildConfigWorkflow();
        return result;
    }

    void validate(PriceStandardDto priceStandardDto) {
        if (priceStandardDto.getPriceSource() == null || priceStandardDto.getPriceSource().isEmpty()) {
            throw new BusinessException("price-source-not-null");
        }

        if (priceStandardDto.getCurrencyId() == null) {
            throw new BusinessException("price-currency-not-null");
        }
    }

    @Transactional
    public PriceStandardDto create(Long cid, String uid, PriceStandardDto request) {
        validate(request);
//        ExternalCurrencyDto currencyDto = mdService.getAllCurrency(cid).stream()
//                .filter(x -> x.getId().equals(request.getCurrencyId())).findFirst()
//                .orElseThrow(() -> new BusinessException("price-currency-not-found"));
        CurrencyDto currencyDto = mdService.getCurrencyById(cid, request.getCurrencyId());
        if (currencyDto == null || currencyDto.getId() == null) {
            throw new BusinessException("price-currency-not-found");
        }

        PriceStandard priceStandard = PriceStandard.of(cid, uid, request);
        priceStandard.setState(StateConstant.APPROVED);
        priceStandard.setStatus(INACTIVE_STATUS);
        priceStandard = repo.save(priceStandard);


        PriceStandard finalPriceStandard = priceStandard;

        request.getPriceSource().forEach(priceSource -> {
            repoSource.save(PriceSource.builder()
                    .key(priceSource)
                    .status(ACTIVE_STATUS)
                    .companyId(cid)
                    .priceStandardId(finalPriceStandard.getId())
                    .build());
        });

        // create state
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                PriceStandard.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(finalPriceStandard).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), priceStandard.getId(), entityName, entityName, priceStandard.getName(), variables);
        List<PriceBank> priceBanks = repoBank.findByPriceSources(request.getPriceSource());
        // lấy ra bản ghi đã được duyệt gần nhất
        PriceStandard latestApproved = repo.findLatestApproved(StateConstant.APPROVED, ACTIVE_STATUS).stream().findFirst().orElse(null);
        Map<Long, PriceStandardDetail> latestApprovedDetailsMap;
        if (!Objects.isNull(latestApproved)) {
            latestApprovedDetailsMap = repoDetail.findByPriceStandardId(latestApproved.getId()).stream()
                    .collect(Collectors.toMap(PriceStandardDetail::getItemId, detail -> detail));
        } else {
            latestApprovedDetailsMap = new HashMap<>();
        }

        List<ExternalCurrencyDto> currencys = mdService.getAllCurrency(cid);


        List<PriceStandardDetail> priceStandardDetails = mdService.getAllItems(cid)
                .parallelStream()
                .map(item -> {
                    // Tìm giá theo điều kiện từ repoBank
                    List<PriceBank> priceBanksValues = priceBanks.parallelStream()
                            .filter(priceBank ->
                                    {
                                        assert priceBank.getId() != null;
                                        return priceBank.getItemId().equals(item.getId()) &&
                                                (request.getStartDate() == null || priceBank.getEffectiveDate().compareTo(request.getStartDate()) >= 0) &&
                                                (request.getEndDate() == null || priceBank.getEffectiveDate().compareTo(request.getEndDate()) <= 0);
                                    }
                            )
                            .toList();
                    // Tính trung bình cộng của unitPrice trong priceBanksValues
                    BigDecimal currentPrice = BigDecimal.ZERO;
                    BigDecimal priceDifference = BigDecimal.ZERO;
                    if (!priceBanksValues.isEmpty()) {
                        currentPrice = priceBanksValues.parallelStream()
                                .map(priceBank -> {
                                    BigDecimal price = priceBank.getMaterialPrice();
                                    ExternalCurrencyDto currency = currencys
                                            .stream()
                                            .filter(x -> x.getId().equals(priceBank.getCurrencyId())).findFirst()
                                            .orElseThrow(null);
                                    ExternalCurrencyDto currencyOutPut = currencys
                                            .stream()
                                            .filter(x -> x.getId().equals(request.getCurrencyId())).findFirst()
                                            .orElseThrow(null);
                                    if (Objects.isNull(currency) || Objects.isNull(currencyOutPut)) {
                                        return BigDecimal.ZERO;
                                    }
                                    return CurrencyConverter.convertCurrency(price, currency.getCode(), currencyOutPut.getCode());
                                })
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
        validate(request);
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("not-found-id: " + id));

        ExternalCurrencyDto currencyDto = mdService.getAllCurrency(cid).stream()
                .filter(x -> x.getId().equals(request.getCurrencyId())).findFirst()
                .orElseThrow(() -> new BusinessException("price-currency-not-found"));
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
                        .companyId(cid)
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
        PriceStandard latestApproved = repo.findLatestApproved(StateConstant.APPROVED, ACTIVE_STATUS).stream().findFirst().orElse(null);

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
                                        assert priceBank.getItemId() != null;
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
                        priceBanksValues.parallelStream()
                                .map(priceBank -> {
                                    BigDecimal price = priceBank.getUnitPrice();
                                    ExternalCurrencyDto currency = mdService.getAllCurrency(cid).stream()
                                            .filter(x -> x.getId().equals(request.getCurrencyId())).findFirst()
                                            .orElseThrow(null);
                                    if (Objects.isNull(currency)) {
                                        return BigDecimal.ZERO;
                                    }
                                    if (CODE_VND.equals(currencyDto.getCode()) && CODE_USD.equals(currency.getCode())) {
                                        return price.multiply(VND_TO_USD_RATE).setScale(2, RoundingMode.HALF_UP);
                                    } else if (CODE_USD.equals(currencyDto.getCode()) && CODE_VND.equals(currency.getCode())) {
                                        return price.multiply(USD_TO_VND_RATE).setScale(0, RoundingMode.HALF_UP);
                                    }
                                    return BigDecimal.ZERO;
                                })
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
                        priceStandardDetail.setModifiedDate(Instant.now());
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

    public List<PriceStandardDetailDto> priceStandardDetail(Long cid, Long priceStandardId) {
        PriceStandard priceStandard = repo.findById(priceStandardId)
                .orElseThrow(() -> new BusinessException("not-found-id: " + priceStandardId));
        return repoDetail.findByPriceStandardId(priceStandardId)
                .parallelStream()
                .map(priceStandardDetail -> {
                    PriceStandardDetailDto detailDto = PriceStandardDetail.toDTO(priceStandardDetail);
                    detailDto.setCurrencyId(priceStandard.getCurrencyId());
                    return detailDto;
                }).toList();
    }

    @Transactional
    public PriceStandardDto changeState(Long cid, String uid, String state, Long id) {
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("" + id));
        return PriceStandard.toDto(repo.save(priceStandard));
    }

    public List<PriceStandardDetailDto> priceStandardDetailByItems(Long cid, PriceStandardDetailRequestDto request) {
        if (ObjectUtils.isEmpty(request.getItemsCode())) {
            return Collections.emptyList();
        }

        Set<String> itemCodes = new HashSet<>(request.getItemsCode());
        Set<Long> itemIdSet = mdService.getAllItems(cid)
                .parallelStream()
                .filter(itemDto -> itemCodes.contains(itemDto.getCode()))
                .map(ItemDto::getId)
                .collect(Collectors.toSet());
        Map<Long, String> itemCodeMap = mdService.getAllItems(cid)
                .parallelStream()
                .filter(itemDto -> itemCodes.contains(itemDto.getCode()))
                .collect(Collectors.toMap(ItemDto::getId, ItemDto::getCode));

        if (itemIdSet.isEmpty()) {
            return Collections.emptyList();
        }

        PriceStandard priceStandard = repo.findLatestApproved(StateConstant.APPROVED, ACTIVE_STATUS)
                .stream().findFirst().orElse(null);

        if (priceStandard == null) {
            return Collections.emptyList();
        }

        return repoDetail.findByPriceStandardId(priceStandard.getId())
                .parallelStream()
                .filter(detail -> itemIdSet.contains(detail.getItemId()))
                .map(detail -> {
                    PriceStandardDetailDto dto = PriceStandardDetail.toDTO(detail);
                    dto.setItemCode(itemCodeMap.get(detail.getItemId()));
                    dto.setCurrencyId(priceStandard.getCurrencyId());
                    return dto;
                })
                .toList();
    }

    private List<String> getGroupHierarchyNames(Long groupId, Map<Long, ItemGroupDto> itemGroupDtos) {
        List<String> names = new ArrayList<>();
        while (groupId != null) {
            ItemGroupDto group = itemGroupDtos.get(groupId);
            if (group == null) break;
            names.add(group.getName());
            groupId = group.getParentId();
        }
        Collections.reverse(names); // để thứ tự từ cha → con
        return names;
    }

    public ResponseEntity<?> export(Long cid, Long id, Map<String, String> payload) throws Exception {

        String departmentName = payload.get("departmentName").toString();
        PriceStandard priceStandard = repo.findById(id)
                .orElseThrow(() -> new BusinessException("Not found Price standard"));

        List<PriceStandardDetailDto> priceStandardDetails = Optional.ofNullable(priceStandardDetail(cid, id))
                .orElse(Collections.emptyList());

        List<ItemDto> items = Optional.ofNullable(mdService.getAllItems(cid))
                .orElse(Collections.emptyList());

        List<ItemGroupDto> itemGroups = Optional.ofNullable(mdService.listItemGroup(cid))
                .orElse(Collections.emptyList());

        List<UnitDto> units = Optional.ofNullable(mdService.listUnit(cid))
                .orElse(Collections.emptyList());

        List<PriceBank> priceBanks = Optional.ofNullable(priceBankRepository.findAllByCompanyId(cid))
                .orElse(Collections.emptyList());

        List<ItemDetaiDto> itemDetails = Optional.ofNullable(mdService.listItemDetailDto(cid))
                .orElse(Collections.emptyList());

        List<ItemOriginDto> itemOrigins = Optional.ofNullable(mdService.listItemOriginDto(cid))
                .orElse(Collections.emptyList());

        List<OriginDto> originDtos = Optional.ofNullable(mdService.listOriginDto(cid))
                .orElse(Collections.emptyList());

        List<PlaceOfOriginDto> placeOfOriginDtos = Optional.ofNullable(mdService.listPlaceOfOriginDto(cid))
                .orElse(Collections.emptyList());

        Map<Long, PriceStandardDetailDto> priceStandardDetailDtos = priceStandardDetails.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PriceStandardDetailDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, ItemDto> itemDtos = items.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ItemDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, ItemGroupDto> itemGroupDtos = itemGroups.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ItemGroupDto::getId, Function.identity(), (a, b) -> a));

        Map<String, UnitDto> unitDtos = units.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(UnitDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, PriceBank> priceBankDtos = priceBanks.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PriceBank::getItemId, Function.identity(), (a, b) -> a));

        Map<Long, ItemDetaiDto> itemDetailDtos = itemDetails.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ItemDetaiDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, ItemOriginDto> itemOriginDtos = itemOrigins.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ItemOriginDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, OriginDto> originMap = originDtos.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(OriginDto::getId, Function.identity(), (a, b) -> a));

        Map<Long, PlaceOfOriginDto> placeMap = placeOfOriginDtos.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(PlaceOfOriginDto::getId, Function.identity(), (a, b) -> a));

        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("export_/priceBankExport.xlsx");
        if (inputStream == null) {
            throw new FileNotFoundException("File not found: export_/priceBankExport.xlsx");
        }

        AtomicInteger rowIndex = new AtomicInteger(1);
        List<ExcelRow> excelRows = priceStandardDetails.stream().map(dto -> {
            Map<String, Object> rowData = new LinkedHashMap<>();

            ItemDto item = itemDtos.get(dto.getItemId());

            String itemCode = Optional.ofNullable(item).map(ItemDto::getCode).orElse("");
            String itemName = Optional.ofNullable(item).map(ItemDto::getName).orElse("");
            String oldCode = Optional.ofNullable(item).map(ItemDto::getOldCode).orElse("");
            String unitName = Optional.ofNullable(item)
                    .map(ItemDto::getUnitId)
                    .map(unitDtos::get)
                    .map(UnitDto::getUnitName)
                    .orElse("");

            List<ItemDetaiDto> matchedDetails = itemDetails.stream()
                    .filter(detail -> dto.getItemId().equals(detail.getItemId()))
                    .collect(Collectors.toList());

            String tskt = matchedDetails.stream()
                    .map(d -> d.getIndicator() + ": " + d.getValue())
                    .collect(Collectors.joining(" | "));

            String thuonghieu = itemOrigins.stream()
                    .map(o -> Optional.ofNullable(o.getOriginId())
                            .map(originMap::get)
                            .map(OriginDto::getName)
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining("\n"));

            String xuatxu = itemOrigins.stream()
                    .map(o -> Optional.ofNullable(o.getPlaceOfOriginId())
                            .map(placeMap::get)
                            .map(PlaceOfOriginDto::getName)
                            .orElse(null))
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining("\n"));

            String model = itemOrigins.stream()
                    .map(ItemOriginDto::getModel)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.joining("\n"));

            PriceBank priceBank = priceBankDtos.get(dto.getItemId());
            BigDecimal materialPrice = Optional.ofNullable(priceBank).map(PriceBank::getMaterialPrice).orElse(BigDecimal.ZERO);
            BigDecimal servicePrice = Optional.ofNullable(priceBank).map(PriceBank::getServicePrice).orElse(BigDecimal.ZERO);
            BigDecimal totalPrice = materialPrice.add(servicePrice);

            List<String> groupNames = getGroupHierarchyNames(
                    Optional.ofNullable(item).map(ItemDto::getItemGroupId).orElse(null),
                    itemGroupDtos
            );

            rowData.put("nganhhang", groupNames.size() > 0 ? groupNames.get(0) : "");
            rowData.put("nhom1", groupNames.size() > 1 ? groupNames.get(1) : "");
            rowData.put("nhom2", groupNames.size() > 2 ? groupNames.get(2) : "");
            rowData.put("nhom3", groupNames.size() > 3 ? groupNames.get(3) : "");
            rowData.put("nhom4", groupNames.size() > 4 ? groupNames.get(4) : "");
            rowData.put("mahangchinh", itemCode);
            rowData.put("tenhang", itemName);
            rowData.put("tskt", tskt);
            rowData.put("maphu", oldCode);
            rowData.put("thuonghieu", thuonghieu);
            rowData.put("xuatxu", xuatxu);
            rowData.put("model", model);
            rowData.put("maphancap", "");
            rowData.put("phancap", "");
            rowData.put("donvitinh", unitName);
            rowData.put("vattu", materialPrice);
            rowData.put("tcdv", servicePrice);
            rowData.put("dongiatong", totalPrice);
            rowData.put("ghichu", "");

            ExcelRow excelRow = new ExcelRow();
            excelRow.setData(rowData);
            return excelRow;
        }).collect(Collectors.toList());

        Map<String, Object> rowData = new LinkedHashMap<>();
        ExcelRow excelLastRow = new ExcelRow();
        excelLastRow.setData(rowData);
        excelRows.add(excelLastRow);

        List<ExcelHeader> excelHeaders = renderExcelHeaderReportDetail();

        Map<String, Object> listDataFieldsTemplate = new HashMap<>();
        listDataFieldsTemplate.put("nganhhangheader", "");
        listDataFieldsTemplate.put("nhom", "");
        listDataFieldsTemplate.put("phongban", departmentName);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); // hoặc yyyy-MM-dd tùy bạn


        String startDateStr = Optional.ofNullable(priceStandard.getStartDate())
                .map(dateFormat::format)
                .orElse("");

        String endDateStr = Optional.ofNullable(priceStandard.getEndDate())
                .map(dateFormat::format)
                .orElse("");

        listDataFieldsTemplate.put("khoangthoigian", startDateStr + " - " + endDateStr);


        return ExcelUtils.processExportData(inputStream, listDataFieldsTemplate, excelHeaders, excelRows, "excel");
    }


    protected List<ExcelHeader> renderExcelHeaderReportDetail() {
        Map<String, ExcelHeaderDTO> renderHeaderExcel = new LinkedHashMap<>();

        Map<String, Object> styleAlignCenter = new HashMap<>();
        styleAlignCenter.put("align", "center");
        renderHeaderExcel.put("nganhhang", new ExcelHeaderDTO("Ngành hàng", styleAlignCenter));
        renderHeaderExcel.put("nhom1", new ExcelHeaderDTO("Nhóm 1", styleAlignCenter));
        renderHeaderExcel.put("nhom2", new ExcelHeaderDTO("Nhóm 2", styleAlignCenter));
        renderHeaderExcel.put("nhom3", new ExcelHeaderDTO("Nhóm 3", styleAlignCenter));
        renderHeaderExcel.put("nhom4", new ExcelHeaderDTO("Nhóm 4", styleAlignCenter));
        renderHeaderExcel.put("mahangchinh", new ExcelHeaderDTO("Mã hàng chính", styleAlignCenter));
        renderHeaderExcel.put("tenhang", new ExcelHeaderDTO("Tên hàng", styleAlignCenter));
        renderHeaderExcel.put("tskt", new ExcelHeaderDTO("Thông số kỹ thuật", styleAlignCenter));
        renderHeaderExcel.put("maphu", new ExcelHeaderDTO("Mã phụ", styleAlignCenter));
        renderHeaderExcel.put("thuonghieu", new ExcelHeaderDTO("Thương hiệu", styleAlignCenter));
        renderHeaderExcel.put("xuatxu", new ExcelHeaderDTO("Xuất xứ", styleAlignCenter));
        renderHeaderExcel.put("model", new ExcelHeaderDTO("Model", styleAlignCenter));
        renderHeaderExcel.put("maphancap", new ExcelHeaderDTO("Mã phân cấp", styleAlignCenter));
        renderHeaderExcel.put("phancap", new ExcelHeaderDTO("Phân cấp", styleAlignCenter));
        renderHeaderExcel.put("donvitinh", new ExcelHeaderDTO("Đơn vị tính", styleAlignCenter));
        renderHeaderExcel.put("vattu", new ExcelHeaderDTO("Vật tư", styleAlignCenter));
        renderHeaderExcel.put("tcdv", new ExcelHeaderDTO("Thi công/dịch vụ", styleAlignCenter));
        renderHeaderExcel.put("dongiatong", new ExcelHeaderDTO("Đơn giá tổng", styleAlignCenter));
        renderHeaderExcel.put("ghichu", new ExcelHeaderDTO("Ghi chú", styleAlignCenter));
        return ExcelUtils.convertToHeaders(renderHeaderExcel);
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
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }

        PriceStandard pr = repo.findByCompanyIdAndProcessInstanceId(cid, Long.parseLong(req.get("processInstanceId").toString())).orElse(new PriceStandard());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if(CommonState.APPROVED.getCode().equals(stage)) {
            List<PriceStandard> priceStandardsByStatus = repo.findByStatus(ACTIVE_STATUS).stream()
                    .map(p -> {
                        p.setStatus(INACTIVE_STATUS);
                        return p;
                    }).toList();
            repo.saveAll(priceStandardsByStatus);
            pr.setStatus(ACTIVE_STATUS);
        }
        pr.setState(stage);
        repo.save(pr);
    }

}