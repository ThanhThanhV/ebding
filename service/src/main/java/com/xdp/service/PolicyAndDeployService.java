package com.xdp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.xdp.bsr.exception.BsrException;
import com.xdp.command.PolicyAndDeployCreateCommand;
import com.xdp.command.PolicyAndDeployUpdateCommand;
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

    public PolicyAndDeployService(PolicyAndDeployRepository repository, PolicyDeployAndTeamRepository policyDeployAndTeamRepository, PolicyDeployAndVendorRepository policyDeployAndVendorRepository, StateService stateService) {
        super(repository);
        this.policyDeployAndTeamRepository = policyDeployAndTeamRepository;
        this.policyDeployAndVendorRepository = policyDeployAndVendorRepository;
        this.stateService = stateService;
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
            listTeam.add(policyDeployAndTeam);
        }
        policyDeployAndTeamRepository.saveAll(listTeam);

        result = PolicyAndDeploy.builder()
                .companyId(cid)
                .createBy(uid)
                .biddingId(command.getBiddingId())
                .decisionId(String.valueOf(decisions))
                .estimateReason(command.getEstimateReason())
                .base(command.getBase())
                .state(Constants.NEW)
                .build();

        return repository.save(result);
    }

    @Transactional
    public PolicyAndDeploy updatePolicyAndDeploy(Long cid, String uid, String id, PolicyAndDeployUpdateCommand command) {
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

        policyDeployAndVendorRepository.deleteByBiddingId(id);
        policyDeployAndTeamRepository.deleteByBiddingId(id);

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
            listTeam.add(policyDeployAndTeam);
        }
        policyDeployAndTeamRepository.saveAll(listTeam);

        bidding.setDecisionId(String.valueOf(decisions));
        bidding.setEstimateReason(command.getEstimateReason());
        bidding.setBase(command.getBase());

        return repository.save(bidding);
    }

    public PolicyAndDeployDto getPolicyAndDeploy(Long cid, String uid, String id) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();
        Optional<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(id);


        if (checkEbidding.isEmpty()) {
            return new PolicyAndDeployDto();
        }

        PolicyAndDeploy bidding = checkEbidding.get();

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingId(id);
        List<PolicyDeployAndTeam> deploymentTeams = policyDeployAndTeamRepository.findByBiddingId(id);

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor i : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(i, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam i : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(i, DeploymentTeamDto.class);
            listTeams.add(team);
        }

        result.setBiddingId(id);
        result.setDecisionId(List.of(bidding.getDecisionId().split(",")));
        result.setEstimateReason(bidding.getEstimateReason());
        result.setBase(bidding.getBase());
        result.setState(bidding.getState());
        result.setVendor(listVendors);
        result.setDeploymentTeam(listTeams);
        return result;
    }

    public PolicyAndDeployDto changeStatePolicyAndDeploy(Long cid, String uid, String id, String state) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();
        Optional<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(id);


        if (checkEbidding.isEmpty()) {
            throw new BsrException("400", "policy_deploy_is_not_existed");
        }
        PolicyAndDeploy bidding = checkEbidding.get();

        boolean states = stateService.checkNextState(Constants.POLICY_AND_DEPLOY,Constants.POLICY_AND_DEPLOY, state);
        if (states) {
            bidding.setState(state);
        } else {
            throw new BsrException("400", "Cannot change state");
        }

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingId(id);
        List<PolicyDeployAndTeam> deploymentTeams = policyDeployAndTeamRepository.findByBiddingId(id);

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor i : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(i, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam i : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(i, DeploymentTeamDto.class);
            listTeams.add(team);
        }
        repository.save(bidding);

        result.setBiddingId(id);
        result.setDecisionId(List.of(bidding.getDecisionId().split(",")));
        result.setEstimateReason(bidding.getEstimateReason());
        result.setBase(bidding.getBase());
        result.setState(bidding.getState());
        result.setVendor(listVendors);
        result.setDeploymentTeam(listTeams);
        return result;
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
