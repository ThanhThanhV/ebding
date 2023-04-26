package com.xdp.service;

import com.xdp.command.RfqIntegrateCommand;
import com.xdp.command.SingleContractCommand;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.SingleContract;
import com.xdp.model.SingleContractItem;
import com.xdp.repository.SingleContractItemRepository;
import com.xdp.repository.SingleContractRepository;
import com.xdp.utils.constant.Constants;
import io.vertx.core.json.JsonObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SingleContractService extends BaseService<SingleContract, String, SingleContractRepository> implements Loggable {
    private final PushToSap push;
    private final SingleContractItemRepository singleContractItemRepository;

    public SingleContractService(SingleContractRepository repository, PushToSap push, SingleContractItemRepository singleContractItemRepository) {
        super(repository);
        this.push = push;
        this.singleContractItemRepository = singleContractItemRepository;
    }


    public SingleContract createContract(Long cid, String uid, SingleContractCommand command) {

//        List<SingleContract> check = repository.findByBiddingCodeAndPartCode(command.getBiddingCode(), command.getPartCode(), Constants.ENTITY_ACTIVE);

//        if (check.isEmpty()){
//        }

        StringBuilder partCode = new StringBuilder();
        if (!(command.getPartCode() == null || command.getPartCode().size() == 0)) {
            for (String a : command.getPartCode()) {
                partCode.append(a).append(";");
            }
        }

        SingleContract singleContract = SingleContract.builder()
                .contractNumber(command.getContractNumber())
                .contractName(command.getContractName())
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .biddingPrice(command.getBiddingPrice())
                .biddingCurrency(command.getBiddingCurrency())
                .orderType(command.getOrderType())
                .contractType(command.getContractType())
                .warrantyPeriod(command.getWarrantyPeriod())
                .warrantyPeriodUnit(command.getWarrantyPeriodUnit())
                .note(command.getNote())

                .partCode(String.valueOf(partCode))
                .companyNameA(command.getCompanyNameA())
                .addressA(command.getAddressA())
                .pronounceA(command.getPronounceA())
                .representA(command.getRepresentA())
                .roleA(command.getRoleA())
                .authorNumberA(command.getAuthorNumberA())
                .authorDateA(command.getAuthorDateA())
                .phoneNumberA(command.getPhoneNumberA())
                .faxA(command.getFaxA())
                .bankNumberA(command.getBankNumberA())
                .bankA(command.getBankA())
                .bankBranchA(command.getBankBranchA())
                .taxCodeA(command.getTaxCodeA())

                .companyNameB(command.getCompanyNameB())
                .addressB(command.getAddressB())
                .representB(command.getRepresentB())
                .roleB(command.getRoleB())
                .phoneNumberB(command.getPhoneNumberB())
                .faxB(command.getFaxB())
                .bankNumberB(command.getBankNumberB())
                .bankB(command.getBankB())
                .bankBranchB(command.getBankBranchB())
                .taxCodeB(command.getTaxCodeB())

                .jointName(command.getJointName())
                .companyNameJoint(command.getCompanyNameJoint())
                .addressJoint(command.getAddressJoint())
                .representJoint(command.getRepresentJoint())
                .roleJoint(command.getRoleJoint())
                .phoneNumberJoint(command.getPhoneNumberJoint())
                .faxJoint(command.getFaxJoint())
                .bankNumberJoint(command.getBankNumberJoint())
                .bankJoint(command.getBankJoint())
                .bankBranchJoint(command.getBankBranchJoint())
                .taxCodeJoint(command.getTaxCodeJoint())

                .guaranteeValidity(command.getGuaranteeValidity())
                .bidCoverValue(command.getBidCoverValue())
                .provisionalValue(command.getProvisionalValue())
                .processTime(command.getProcessTime())
                .processTimeUnit(command.getProcessTimeUnit())
                .currencyPay(command.getCurrencyPay())
                .paymentMethod(command.getPaymentMethod())
                .deliveryTime(command.getDeliveryTime())
                .deliveryUnit(command.getDeliveryUnit())
                .mileStone(command.getMileStone())
                .validContract(command.getValidContract())
                .validContractUnit(command.getValidContractUnit())
                .paymentTime(command.getPaymentTime())
                .warehouse(command.getWarehouse())
                .needDocument(command.getNeedDocument())
                .paymentDetail(command.getPaymentDetail())

                .build();
        SingleContract result = repository.save(singleContract);

        List<SingleContractItem> itemList = new ArrayList<>();
        for (SingleContractItem detail : command.getItems()) {
            SingleContractItem itemSave = MapperUtils.map(detail, SingleContractItem.class);
            itemSave.setSingleContractId(result.getId());
            itemList.add(itemSave);
        }

        singleContractItemRepository.saveAll(itemList);

        return result;
    }

    public SingleContract updateContract(Long cid, String uid, String id, SingleContractCommand command) {

//        List<SingleContract> check = repository.findByBiddingCodeAndPartCode(command.getBiddingCode(), command.getPartCode(), Constants.ENTITY_ACTIVE);

//        if (check.isEmpty()){
//        }
        Optional<SingleContract> check = repository.findById(id);
        SingleContract singleContract = check.get();

        StringBuilder partCode = new StringBuilder();
        if (!(command.getPartCode() == null || command.getPartCode().size() == 0)) {
            for (String a : command.getPartCode()) {
                partCode.append(a).append(";");
            }
        }

        singleContract.setContractNumber(command.getContractNumber());
        singleContract.setContractName(command.getContractName());
        singleContract.setBiddingCode(command.getBiddingCode());
        singleContract.setBiddingName(command.getBiddingName());
        singleContract.setBiddingPrice(command.getBiddingPrice());
        singleContract.setOrderType(command.getOrderType());
        singleContract.setContractType(command.getContractType());
        singleContract.setWarrantyPeriod(command.getWarrantyPeriod());
        singleContract.setWarrantyPeriodUnit(command.getWarrantyPeriodUnit());
        singleContract.setNote(command.getNote());

        singleContract.setPartCode(String.valueOf(partCode));
        singleContract.setCompanyNameA(command.getCompanyNameA());
        singleContract.setAddressA(command.getAddressA());
        singleContract.setPronounceA(command.getPronounceA());
        singleContract.setRepresentA(command.getRepresentA());
        singleContract.setRoleA(command.getRoleA());
        singleContract.setAuthorNumberA(command.getAuthorNumberA());
        singleContract.setAuthorDateA(command.getAuthorDateA());
        singleContract.setPhoneNumberA(command.getPhoneNumberA());
        singleContract.setFaxA(command.getFaxA());
        singleContract.setBankNumberA(command.getBankNumberA());
        singleContract.setBankA(command.getBankA());
        singleContract.setBankBranchA(command.getBankBranchA());
        singleContract.setTaxCodeA(command.getTaxCodeA());

        singleContract.setCompanyNameB(command.getCompanyNameB());
        singleContract.setAddressB(command.getAddressB());
        singleContract.setRepresentB(command.getRepresentB());
        singleContract.setRoleB(command.getRoleB());
        singleContract.setPhoneNumberB(command.getPhoneNumberB());
        singleContract.setFaxB(command.getFaxB());
        singleContract.setBankNumberB(command.getBankNumberB());
        singleContract.setBankB(command.getBankB());
        singleContract.setBankBranchB(command.getBankBranchB());
        singleContract.setTaxCodeB(command.getTaxCodeB());

        singleContract.setJointName(command.getJointName());
        singleContract.setCompanyNameJoint(command.getCompanyNameJoint());
        singleContract.setAddressJoint(command.getAddressJoint());
        singleContract.setRepresentJoint(command.getRepresentJoint());
        singleContract.setRoleJoint(command.getRoleJoint());
        singleContract.setPhoneNumberJoint(command.getPhoneNumberJoint());
        singleContract.setFaxJoint(command.getFaxJoint());
        singleContract.setBankNumberJoint(command.getBankNumberJoint());
        singleContract.setBankJoint(command.getBankJoint());
        singleContract.setBankBranchJoint(command.getBankBranchJoint());
        singleContract.setTaxCodeJoint(command.getTaxCodeJoint());

        singleContract.setGuaranteeValidity(command.getGuaranteeValidity());
        singleContract.setBidCoverValue(command.getBidCoverValue());
        singleContract.setProvisionalValue(command.getProvisionalValue());
        singleContract.setProcessTime(command.getProcessTime());
        singleContract.setProcessTimeUnit(command.getProcessTimeUnit());
        singleContract.setCurrencyPay(command.getCurrencyPay());
        singleContract.setPaymentMethod(command.getPaymentMethod());
        singleContract.setDeliveryTime(command.getDeliveryTime());
        singleContract.setDeliveryUnit(command.getDeliveryUnit());
        singleContract.setMileStone(command.getMileStone());
        singleContract.setValidContract(command.getValidContract());
        singleContract.setValidContractUnit(command.getValidContractUnit());
        singleContract.setPaymentTime(command.getPaymentTime());
        singleContract.setWarehouse(command.getWarehouse());
        singleContract.setNeedDocument(command.getNeedDocument());
        singleContract.setPaymentDetail(command.getPaymentDetail());

        repository.save(singleContract);

        List<SingleContractItem> listItem = singleContractItemRepository.findBySingleContractIdAndStatus(id, Constants.ENTITY_ACTIVE);

        for (SingleContractItem detail : command.getItems()) {
            for (SingleContractItem item : listItem) {
                if (detail.getId().equals(item.getId())) {
                    item.setProducer(detail.getProducer());
                    item.setEquipmentCode(detail.getEquipmentCode());
                    item.setTagCode(item.getTagCode());
                    item.setWOCode(item.getWOCode());
                    item.setWOdescription(item.getWOdescription());
                }
            }
        }

        singleContractItemRepository.saveAll(listItem);

        return singleContract;
    }

    public List<SingleContract> findAll(Long cid, String uid, SingleContractFilterCommand command) {
        List<SingleContract> list = repository.findAll();
        return list;
    }

    public SingleContract findById(Long cid, String uid, String id) {
        Optional<SingleContract> list = repository.findById(id);
        return list.get();
    }

    // push PO to SAP
    @Transactional
    public void integratePO(Long cid, String uid, RfqIntegrateCommand command) {

        JsonObject payload = JsonObject.mapFrom(command);

        push.pushData(cid, Constants.SYSTEM, "vi", payload, "/eprocure-to-sap/push-rfq");
    }
}
