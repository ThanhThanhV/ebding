package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.PolicyAndDeployCreateCommand;
import com.xdp.command.PolicyAndDeployUpdateCommand;
import com.xdp.dto.DeploymentTeamDto;
import com.xdp.dto.PolicyAndDeployDto;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.repository.PolicyAndDeployRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Service
@Log4j2
public class PolicyAndDeployService extends BaseService<PolicyAndDeploy, String, PolicyAndDeployRepository> implements Loggable {
    public PolicyAndDeployService(PolicyAndDeployRepository repository) {
        super(repository);
    }

    public List createPolicyAndDeploy(Long cid, String uid, PolicyAndDeployCreateCommand command) {

        List<PolicyAndDeploy> result = new ArrayList<>();

        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(command.getBiddingId());
        if (!checkEbidding.isEmpty()) {
            throw new BsrException(Constants.BAD_REQUEST, "policy_deploy_is_existed");
        }

        for (DeploymentTeamDto deploymentTeam : command.getDeploymentTeam()) {

            StringBuilder vendors = new StringBuilder();
            StringBuilder employees = new StringBuilder();
            for (String a : command.getVendor()) {
                vendors.append(a).append(",");
            }

            for (String a : deploymentTeam.getEmployeeId()) {
                employees.append(a).append(",");
            }

            result.add(PolicyAndDeploy.builder()
                    .companyId(cid)
                    .createBy(uid)
                    .biddingId(command.getBiddingId())
                    .decisionId(command.getDecisionId())
                    .estimateReason(command.getEstimateReason())
                    .base(command.getBase())
                    .vendor(String.valueOf(vendors))
                    .deploymentTeamId(deploymentTeam.getDeploymentTeamId())
                    .employeeId(String.valueOf(employees))
                    .time(deploymentTeam.getTime())
                    .state(Constants.NEW)
                    .build()
            );
        }

        return repository.saveAll(result);
    }

    @Transactional
    public List updatePolicyAndDeploy(Long cid, String uid, String id, PolicyAndDeployUpdateCommand command) {

        List<PolicyAndDeploy> result = new ArrayList<>();

        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(id);

        if (!checkEbidding.get(0).getState().equals(Constants.NEW)){
            throw new BsrException("400","Cannot update");
        }

        for (int i = 0; i < checkEbidding.size(); i++) {
            if (!checkEbidding.get(i).getState().equals(Constants.NEW)){
                throw new BsrException("400","Cannot update");
            }
            StringBuilder vendors = new StringBuilder();
            StringBuilder employees = new StringBuilder();

            for (int j = 0; j < checkEbidding.size(); j++) {

                if (checkEbidding.get(i).getDeploymentTeamId().equals(command.getDeploymentTeam().get(j).getDeploymentTeamId())){
                    for (String a : command.getDeploymentTeam().get(j).getEmployeeId()) {
                        employees.append(a).append(",");
                    }

                    for (String a : command.getVendor()) {
                        vendors.append(a).append(",");
                    }

                    checkEbidding.get(i).setDecisionId(command.getDecisionId());
                    checkEbidding.get(i).setEstimateReason(command.getEstimateReason());
                    checkEbidding.get(i).setBase(command.getBase());
                    checkEbidding.get(i).setVendor(String.valueOf(vendors));
                    checkEbidding.get(i).setEstimateReason(command.getEstimateReason());
                    checkEbidding.get(i).setEmployeeId(String.valueOf(employees));
                    checkEbidding.get(i).setTime(command.getDeploymentTeam().get(j).getTime());
                }
            }

        }

        return repository.saveAll(checkEbidding);
    }

    public PolicyAndDeployDto getPolicyAndDeploy(Long cid, String uid, String id){
        PolicyAndDeployDto result = new PolicyAndDeployDto();
        List<String> vendors;
        List<DeploymentTeamDto> deploymentTeams = new ArrayList<>();

        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(id);

        if (checkEbidding.size() < 1){
            throw new BsrException("400","policy_deploy_is_existed");
        }

        vendors = List.of(checkEbidding.get(0).getVendor().split(","));

        for (int i = 0; i < checkEbidding.size(); i ++){
            DeploymentTeamDto element = new DeploymentTeamDto();
            element.setTime(checkEbidding.get(i).getTime());
            element.setDeploymentTeamId(checkEbidding.get(i).getDeploymentTeamId());
            element.setEmployeeId(List.of(checkEbidding.get(i).getEmployeeId().split(",")));
            deploymentTeams.add(element);
        }

        result.setBiddingId(id);
        result.setDecisionId(checkEbidding.get(0).getDecisionId());
        result.setEstimateReason(checkEbidding.get(0).getEstimateReason());
        result.setBase(checkEbidding.get(0).getBase());
        result.setState(checkEbidding.get(0).getState());
        result.setVendor(vendors);
        result.setDeploymentTeam(deploymentTeams);
        return result;
    }

    public PolicyAndDeployDto changeStatePolicyAndDeploy(Long cid, String uid, String id){
        PolicyAndDeployDto result = new PolicyAndDeployDto();
        List<String> vendors;
        List<DeploymentTeamDto> deploymentTeams = new ArrayList<>();

        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingId(id);


        if (checkEbidding.size() < 1){
            throw new BsrException("400","policy_deploy_is_existed");
        }

        if (!checkEbidding.get(0).getState().equals(Constants.NEW)){
            throw new BsrException("400","Cannot update");
        }

        vendors = List.of(checkEbidding.get(0).getVendor().split(","));

        for (int i = 0; i < checkEbidding.size(); i ++){
            DeploymentTeamDto element = new DeploymentTeamDto();
            element.setTime(checkEbidding.get(i).getTime());
            element.setDeploymentTeamId(checkEbidding.get(i).getDeploymentTeamId());
            element.setEmployeeId(List.of(checkEbidding.get(i).getEmployeeId().split(",")));
            deploymentTeams.add(element);
            checkEbidding.get(i).setState(Constants.PENDING);
        }

        repository.saveAll(checkEbidding);

        result.setBiddingId(id);
        result.setDecisionId(checkEbidding.get(0).getDecisionId());
        result.setEstimateReason(checkEbidding.get(0).getEstimateReason());
        result.setBase(checkEbidding.get(0).getBase());
        result.setVendor(vendors);
        result.setState(Constants.PENDING);
        result.setDeploymentTeam(deploymentTeams);
        return result;
    }

}
