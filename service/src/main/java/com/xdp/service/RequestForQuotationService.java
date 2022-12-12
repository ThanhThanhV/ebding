package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.RequestForQuotationDto;
import com.xdp.dto.RequestForQuotationCreateDto;
import com.xdp.dto.VendorRfqUpdateDto;
import com.xdp.event.RfqCreateEvent;
import com.xdp.event.VendorRfqUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.RequestForQuotation;
import com.xdp.model.RequestForQuotationItem;
import com.xdp.repository.RequestForQuotationItemRepository;
import com.xdp.repository.RequestForQuotationRepository;
import com.xdp.utils.enums.RequestOfQuotationEnum;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestForQuotationService implements Loggable {
    private final RequestForQuotationRepository requestForQuotationRepository;
    private final RequestForQuotationItemRepository requestForQuotationItemRepository;
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final PushToSap push;

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    public RequestForQuotationDto findOne(Long companyId, String rfqNumber) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        RequestForQuotationDto rfqDto = MapperUtils.map(rfq, RequestForQuotationDto.class);
        rfqDto.setPurchaseRequisition(purchaseRequisitionService.findByPrNumber(companyId, rfq.getPrNumber()));
        return rfqDto;
    }

    @Transactional(readOnly = true)
    public Page<RequestForQuotationDto> filterByVendor(Long companyId, String uid, String vendor,
                                                       List<String> state, String query, Pageable pageable) {
        if (state == null || state.isEmpty()) {
            state = null;
        }
        Page<RequestForQuotation> rfqPage = requestForQuotationRepository.filterByVendor
                (companyId, vendor, query, state, pageable);
        List<RequestForQuotationDto> rfqDtos = MapperUtils.map(rfqPage.getContent(), RequestForQuotationDto.class);
        return new PageImpl(rfqDtos, pageable, rfqPage.getTotalElements());
    }

    @Transactional
    public RequestForQuotationDto update(Long companyId, String actor, String rfqNumber, @Valid RfqUpdateCommand command) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        if (!RequestOfQuotationEnum.NEW.getValue().equals(rfq.getState())) {
            throw new BusinessException("state_of_rfq_not_valid");
        }
        rfq.setRfqTitle(command.getRfqTitle());
        rfq.setQuotationDeadline(command.getQuotationDeadline());
        rfq.setModifiedDate(Date.from(Instant.now()));
        rfq.setUpdateBy(actor);
        RequestForQuotation save = requestForQuotationRepository.save(rfq);
//        update general comment
        purchaseRequisitionService.updateGeneralComment(companyId, rfq.getPrNumber(), command.getGeneralComment());
        return MapperUtils.map(save, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto pushRFQ(Long companyId, String actor, String rfqNumber) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
        if (!RequestOfQuotationEnum.NEW.getValue().equals(rfq.getState())) {
            throw new BusinessException("state_of_rfq_not_valid");
        }

        rfq.setState(RequestOfQuotationEnum.RECEIVED_QUOTE.getValue());

        RequestForQuotation save = requestForQuotationRepository.save(rfq);

        List<RequestForQuotationItem> items = requestForQuotationItemRepository.findByCompanyIdAndRfqNumber(companyId, rfqNumber);

        RFQPushCommand rfqPushCommand = new RFQPushCommand();
        List<RFQItemPushCommand> rfqItemPushCommand = new ArrayList<>();


        RFQContentPushCommand rfqContentPushCommand = new RFQContentPushCommand();
        rfqPushCommand.setRfqContentPushCommand(
                rfqContentPushCommand
                        .builder()
                        .rfqNumber(rfq.getRfqNumber())
                        .rfqType(rfq.getRfqType())
                        .prNumber(rfq.getPrNumber())
                        .vendor(rfq.getVendor())
                        .vendorShortName(rfq.getVendorShortName())
                        .vendorFullName(rfq.getVendorFullName())
                        .email(rfq.getEmail())
                        .phoneNumber(rfq.getPhoneNumber())
                        .city(rfq.getCity())
                        .street(rfq.getStreet())
                        .taxIdentificationNumber(rfq.getTaxIdentificationNumber())
                        .internationalCallingCode(rfq.getInternationalCallingCode())
                        .quotationDeadline(rfq.getQuotationDeadline())
                        .state(rfq.getState())
                        .rfqTitle(rfq.getRfqTitle())
                        .divisionRefNo(rfq.getDivisionRefNo())
                        .estimator(rfq.getEstimator())
                        .publishDate(rfq.getPublishDate())
                        .currencyCode(rfq.getCurrencyCode())
                        .netTotalCost(rfq.getNetTotalCost())
                        .otherCost(rfq.getOtherCost())
                        .totalAmount(rfq.getTotalAmount())
                        .totalAmountInWord(rfq.getTotalAmountInWord())
                        .build());

        for (RequestForQuotationItem i : items) {
            RFQItemPushCommand value = new RFQItemPushCommand();
            rfqItemPushCommand.add(value.builder()
                    .prNumber(i.getPrNumber())
                    .rfqNumber(i.getRfqNumber())
                    .itemNumber(i.getItemNumber())
                    .prItemNumber(i.getPrItemNumber())
                    .materialCode(i.getMaterialCode())
                    .name(i.getName())
                    .description(i.getDescription())
                    .remark(i.getRemark())
                    .plannedDeliveryTime(i.getPlannedDeliveryTime())
                    .quantity(i.getQuantity())
                    .unit(i.getUnit())
                    .netPrice(i.getNetPrice())
                    .perUnit(i.getPerUnit())
                    .currencyCode(i.getCurrencyCode())
                    .netTotalAmount(i.getNetTotalAmount())
                    .serialNumber(i.getSerialNumber())
                    .oem(i.getOem())
                    .build());
        }

        rfqPushCommand.setRfqItemPushCommands(rfqItemPushCommand);

        JsonObject payload = JsonObject.mapFrom(rfqPushCommand);

        push.pushData(companyId, Constants.SYSTEM, "vi", payload, "/bsr-sync/eprocure-to-sap/push-rfq");
        return MapperUtils.map(save, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto create(Long companyId, String actor, RequestOfQuotationCreateCommand createCommand) {
        RfqCreateCommand command = createCommand.getRfqCreateCommand();
        List<RfqItemCreateCommand> itemCreateCommands = createCommand.getItemCreateCommands();
        if (itemCreateCommands.isEmpty()) {
            throw new BusinessException("rfq_item_empty");
        }
        RfqItemCreateCommand firstItemCreateCommand = itemCreateCommands.get(0);
        String prNumber = firstItemCreateCommand.getPrNumber();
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
                .state(command.getState())
                .rfqTitle(command.getRfqTitle())
                .divisionRefNo(command.getDivisionRefNo())
                .estimator(command.getEstimator())
                .createBy(actor)
                .build();
        RequestForQuotation savedRfq = requestForQuotationRepository.save(rfq);

//        publish event to save data of item in rfq
        RequestForQuotationCreateDto createDto = RequestForQuotationCreateDto
                .builder()
                .actor(actor)
                .rfqNumber(rfq.getRfqNumber())
                .items(createCommand.getItemCreateCommands())
                .build();
        applicationEventPublisher.publishEvent(new RfqCreateEvent(companyId, createDto));

        return MapperUtils.map(savedRfq, RequestForQuotationDto.class);
    }

    @Transactional
    public RequestForQuotationDto updateQuotationByVendor(Long companyId, String actor, String rfqNumber, VendorRfqUpdateCommand updateCommand) {
        Optional<RequestForQuotation> rfqOptional = requestForQuotationRepository.findByCompanyIdAndVendorAndRfqNumber
                (companyId, updateCommand.getVendor(), rfqNumber);
        if (rfqOptional.isEmpty()) {
            throw new BusinessException("rfq_not_found");
        }
        RequestForQuotation rfq = rfqOptional.get();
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

    @Transactional
    public void integrateQuotation(Long companyId, String actor, RfqIntegrateCommand command) {
        getLogger().info("Integrate rfq information to SAP");
        List<RequestForQuotation> requestForQuotations = requestForQuotationRepository.findByCompanyIdAndRfqNumberInAndState
                (companyId, command.getRfqNumbers(), RequestOfQuotationEnum.SENT_QUOTE_VALID.getValue());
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


//        update state of rfq after integrating with SAP successful
        Date now = Date.from(Instant.now());
        for (RequestForQuotation rfq : requestForQuotations) {
            rfq.setState(RequestOfQuotationEnum.SENT_QUOTE_TO_SAP.getValue());
            rfq.setUpdateBy(actor);
            rfq.setModifiedDate(now);
        }
        requestForQuotationRepository.saveAll(requestForQuotations);
    }
}
