package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.DeploymentTeamAdjustCommand;
import com.xdp.command.DeploymentTeamCreateCommand;
import com.xdp.dto.DeploymentTeamAdjustDto;
import com.xdp.dto.DeploymentTeamDto;
import com.xdp.dto.EstimateTeamDto;
import com.xdp.dto.PolicyAndDeployDto;
import com.xdp.event.EstimateTeamCreateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.PolicyDeployAndTeam;
import com.xdp.repository.PolicyAndDeployRepository;
import com.xdp.repository.DeploymentTeamRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class DeploymentTeamService extends BaseService<PolicyDeployAndTeam, String, DeploymentTeamRepository> implements Loggable {
    private final StateService stateService;
    private final ApplicationEventPublisher applicationEventPublisher;

//    private final PolicyAndDeployForTeamRepository policyAndDeployForTeamRepository;

    private final PolicyAndDeployRepository policyAndDeployRepository;

    public DeploymentTeamService(DeploymentTeamRepository repository, StateService stateService,
                                 ApplicationEventPublisher applicationEventPublisher,
                                 PolicyAndDeployRepository policyAndDeployRepository) {
        super(repository);
        this.stateService = stateService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.policyAndDeployRepository = policyAndDeployRepository;
    }

    @Transactional
    public PolicyAndDeploy createPrDeploymentTeam(Long cid, DeploymentTeamCreateCommand command) {
        if (!command.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")
                && command.getPrice().compareTo(new BigDecimal("5000000000.0")) < 0) {
            throw new BsrException(400, "Cannot_create_deployment_team_TYPE_EXPERTISE_ESTIMATES");
        }

        Optional<PolicyAndDeploy> optional = policyAndDeployRepository.findByPrNumberAndStateIn(command.getPrNumber(), Set.of("NEW", "PENDING", "APPROVED", "REJECT", "RETRIEVE"));

        if (optional.isPresent()) {
            throw new BsrException(400, "Cannot_create_deployment_team_TYPE_EXPERTISE_ESTIMATES");
        }

        String checkIfCreateTeam = checkTeam(cid, Set.of(command.getPrNumber()));
        Integer count = 0;
        for (DeploymentTeamDto i : command.getDeploymentTeam()) {
            if (i.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                count++;
            }
        }
        if (count > 0) {
            if (checkIfCreateTeam.equals("HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM")) {
                throw new BusinessException(String.format("Tồn tại đơn hàng chưa có tổ thẩm định dự toán"));
            }
        }
        List<PolicyAndDeployDto> list = getFromBidding(command.getPrNumber());
        if (list.size() > 0) {
            throw new BsrException(400, "Cannot_create_deployment_team_TYPE_EXPERTISE_ESTIMATES");
        }
        //tạo bên chủ trương : quyết định, căn cứ
        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        PolicyAndDeploy result = PolicyAndDeploy.builder()
                .companyId(cid)
                .decisionId(String.valueOf(decisions))
                .estimateReason(command.getEstimateReason())
                .base(command.getBase())
                .prNumber(command.getPrNumber())
                .state(Constants.NEW)
                .title(command.getTitle())
                .type("NEW")
                .build();
        PolicyAndDeploy policyAndDeployForTeam = policyAndDeployRepository.save(result);
        //tạo tổ thẩm định mời thầu
        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
            PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
            policyDeployAndTeam.setDeploymentTeamId(command.getDeploymentTeamId());
            policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
            policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
            policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
            policyDeployAndTeam.setRole(dto.getRole());
            policyDeployAndTeam.setTime(dto.getTime());
            policyDeployAndTeam.setStatus(1);
            policyDeployAndTeam.setDescription(dto.getDescription());
            policyDeployAndTeam.setGender(dto.getGender());
            policyDeployAndTeam.setEmail(dto.getEmail());
            policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
            policyDeployAndTeam.setPolicyDeployForTeamId(policyAndDeployForTeam.getId());
            policyDeployAndTeam.setPrNumber(command.getPrNumber());
            policyDeployAndTeam.setNote(dto.getNote());
            listTeam.add(policyDeployAndTeam);
        }
        repository.saveAll(listTeam);

//        update cost estimate process in pr
        EstimateTeamDto data = EstimateTeamDto.builder()
                .currentState(Constants.NEW)
                .prNumbers(Set.of(command.getPrNumber()))
                .build();
        applicationEventPublisher.publishEvent(new EstimateTeamCreateEvent(cid, data));

        return result;
    }

    @Transactional
    public DeploymentTeamCreateCommand updatePrDeploymentTeam(Long cid, DeploymentTeamCreateCommand command, String prNumber) {
        if (!command.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")
                && command.getPrice().compareTo(new BigDecimal(5000000000.0)) < 0) {
            throw new BsrException(400, "Cannot_create_deployment_team_TYPE_EXPERTISE_ESTIMATES");
        }

        String checkIfCreateTeam = checkTeam(cid, Set.of(command.getPrNumber()));
        Integer count = 0;
        for (DeploymentTeamDto i : command.getDeploymentTeam()) {
            if (i.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                count++;
            }
        }
        if (count > 0) {
            if (checkIfCreateTeam.equals("HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM")) {
                throw new BusinessException(String.format("Tồn tại đơn hàng chưa có tổ thẩm định dự toán"));
            }
        }

        Optional<PolicyAndDeploy> optional = policyAndDeployRepository.findByPrNumberAndStateIn(prNumber, Set.of("NEW", "REJECT", "RETRIEVE", "ADJUST"));

        if (optional.isEmpty()) {
            throw new BsrException(400, "Cannot_create_deployment_team_TYPE_EXPERTISE_ESTIMATES");
        }
        //update bên chủ trương : quyết định, căn cứ
        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        Optional<PolicyAndDeploy> policyAndDeployOptional = policyAndDeployRepository.findByPrNumberAndStateIn(prNumber, Set.of("NEW", "REJECT", "RETRIEVE", "ADJUST"));
        PolicyAndDeploy policyAndDeploy = policyAndDeployOptional.get();
        policyAndDeploy.setBase(command.getBase());
        policyAndDeploy.setDecisionId(String.valueOf(decisions));
        policyAndDeploy.setEstimateReason(command.getEstimateReason());
        policyAndDeploy.setTitle(command.getTitle());
        policyAndDeployRepository.save(policyAndDeploy);

        //xóa tổ thẩm định mời thầu
        repository.deleteByPrNumberAndPolicyDeployForTeamId(prNumber, policyAndDeploy.getId());
        //tạo tổ thẩm định mời thầu
        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();

        for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
            PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
            policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
            policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
            policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
            policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
            policyDeployAndTeam.setRole(dto.getRole());
            policyDeployAndTeam.setTime(dto.getTime());
            policyDeployAndTeam.setDescription(dto.getDescription());
            policyDeployAndTeam.setGender(dto.getGender());
            policyDeployAndTeam.setEmail(dto.getEmail());
            policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
            policyDeployAndTeam.setPrNumber(prNumber);
            policyDeployAndTeam.setPolicyDeployForTeamId(policyAndDeploy.getId());
            policyDeployAndTeam.setNote(dto.getNote());
            listTeam.add(policyDeployAndTeam);
        }

        repository.saveAll(listTeam);
        return command;
    }

    @Transactional
    public PolicyAndDeploy deleteById(Long cid, String id) {
        Optional<PolicyAndDeploy> checkEbidding = policyAndDeployRepository.findByIdAndStateIn(id, List.of("NEW", "CANCELED_EOFFICE", "ADJUST"));
        if (checkEbidding.isEmpty()) {
            throw new BsrException(400, "cannot_delete_team");
        }
        repository.deleteByPolicyDeployForTeamId(checkEbidding.get().getId());
        policyAndDeployRepository.deleteById(id);
        return new PolicyAndDeploy();
    }

    public PolicyAndDeployDto getPrDeploymentTeam(Long cid, String id) {

        PolicyAndDeployDto result = new PolicyAndDeployDto();

        Optional<PolicyAndDeploy> checkEbidding = policyAndDeployRepository.findById(id);

        if (checkEbidding.isEmpty()) {
            return new PolicyAndDeployDto();
        }

        List<PolicyDeployAndTeam> deploymentTeamsBidding = repository.findByPolicyDeployIdAndDeploymentTeamId(checkEbidding.get().getId(), "TEAM_TYPE_EXPERTISE_ESTIMATES");

        List<PolicyDeployAndTeam> deploymentTeamsPR = repository.findByPrNumberAndPolicyDeployForTeamId(checkEbidding.get().getPrNumber(), checkEbidding.get().getId());

        List<PolicyDeployAndTeam> deploymentTeams = new ArrayList<>();

        deploymentTeams.addAll(deploymentTeamsBidding);
        deploymentTeams.addAll(deploymentTeamsPR);

        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            if (j.getPolicyDeployForTeamId() != null) {
                team.setInPR(true);
            } else team.setInPR(false);
            listTeams.add(team);
        }

        List<String> listDecisionString = List.of(checkEbidding.get().getDecisionId().split(","));
        List<String> listDecision = new ArrayList<>();
        List<String> listTypeDecision = new ArrayList<>();
        for (String i : listDecisionString) {
            List<String> a = List.of(i.split(";"));
            listDecision.add(a.get(1));
            listTypeDecision.add(a.get(0));
        }

        result.setId(checkEbidding.get().getId());
        result.setDecisionId(listDecision);
        result.setEstimateReason(checkEbidding.get().getEstimateReason());
        result.setBase(checkEbidding.get().getBase());
        result.setState(checkEbidding.get().getState());
        result.setDeploymentTeam(listTeams);
        result.setPrNumber(checkEbidding.get().getPrNumber());
        result.setCreateDate(checkEbidding.get().getCreateDate());
        result.setTypeDecision(listTypeDecision);
        result.setTitle(checkEbidding.get().getTitle());
        return result;
    }

    public List<PolicyAndDeployDto> getTeamApprovedByPRNumber(Long cid, String prNumber) {
        List<PolicyAndDeployDto> response = new ArrayList<>();
        List<PolicyAndDeployDto> result = getNewestTeam(cid, Set.of(prNumber));
        for (PolicyAndDeployDto i : result) {
            if (i.getState().equals("APPROVED")) {
                response.add(i);
            }
        }
        return response;
    }

    public List<PolicyAndDeployDto> getByPrNumber(Long cid, String prNumber) {
        List<PolicyAndDeployDto> response = new ArrayList<>();
        List<PolicyAndDeploy> checkEbidding = policyAndDeployRepository.findByPrNumber(prNumber);

        if (checkEbidding.size() == 0) {
            //check xem có tạo ở gói thầu hay k
            response = getFromBidding(prNumber);
        } else {
            for (PolicyAndDeploy i : checkEbidding) {

                List<PolicyDeployAndTeam> deploymentTeams = repository.findByPrNumberAndPolicyDeployForTeamId(i.getPrNumber(), i.getId());

                List<DeploymentTeamDto> listTeams = new ArrayList<>();
                for (PolicyDeployAndTeam j : deploymentTeams) {
                    DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
                    team.setInPR(j.getPolicyDeployForTeamId() != null);
                    listTeams.add(team);
                }

                PolicyAndDeployDto resultCheck = new PolicyAndDeployDto();
                resultCheck.setId(i.getId());
                resultCheck.setDecisionId(List.of(i.getDecisionId().split(",")));
                resultCheck.setEstimateReason(i.getEstimateReason());
                resultCheck.setBase(i.getBase());
                resultCheck.setState(i.getState());
                resultCheck.setDeploymentTeam(listTeams);
                resultCheck.setPrNumber(i.getPrNumber());
                resultCheck.setCreateDate(i.getCreateDate());
                resultCheck.setTitle(i.getTitle());
                resultCheck.setType(i.getType());
                response.add(resultCheck);
            }
        }
        return response;
    }

    public List<PolicyAndDeployDto> getFromBidding(String prNumber) {
        List<PolicyAndDeployDto> response = new ArrayList<>();
        List<PolicyDeployAndTeam> list;
        Set<PolicyAndDeployDto> response1 = new HashSet<>();
        list = repository.findByPrNumberLike(prNumber + ",");

        if (list.size() == 0) {
            return new ArrayList<>();
        }
        Set<String> ids = new HashSet<>();
        for (PolicyDeployAndTeam i : list){
            ids.add(i.getPolicyDeployId());
        }
        for (String i : ids) {
            PolicyAndDeployDto result = new PolicyAndDeployDto();
            Optional<PolicyAndDeploy> optional = policyAndDeployRepository.findByIdOrderByCreateDateDesc(i);
            if (optional.isEmpty()) {
                break;
            } else {
                List<DeploymentTeamDto> listTeams = new ArrayList<>();
                for (PolicyDeployAndTeam j : list) {
                    DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
                    team.setInPR(j.getPolicyDeployForTeamId() != null);
                    listTeams.add(team);
                }
                PolicyAndDeploy policyAndDeploy;
                policyAndDeploy = optional.get();

                result.setId(policyAndDeploy.getId());
                result.setDecisionId(List.of(policyAndDeploy.getDecisionId().split(",")));
                result.setEstimateReason(policyAndDeploy.getEstimateReason());
                result.setBase(policyAndDeploy.getBase());
                result.setState(policyAndDeploy.getState());
                result.setDeploymentTeam(listTeams);
                result.setPrNumber(policyAndDeploy.getPrNumber());
                result.setCreateDate(policyAndDeploy.getCreateDate());
                result.setTitle(policyAndDeploy.getTitle());
                result.setType(policyAndDeploy.getType());
                result.setPrNumber(prNumber);
                response1.add(result);
            }
        }

        response.addAll(response1);
        return response;
    }

    @Transactional
    public PolicyAndDeployDto changeStatePolicyAndDeploy(Long cid, String uid, String id, String state, String cancelReason) {
        PolicyAndDeployDto result;
        Optional<PolicyAndDeploy> checkEbiddingForTeam = policyAndDeployRepository.findByPrNumberAndStateIn(id,
                Set.of(Constants.NEW, Constants.PENDING, Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE, Constants.ADD, Constants.ADJUST));

        if (checkEbiddingForTeam.isEmpty()) {
            throw new BsrException("400", "policy_deploy_is_not_existed");
        }
        PolicyAndDeploy team = checkEbiddingForTeam.get();

        boolean states = stateService.checkNextState(Constants.POLICY_DEPLOY_AND_TEAM, Constants.POLICY_DEPLOY_AND_TEAM, state);
        if (states) {
            team.setState(state);
            if (state.equals(Constants.CANCELED_EPROCURE)) {
                team.setCancelReason(cancelReason);
            }
        } else {
            throw new BsrException("400", "policy_deploy_cannot_change_state");
        }
        policyAndDeployRepository.save(team);
        List<PolicyDeployAndTeam> deploymentTeams = repository.findByPrNumberAndPolicyDeployForTeamId(id, team.getId());

        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto teamDeploy = MapperUtils.map(j, DeploymentTeamDto.class);
            listTeams.add(teamDeploy);
        }

        result = MapperUtils.map(team, PolicyAndDeployDto.class);
        result.setDeploymentTeam(listTeams);
        result.setNextStates(stateService.getNextState(Constants.POLICY_DEPLOY_AND_TEAM, Constants.POLICY_DEPLOY_AND_TEAM, state));
        return result;
    }

    public List<PolicyAndDeployDto> getNewestTeam(Long cid, Set<String> prNumbers) {
        List<PolicyAndDeployDto> listByPR = new ArrayList<>();

        List<PolicyAndDeploy> list = policyAndDeployRepository.findByPrNumberInAndStateInOrderByCreateDateDesc(prNumbers,
                Set.of("NEW", "PENDING", "APPROVED", "REJECT", "RETRIEVE", "ADJUST"));
        Map<String, Date> mapDate = new HashMap<>();
        Map<String, String> mapIds = new HashMap<>();
        //get from bidding
        if (list.size() < prNumbers.size()) {
            for (String i : prNumbers) {
                List<PolicyAndDeployDto> j = getFromBidding(i);
                listByPR.addAll(j);
            }
        }
        //get from prNumber
        for (int i = 0; i < list.size(); i++) {
            if (mapDate.containsKey(list.get(i).getPrNumber())) {
                if (mapDate.get(list.get(i).getPrNumber()).before(list.get(i).getCreateDate())) {
                    mapDate.put(list.get(i).getPrNumber(), list.get(i).getCreateDate());
                    mapIds.put(list.get(i).getPrNumber(), list.get(i).getId());
                }
            } else {
                mapDate.put(list.get(i).getPrNumber(), list.get(i).getCreateDate());
                mapIds.put(list.get(i).getPrNumber(), list.get(i).getId());
            }
        }
        for (String i : prNumbers) {
            if (mapIds.size() == 0) {
                break;
            }
            if ( mapIds.get(i) == null){
                continue;
            }
            listByPR.add(getPrDeploymentTeam(cid, mapIds.get(i)));
        }

        return listByPR;
    }

    public String checkTeam(Long cid, Set<String> prNumbers) {
        String result;
        Set<String> teamNeedCheck = new HashSet<>();
        List<PolicyAndDeploy> list = policyAndDeployRepository.findByPrNumberInAndStateIn(prNumbers,
                Set.of("NEW", "PENDING", "APPROVED", "REJECT", "RETRIEVE"));

        if (list.size() == 0) {
            result = "NOT_HAVE_EXPERTISE_ESTIMATES_TEAM";
        } else {
            Set<String> prNumberInDB = new HashSet<>();
            for (PolicyAndDeploy i : list) {
                prNumberInDB.add(i.getPrNumber());
            }
            if (prNumbers.equals(prNumberInDB)) {
                result = "HAVE_FULL_EXPERTISE_ESTIMATES_TEAM";
            } else {
                teamNeedCheck = prNumbers.stream().filter(e -> !prNumberInDB.contains(e)).collect(Collectors.toSet());
                result = "HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM";
            }
        }
        // check bên gói thầu
        if (result.equals("NOT_HAVE_EXPERTISE_ESTIMATES_TEAM")) {
            Integer checkCount = 0;
            for (String i : prNumbers) {
                List<PolicyDeployAndTeam> teams = repository.findByPrNumberLike(i + ",");
                Set<String> ids = new HashSet<>();
                for (PolicyDeployAndTeam j : teams) {
                    ids.add(j.getPolicyDeployId());
                }
                List<PolicyAndDeploy> check = policyAndDeployRepository.findByIdInAndStateNotIn(ids, Set.of("CANCELED_EOFFICE"));
                if (check.size() > 0) {
                    checkCount++;
                }
            }
            if (checkCount == prNumbers.size()) {
                // return khi có đơn hàng đã các tổ đc tạo ở chỗ khác
                return "HAVE_EXPERTISE_ESTIMATES_TEAM_OTHER_BIDDING";
            } else if (checkCount == 0) {
                // return khi trường hợp trả về đơn hàng có tổ chưa đc tạo ở đâu
                return "NOT_HAVE_EXPERTISE_ESTIMATES_TEAM";
            } else if (checkCount < prNumbers.size()) {
                // return khi có đơn hàng chưa tạo tổ
                return "HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM";
            }
        }

        // check bên PR
        if (result.equals("HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM")) {
            Integer checkCount = 0;
            for (String i : teamNeedCheck) {
                List<PolicyDeployAndTeam> teams = repository.findByPrNumberLike(i + ",");
                Set<String> ids = new HashSet<>();
                for (PolicyDeployAndTeam j : teams) {
                    ids.add(j.getPolicyDeployId());
                }
                List<PolicyAndDeploy> check = policyAndDeployRepository.findByIdInAndStateNotIn(ids, Set.of("CANCELED_EOFFICE"));
                if (check.size() > 0) {
                    checkCount++;
                }
            }
            if (checkCount == teamNeedCheck.size()) {
                // return khi có đơn hàng đã các tổ đc tạo ở chỗ khác
                return "HAVE_FULL_EXPERTISE_ESTIMATES_TEAM";
            } else if (checkCount < teamNeedCheck.size()) {
                // return khi có đơn hàng chưa tạo tổ
                return "HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM";
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public PolicyAndDeployDto findLatestEstimationTeamByPrNumber(Long companyId, String prNumber) {
        List<PolicyAndDeploy> policyAndDeploys = policyAndDeployRepository.findEstimationTeamsPrNumber
                (companyId, prNumber);
        if (policyAndDeploys.isEmpty()) {
            return new PolicyAndDeployDto();
        }
        PolicyAndDeploy firstEstimationTeam = policyAndDeploys.get(0);
        if (!Constants.CANCELED_EOFFICE.equals(firstEstimationTeam.getState())) {
            return MapperUtils.map(firstEstimationTeam, PolicyAndDeployDto.class);
        }
        if (policyAndDeploys.size() >= 2) {
            return MapperUtils.map(policyAndDeploys.get(1), PolicyAndDeployDto.class);
        }
        return new PolicyAndDeployDto();
    }

    @Transactional(readOnly = true)
    public Map<String, PolicyAndDeploy> findLatestEstimationTeamByPrNumberV2(Long companyId, List<String> prNumbers) {
//        String concatPrNumber = StringUtils.join(prNumbers, ",");
        List<PolicyAndDeploy> policyAndDeploys = policyAndDeployRepository.findEstimationTeamsPrNumbersV2
                (companyId, prNumbers);
        if (policyAndDeploys.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, List<PolicyAndDeploy>> maps = new HashMap<>();
        for (PolicyAndDeploy item : policyAndDeploys) {
            for (String prNumber : prNumbers) {
                if (item.getPrNumber().equals(prNumber)) {
                    if (!maps.containsKey(prNumber)) {
                        maps.put(prNumber, new ArrayList<>());
                    }
                    maps.get(prNumber).add(item);
                }
            }
        }
        Map<String, PolicyAndDeploy> result = new HashMap<>();
        for (Map.Entry<String, List<PolicyAndDeploy>> entry : maps.entrySet()) {
            if (!result.containsKey(entry.getKey())) {
                if (!Constants.CANCELED_EOFFICE.equals(entry.getValue().get(0))) {
                    result.put(entry.getKey(), entry.getValue().get(0));
                }
                if (entry.getValue().size() >= 2) {
                    result.put(entry.getKey(), entry.getValue().get(1));
                }
                result.put(entry.getKey(), new PolicyAndDeploy());
            }
        }
        return result;
    }

    @Transactional
    public DeploymentTeamAdjustDto addOrAdjust(Long cid, String prNumber, String action, DeploymentTeamAdjustCommand command) {
        PolicyAndDeployDto responseResult = new PolicyAndDeployDto();
        String type;
        List<PolicyAndDeploy> optional = policyAndDeployRepository.findByPrNumberAndStateNotInOrderByCreateDateDesc
                (prNumber, List.of("CANCEL_EPROCURE", "CANCEL_EOFFICE"));
        if (optional.size() < 1) {
            throw new BsrException(400, "not found");
        }

        if (!optional.get(0).getState().equals("APPROVED")) {
            throw new BsrException(400, "Cannot add or adjust");
        }

        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        // nếu là bổ sung
        if (action.equals("ADJUST")) {
            String checkIfCreateTeam = checkTeam(cid, Set.of(command.getPrNumber()));
            Integer count = 0;
            for (DeploymentTeamDto i : command.getDeploymentTeam()) {
                if (i.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                    count++;
                }
            }
            if (count > 0) {
                if (checkIfCreateTeam.equals("HAVE_NON_FULL_EXPERTISE_ESTIMATES_TEAM")) {
                    throw new BusinessException(String.format("Tồn tại đơn hàng chưa có tổ thẩm định dự toán"));
                }
            }
            //tạo 1 chủ trương mới từ 1 cái cũ
            PolicyAndDeploy result = PolicyAndDeploy.builder()
                    .biddingId(optional.get(0).getBiddingId())
                    .decisionId(String.valueOf(decisions))
                    .estimateReason(optional.get(0).getEstimateReason())
                    .base(optional.get(0).getBase())
                    .cancelReason(optional.get(0).getCancelReason())
                    .ref(optional.get(0).getId())
                    .state("ADJUST")
                    .teams(optional.get(0).getTeams())
                    .type("ADJUST")
                    .title(command.getTitle())
                    .prNumber(optional.get(0).getPrNumber())
                    .build();
            PolicyAndDeploy response = policyAndDeployRepository.save(result);
            type = response.getType();
            //Tạo tổ triển khai mới
            List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
            for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
                PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
                policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
                policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
                policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
                policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
                policyDeployAndTeam.setRole(dto.getRole());
                policyDeployAndTeam.setTime(dto.getTime());
                policyDeployAndTeam.setStatus(1);
                policyDeployAndTeam.setPolicyDeployForTeamId(response.getId());
                policyDeployAndTeam.setDescription(dto.getDescription());
                policyDeployAndTeam.setGender(dto.getGender());
                policyDeployAndTeam.setEmail(dto.getEmail());
                policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
                policyDeployAndTeam.setNote(dto.getNote());
                if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                    policyDeployAndTeam.setPrNumber(command.getPrNumber());
                }
                listTeam.add(policyDeployAndTeam);
            }
            repository.saveAll(listTeam);
            command.setId(response.getId());
        } else return new DeploymentTeamAdjustDto();
        DeploymentTeamAdjustDto result = MapperUtils.map(command, DeploymentTeamAdjustDto.class);
        result.setType(type);
        return result;
    }
}