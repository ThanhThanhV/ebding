package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.services.dto.ObjectChangeDto;
import com.xdp.ebiddinglib.utils.enums.ObjectDiff;
import com.xdp.command.*;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.VendorRfqUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.*;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.Constants;
import com.xdp.event.RfqCreateEvent;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.repository.HistoryRepository;
import com.xdp.repository.RequestForQuotationItemRepository;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.CommonStateEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.RequestForQuotationEnum;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestForQuotationService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestForQuotationService.class);
    private final RequestForQuotationRepository requestForQuotationRepository;
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final HistoryRepository historyRepository;
    private final PushToSap push;

    //@Transactional(readOnly = true)
    public Page<RequestForQuotationDto> filterByPR(Long companyId, String userId, String query, String prNumber,
                                                   List<String> state, Pageable pageable) {
        if (state == null || state.isEmpty()) {
            state = null;
        }
        Page<RequestForQuotation> requestForQuotationPage = requestForQuotationRepository.filter
                (companyId, query, prNumber, state, pageable);
        List<RequestForQuotationDto> requestForQuotationDtos = MapperUtils.map(requestForQuotationPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(requestForQuotationDtos, pageable, requestForQuotationPage.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public RequestForQuotationDto findOne(Long companyId, String rfqNumber) {
//        TODO temp not check by company id
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByRfqNumber(rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        RequestForQuotationDto rfqDto = MapperUtils.map(rfq, RequestForQuotationDto.class);
//        rfqDto.setPurchaseRequisition(purchaseRequisitionService.findByPrNumber(companyId, rfq.getPrNumber()));
        return rfqDto;
    }

//    @Transactional(readOnly = true)
//    public Page<RequestForQuotationDto> filterByVendor(Long companyId, String uid, String vendor,
//                                                       List<String> state, String query, Pageable pageable) {
//        //        TODO temp not check company id
//        if (state == null || state.isEmpty()) {
//            state = null;
//        }
////        Page<RequestForQuotation> rfqPage = requestForQuotationRepository.search(vendor,pageable);
//        List<RequestForQuotationDto> rfqDtos = MapperUtils.map(rfqPage.getContent(), RequestForQuotationDto.class);
//        return new PageImpl(rfqDtos, pageable, rfqPage.getTotalElements());
//    }

    public Page<RequestForQuotation> filterByVendor(Long companyId, String uid, RequestForQuotationSearchDto payload, Pageable pageable) {
        payload.getState().add("SENT_RFQ");
        payload.getState().add("RECEIVED_QUOTE");
        var state = !payload.getState().isEmpty() ? payload.getState() : null;
        var vendor = payload.getVendor() == null ? "#" : payload.getVendor();
        var filter = payload.getFilter() == null ? "#" : payload.getFilter();
        return requestForQuotationRepository.search(
                state,
                filter,
                vendor ,
                pageable
        );
    }

    @Transactional
    public RequestForQuotationDto update(Long companyId, String actor, String rfqNumber, RfqUpdateCommand command) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        RequestForQuotation oldRfq = MapperUtils.copy(rfq, new RequestForQuotation());
        List<String> validState = List.of(RequestForQuotationEnum.NEW.getValue(),
                RequestForQuotationEnum.SENT_RFQ.getValue(),
                RequestForQuotationEnum.SENT_QUOTE_LATE.getValue(),
                RequestForQuotationEnum.RECEIVED_QUOTE.getValue(),
                RequestForQuotationEnum.NOT_SENT_RFQ.getValue()
                );

        if (StringUtils.isEmpty(rfq.getState()) || !validState.contains(rfq.getState())) {
            throw new BusinessException("state_of_rfq_not_valid");
        }
        rfq.setRfqTitle(command.getRfqTitle());
        rfq.setQuotationDeadline(command.getQuotationDeadline());
        rfq.setModifiedDate(Date.from(Instant.now()));
        rfq.setUpdateBy(actor);
//        rfq.setState(command.getState());
        rfq.setCurrencyCode(command.getCurrencyCode());
        rfq.setGeneralRequirement(command.getGeneralRequirement());
        rfq.setDescription(command.getDescription());
        rfq.setRfqType(command.getRfqType());
        rfq.setQuotationDeadline(command.getQuotationDeadline());
        var save = requestForQuotationRepository.save(rfq);

        // update change history
        List<ObjectChangeDto> diffs = ObjectDiff.compare(oldRfq, save);
        Gson gson = new Gson();
        History history = History.builder()
                .content(gson.toJson(diffs))
                .refType(RequestForQuotation.class.getSimpleName())
                .refId(rfq.getRfqNumber())
                .action(Constants.ACTION_UPDATE)
                .createBy(actor)
                .build();
        historyRepository.save(history);

        var listItemOld = requestForQuotationItemRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        var listRequestForQuotationItemList = command.getListRequestForQuotationItemList();

        List<RequestForQuotationItem> listItemNew = new ArrayList<>();

        listItemOld.forEach(item -> {
            var found = listItemOld.stream().anyMatch(i -> i.getId().equals(item.getId()));
            if(!found) {
                item.setStatus(com.xdp.lib.utils.Constants.ENTITY_INACTIVE);
                requestForQuotationItemRepository.save(item);
            }
        });

        listRequestForQuotationItemList.forEach(item -> {
            if(item.getId() == null) {
                item.setRfqNumber(rfqNumber);
                item.setCreateBy(actor);
                item.setUpdateBy(actor);
                item.setCompanyId(companyId);
                item.setStatus(com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
                listItemNew.add(item);
            } else {
                var prItem = requestForQuotationItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Procurement Request Item not found with id: " + item.getId())
                );
                MapperUtils.mapIgnoreNull(item, prItem);
                prItem.setUpdateBy(actor);
                requestForQuotationItemRepository.save(prItem);
            }
        });

        var listNew = requestForQuotationItemRepository.saveAll(listItemNew);


//        update general comment
        purchaseRequisitionService.updateGeneralComment(companyId, rfq.getPrNumber(),rfq.getBiddingPackageId(), command.getGeneralComment());
        return save.toDto(save,listNew);
    }

    @Transactional
    public RequestForQuotationDto pushRFQ(Long companyId, String actor, String rfqNumber) {
//        TODO temp not check company id
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByRfqNumber(rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        if (!RequestForQuotationEnum.NOT_SENT_RFQ.getValue().equals(rfq.getState())) {
            throw new BusinessException("state_of_rfq_not_valid");
        }

        rfq.setState(RequestForQuotationEnum.SENT_RFQ.getValue());

        RequestForQuotation save = requestForQuotationRepository.save(rfq);

//        update process state of pr after sending quotation to ebidding
//        List<RequestForQuotation> requestForQuotations = requestForQuotationRepository.findByBiddingPackageId(rfq.getBiddingPackageId());
//        List<RequestForQuotation> sentQuotationRfq = requestForQuotations.stream()
//                .filter(o -> (RequestForQuotationEnum.SENT_RFQ.getValue().equals(o.getState())) ||
//                        (RequestForQuotationEnum.SENT_QUOTE_LATE.getValue().equals(o.getState())))
//                .collect(Collectors.toList());
//        if(requestForQuotations.size() == sentQuotationRfq.size()){
//            purchaseRequisitionService.updateAfterReceivingQuotation(companyId, rfq.getBiddingPackageId());
//        }
        return MapperUtils.map(save, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto receiveRFQ(Long companyId, String actor, String rfqNumber) {
//        TODO temp not check company id
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByRfqNumber(rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        if (!RequestForQuotationEnum.SENT_RFQ.getValue().equals(rfq.getState())) {
            throw new BusinessException("state_of_rfq_not_valid");
        }

        rfq.setState(RequestForQuotationEnum.RECEIVED_QUOTE.getValue());

        RequestForQuotation save = requestForQuotationRepository.save(rfq);

//        update process state of pr after sending quotation to ebidding
        List<RequestForQuotation> requestForQuotations = requestForQuotationRepository.findByBiddingPackageId(rfq.getBiddingPackageId());
        List<RequestForQuotation> sentQuotationRfq = requestForQuotations.stream()
                .filter(o -> (RequestForQuotationEnum.RECEIVED_QUOTE.getValue().equals(o.getState())))
                .collect(Collectors.toList());
        if(requestForQuotations.size() == sentQuotationRfq.size()){
            purchaseRequisitionService.updateAfterReceivingQuotation(companyId, rfq.getBiddingPackageId());
        }
        return MapperUtils.map(save, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto create(Long companyId, String actor, RequestOfQuotationCreateCommand createCommand) {
        RfqCreateCommand command = createCommand.getRfqCreateCommand();
//        List<RfqItemCreateCommand> itemCreateCommands = createCommand.getItemCreateCommands();
        List<RequestForQuotationItem> requestForQuotationItemList = createCommand.getRequestForQuotationItemList();
        if (requestForQuotationItemList.isEmpty()) {
            throw new BusinessException("rfq_item_empty");
        }
        RequestForQuotationItem firstItemCreateCommand = requestForQuotationItemList.get(0);
        String prNumber = firstItemCreateCommand.getPrNumber();
        String biddingPackageId = firstItemCreateCommand.getBiddingPackageId();
        String biddingPackageCode = firstItemCreateCommand.getBiddingPackageCode();
        Boolean isExist = requestForQuotationRepository.existsByCompanyIdAndRfqNumber(companyId, command.getRfqNumber());
        if (isExist) {
            throw new BusinessException("rfq_is_exists");
        }

        RequestForQuotation rfq = RequestForQuotation.builder()
                .companyId(companyId)
                .prNumber(prNumber)
                .rfqNumber(command.getRfqNumber())
                .vendor(command.getVendor())
                .vendorFullName(command.getVendorFullName())
                .vendorShortName(command.getVendorShortName())
                .email(command.getEmail())
                .phoneNumber(command.getPhoneNumber())
                .city(command.getCity())
                .street(command.getStreet())
                .taxIdentificationNumber(command.getTaxIdentificationNumber())
                .internationalCallingCode(command.getInternationalCallingCode())
                .quotationDeadline(command.getQuotationDeadline())
                .state(RequestForQuotationEnum.NOT_SENT_RFQ.getValue())
                .rfqTitle(command.getRfqTitle())
                .divisionRefNo(command.getDivisionRefNo())
                .estimator(command.getEstimator())
                .createBy(actor)
                .name2(command.getName2())
                .name3(command.getName3())
                .name4(command.getName4())
//                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .biddingPackageId(command.getBiddingPackageId())
                .purchaseRequisitionId(command.getPurchaseRequisitionId())
                .description(command.getDescription())
                .generalRequirement(command.getGetGeneralRequirement())
                .purchaseRequisitionId(command.getPurchaseRequisitionId())
                .biddingPackageId(command.getBiddingPackageId())
                .biddingPackageName(command.getBiddingPackageName())
                .biddingPackageCode(command.getBiddingPackageCode())
                .description(command.getDescription())
                .rfqType(command.getRfqType())
                .currencyCode(command.getCurrencyCode())
                .build();
        RequestForQuotation savedRfq = requestForQuotationRepository.save(rfq);

        //create items
        var requestForQuotationItem = createCommand.getRequestForQuotationItemList();
        requestForQuotationItem.forEach(item -> {
            item.setRfqNumber(savedRfq.getRfqNumber());
            item.setCreateBy(actor);
            item.setUpdateBy(actor);
            item.setCompanyId(companyId);
            item.setStatus(com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
        });

        requestForQuotationItemRepository.saveAll(requestForQuotationItem);


        //        if pr is not exist then temp create pr with pr number
        PRCreateCommand prCommand = PRCreateCommand.builder()
                .prNumber(prNumber)
                .biddingPackageId(biddingPackageId)
                .biddingPackageCode(biddingPackageCode)
                .build();
        List<PRItemCreateCommand> prItemCreateCommand = new ArrayList<>();
        List<PRAttachmentCommand> prAttachmentCommands = new ArrayList<>();
        PurchaseRequisitionCreateCommand prCreateCommand = PurchaseRequisitionCreateCommand
                .builder()
                .prCommand(prCommand)
                .prItemCommand(prItemCreateCommand)
                .prAttachmentCommand(prAttachmentCommands)
                .build();
        purchaseRequisitionService.createOrUpdate(companyId, actor, prCreateCommand, Constants.INDIRECT_ACTION);

//        publish event to save data of item in rfq
//        RequestForQuotationCreateDto createDto = RequestForQuotationCreateDto
//                .builder()
//                .actor(actor)
//                .rfqNumber(rfq.getRfqNumber())
//                .items(createCommand.getItemCreateCommands())
//                .build();
//        applicationEventPublisher.publishEvent(new RfqCreateEvent(companyId, createDto));

        return MapperUtils.map(savedRfq, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto updateQuotationByVendor(Long companyId, String actor, String rfqNumber, VendorRfqUpdateCommand updateCommand) {
        //        TODO temp not check company id
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByVendorAndRfqNumber
                (updateCommand.getVendor(), rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        if(!RequestForQuotationEnum.SENT_RFQ.getValue().equals(rfq.getState())){
            throw new BusinessException("state_of_rfq_not_valid");
        }
        rfq.setNetTotalCost(updateCommand.getNetTotalCost());
        rfq.setOtherCost(updateCommand.getOtherCost() == null ? BigDecimal.ZERO : updateCommand.getOtherCost());
        rfq.setTotalAmount(updateCommand.getTotalAmount());
        rfq.setTotalAmountInWord(updateCommand.getTotalAmountInWord());
        rfq.setVatAmount(updateCommand.getVatAmount());
        rfq.setVatPercent(updateCommand.getVatPercent());
        rfq.setCurrencyCode(updateCommand.getCurrencyCode());
        rfq.setOtherCostRemark(updateCommand.getOtherCostRemark());

//        publish event to save data of quotation in item
        VendorRfqUpdateDto updateDto = VendorRfqUpdateDto.builder()
                .actor(actor)
                .rfqNumber(rfq.getRfqNumber())
                .prNumber(rfq.getPrNumber())
                .itemUpdateCommandList(updateCommand.getRfqItems())
                .build();
        applicationEventPublisher.publishEvent(new VendorRfqUpdateEvent(companyId, updateDto));

        return MapperUtils.map(requestForQuotationRepository.save(rfq), RequestForQuotationDto.class);
    }

    // push RFQ to SAP
    @Transactional
    public void integrateQuotation(Long companyId, String actor, RfqIntegrateCommand command) {
        LOGGER.info("Integrate rfq information to SAP");
        List<RequestForQuotation> requestForQuotations = requestForQuotationRepository.findByCompanyIdAndRfqNumberInAndState
                (companyId, command.getRfqNumbers(), RequestForQuotationEnum.SENT_QUOTE_VALID.getValue());
        if (requestForQuotations.isEmpty()) {
            throw new BusinessException("state_all_rfq_invalid");
        }
        List<RFQPushCommand> request = new ArrayList<>();
        List<String> validRfqNumbers = requestForQuotations.stream().map(RequestForQuotation::getRfqNumber).collect(Collectors.toList());

        List<RequestForQuotationItem> rfqItems = requestForQuotationItemRepository.findByCompanyIdAndRfqNumberIn(companyId, validRfqNumbers);
        Map<String, List<RequestForQuotationItem>> map = new HashMap<>();
        for (RequestForQuotation rfq : requestForQuotations) {
            if (!map.containsKey(rfq.getRfqNumber())) {
                List<RequestForQuotationItem> items = rfqItems.stream()
                        .filter(o -> o.getRfqNumber().equals(rfq.getRfqNumber()))
                        .collect(Collectors.toList());
                map.put(rfq.getRfqNumber(), items);
            }
        }

        for (Map.Entry<String, List<RequestForQuotationItem>> entry : map.entrySet()) {
            for (RequestForQuotation rfq : requestForQuotations) {
                if (rfq.getRfqNumber().equals(entry.getKey())) {
                    RFQContentPushCommand contentPushCommand = MapperUtils.map(rfq, RFQContentPushCommand.class);
                    List<RFQItemPushCommand> itemPushCommand = MapperUtils.map(entry.getValue(), RFQItemPushCommand.class);
                    RFQPushCommand pushCommand = RFQPushCommand.builder()
                            .rfqContentPushCommand(contentPushCommand)
                            .rfqItemPushCommands(itemPushCommand)
                            .build();
                    request.add(pushCommand);
                }
            }
        }

//        call internal api to integrate rfq with SAP
        for (RFQPushCommand rfqPushCommand : request) {
            JsonObject payload = JsonObject.mapFrom(rfqPushCommand);

            push.pushData(companyId, Constants.SYSTEM, "vi", payload, "/eprocure-to-sap/push-rfq");
        }
//        update state of rfq after integrating with SAP successful
        Date now = Date.from(Instant.now());
        for (RequestForQuotation rfq : requestForQuotations) {
            rfq.setState(RequestForQuotationEnum.SENT_QUOTE_TO_SAP.getValue());
            rfq.setUpdateBy(actor);
            rfq.setModifiedDate(now);
        }
        requestForQuotationRepository.saveAll(requestForQuotations);
    }

    @Transactional
    public void updateStateAfterSendRFQ(Long companyId, String actor, String rfqNumber){
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation requestForQuotation = rfqOptional.get();
        requestForQuotation.setState(RequestForQuotationEnum.SENT_RFQ.getValue());
        requestForQuotation.setModifiedDate(Date.from(Instant.now()));
        requestForQuotation.setUpdateBy(actor);
        requestForQuotationRepository.save(requestForQuotation);

//        update process state of pr after sending rfq by cost estimator
        purchaseRequisitionService.updateAfterSendRFQ(companyId, requestForQuotation.getPrNumber());
    }

    @Transactional
    public RequestForQuotationDto updateEvaluationResult(Long companyId, String actor, String rfqNumber, HashMap<String, String> eval) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        rfq.setEvaluationResult(Objects.requireNonNull(CommonStateEnum.of(eval.get("isValid"))).getValue());

        return MapperUtils.map(requestForQuotationRepository.save(rfq), RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto changeState(Long companyId, String actorId, String id, String nextState){
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findById(id);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        rfq.setState(nextState);
        rfq.setUpdateBy(actorId);
        rfq.setModifiedDate(Date.from(Instant.now()));

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", RequestForQuotation.class.getSimpleName());
            put("refId", id);
            put("state", nextState);
            put("executedPerson", rfq.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return MapperUtils.map(requestForQuotationRepository.save(rfq), RequestForQuotationDto.class);
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        RequestForQuotation requestForQuotation = requestForQuotationRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            // check if isValid = yes (in history)
            if (Objects.equals(requestForQuotation.getEvaluationResult(), CommonStateEnum.YES.getValue()))
                nexState = RequestForQuotationEnum.SENT_QUOTE_VALID.getValue();
            else
                nexState = RequestForQuotationEnum.SENT_QUOTE_INVALID.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = RequestForQuotationEnum.REJECT.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = RequestForQuotationEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
//                nexState = RequestForQuotationEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = RequestForQuotationEnum.RECALL.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = RequestForQuotationEnum.RECALL.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, requestForQuotation.getId(), nexState);

        }
    }

    public RequestForQuotation create(RequestForQuotationDto payload, String userId, Long companyId) throws Exception {

        boolean exists = requestForQuotationRepository.existsByRfqNumberAndCompanyId(payload.getRfqNumber(), companyId);
        if (exists) {
            throw new Exception("Request For Quotation with rfqNumber: "+payload.getRfqNumber()+" already exists");
        }
        var requestForQuotation = new RequestForQuotation();
        requestForQuotation = MapperUtils.map(payload, requestForQuotation);
        requestForQuotation.setStatus(com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
        requestForQuotation.setCreateBy(userId);
        requestForQuotation.setCompanyId(companyId);
        requestForQuotation.setUpdateBy(userId);

        return requestForQuotationRepository.save(requestForQuotation);
    }

    public Page<RequestForQuotationDto> filterByBiddingPackageId(Long companyId, String userId, String query, String from, String to, List<String> vendor, String biddingPackageId,
                                                   List<String> state, Pageable pageable) throws ParseException {


        Date fromDate = null;
        Date toDate = null;

        if (from != null) {
            fromDate = DateFormatter.formatDate(from);
        }
        if (to != null) {
            toDate = DateFormatter.formatDate(to);
        }
        if (vendor == null || vendor.isEmpty()) {
            vendor = null;
        }
        if (StringUtils.isEmpty(query)) {
            query = "#";
        }
        if (state == null || state.isEmpty()) {
            state = null;
        }


        Page<RequestForQuotation> requestForQuotationPage = requestForQuotationRepository.filterByPurchaseRequisitionId
                (companyId, query, biddingPackageId, fromDate, toDate, vendor, state, pageable);

//        check quotationDeadline then change status

        List<RequestForQuotationDto> requestForQuotationDtos = MapperUtils.map(requestForQuotationPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(requestForQuotationDtos, pageable, requestForQuotationPage.getTotalElements());
    }

    public List<Map<String, Object>> getListRfqForCostEstimating(Long cid, Map<String, Object> payload) {
        String biddingPackageId = (String) payload.get("biddingPackageId") != null ? (String) payload.get("biddingPackageId") : null;
        if(biddingPackageId == null) {
            throw new BusinessException("bidding_package_id_is_required");
        }
        List<String> listMaterialCode;
        if (payload.get("listMaterialCode") == null || ((List<?>) payload.get("listMaterialCode")).isEmpty())
            listMaterialCode = null;
        else listMaterialCode = (List<String>) payload.get("listMaterialCode");

        if(listMaterialCode == null) {
            throw new BusinessException("list_material_code_is_required");
        }

        List<RequestForQuotation> listRfq = requestForQuotationRepository.findByCompanyIdAndBiddingPackageIdAndStatus(cid, biddingPackageId, Constants.ENTITY_ACTIVE);
        if(listRfq.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        List<String> listRfqNumber = listRfq.stream().map(RequestForQuotation::getRfqNumber).collect(Collectors.toList());
        Map<String, Map<String, Object>> VendorMapper = new HashMap<>();
        listRfq.forEach(rfq -> {
            Map<String, Object> vendor = new HashMap<>();
            vendor.put("vendor", rfq.getVendor());
            vendor.put("vendorFullName", rfq.getVendorFullName());
            vendor.put("vendorShortName", rfq.getVendorShortName());
            VendorMapper.put(rfq.getRfqNumber(), vendor);
        });

        List<RequestForQuotationItem> requestForQuotationItemDtos = requestForQuotationItemRepository.findByCompanyIdAndRfqNumberIn(cid, listRfqNumber);

        List<Map<String, Object>> result = new ArrayList<>();
        for(String materialCode: listMaterialCode) {
            Map<String, Object> item = new HashMap<>();

            List<RequestForQuotationItem> listRfqItem = requestForQuotationItemDtos.stream()
                    .filter(o -> o.getMaterialCode().equals(materialCode))
                    .collect(Collectors.toList());
            List<Map<String, Object>> rfqItem = new ArrayList<>();
            for(RequestForQuotationItem rfqItemDto: listRfqItem) {
                Map<String, Object> rfqItemMap = new HashMap<>();
                rfqItemMap.put("rfqNumber", rfqItemDto.getRfqNumber());
                rfqItemMap.put("vendor", VendorMapper.get(rfqItemDto.getRfqNumber()));
                rfqItemMap.put("quantity", rfqItemDto.getQuantity());
                rfqItemMap.put("unit", rfqItemDto.getUnit());
                rfqItemMap.put("netPrice", rfqItemDto.getNetPrice());
                rfqItemMap.put("pricePerUnit", rfqItemDto.getPricePerUnit());
                rfqItemMap.put("netTotalAmount", rfqItemDto.getNetTotalAmount());
                rfqItemMap.put("currencyCode", rfqItemDto.getCurrencyCode());
                rfqItemMap.put("taxAmount", rfqItemDto.getTaxAmount());
                rfqItemMap.put("taxPercent", rfqItemDto.getTaxPercent());
                rfqItemMap.put("totalAmount", rfqItemDto.getTotalAmount());
                rfqItemMap.put("valuationPrice", rfqItemDto.getValuationPrice());

                rfqItem.add(rfqItemMap);
            }
            item.put("materialCode", materialCode);
            item.put("rfqItem", rfqItem);
            result.add(item);

        }
        return result;
    }

//    @Transactional
//    public RequestForQuotationDto quoteReceive(Long companyId, String actor, String rfqNumber, RfqUpdateCommand command) {
//        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
//        if (rfqOptional.isEmpty()) {
//            throw new BusinessException("rfq_not_found");
//        }
//        RequestForQuotation rfq = rfqOptional.get();
//        RequestForQuotation oldRfq = MapperUtils.copy(rfq, new RequestForQuotation());
//        List<String> validState = List.of(RequestForQuotationEnum.NEW.getValue(),
//                RequestForQuotationEnum.SENT_RFQ.getValue(),
//                RequestForQuotationEnum.SENT_QUOTE_LATE.getValue(),
//                RequestForQuotationEnum.RECEIVED_QUOTE.getValue(),
//                RequestForQuotationEnum.NOT_SENT_RFQ.getValue()
//        );
//
//        if (StringUtils.isEmpty(rfq.getState()) || !validState.contains(rfq.getState())) {
//            throw new BusinessException("state_of_rfq_not_valid");
//        }
//        rfq.setRfqTitle(command.getRfqTitle());
//        rfq.setQuotationDeadline(command.getQuotationDeadline());
//        rfq.setModifiedDate(Date.from(Instant.now()));
//        rfq.setUpdateBy(actor);
//        RequestForQuotation save = requestForQuotationRepository.save(rfq);
//
//        // update change history
//        List<ObjectChangeDto> diffs = ObjectDiff.compare(oldRfq, save);
//        Gson gson = new Gson();
//        History history = History.builder()
//                .content(gson.toJson(diffs))
//                .refType(RequestForQuotation.class.getSimpleName())
//                .refId(rfq.getRfqNumber())
//                .action(Constants.ACTION_UPDATE)
//                .createBy(actor)
//                .build();
//        historyRepository.save(history);
//
//        var listItemOld = requestForQuotationItemRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
//        var listRequestForQuotationItemList = command.getListRequestForQuotationItemList();
//
//        List<RequestForQuotationItem> listItemNew = new ArrayList<>();
//
//        listItemOld.forEach(item -> {
//            var found = listItemOld.stream().anyMatch(i -> i.getId().equals(item.getId()));
//            if(!found) {
//                item.setStatus(com.xdp.lib.utils.Constants.ENTITY_INACTIVE);
//                requestForQuotationItemRepository.save(item);
//            }
//        });
//
//        listRequestForQuotationItemList.forEach(item -> {
//            if(item.getId() == null) {
//                item.setRfqNumber(rfqNumber);
//                item.setCreateBy(actor);
//                item.setUpdateBy(actor);
//                item.setCompanyId(companyId);
//                item.setStatus(com.xdp.lib.utils.Constants.ENTITY_ACTIVE);
//                listItemNew.add(item);
//            } else {
//                var prItem = requestForQuotationItemRepository.findById(item.getId()).orElseThrow(
//                        () -> new RuntimeException("Procurement Request Item not found with id: " + item.getId())
//                );
//                MapperUtils.mapIgnoreNull(item, prItem);
//                prItem.setUpdateBy(actor);
//                requestForQuotationItemRepository.save(prItem);
//            }
//        });
//
//        var listNew = requestForQuotationItemRepository.saveAll(listItemNew);
//
//
////        update general comment
//        purchaseRequisitionService.updateGeneralComment(companyId, rfq.getPrNumber(),rfq.getBiddingPackageId(), command.getGeneralComment());
//        return save.toDto(save,listNew);
//    }

}
