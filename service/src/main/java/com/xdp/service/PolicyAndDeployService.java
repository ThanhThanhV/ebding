package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.TeamTypeEnum;
import com.xdp.event.*;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.EMAILS_KEY;


@Service
@Slf4j
public class PolicyAndDeployService extends BaseService<PolicyAndDeploy, Long, PolicyAndDeployRepository> {

    @Value("${nspace.application:bidding-service}")
    public String applicationName;

    private final DeploymentTeamRepository deploymentTeamRepository;
    private final PolicyDeployAndVendorRepository policyDeployAndVendorRepository;
    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final DeploymentTeamService deploymentTeamService;
    private final EventService eventService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final ProcurementRequestRepo procurementRequestRepo;

    public PolicyAndDeployService(PolicyAndDeployRepository repository,
                                  DeploymentTeamRepository deploymentTeamRepository,
                                  PolicyDeployAndVendorRepository policyDeployAndVendorRepository,
                                  StateService stateService,
                                  BiddingPackageVendorService _biddingPackageVendorService,
                                  BiddingPackageService biddingPackageService,
                                  ApplicationEventPublisher applicationEventPublisher,
                                  DeploymentTeamService deploymentTeamService,
                                  EventService eventService,
                                  BiddingPackageRepository biddingPackageRepository, BiddingPackageRepository biddingPackageRepository1, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo, ProcurementRequestRepo procurementRequestRepo) {
        super(repository);
        this.deploymentTeamRepository = deploymentTeamRepository;
        this.policyDeployAndVendorRepository = policyDeployAndVendorRepository;
        this.stateService = stateService;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageVendorService = _biddingPackageVendorService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.deploymentTeamService = deploymentTeamService;
        this.eventService = eventService;
        this.biddingPackageRepository = biddingPackageRepository1;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.procurementRequestRepo = procurementRequestRepo;
    }

    @Transactional
    public PolicyAndDeploy createPolicyAndDeploy(Long cid, String uid, PolicyAndDeployCreateCommand command) {
        PolicyAndDeploy result;

        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        List<PolicyDeployAndVendor> listVendor = new ArrayList<>();

        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdAndPadStateInAndStatus(command.getBiddingId(),
                List.of(Constants.NEW, Constants.PENDING, Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE), Constants.ENTITY_ACTIVE);
        List<PolicyAndDeploy> checkTaskForce = repository.findByBiddingIdAndProcurementRequestCodeNotNullAndPadStateInAndStatus(command.getBiddingId(),
                List.of(Constants.APPROVED), Constants.ENTITY_ACTIVE);
        if (checkEbidding.size() > 0) {
            throw new BusinessException(ValidationCode.policy_deploy_is_existed);
        }
        if (checkTaskForce.size() > 0) {
            throw new BusinessException(ValidationCode.task_force_is_existed);
        }

        Set<String> prNumberCmd = new HashSet<>(command.getPrNumber());

        String checkIfCreateTeam = deploymentTeamService.checkTeam(cid, prNumberCmd, null);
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
        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        StringBuilder teams = new StringBuilder();
        for (String a : command.getTeams()) {
            teams.append(a).append(",");
        }

        result = PolicyAndDeploy.builder()
                .companyId(cid)
                .createBy(uid)
                .biddingId(command.getBiddingId())
                .decisionId(String.valueOf(decisions))
                .estimateReason(command.getEstimateReason())
                .base(command.getBase())
                .padState(Constants.NEW)
                .teams(String.valueOf(teams))
                .description(command.getDescription())
                .title(command.getTitle())
                .type(Constants.NEW)
                .authority(command.getAuthority())
                .build();

        PolicyAndDeploy response = repository.save(result);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                PolicyAndDeploy.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(response).getMap());
       workflowService.startRequest(RequestContext.of(cid, uid), response.getId(), entityName, entityName, response.getPrNumber(), variables);

        //done job
        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_40.getValue())
                .refType(BiddingPackage.class.getSimpleName())
                .refId(response.getBiddingId())
                .state(ObjectAssignStateEnum.COMPLETED.getValue())
                .userId(response.getCreateBy())
                .hardComplete(Constants.FORCE_UPDATE)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, cid, 0, null, completeCheckListDto));

        // create check list for buyer
        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                .biddingPackageCode(response.getBiddingId())
                .type(CheckListTypeEnum.CHECK_LIST_TYPE_50.getValue())
                .refType(PolicyAndDeploy.class.getSimpleName())
                .refId(response.getBiddingId())
                .payload(CheckListPayloadDto.builder()
                        .type(BiddingPackage.class.getSimpleName())
                        .code(response.getBiddingId())
                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, response.getBiddingId()))
                        .build()
                )
                .requireDone(Constants.REQUIRE_ALL)
                .masterUid(response.getCreateBy())
                .title("Trình ký Chủ trương và Tổ triển khai")
                .involve(List.of(response.getCreateBy()))
//                .priority(response.get)
                .build();
        applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, createCheckListDto));

        for (VendorPolicyAndDeployDto dto : command.getVendor()) {
            PolicyDeployAndVendor item = new PolicyDeployAndVendor();
            item.setBiddingId(command.getBiddingId());
            item.setVendorId(dto.getVendorId());
            item.setVendorCode(dto.getVendorCode());
            item.setVendorName(dto.getVendorName());
            item.setTaxIdentificationNumber(dto.getTaxIdentificationNumber());
            item.setVendorMail(dto.getVendorMail());
            item.setVendorPhone(dto.getVendorPhone());
            item.setReportNumber(dto.getReportNumber());
            item.setReportDate(dto.getReportDate());
            item.setReason(dto.getReason());
            item.setStatus(1);
            item.setPolicyDeployId(response.getId());
            if (!(dto.getVendorCode() == null)) {
                listVendor.add(item);
            }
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
            policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
            policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
            policyDeployAndTeam.setNote(dto.getNote());
            if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                StringBuilder prNumbers = new StringBuilder();
                for (String a : command.getPrNumber()) {
                    prNumbers.append(a).append(",");
                }
                policyDeployAndTeam.setPrNumber(String.valueOf(prNumbers));
            }
            listTeam.add(policyDeployAndTeam);
        }
        deploymentTeamRepository.saveAll(listTeam);
//        update cost estimate process in pr after creating estimate team
//        with getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")
        updateCostEstimateProcessInPr(cid, listTeam, new ArrayList<>());

        // TASK
        // create policy and deploy
        Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(response.getBiddingId(), Constants.ENTITY_ACTIVE);
        if (biddingPackageOptional.isPresent()) {
            BiddingPackage biddingPackage = biddingPackageOptional.get();
            CheckListCreateCommand checkListCreateCommand = CheckListCreateCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_40.getValue())
                    .refType(BiddingPackage.class.getSimpleName())
                    .refId(response.getBiddingId())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(response.getBiddingId())
                            .build()
                    )
                    .requireDone(Constants.REQUIRE_ALL)
                    .masterUid(response.getCreateBy())
                    .title("Tạo thẩm định dự toán")
                    .involve(biddingPackage.getBuyer() != null
                            ? List.of(biddingPackage.getBuyer())
                            : new ArrayList<>())  // Nếu null, truyền vào danh sách rỗng                    .priority(biddingPackage.getPriority())
                    .build();
            applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, cid, 0, null, checkListCreateCommand));
        }
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(command.getBiddingId()).orElseThrow(
                () -> new RuntimeException("ProcurementPlan Request not found with id: " + command.getId()));
        biddingPackage.setState(BiddingPackageEnum.TRANSFERRING_ASSIGNMENT.getValue());

        biddingPackageRepository.save(biddingPackage);
        return response;
    }

    @Transactional
    public PolicyAndDeployUpdateCommand updatePolicyAndDeploy(Long cid, String uid, Long id, PolicyAndDeployUpdateCommand command) {
        StringBuilder decisions = new StringBuilder();
        String type;
        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        List<PolicyDeployAndVendor> listVendor = new ArrayList<>();

        Set<String> prNumberCmd = new HashSet<>(command.getPrNumber());

        String checkIfCreateTeam = deploymentTeamService.checkTeam(cid, prNumberCmd, null);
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

        Optional<PolicyAndDeploy> checkEbidding = repository.findByIdAndPadStateInAndStatus(id,
                List.of(Constants.NEW, Constants.RETRIEVE, Constants.REJECT, Constants.ADD, Constants.ADJUST), Constants.ENTITY_ACTIVE);

        if (checkEbidding.isEmpty()) {
            throw new BusinessException(ValidationCode.policy_deploy_is_not_existed);
        }

        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        StringBuilder teams = new StringBuilder();
        for (String a : command.getTeams()) {
            teams.append(a).append(",");
        }

//        determine pr numbers in cost estimate team of bidding package
//        if no cost estimate team in bidding package then update cost estimate processing in PR
        PolicyAndDeploy policyAndDeploy = checkEbidding.get();
        Long policyAndDeployId = policyAndDeploy.getId();
        String biddingId = policyAndDeploy.getBiddingId();
        List<PolicyDeployAndTeam> policyDeployAndTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployId
                (biddingId, policyAndDeployId);

        List<String> previousPrNumbers = new ArrayList<>();
        for (PolicyDeployAndTeam team : policyDeployAndTeams) {
            if (Constants.TEAM_TYPE_EXPERTISE_ESTIMATES.equals(team.getDeploymentTeamId())) {
                List<String> items = Arrays
                        .stream(team.getPrNumber().split(","))
                        .collect(Collectors.toList());
                previousPrNumbers.addAll(items);
            }
        }

//        remove all deployment team and vendor in policy and deploy
        policyDeployAndVendorRepository.deleteByBiddingIdAndPolicyDeployId(biddingId, policyAndDeployId);
        deploymentTeamRepository.deleteByBiddingIdAndPolicyDeployId(biddingId, policyAndDeployId);

        PolicyAndDeploy bidding = checkEbidding.get();

        for (VendorPolicyAndDeployDto dto : command.getVendor()) {
            PolicyDeployAndVendor item = new PolicyDeployAndVendor();
            item.setBiddingId(biddingId);
            item.setVendorId(dto.getVendorId());
            item.setVendorCode(dto.getVendorCode());
            item.setVendorName(dto.getVendorName());
            item.setTaxIdentificationNumber(dto.getTaxIdentificationNumber());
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
            policyDeployAndTeam.setBiddingId(biddingId);
            policyDeployAndTeam.setDeploymentTeamId(dto.getDeploymentTeamId());
            policyDeployAndTeam.setEmployeeName(dto.getEmployeeName());
            policyDeployAndTeam.setEmployeePart(dto.getEmployeePart());
            policyDeployAndTeam.setEmployeeId(dto.getEmployeeId());
            policyDeployAndTeam.setRole(dto.getRole());
            policyDeployAndTeam.setTime(dto.getTime());
            policyDeployAndTeam.setPolicyDeployId(policyAndDeployId);
            policyDeployAndTeam.setDescription(dto.getDescription());
            policyDeployAndTeam.setGender(dto.getGender());
            policyDeployAndTeam.setEmail(dto.getEmail());
            policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
            policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
            policyDeployAndTeam.setNote(dto.getNote());
            if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                StringBuilder prNumbers = new StringBuilder();
                for (String a : command.getPrNumber()) {
                    prNumbers.append(a).append(",");
                }
                policyDeployAndTeam.setPrNumber(String.valueOf(prNumbers));
            }
            listTeam.add(policyDeployAndTeam);
        }
        deploymentTeamRepository.saveAll(listTeam);
        bidding.setDecisionId(String.valueOf(decisions));
        bidding.setEstimateReason(command.getEstimateReason());
        bidding.setBase(command.getBase());
        bidding.setTeams(String.valueOf(teams));
        bidding.setDescription(command.getDescription());
        bidding.setTitle(command.getTitle());
        bidding.setAuthority(command.getAuthority());

        repository.save(bidding);
        type = bidding.getType();
        command.setType(type);
//        update cost estimate process in pr after creating estimate team
//        with getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")
        updateCostEstimateProcessInPr(cid, listTeam, previousPrNumbers);
        return command;
    }




    public PolicyAndDeployDto getPolicyAndDeployId(Long cid, String uid, Long id) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();

        Optional<PolicyAndDeploy> checkEbidding = repository.findById(id);

        if (checkEbidding.isEmpty()) {
            return new PolicyAndDeployDto();
        }
        Long vendorId = id;
        if (checkEbidding.get().getRef() != null) {
            vendorId = checkEbidding.get().getRef();
        }

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(checkEbidding.get().getBiddingId(), vendorId);
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployId(checkEbidding.get().getBiddingId(), checkEbidding.get().getId());

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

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
            if (i == null || i.equals("")) {
                continue;
            }
            List<String> a = List.of(i.split(";"));
            listDecision.add(a.get(1));
            listTypeDecision.add(a.get(0));
        }

        result.setId(checkEbidding.get().getId());
        result.setBiddingId(id.toString());
        result.setDecisionId(listDecision);
        result.setEstimateReason(checkEbidding.get().getEstimateReason());
        result.setBase(checkEbidding.get().getBase());
        result.setPadState(checkEbidding.get().getPadState());
        result.setState(checkEbidding.get().getState());
        result.setProcessInstanceId(checkEbidding.get().getProcessInstanceId());
        result.setVendor(listVendors);
        result.setCancelReason(checkEbidding.get().getCancelReason());
        result.setDeploymentTeam(listTeams);
        result.setDescription(checkEbidding.get().getDescription());
        result.setCreateDate(checkEbidding.get().getCreateDate());
        result.setType(checkEbidding.get().getType());
        result.setTypeDecision(listTypeDecision);
        result.setTitle(checkEbidding.get().getTitle());
        result.setAuthority(checkEbidding.get().getAuthority());
        result.setProcurementRequestCode(checkEbidding.get().getProcurementRequestCode());
        result.buildConfigWorkflow();
        return result;
    }

    public Map<String, Object> checkIfExistsByType(Long cid, String type, String code) {
        Map<String, Object> result = new HashMap<>();
        List<PolicyAndDeploy> check = new ArrayList<>();
        if (Objects.equals(type, "task_force")) {
            //check xem da ton tai ban ghi to cong tac nao chua
            check = repository.listExistsByPrCode(cid,
                    List.of(Constants.CANCELED, Constants.REJECT, Constants.REJECTED),
                    code);
        } else if (Objects.equals(type, "bidding")) {
            ////check xem da ton tai ban ghi to trien khai
            check = repository.listExistsByBiddingCode(cid,
                    List.of(Constants.APPROVED), code);
        }
        if (!check.isEmpty()) {
            result.put("isExists", true);
            result.put("policyAndDeploy", check);
        } else {
            result.put("isExists", false);
        }

        return result;
    }

    public List getPolicyAndDeploy(Long cid, String uid, String biddingPackageCode) {
        List<PolicyAndDeployDto> response = new ArrayList<>();
        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdAndStatusOrderByCreateDateDesc(biddingPackageCode, Constants.ENTITY_ACTIVE);

        if (checkEbidding.isEmpty()) {
            return new ArrayList();
        }
        for (int i = 0; i < checkEbidding.size(); i++) {

            PolicyAndDeployDto result = new PolicyAndDeployDto();

            List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(
                    biddingPackageCode, checkEbidding.get(i).getId());
            List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployId(
                    biddingPackageCode, checkEbidding.get(i).getId());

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
            result.setBiddingId(biddingPackageCode);
            result.setDecisionId(List.of(checkEbidding.get(i).getDecisionId().split(",")));
            result.setEstimateReason(checkEbidding.get(i).getEstimateReason());
            result.setBase(checkEbidding.get(i).getBase());
            result.setPadState(checkEbidding.get(i).getPadState());
            result.setState(checkEbidding.get(i).getState());
            result.setVendor(listVendors);
            result.setCancelReason(checkEbidding.get(i).getCancelReason());
            result.setDeploymentTeam(listTeams);
            result.setCreateDate(checkEbidding.get(i).getCreateDate());
            result.setType(checkEbidding.get(i).getType());
            result.setTitle(checkEbidding.get(i).getTitle());
            response.add(result);
        }


        return response;
    }

    @Transactional
    public PolicyAndDeployDto changeStatePolicyAndDeploy(Long cid, String uid, Long id, String state, String cancelReason) {
        PolicyAndDeployDto result;
        PolicyAndDeploy bidding = repository.findByIdAndPadStateInAndStatus(id,
                        List.of(Constants.NEW, Constants.PENDING, Constants.APPROVED, Constants.REJECT, Constants.RETRIEVE, Constants.ADJUST, Constants.ADD),
                        Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException(ValidationCode.policy_deploy_is_not_existed));

        boolean states = stateService.checkNextState(Constants.POLICY_AND_DEPLOY, Constants.POLICY_AND_DEPLOY, state, bidding.getPadState());
        if (states) {
            bidding.setPadState(state);
            if (state.equals(Constants.CANCELED_EPROCURE)) {
                bidding.setCancelReason(cancelReason);
            }
        } else {
            throw new BusinessException(BusinessCode.policy_deploy_cannot_change_state);
        }
        repository.save(bidding);

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(bidding.getBiddingId(), bidding.getId());
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployId(bidding.getBiddingId(), bidding.getId());

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<BiddingPackageVendorCreateCommand> biddingPackageVendors = new ArrayList<>();

        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);

            // add to package vendor
            if (state.equals(Constants.APPROVED)) {
                BiddingPackageVendorCreateCommand biddingPackageVendor = BiddingPackageVendorCreateCommand.builder()
                        .biddingPackageCode(j.getBiddingId())
                        .code(j.getVendorCode())
                        .formalName(j.getVendorName())
                        .email(j.getVendorMail())
                        .phoneNumber(j.getVendorPhone())
                        .policyDeployId(j.getPolicyDeployId())
                        .taxIdentificationNumber(j.getTaxIdentificationNumber())
//                        .state(Constants.STATE_DRAFT)
                        .createSource(CreateSourceEnum.VENDOR_SHORT_LIST.getValue())
                        .build();
                biddingPackageVendors.add(biddingPackageVendor);
            }
        }
        // add to package vendor
        if (!biddingPackageVendors.isEmpty()) {
            biddingPackageVendorService.bulkUpdateOrCreate(biddingPackageVendors, uid, cid);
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
        if (Constants.APPROVED.equals(state) && bidding.getBiddingId() != null) {
            if (bidding.getType().equals("NEW")) {
                biddingPackageService.changeState(cid, uid, bidding.getBiddingId(),
                        BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue(), null);
            }
            // update buyer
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
        notDeployAndPolicy
                .append("COMPARE_COMPETITIVE_QUOTE").append(",");

        if (String.valueOf(notDeployAndPolicy).contains(biddingType)) {
            check.setHaveDeployAndPolicy(false);
            check.setHavePolicy(false);

        } else {
            if (String.valueOf(notPolicy).contains(biddingType)) {
                check.setHavePolicy(true);
            }
        }

        if (BiddingTypeEnum.DIRECT_PURCHASE.name().equals(biddingType)
                || BiddingTypeEnum.JOINT_VENTURE.name().equals(biddingType)
                || BiddingTypeEnum.FRAMEWORK_AGREEMENT.name().equals(biddingType)
                || BiddingTypeEnum.PRE_BID_AGREEMENT.name().equals(biddingType)
                || BiddingTypeEnum.SIMILAR_SUPPLY_WITHIN_6_MONTHS.name().equals(biddingType)
                || BiddingTypeEnum.INVITE_THREE_SUPPLIERS.name().equals(biddingType)
                || BiddingTypeEnum.INVITE_ONE_SUPPLIER_UNDER_100M_OR_DIRECT_NEGOTIATION.name()
                .equals(biddingType)) {
            CheckDeployAndPolicyDto directPurchase = new CheckDeployAndPolicyDto();
            directPurchase.setHavePolicy(true);
            directPurchase.setHaveDeployAndPolicy(true);
            return directPurchase;
        }
        return check;
    }

    public List<PolicyDeployAndTeam> getEmployeePolicyAndDeploy(Long cid, String uid, String biddingId, String teamCode, String biddingType) {
        List<PolicyDeployAndTeam> check = new ArrayList<>();
        List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateInAndStatusOrderByCreateDateDesc(biddingId, List.of("APPROVED"), Constants.ENTITY_ACTIVE);

        if (list.size() == 0) {
            return check;
        }

        if (Objects.equals(teamCode, "")) teamCode = null;

        if (biddingType != null) {
            if (List.of(
//                    BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
//                    BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name(),
//                    BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name()
//                    BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
//                    BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name()
            ).contains(biddingType)) {
                teamCode = TeamTypeEnum.TEAM_TYPE_EXPERT.name();

            } else {
                teamCode = TeamTypeEnum.TEAM_TYPE_NEGOTIATE.name();
            }
        }

        check = deploymentTeamRepository.findByBiddingIdAndPolicyDeployIdAndDeploymentTeamId(biddingId, list.get(0).getId(), teamCode);
        return check;
    }

    public Boolean checkAppraisal(String biddingId) {
        List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateAndTeamsLike(biddingId, "APPROVED", "TEAM_TYPE_EXPERT");
        if (list.size() > 0) {
            return true;
        } else return false;
    }

    public PolicyAndDeployDto getAllByTeamCode(Long cid, String uid, String biddingId, String teamCode) {
        PolicyAndDeployDto check = new PolicyAndDeployDto();
        List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateInAndStatusOrderByCreateDateDesc(biddingId, List.of("APPROVED"), Constants.ENTITY_ACTIVE);

        if (list.size() == 0) {
            return check;
        }
        Set<Long> ids = new HashSet<>();
        for (PolicyAndDeploy po : list) {
            ids.add(po.getId());
        }

        check = MapperUtils.map(list.get(0), PolicyAndDeployDto.class);

        Long vendorId = list.get(0).getId();
        if (list.get(0).getRef() != null) {
            vendorId = list.get(0).getRef();
        }
        if (teamCode == null || teamCode.equals("")) {
            teamCode = null;
        }
        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(list.get(0).getBiddingId(), vendorId);
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployIdInAndDeploymentTeamId(biddingId, ids, teamCode);

        if (deploymentTeams.size() == 0) {
            return new PolicyAndDeployDto();
        }

        Map<String, Instant> compareTeam = new HashMap<>();
        Set<String> deploymentCode = new HashSet<>();
        Set<String> idsNewest = new HashSet<>();

        for (PolicyDeployAndTeam team : deploymentTeams) {
            compareTeam.put(team.getPolicyDeployId() + ";" + team.getDeploymentTeamId(), team.getCreateDate());
            deploymentCode.add(team.getDeploymentTeamId());
        }
        for (String deployCode : deploymentCode) {
            String idNewest = "";
            Instant dateNewest = null;
            for (String key : compareTeam.keySet()) {
                if (!key.contains(deployCode)) {
                    continue;
                }
                if (dateNewest == null) {
                    dateNewest = compareTeam.get(key);
                }
                if (compareTeam.get(key).isAfter(dateNewest) || compareTeam.get(key) == dateNewest) {
                    idNewest = key;
                    dateNewest = compareTeam.get(key);
                }
            }
            List<String> split = List.of(idNewest.split(";"));
            idsNewest.add(split.get(0));
        }

        List<PolicyDeployAndTeam> teamResult = new ArrayList<>();
        for (PolicyDeployAndTeam team : deploymentTeams) {
            for (String idNewest : idsNewest) {
                if (team.getPolicyDeployId().equals(idNewest)) {
                    teamResult.add(team);
                }
            }
        }

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam j : teamResult) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            if (j.getPolicyDeployForTeamId() != null) {
                team.setInPR(true);
            } else team.setInPR(false);
            listTeams.add(team);
        }

        List<String> listDecisionString = List.of(list.get(0).getDecisionId().split(","));
        List<String> listDecision = new ArrayList<>();
        List<String> listTypeDecision = new ArrayList<>();
        for (String i : listDecisionString) {
            List<String> a = List.of(i.split(";"));
            listDecision.add(a.get(1));
            listTypeDecision.add(a.get(0));
        }
        check.setId(list.get(0).getId());
        check.setBiddingId(biddingId);
        check.setDecisionId(listDecision);
        check.setEstimateReason(list.get(0).getEstimateReason());
        check.setBase(list.get(0).getBase());
        check.setPadState(list.get(0).getPadState());
        check.setState(list.get(0).getState());
        check.setVendor(listVendors);
        check.setCancelReason(list.get(0).getCancelReason());
        check.setDeploymentTeam(listTeams);
        check.setDescription(list.get(0).getDescription());
        check.setCreateDate(list.get(0).getCreateDate());
        check.setType(list.get(0).getType());
        check.setTypeDecision(listTypeDecision);
        check.setTitle(list.get(0).getTitle());
        return check;
    }


    /**
     * Gửi email cho toạn bộ tổ chuyên gia khi có thay đổi trạng thái tổ
     *
     * @param companyId
     * @param data
     */
    public void sendNotification(Long companyId, PolicyAndDeployNoticeDto data) {
        List<PolicyDeployAndTeam> members = deploymentTeamRepository.findByPolicyDeployIdAndStatus(data.getId(), Constants.ENTITY_ACTIVE);
        if (members.isEmpty()) return;

        // add notice template
        Map<String, NoticeInfoDto> noticeTemps = new HashMap<>();
        // add user-id
        members.forEach(item -> {
            try {
                if (!Objects.equals(item.getEmail(), null)) {
                    // action theo mã tổ triển khai + trạng thái
                    String action = item.getDeploymentTeamId() + "." + data.getPadState();
                    Map<String, Object> mapper = new HashMap<>() {{
                        put("biddingPackageCode", item.getBiddingId());
//                        put("biddingPackageName", biddingPackageName);
                        put("time", item.getTime());
                    }};

                    if (noticeTemps.containsKey(action)) {
                        // add user
                        List<String> users = new ArrayList<>(noticeTemps.get(action).getUsers());
                        users.add(item.getEmail());
                        noticeTemps.get(action).setUsers(users);
                        noticeTemps.get(action).setMapper(mapper);
                    } else {
                        NoticeInfoDto content = NoticeInfoDto.builder()
                                .users(Arrays.asList(item.getEmail()))
                                .mapper(mapper)
                                .build();
                        noticeTemps.put(action, content);
                    }
                }
            } catch (Exception ex) {
                log.error(ex.getMessage());
            }
        });

        // get all document did signed
        Page<DocumentDto> docs = StaticContextAccessor.getBean(DocumentService.class).filterSignedByRef(
                PolicyAndDeploy.class.getSimpleName(), data.getId().toString(), null, null, PageRequest.of(0, 20));

        List<String> attachments = new ArrayList<>();
        if (docs.hasContent()) {
            docs.getContent().forEach(doc -> {
                if (doc.getApprovalFileId() != null) attachments.add(doc.getApprovalFileId());
            });
        }

        // send
        for (Map.Entry<String, NoticeInfoDto> entry : noticeTemps.entrySet()) {
            if (entry.getValue().getUsers().isEmpty()) continue;

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, entry.getValue().getUsers());

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId("system")
                    .application(applicationName)
                    .code(EventCodeEnum.POLICY_DEPLOYMENT.getValue())
                    .locale("vi")
                    .actions(new HashSet<>(List.of(entry.getKey())))
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(entry.getValue().getMapper())
                    .to(to)
                    .attachments(attachments) // lấy danh sách id của file
                    .build();

            eventService.sendByTemplates(companyId, "system", command);
        }
    }

    @Transactional
    public PolicyAndDeployAddAdjustDto addOrAdjust(Long cid, String uid, String biddingId, String action, PolicyAndDeployCreateCommand command) {
        PolicyAndDeployDto responseResult = new PolicyAndDeployDto();
        Long id;
        String type;
        Optional<PolicyAndDeploy> optional = repository.findByBiddingIdAndPadStateNotInAndRefIsNullAndStatus
                (biddingId, List.of("CANCELED_EPROCURE", "CANCELED_EOFFICE"), Constants.ENTITY_ACTIVE);
        if (optional.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        if (!optional.get().getPadState().equals("APPROVED")) {
            throw new BusinessException(BusinessCode.cannot_add_or_adjust);
        }

        // nếu là bổ sung
        if (action.equals("ADD")) {

            Set<String> prNumberCmd = new HashSet<>(command.getPrNumber());

            String checkIfCreateTeam = deploymentTeamService.checkTeam(cid, prNumberCmd, null);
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

            Set<String> teams = new HashSet<>();
            for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
                teams.add(dto.getDeploymentTeamId());
            }
            Set<String> teamEmpty = getTeamCreated(cid, "system", command.getBiddingId());
            for (String i : teams) {
                if (teamEmpty.contains(i)) {
                    throw new BusinessException(BusinessCode.team_was_created);
                }
            }
            //tạo 1 chủ trương mới
            PolicyAndDeploy result = PolicyAndDeploy.builder()
                    .companyId(cid)
                    .createBy(uid)
                    .biddingId(optional.get().getBiddingId())
                    .decisionId(optional.get().getDecisionId())
                    .estimateReason(optional.get().getEstimateReason())
                    .base(optional.get().getBase())
                    .cancelReason(optional.get().getCancelReason())
                    .ref(optional.get().getId())
                    .authority(optional.get().getAuthority())
                    .padState("ADD")
                    .type("ADD")
                    .teams(optional.get().getTeams())
                    .title(command.getTitle())
                    .build();
            PolicyAndDeploy response = repository.save(result);
            id = response.getId();
            type = response.getType();
            //Tạo tổ triển khai mới
            List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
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
                policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
                policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
                policyDeployAndTeam.setCompanyId(cid);
                policyDeployAndTeam.setCreateBy(uid);
                if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                    StringBuilder prNumbers = new StringBuilder();
                    for (String a : command.getPrNumber()) {
                        prNumbers.append(a).append(",");
                    }
                    policyDeployAndTeam.setPrNumber(String.valueOf(prNumbers));
                }
                listTeam.add(policyDeployAndTeam);
            }
            deploymentTeamRepository.saveAll(listTeam);

            // nếu là chỉnh sửa
        } else if (action.equals("ADJUST")) {
            Set<String> teams = new HashSet<>();
            for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
                teams.add(dto.getDeploymentTeamId());
            }
            Set<String> teamEmpty = getTeamEmpty(cid, "system", command.getBiddingId(), command.getPrNumber());
            for (String i : teams) {
                if (teamEmpty.contains(i)) {
                    throw new BusinessException(BusinessCode.team_was_created);
                }
            }
            StringBuilder decisions = new StringBuilder();
            for (String a : command.getDecisionId()) {
                decisions.append(a).append(",");
            }

            //tạo 1 chủ trương mới từ 1 cái cũ
            PolicyAndDeploy result = PolicyAndDeploy.builder()
                    .companyId(cid)
                    .createBy(uid)
                    .biddingId(optional.get().getBiddingId())
                    .decisionId(String.valueOf(decisions))
                    .estimateReason(optional.get().getEstimateReason())
                    .base(optional.get().getBase())
                    .cancelReason(optional.get().getCancelReason())
                    .ref(optional.get().getId())
                    .authority(optional.get().getAuthority())
                    .padState("ADJUST")
                    .teams(optional.get().getTeams())
                    .type("ADJUST")
                    .title(command.getTitle())
                    .build();
            PolicyAndDeploy response = repository.save(result);
            id = response.getId();
            type = response.getType();
            //Tạo tổ triển khai mới
            List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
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
                policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
                policyDeployAndTeam.setNote(dto.getNote());
                policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
                policyDeployAndTeam.setCompanyId(cid);
                policyDeployAndTeam.setCreateBy(uid);
                if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                    StringBuilder prNumbers = new StringBuilder();
                    for (String a : command.getPrNumber()) {
                        prNumbers.append(a).append(",");
                    }
                    policyDeployAndTeam.setPrNumber(String.valueOf(prNumbers));
                }
                listTeam.add(policyDeployAndTeam);
            }
            deploymentTeamRepository.saveAll(listTeam);
        } else return new PolicyAndDeployAddAdjustDto();
        command.setId(id);
        PolicyAndDeployAddAdjustDto response = MapperUtils.map(command, PolicyAndDeployAddAdjustDto.class);
        response.setType(type);
        return response;
    }

    public Set<String> getTeamEmpty(Long cid, String uid, String biddingId, List<String> prNumber) {
        List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateInAndStatus(biddingId, List.of("APPROVED"), Constants.ENTITY_ACTIVE);
        List<Long> policyIds = new ArrayList<>();
        Set<String> team = new HashSet<>();
        List<PolicyDeployAndTeam> listTeamPolicy;
        List<PolicyDeployAndTeam> listTeamPR;
        if (list.size() > 0) {
            for (PolicyAndDeploy i : list) {
                policyIds.add(i.getId());
            }
            listTeamPolicy = deploymentTeamRepository.findByBiddingIdAndPolicyDeployIdIn(biddingId, policyIds);
            listTeamPR = deploymentTeamRepository.findByPrNumberIn(prNumber);

            for (PolicyDeployAndTeam i : listTeamPolicy) {
                team.add(i.getDeploymentTeamId());
            }
            for (PolicyDeployAndTeam i : listTeamPR) {
                team.add(i.getDeploymentTeamId());
            }
        }
        String listTeams = list.get(0).getTeams();
        Set<String> teams = Set.of(listTeams.split(","));
        return teams.stream().filter(e -> !team.contains(e)).collect(Collectors.toSet());
    }

    public Set<String> getTeamCreated(Long cid, String uid, String biddingId) {
        List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateInAndStatus(biddingId, List.of("APPROVED"), Constants.ENTITY_ACTIVE);
        List<Long> policyIds = new ArrayList<>();
        Set<String> team = new HashSet<>();
        List<PolicyDeployAndTeam> listTeam;
        if (list.size() > 0) {
            for (PolicyAndDeploy i : list) {
                policyIds.add(i.getId());
            }
            listTeam = deploymentTeamRepository.findByBiddingIdAndPolicyDeployIdIn(biddingId, policyIds);

            for (PolicyDeployAndTeam i : listTeam) {
                team.add(i.getDeploymentTeamId());
            }
        }
        Set<String> teams = Set.of(list.get(0).getTeams().split(","));
        Set<String> result = teams.stream().filter(team::contains).collect(Collectors.toSet());

        return result;
    }

    public Map<String, Boolean> getPolicyAndDeployInBiddingIds(List<String> biddingId) {
        Map<String, Boolean> response = new HashMap<>();
        List<Long> policyDeployIds = new ArrayList<>();
        List<PolicyAndDeploy> checkEbidding = repository.findByBiddingIdInAndPadStateInAndStatus(biddingId, List.of("APPROVED"), Constants.ENTITY_ACTIVE);
        for (String i : biddingId) {
            CheckTeamPolicyAndDeployDto check = new CheckTeamPolicyAndDeployDto();
            response.put(i, false);
        }
        if (checkEbidding.isEmpty()) {
            return new HashMap<>();
        }
        for (int i = 0; i < checkEbidding.size(); i++) {
            policyDeployIds.add(checkEbidding.get(i).getId());
        }
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByPolicyDeployIdInAndDeploymentTeamId(policyDeployIds, "TEAM_TYPE_EXPERTISE_HSMT");

        for (PolicyDeployAndTeam i : deploymentTeams) {
            if (response.containsKey(i.getBiddingId())) {
                response.put(i.getBiddingId(), true);
            }
        }
        return response;
    }

    @Transactional
    public void deleteIfBiddingDelete(String biddingCode) {
        List<PolicyAndDeploy> checkExist = repository.findByBiddingIdAndPadStateNotAndTypeAndStatus(biddingCode,
                "CANCELED_EOFFICE", "NEW", Constants.ENTITY_ACTIVE);
        if (checkExist.size() == 0) {
            List<PolicyAndDeploy> list = repository.findByBiddingIdAndPadStateAndTypeAndStatus(biddingCode,
                    "CANCELED_EOFFICE", "NEW", Constants.ENTITY_ACTIVE);
            if (list.size() > 0) {
                for (PolicyAndDeploy i : list) {
                    policyDeployAndVendorRepository.deleteByBiddingIdAndPolicyDeployId(i.getBiddingId(), i.getId());
                    deploymentTeamRepository.deleteByBiddingIdAndPolicyDeployId(i.getBiddingId(), i.getId());
                    repository.deleteById(i.getId());
                }
            }
        } else {
            throw new BusinessException("policy_and_deploy_cannot_delete");
        }
    }

    private void updateCostEstimateProcessInPr(Long cid, List<PolicyDeployAndTeam> listTeam, List<String> previousPrNumbers) {
        List<String> prNumbers = new ArrayList<>();
        for (PolicyDeployAndTeam team : listTeam) {
            if (Constants.TEAM_TYPE_EXPERTISE_ESTIMATES.equals(team.getDeploymentTeamId())) {
                List<String> items = Arrays
                        .stream(team.getPrNumber().split(","))
                        .collect(Collectors.toList());
                prNumbers.addAll(items);
            }
        }
        Set<String> distinctPrNumber = new HashSet<>(prNumbers);

        /* remove cost estimate team by bidding package in policy and deploy */
        if (previousPrNumbers != null && previousPrNumbers.size() > 0 && distinctPrNumber.isEmpty()) {
            Set<String> distinctPrNumbers = previousPrNumbers.stream().collect(Collectors.toSet());
            EstimateTeamDto data = EstimateTeamDto.builder()
                    .prNumbers(distinctPrNumbers)
                    .currentState(Constants.REMOVED_ESTIMATE_TEAM)
                    .build();
            applicationEventPublisher.publishEvent(new EstimateTeamDeletedEvent(cid, data));
        }

        /*
            add cost estimate team
         */
        if (distinctPrNumber.size() > 0) {
            EstimateTeamDto dto = EstimateTeamDto.builder()
                    .prNumbers(distinctPrNumber)
                    .currentState(Constants.NEW)
                    .build();
            applicationEventPublisher.publishEvent(new EstimateTeamCreateEvent(cid, dto));
        }
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        PolicyAndDeploy policyAndDeploy = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = Constants.APPROVED;

        } else if (state == EOStateEnum.REJECTED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.CANCELED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.SIGNING) {
//            nexState = Constants.PENDING;

        } else if (state == EOStateEnum.RETURNED) {
            nexState = Constants.REJECT;

        } else if (state == EOStateEnum.DRAFT) {
            nexState = Constants.RETRIEVE;

        } else {
            // nexState = null;
        }

        if (nexState != null) {
            if (nexState.equals(Constants.PENDING)) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_50.getValue())
                        .refType(PolicyAndDeploy.class.getSimpleName())
                        .refId(policyAndDeploy.getBiddingId())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(policyAndDeploy.getCreateBy())
                        .hardComplete(Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            }
            if (nexState.equals(Constants.APPROVED)) {
                // grant user to group
                HashMap<String, Object> grantData = new HashMap<>() {{
                    put("refType", PolicyAndDeploy.class.getSimpleName());
                    put("refId", policyAndDeploy.getId());
                    put("biddingPackageCode", policyAndDeploy.getBiddingId());
                    put("prNumber", policyAndDeploy.getPrNumber());
                }};
                applicationEventPublisher.publishEvent(new AsyncPermissionEvent(this, companyId, 0, GrantActionEnum.GRANT_USER.getValue(), grantData));

                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_50.getValue())
                        .refType(PolicyAndDeploy.class.getSimpleName())
                        .refId(policyAndDeploy.getBiddingId())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(policyAndDeploy.getCreateBy())
                        .hardComplete(Constants.FORCE_UPDATE)
                        .build();

                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(policyAndDeploy.getBiddingId())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_60.getValue())
                        .refType(BiddingPackage.class.getSimpleName())
                        .refId(policyAndDeploy.getBiddingId())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(policyAndDeploy.getBiddingId())
                                .build()
                        )
                        .requireDone(Constants.REQUIRE_ALL)
                        .masterUid(policyAndDeploy.getCreateBy())
                        .title("Chuyển Kế hoạch LCNT")
                        .involve(List.of(policyAndDeploy.getCreateBy()))
                        .build();
                if (policyAndDeploy.getBiddingId() != null) {
                    createCheckListDto.getPayload().setName(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, policyAndDeploy.getBiddingId()));
                }

                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            }

            changeStatePolicyAndDeploy(companyId, null, policyAndDeploy.getId(), nexState, reason);

            // check estimate team
            if (policyAndDeploy.getPrNumber() != null) {
                Set<String> prNumbers = Arrays.stream(policyAndDeploy.getPrNumber().split(","))
                        .collect(Collectors.toSet());
                StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                        companyId, nexState, prNumbers);

            } else {

                // nếu tạo tổ thỉ kiểm tra danh sách nhân viên
                List<PolicyDeployAndTeam> members = deploymentTeamRepository.getAllWhereCreateFromPR(policyAndDeploy.getId());
                if (members.size() > 0) {
                    Set<String> prNumbers = Arrays.stream(members.get(0).getPrNumber().split(","))
                            .collect(Collectors.toSet());
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                            companyId, nexState, prNumbers);
                }
            }

            // send notification to team group -> event
            PolicyAndDeployNoticeDto data = PolicyAndDeployNoticeDto.builder()
                    .id(policyAndDeploy.getId())
                    .padState(nexState)
                    .companyId(companyId)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncSendMailDeploymentMemberEvent(this, companyId, 0, "sendMailDeploymentMember", data));
        }
    }

    public Object changeBuyer(Long companyId, String code, EmployeesCommand employee) {
        List<PolicyAndDeploy> policyAndDeploys = repository.findByCompanyIdAndBiddingId(companyId, code);

        if (policyAndDeploys.isEmpty()) return null;

        policyAndDeploys.forEach(policyAndDeploy -> {
            policyAndDeploy.setCreateBy(employee.getUserId());
        });

        return repository.saveAll(policyAndDeploys);
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.PENDING, req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.REJECT, req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.APPROVED, req); // 3 phê duyệt
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pad = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new PolicyAndDeploy());
        if (pad.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu " + req.get("processInstanceId"));
        }
        pad.setPadState(stage);
        repository.save(pad);

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployId(pad.getBiddingId(), pad.getId());
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployId(pad.getBiddingId(), pad.getId());

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<BiddingPackageVendorCreateCommand> biddingPackageVendors = new ArrayList<>();

        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);

            // add to package vendor
            if (stage.equals(Constants.APPROVED)) {
                BiddingPackageVendorCreateCommand biddingPackageVendor = BiddingPackageVendorCreateCommand.builder()
                        .biddingPackageCode(j.getBiddingId())
                        .code(j.getVendorCode())
                        .formalName(j.getVendorName())
                        .email(j.getVendorMail())
                        .phoneNumber(j.getVendorPhone())
                        .policyDeployId(j.getPolicyDeployId())
                        .taxIdentificationNumber(j.getTaxIdentificationNumber())
//                        .state(Constants.STATE_DRAFT)
                        .createSource(CreateSourceEnum.VENDOR_SHORT_LIST.getValue())
                        .build();
                biddingPackageVendors.add(biddingPackageVendor);
            }
        }
        // add to package vendor
        if (!biddingPackageVendors.isEmpty()) {
            biddingPackageVendorService.bulkUpdateOrCreate(biddingPackageVendors, uid, cid);
        }

        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            listTeams.add(team);
        }

        var result = MapperUtils.map(pad, PolicyAndDeployDto.class);
        result.setVendor(listVendors);
        result.setDeploymentTeam(listTeams);
        result.setNextStates(stateService.getNextState(Constants.POLICY_AND_DEPLOY, Constants.POLICY_AND_DEPLOY, stage));
//        update state of bidding package after policy deploy is approved
        if (Constants.APPROVED.equals(stage) && pad.getBiddingId() != null) {
            if (pad.getType().equals("NEW")) {
                biddingPackageService.changeState(cid, uid, pad.getBiddingId(),
                        BiddingPackageEnum.TRANSFERRED_ASSIGNMENT.getValue(), null);
            }
            // update buyer
        }
    }

    //du ma ong nao dat biddingPackCode la bidding_id lu vai -.-
    public PolicyAndDeployDto getPolicyAndDeployByBiddingPackageCode(Long cid, String uid, String biddingPackageCode) {
        PolicyAndDeployDto result = new PolicyAndDeployDto();

        List<PolicyAndDeploy> checkEbidding = repository.findByCompanyIdAndBiddingId(cid, biddingPackageCode);
        PolicyAndDeploy policyAndDeploy = new PolicyAndDeploy();
        List<Long> policyAndDeployIds = new ArrayList<>();
        if (checkEbidding.isEmpty()) {
            return new PolicyAndDeployDto();
        } else {
            Optional<PolicyAndDeploy> findOne = checkEbidding.stream()
                    .filter(item -> "NEW".equals(item.getType()) && "APPROVED".equals(item.getPadState()))
                    .findFirst();
            policyAndDeployIds = checkEbidding.stream()
                    .filter(item -> "APPROVED".equals(item.getPadState())) // Điều kiện lọc
                    .map(PolicyAndDeploy::getId) // Lấy id của các phần tử thỏa mãn
                    .collect(Collectors.toList()); // Thu thập thành List
            if (findOne.isPresent()) {
                policyAndDeploy = findOne.get();
            } else {
                return new PolicyAndDeployDto();
            }
        }
        Long vendorId = policyAndDeploy.getId();
        if (policyAndDeploy.getRef() != null) {
            vendorId = policyAndDeploy.getRef();
        }

        List<PolicyDeployAndVendor> vendors = policyDeployAndVendorRepository.findByBiddingIdAndPolicyDeployIdIn(policyAndDeploy.getBiddingId(), policyAndDeployIds);
        List<PolicyDeployAndTeam> deploymentTeams = deploymentTeamRepository.findByBiddingIdAndPolicyDeployIdIn(policyAndDeploy.getBiddingId(), policyAndDeployIds);

        List<VendorPolicyAndDeployDto> listVendors = new ArrayList<>();
        List<DeploymentTeamDto> listTeams = new ArrayList<>();
        for (PolicyDeployAndVendor j : vendors) {
            VendorPolicyAndDeployDto vendor = MapperUtils.map(j, VendorPolicyAndDeployDto.class);
            listVendors.add(vendor);
        }

        for (PolicyDeployAndTeam j : deploymentTeams) {
            DeploymentTeamDto team = MapperUtils.map(j, DeploymentTeamDto.class);
            if (j.getPolicyDeployForTeamId() != null) {
                team.setInPR(true);
            } else team.setInPR(false);
            listTeams.add(team);
        }

        List<String> listDecisionString = List.of(policyAndDeploy.getDecisionId().split(","));
        List<String> listDecision = new ArrayList<>();
        List<String> listTypeDecision = new ArrayList<>();
        for (String i : listDecisionString) {
            if (i == null || i.equals("")) {
                continue;
            }
            List<String> a = List.of(i.split(";"));
            listDecision.add(a.get(1));
            listTypeDecision.add(a.get(0));
        }

        result.setId(policyAndDeploy.getId());
        result.setBiddingId(biddingPackageCode);
        result.setDecisionId(listDecision);
        result.setEstimateReason(policyAndDeploy.getEstimateReason());
        result.setBase(policyAndDeploy.getBase());
        result.setPadState(policyAndDeploy.getPadState());
        result.setState(policyAndDeploy.getState());
        result.setProcessInstanceId(policyAndDeploy.getProcessInstanceId());
        result.setVendor(listVendors);
        result.setCancelReason(policyAndDeploy.getCancelReason());
        result.setDeploymentTeam(listTeams);
        result.setDescription(policyAndDeploy.getDescription());
        result.setCreateDate(policyAndDeploy.getCreateDate());
        result.setType(policyAndDeploy.getType());
        result.setTypeDecision(listTypeDecision);
        result.setTitle(policyAndDeploy.getTitle());
        result.setAuthority(policyAndDeploy.getAuthority());
        return result;
    }

    @Transactional
    public PolicyAndDeploy createTaskForce(Long cid, String uid, PolicyAndDeployCreateCommand command) {

        PolicyAndDeploy result;

        List<PolicyDeployAndTeam> listTeam = new ArrayList<>();
        List<PolicyDeployAndVendor> listVendor = new ArrayList<>();

        List<PolicyAndDeploy> checkExist = repository.findByProcurementRequestCode(command.getProcurementRequestCode());
        if (checkExist.size() > 0) {
            throw new BusinessException(ValidationCode.policy_deploy_is_existed);
        }

        Set<String> prNumberCmd = new HashSet<>(command.getPrNumber());

        String checkIfCreateTeam = deploymentTeamService.checkTeam(cid, prNumberCmd, null);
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
        StringBuilder decisions = new StringBuilder();
        for (String a : command.getDecisionId()) {
            decisions.append(a).append(",");
        }

        StringBuilder teams = new StringBuilder();
        for (String a : command.getTeams()) {
            teams.append(a).append(",");
        }

        result = PolicyAndDeploy.builder()
                .companyId(cid)
                .createBy(uid)
                .procurementRequestCode(command.getProcurementRequestCode())
                .decisionId(String.valueOf(decisions))
                .estimateReason(command.getEstimateReason())
                .base(command.getBase())
                .padState(Constants.NEW)
                .teams(String.valueOf(teams))
                .description(command.getDescription())
                .title(command.getTitle())
                .type(com.xdp.utils.constant.Constants.NEW)
                .authority(command.getAuthority())
                .build();

        PolicyAndDeploy response = repository.save(result);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                PolicyAndDeploy.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(response).getMap());

        workflowService.startRequest(RequestContext.of(cid, uid), response.getId(), entityName, entityName, response.getPrNumber(), variables);

        for (VendorPolicyAndDeployDto dto : command.getVendor()) {
            PolicyDeployAndVendor item = new PolicyDeployAndVendor();
            item.setProcurementRequestCode(command.getProcurementRequestCode());
            item.setVendorId(dto.getVendorId());
            item.setVendorCode(dto.getVendorCode());
            item.setVendorName(dto.getVendorName());
            item.setTaxIdentificationNumber(dto.getTaxIdentificationNumber());
            item.setVendorMail(dto.getVendorMail());
            item.setVendorPhone(dto.getVendorPhone());
            item.setReportNumber(dto.getReportNumber());
            item.setReportDate(dto.getReportDate());
            item.setReason(dto.getReason());
            item.setStatus(1);
            item.setPolicyDeployId(response.getId());
            if (!(dto.getVendorCode() == null)) {
                listVendor.add(item);
            }
        }
        policyDeployAndVendorRepository.saveAll(listVendor);


        for (DeploymentTeamDto dto : command.getDeploymentTeam()) {
            PolicyDeployAndTeam policyDeployAndTeam = new PolicyDeployAndTeam();
            policyDeployAndTeam.setProcurementRequestCode(command.getProcurementRequestCode());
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
            policyDeployAndTeam.setHierarchyArea(dto.getHierarchyArea());
            policyDeployAndTeam.setGroupTeam(dto.getGroupTeam());
            policyDeployAndTeam.setNote(dto.getNote());
            if (dto.getDeploymentTeamId().equals("TEAM_TYPE_EXPERTISE_ESTIMATES")) {
                StringBuilder prNumbers = new StringBuilder();
                for (String a : command.getPrNumber()) {
                    prNumbers.append(a).append(",");
                }
                policyDeployAndTeam.setPrNumber(String.valueOf(prNumbers));
            }
            listTeam.add(policyDeployAndTeam);
        }
        deploymentTeamRepository.saveAll(listTeam);
        return response;
    }

    public Page<TaskForceDto> filterTaskForce(PolicyAndDeploySearchDto command, Long cid, Pageable pageable) throws ParseException {
        var listPadState = !command.getPadState().isEmpty() ? command.getPadState() : null;
        var listProcurementRequestCode = !command.getProcurementRequestCode().isEmpty() ? command.getProcurementRequestCode() : null;
        var listCreateBy = !command.getCreateBy().isEmpty() ? command.getCreateBy() : null;
        var from = command.getFrom() != null ? DateFormatter.formatDate(command.getFrom()) : null;
        var to = command.getTo() != null ? DateFormatter.formatDate(command.getTo()) : null;
        var searh = command.getSearch() != null ? command.getSearch() : "#";
        List<PolicyAndDeploy> listPolicyAndDeploy = repository.filterTaskForce(cid,
                listPadState,
                listProcurementRequestCode,
                from,
                1,
                to,
                1,
                listCreateBy,
                searh
        );

        List<String> procurementRequestCode = listPolicyAndDeploy.stream()
                .map(PolicyAndDeploy::getProcurementRequestCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<ProcurementRequest> listProcurementRequest = procurementRequestRepo.findByPrCodeIn(procurementRequestCode);

        List<TaskForceDto> taskForceDtos = listPolicyAndDeploy.stream()
                .map(policy -> {
                    TaskForceDto dto = new TaskForceDto();
                    dto.setId(policy.getId());
                    dto.setBiddingId(policy.getBiddingId());
                    dto.setDecisionId(policy.getDecisionId());
                    dto.setEstimateReason(policy.getEstimateReason());
                    dto.setBase(policy.getBase());
                    dto.setPadState(policy.getPadState());
                    dto.setCancelReason(policy.getCancelReason());
                    dto.setPrNumber(policy.getPrNumber());
                    dto.setRef(policy.getRef());
                    dto.setTeams(policy.getTeams());
                    dto.setDescription(policy.getDescription());
                    dto.setType(policy.getType());
                    dto.setTitle(policy.getTitle());
                    dto.setAuthority(policy.getAuthority());
                    dto.setCostEstimateRefNo(policy.getCostEstimateRefNo());
                    dto.setCostEstimateSigning(policy.getCostEstimateSigning());
                    dto.setProcurementRequestCode(policy.getProcurementRequestCode());
                    dto.setState(policy.getState());
                    dto.setProcessInstanceId(policy.getProcessInstanceId());
                    dto.setCreateDate(policy.getCreateDate());
                    dto.setCreateBy(policy.getCreateBy());
                    // Nếu cần thêm thông tin từ ProcurementRequest, bạn có thể xử lý ở đây
                    Optional<ProcurementRequest> matchingRequest = listProcurementRequest.stream()
                            .filter(req -> req.getPrCode().equals(policy.getProcurementRequestCode()))
                            .findFirst();
                    matchingRequest.ifPresent(request -> {
                        dto.setProcurementRequestName(request.getPrName());
                    });

                    return dto;
                })
                .sorted(Comparator.comparing(TaskForceDto::getCreateDate).reversed())
                .collect(Collectors.toList());

        return new PageImpl<>(taskForceDtos, pageable, taskForceDtos.size());
    }
}
