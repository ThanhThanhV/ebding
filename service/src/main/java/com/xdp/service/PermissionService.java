package com.xdp.service;


import com.xdp.utils.JsonUtils;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.extern.UserExternService;
import com.xdp.lib.exceptions.BusinessException;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.md.sdk.MdServiceShare;
import com.xdp.md.sdk.shared.EmployeeSharedService;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.PermissionDefineRepository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import com.xdp.user.share.UserService;
import org.springframework.transaction.annotation.Transactional;

import static com.xdp.utils.constant.Constants.SYSTEM_CONFIG_ROLE;
import static com.xdp.utils.constant.Constants.ROLE_FOLLOW_BIDDING_PACKAGE;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService  {

    @Value("${nspace.ebidding.application:ebidding_bsr}")
    public String application;

    final private UserService userService;
    private final UserExternService userExternService;
    private final PermissionDefineRepository permissionDefineRepository;
    private final SystemConfigService systemConfigService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final HcmService hcmService;
    private final EmployeeSharedService employeeSharedService;

    /**
     * {
     *         "application": "ebidding_bsr",
     *         "refType": "BiddingPackageVendor",
     *         "refId": "398",
     *         "scope": "onlyMeView",
     *         "typeData": true,
     *         "status": 1
     * }
     * @param cid
     * @param uid
     * @return
     */
    public HashMap check(Long cid, String uid) {
        HashMap res = new HashMap<>();

        String refType = "";
        String refId = "";

//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, refId);
//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, "", "", "");
        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, "ebidding_bsr", refType, refId, null);
        // sử dụng policyData, phần phân quyền này là do FE add do cách tổ chức hệ thống.
        // Map<String, Object> userApiPermission = userService.getUserApiPermission(cid, uid,  application, refType, refId);

        return res;
    }

    public PermissionResultDto checkPermission(Long companyId, String userId, String refType) {
        // check permission
        HashMap<String, List<String>> scopes = getScopeByRef(companyId, userId, refType);

        List<String> allowItems = new ArrayList<>(){{add(userId);}};
        List<String> biddingPackageCodes = new ArrayList<>();
        int full = 0;
        int follow = 0;
        String organization = "#";

        if (scopes.containsKey(PolicyScopeEnum.VIEW_ALL.getValue())) {
            full = 1;
        }
        if (scopes.containsKey(PolicyScopeEnum.ASSIGNEE_ME.getValue())) {
            // get user by uid --> get email
            if ((PurchaseRequisition.class.getSimpleName()).equals(refType)) {
                String userEmail = userExternService.getLocalCacheUserById(companyId, userId);
                if (userEmail != null) allowItems.add(userEmail);
            }
            else {
                allowItems.add(userId);
            }
        }
        if (!Collections.disjoint(List.of("FOLLOW_ORGANIZATION", "FOLLOW_PACKAGE"), scopes.keySet())) {
            follow = 1;

            if (scopes.keySet().contains("FOLLOW_ORGANIZATION")) {
                HashMap<String, Object> employeeInfo = userExternService.getEmployeeById(companyId, userId);
                String positionCode = (String) employeeInfo.getOrDefault("code", null);

                // Lấy danh sách EmployeeDto của nhân viên hiện tại
                List<EmployeeDto> employees = hcmService.getListEmployeeEmpCode(
                        companyId,
                        userId,
                        Collections.singletonList(positionCode)
                );

                if (employees != null && !employees.isEmpty()) {
                    EmployeeDto currentEmployee = employees.get(0);

                    // Kiểm tra orgId của nhân viên hiện tại
                    if (currentEmployee.getOrgId() != null) {
                        // Lấy tất cả nhân viên cùng phòng ban
                        List<Long> orgIds = Collections.singletonList(currentEmployee.getOrgId());

                        List<EmployeeDto> employeesInSameOrg = hcmService.findEmployeeDTOByOrgIdsAndIds(
                                companyId,
                                userId,
                                orgIds,
                                null,   // empIds = null để lấy tất cả
                                null,   // states = null để không lọc theo trạng thái
                                null    // search = null để không lọc theo từ khóa
                        );

                        if (employeesInSameOrg != null && !employeesInSameOrg.isEmpty()) {
                            // Gom tất cả code của nhân viên cùng phòng ban
                            List<Long> ids = employeesInSameOrg.stream()
                                    .map(EmployeeDto::getId)
                                    .map(Long:: valueOf)
                                    .collect(Collectors.toList());

                            if (!ids.isEmpty()) {
                                // Lấy danh sách EmployeeDto đầy đủ với userMappingId
                                List<EmployeeDto> employeesWithMappingId = hcmService.findEmployeesByIds(
                                        companyId,
                                        userId,
                                        ids
                                );

                                // Thêm tất cả userMappingId vào allowItems
                                employeesWithMappingId.stream()
                                        .map(EmployeeDto::getUserMappingId)
                                        .filter(Objects::nonNull)
                                        .distinct()
                                        .filter(id -> !Objects.equals(id, userId))
                                        .forEach(allowItems::add);
                            }
                        }
                    }
                }
            }
            Map<String, Object> empInfo = employeeSharedService.getEmployeeInfo(companyId, userId);
            String employeeId = empInfo.get("id") != null ? String.valueOf(empInfo.get("id")) : null;
            if (scopes.keySet().contains("FOLLOW_PACKAGE")) {
                List<String> packageCodes = biddingPackageRepository.findAllUserIdsInSamePackages(companyId, userId,employeeId);
//                List<String> packageCodes = biddingPackageRepository.findAllUserIdsInSamePackages(companyId, userId);
                if (packageCodes != null && !packageCodes.isEmpty()) {
                    biddingPackageCodes.addAll(packageCodes);
                }
            }

        }

//        List<String> groups = userExternService.getUserGroups(companyId, userId);
        List<String> groups = new ArrayList<>();

        return PermissionResultDto.builder()
                .full(full)
                .biddingPackages(biddingPackageCodes)
//                .full(1) //lấy full quyền, không cần check -- nếu cần check quyền thì bỏ comment dòng trên và comment dòng này
                .allowItems(allowItems)
                .groups(groups)
                .follow(1)
//                .follow(follow) //lấy full quyền, không cần check -- nếu cần check quyền thì bỏ comment dòng trên và comment dòng này
                .org(organization)
                .build();
    }


    public List<PermissionDto> list(Long cid, String uid) {
//        List<PermissionDefine> permissionDefines = permissionDefineRepository.findAll();
        List<PermissionDefine> permissionDefines = PermissionDefEnum.getList();

        if (permissionDefines.isEmpty()) return new ArrayList<>();

        Map<String, PermissionDto> content = new HashMap<>();

        permissionDefines.forEach(item -> {
            String key = item.getRefType() + "." + (item.getRefId() == null ? "" : item.getRefId());
            List<String> codes = new ArrayList<String>(Arrays.asList(item.getScope().split(",")));
            List<PermissionDto.Scope> gScopes = new ArrayList<>();
            codes.forEach(cope -> {
                gScopes.add(
                        PermissionDto.Scope.builder()
                                .code(cope)
                                .name(MessageContext.getMessage(cope.toLowerCase(), LocaleContextHolder.getLocale()))
                                .actions(item.getActionList())
                                .build()
                );
            });

            if (!content.containsKey(key)) {
                content.put(key,
                        PermissionDto.builder()
                                .refType(item.getRefType())
                                .refId(item.getRefId())
                                .name(MessageContext.getMessage(item.getRefName(), LocaleContextHolder.getLocale()))
                                .scopes(gScopes)
                                .build());
            }
            else {
                /*List<PermissionDto.Scope> scopes = new ArrayList<>(content.get(key).getScopes());
                scopes.add(
                        PermissionDto.Scope.builder()
                        .code(item.getScope())
                        .name(MessageContext.getMessage(item.getScopeName(), LocaleContextHolder.getLocale()))
                        .actions(item.getActionList())
                        .build()
                );

                content.get(key).setScopes(scopes);*/
            }
        });

        return new ArrayList<>(content.values());
    }

    public PermissionDefine updateOrCreate(Long cid, String uid, byte[] payload) {
        JsonObject data = Buffer.buffer(payload).toJsonObject();
        PermissionDefine entity = (PermissionDefine) data.mapTo(PermissionDefine.class);
        entity.setCreateBy(uid);
        entity.setUpdateBy(uid);
        entity.setCompanyId(cid);
        return permissionDefineRepository.save(entity);
    }

    public List<HashMap<String, Object>> grantForMe(Long cid, String uid, Map<String, String> condition) {
        String application = "";
        String refType = condition.getOrDefault("refType", null);
        String refId = condition.getOrDefault("refType", null);
        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, refId, null);
        List<HashMap<String, Object>> policyData = MapperUtils.map(userDataPermission.get("policyData"), List.class);
        return policyData;
    }

    public HashMap<String, List<String>> getScopeByRef(Long cid, String uid, String refType) {
        HashMap<String, List<String>> res = new HashMap<>();

//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, refType, "");
//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, "ebidding", refType, "ANY");
        Map<String, Object> userDataPermission = userExternService.getUserDataPermission(cid, uid, "ebidding");

        if (userDataPermission.isEmpty()) return res;

        List<HashMap<String, Object>> policyData = MapperUtils.map(userDataPermission.get("policyData"), List.class);

        if (policyData.isEmpty()) return res;

        policyData.forEach(policy -> {
            if (refType != null && !policy.get("refType").equals(refType)) return;

            String scope = (String) policy.get("scope");
            List<String> parts = Arrays.asList(scope.split("\\."));
            if (parts.size() == 1) {
                res.put(parts.get(0), new ArrayList<>());
            }
            else {
                res.put(parts.get(0), parts.subList(1, parts.size()));
            }
        });

        return res;
    }

    public void switchPermissionGrant(Long companyId, String eventKey, HashMap<String, Object> cmd){
        if (GrantActionEnum.CREATE_GROUP.getValue().equals(eventKey)) {
            Map<String, Object> payload = new HashMap<>();
            //userService.createGroup(companyId, payload);
        }
        else if (GrantActionEnum.GRANT_USER.getValue().equals(eventKey)) {
            String refType = (String) cmd.get("refType");
            Long refId = (Long) cmd.get("refId");
            String biddingPackageCode = (String) cmd.get("biddingPackageCode");
            String prNumber = (String) cmd.get("prNumber");

            if (refType.equals(PolicyAndDeploy.class.getSimpleName())) {
                if (biddingPackageCode != null) {
                    StaticContextAccessor.getBean(BiddingPackageService.class).grantPermissionForMember(companyId, biddingPackageCode);
                }
                else if (prNumber != null) {
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).grantPermissionForMemberByPolicy(companyId, refId, prNumber);
                }
                else {
                    // nothing
                }
            }
        }
    }

    public RoleConfigCommand getConfigByType(Long companyId, String uid, String type) {
        String fullType = String.format("%s.%s", SYSTEM_CONFIG_ROLE, type);
        SystemConfigDto systemConfigDto = systemConfigService.getData(companyId, uid, fullType);
        if (systemConfigDto != null) {
            RoleConfigCommand roleConfigCommand = MapperUtils.map(systemConfigDto.getContent(), RoleConfigCommand.class);
            roleConfigCommand.setCode(type);
            return roleConfigCommand;
        }
        else {
            return RoleConfigCommand.builder().code(type).build();
        }
    }

    public List<RoleConfigCommand> configRolePackage(Long companyId, String uid, String type) {
        List<RoleConfigCommand> res = new ArrayList<>();
        if (type == null) {
            for(SystemConfigCode s : SystemConfigCode.values()){
                res.add(getConfigByType(companyId, uid, s.getValue()));
            }
        }
        else {
            res.add(getConfigByType(companyId, uid, type));
        }
        return res;
    }
    public Object createRolePackage(Long companyId, String uid, RoleConfigCommand data) {
        SystemConfigCommand cmd = SystemConfigCommand.builder()
                .type(String.format("%s.%s", SYSTEM_CONFIG_ROLE, data.getCode()))
                .content(JsonUtils.toJson(data))
                .build();
        return systemConfigService.createOrUpdate(companyId, uid, cmd);
    }

    public Object addUserToRole(Long companyId, String uid, RoleAddUserCommand data) {
        // RoleAddUserCommand
        //0. get config by type
        RoleConfigCommand roleConfigCommand = getConfigByType(companyId, uid, data.getType());
        if (roleConfigCommand == null || roleConfigCommand.getRoleId() == null) {
            throw new BusinessException(BusinessCode.role_sample_not_config);
        }

        //1. cloneRole
        RoleCloneOrGetCommand roleCloneOrGetCommand = RoleCloneOrGetCommand.builder()
                .code(String.format("%s.%s.%s", data.getRefType(), data.getRefId(), data.getType()))
                .name(String.format("%s.%s.%s", data.getRefType(), data.getRefId(), data.getType()))
                .refType(data.getRefType())
                .refId(data.getRefId())
                .type(ROLE_FOLLOW_BIDDING_PACKAGE)
                .application(application)
//                .policyData(true)
                .build();

        HashMap role = userExternService.cloneRole(companyId, roleConfigCommand.getRoleId(), roleCloneOrGetCommand);

        if (role == null || role.get("id") == null) {
            throw new BusinessException(BusinessCode.role_config_not_found);
        }

        //2. addUserToRole
        HashMap res = userExternService.addUserToRole(companyId, (Long)role.get("id"), data.getUserIds());

        return role;
    }

}
