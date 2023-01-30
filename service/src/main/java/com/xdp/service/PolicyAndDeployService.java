package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.PolicyAndDeployCreateCommand;
import com.xdp.command.PolicyAndDeployUpdateCommand;
import com.xdp.dto.CheckDeployAndPolicyDto;
import com.xdp.dto.DeploymentTeamDto;
import com.xdp.dto.PolicyAndDeployDto;
import com.xdp.dto.VendorPolicyAndDeployDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PolicyDeployAndTeam;
import com.xdp.model.PolicyDeployAndVendor;
import com.xdp.repository.PolicyAndDeployRepository;
import com.xdp.repository.PolicyDeployAndTeamRepository;
import com.xdp.repository.PolicyDeployAndVendorRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Service
@Log4j2
public class PolicyAndDeployService extends BaseService<PolicyAndDeploy, String, PolicyAndDeployRepository> implements Loggable {

    private final PolicyDeployAndTeamRepository policyDeployAndTeamRepository;
    private final PolicyDeployAndVendorRepository policyDeployAndVendorRepository;

    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;

    public PolicyAndDeployService(PolicyAndDeployRepository repository,
                                  PolicyDeployAndTeamRepository policyDeployAndTeamRepository,
                                  PolicyDeployAndVendorRepository policyDeployAndVendorRepository,
                                  StateService stateService,
                                  BiddingPackageService biddingPackageService) {
        super(repository);
        this.policyDeployAndTeamRepository = policyDeployAndTeamRepository;
        this.policyDeployAndVendorRepository = policyDeployAndVendorRepository;
        this.stateService = stateService;
        this.biddingPackageService = biddingPackageService;
    }

    public PolicyAndDeploy createPolicyAndDeploy(Long cid, String uid, PolicyAndDeployCreateCommand command) {

        PolicyAndDeploy result;

        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        List<PolicyDeployAndVendor> listVendor = new ArrayList<>();

        Optional<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdAndStateIn(command.getBiddingId(),
                List.of(Constants.NEW, Constants.PENDING, Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE));
        if (checkEbidding.isPresent()) {
            throw new BsrException(Constants.BAD_REQUEST, "policy_deploy_is_existed");
        }

        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        result = PolicyAndDeploy.builder()
                .companyId(cid)
                .createBy(uid)
                .biddingId(command.getBiddingId())
                .decisionId(String.valueOf(decisions))
                .estimateReason(command.getEstimateReason())
                .base(command.getBase())
                .state(Constants.NEW)
                .build();

        PolicyAndDeploy response = repository.save(result);

        for (VendorPolicyAndDeployDto dto : command.getVendor()) {
            PolicyDeployAndVendor item = new PolicyDeployAndVendor();
            item.setBiddingId(command.getBiddingId());
            item.setVendorId(dto.getVendorId());
            item.setVendorCode(dto.getVendorCode());
            item.setVendorName(dto.getVendorName());
            item.setVendorMail(dto.getVendorMail());
            item.setVendorPhone(dto.getVendorPhone());
            item.setReportNumber(dto.getReportNumber());
            item.setReportDate(dto.getReportDate());
            item.setReason(dto.getReason());
            item.setStatus(1);
            item.setPolicyDeployId(response.getId());
            listVendor.add(item);
        }
        policyDeployAndVendorRepository.saveAll(listVendor);


        for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
            PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
            policyDeployAndTeam.setBiddingId(command.getBiddingId());
            policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
            policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
            policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
            policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
            policyDeployAndTeam.setRole(dto.getRole());
            policyDeployAndTeam.setTime(dto.getTime());
            policyDeployAndTeam.setStatus(1);
            policyDeployAndTeam.setPolicyDeployId(response.getId());
            policyDeployAndTeam.setDescription(dto.getDescription());
            policyDeployAndTeam.setGender(dto.getGender());
            policyDeployAndTeam.setEmail(dto.getEmail());
            listTeam.add(policyDeployAndTeam);
        }
        policyDeployAndTeamRepository.saveAll(listTeam);

        return response;
    }

    @Transactional
    public PolicyAndDeployUpdateCommand updatePolicyAndDeploy(Long cid, String uid, String id, PolicyAndDeployUpdateCommand command) {
        StringBuilder decisions = new StringBuilder();
        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        List<PolicyDeployAndVendor> listVendor = new ArrayList<>();

        Optional<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdAndStateIn(id,
                List.of(Constants.NEW, Constants.RETRIEVE, Constants.REJECT));

        if (checkEbidding.isEmpty()) {
            throw new BsrException("400", "policy_deploy_is_not_existed");
        }

        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        policyDeployAndVendorRepository.deleteByBiddingIdAndPolicyDeployId(id, checkEbidding.get().getId());
        policyDeployAndTeamRepository.deleteByBiddingIdAndPolicyDeployId(id, checkEbidding.get().getId());

        PolicyAndDeploy bidding = checkEbidding.get();

        for (VendorPolicyAndDeployDto dto : command.getVendor()) {
            PolicyDeployAndVendor item = new PolicyDeployAndVendor();
            item.setBiddingId(id);
            item.setVendorId(dto.getVendorId());
            item.setVendorCode(dto.getVendorCode());
            item.setVendorName(dto.getVendorName());
            item.setVendorMail(dto.getVendorMail());
            item.setVendorPhone(dto.getVendorPhone());
            item.setReportNumber(dto.getReportNumber());
            item.setReportDate(dto.getReportDate());
            item.setReason(dto.getReason());
            item.setPolicyDeployId(checkEbidding.get().getId());
            listVendor.add(item);
        }
        policyDeployAndVendorRepository.saveAll(listVendor);


        for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
            PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
            policyDeployAndTeam.setBiddingId(id);
            policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
            policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
            policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
            policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
            policyDeployAndTeam.setRole(dto.getRole());
            policyDeployAndTeam.setTime(dto.getTime());
            policyDeployAndTeam.setPolicyDeployId(checkEbidding.get().getId());
            policyDeployAndTeam.setDescription(dto.getDescription());
            policyDeployAndTeam.setGender(dto.getGender());
            policyDeployAndTeam.setEmail(dto.getEmail());
            listTeam.add(policyDeployAndTeam);
        }
        policyDeployAndTeamRepository.saveAll(listTeam);

        bidding.setDecisionId(String.valueOf(decisions));
        bidding.setEstimateReason(command.getEstimateReason());
        bidding.setBase(command.getBase());

        repository.save(bidding);
        return command;
    }

    public PolicyAndDeployDto getPolicyAndDeployId(Long cid, String uid, String id) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();

        Optional<PolicyAndDeploy> checkEbidding = repository.findById(id);

        if (checkEbidding.isEmpty()){
            return new PolicyAndDeployDto();
        }

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(checkEbidding.get().getBiddingId(), checkEbidding.get().getId());
        List<PolicyDeployAndTeam> deploymentTeams = policyDeployAndTeamRepository.findByBiddingIdAndPolicyDeployId(checkEbidding.get().getBiddingId(), checkEbidding.get().getId());

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            listTeams.add(team);
        }

        result.setId(checkEbidding.get().getId());
        result.setBiddingId(id);
        result.setDecisionId(List.of(checkEbidding.get().getDecisionId().split(",")));
        result.setEstimateReason(checkEbidding.get().getEstimateReason());
        result.setBase(checkEbidding.get().getBase());
        result.setState(checkEbidding.get().getState());
        result.setVendor(listVendors);
        result.setCancelReason(checkEbidding.get().getCancelReason());
        result.setDeploymentTeam(listTeams);
        result.setCreateDate(checkEbidding.get().getCreateDate());

        return result;
    }

    public List getPolicyAndDeploy(Long cid, String uid, String id) {
        List<PolicyAndDeployDto> response = new ArrayList<>();
        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdOrderByCreateDateDesc(id);

        if (checkEbidding.isEmpty()) {
            return new ArrayList();
        }
        for (int i = 0; i < checkEbidding.size(); i++) {

            PolicyAndDeployDto result = new PolicyAndDeployDto();

            List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(id, checkEbidding.get(i).getId());
            List<PolicyDeployAndTeam> deploymentTeams = policyDeployAndTeamRepository.findByBiddingIdAndPolicyDeployId(id, checkEbidding.get(i).getId());

            List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
            List<DeploymentTeamDto> listTeams = new ArrayList<>();
            for (PolicyDeployAndVendor j : vendors) {
                VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
                listVendors.add(vendor);
            }

            for (PolicyDeployAndTeam j : deploymentTeams) {
                DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
                listTeams.add(team);
            }

            result.setId(checkEbidding.get(i).getId());
            result.setVersion(Constants.NAME.concat(String.valueOf(i + 1)));
            result.setBiddingId(id);
            result.setDecisionId(List.of(checkEbidding.get(i).getDecisionId().split(",")));
            result.setEstimateReason(checkEbidding.get(i).getEstimateReason());
            result.setBase(checkEbidding.get(i).getBase());
            result.setState(checkEbidding.get(i).getState());
            result.setVendor(listVendors);
            result.setCancelReason(checkEbidding.get(i).getCancelReason());
            result.setDeploymentTeam(listTeams);
            result.setCreateDate(checkEbidding.get(i).getCreateDate());

            response.add(result);
        }


        return response;
    }

    public PolicyAndDeployDto changeStatePolicyAndDeploy(Long cid, String uid, String id, String state, String cancelReason) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();
        Optional<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdAndStateIn(id,
                List.of(Constants.NEW, Constants.PENDING, Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE));

        if (checkEbidding.isEmpty()) {
            throw new BsrException("400", "policy_deploy_is_not_existed");
        }
        PolicyAndDeploy bidding = checkEbidding.get();

        boolean states = stateService.checkNextState(Constants.POLICY_AND_DEPLOY, Constants.POLICY_AND_DEPLOY, state);
        if (states) {
            bidding.setState(state);
            if (state.equals(Constants.CANCELED_EPROCURE)) {
                bidding.setCancelReason(cancelReason);
            }
        } else {
            throw new BsrException("400", "policy_deploy_cannot_change_state");
        }
        repository.save(bidding);

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(id, bidding.getId());
        List<PolicyDeployAndTeam> deploymentTeams = policyDeployAndTeamRepository.findByBiddingIdAndPolicyDeployId(id,  bidding.getId());

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            listTeams.add(team);
        }

        result = MapperUtils.map(bidding, PolicyAndDeployDto.class);
        result.setVendor(listVendors);
        result.setDeploymentTeam(listTeams);
        result.setNextStates(stateService.getNextState(Constants.POLICY_AND_DEPLOY, Constants.POLICY_AND_DEPLOY, state));
//        update state of bidding package after policy deploy is approved
        if(Constants.APPROVED.equals(state)){
            biddingPackageService.changeState(cid, uid, bidding.getBiddingId(),
                    BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue(), null);
        }
        return result;
    }


    public CheckDeployAndPolicyDto checkCreatePolicyAndDeploy(Long cid, String uid, String biddingType) {
        CheckDeployAndPolicyDto check = new CheckDeployAndPolicyDto();

        check.setHaveDeployAndPolicy(true);
        check.setHavePolicy(true);

        StringBuilder notPolicy = new StringBuilder();
        notPolicy.append("DOMESTIC_OPEN_BIDDING").append(",")
                .append("INTERNATIONAL_OPEN_BIDDING").append(",")
                .append("DOMESTIC_NORMAL_COMPETITIVE_OFFER").append(",")
                .append("REGULAR_FOREIGN_COMPETITIVE_OFFER").append(",");

        StringBuilder notDeployAndPolicy = new StringBuilder();
        notDeployAndPolicy.append("DIRECT_PURCHASE").append(",")
                .append("COMPARE_COMPETITIVE_QUOTE").append(",");

        if (String.valueOf(notDeployAndPolicy).contains(biddingType)) {
            check.setHaveDeployAndPolicy(false);
            check.setHavePolicy(false);

        } else {
            if (String.valueOf(notPolicy).contains(biddingType)) {
                check.setHavePolicy(true);
            }
        }
        return check;
    }

    private String[] getState(String currentState) {
        List<String> list = new ArrayList<>();
        if (currentState.equals(Constants.NEW)) {
            return new String[]{Constants.PENDING};
        } else if (currentState.equals(Constants.PENDING)) {
            return new String[]{Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE, Constants.CANCELED_EOFFICE};
        } else if (currentState.equals(Constants.APPROVED)) {
            return new String[]{Constants.CANCELED_EPROCURE};
        } else if (currentState.equals(Constants.REJECT)) {
            return new String[]{Constants.PENDING};
        } else if (currentState.equals(Constants.CANCELED_EPROCURE)) {
            return new String[]{};
        } else if (currentState.equals(Constants.CANCELED_EOFFICE)) {
            return new String[]{};
        } else if (currentState.equals(Constants.RETRIEVE)) {
            return new String[]{Constants.PENDING};
        } else return new String[]{};
    }

}
