package com.xdp.service;

import com.xdp.command.EvaluationCriteriaV2Command;
import com.xdp.command.EvaluationFormV2Command;
import com.xdp.command.EvaluationTypeV2Command;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.model.BiddingDocument;
import com.xdp.model.EvaluationCriteriaV2;
import com.xdp.model.EvaluationFormV2;
import com.xdp.model.EvaluationTypeV2;
import com.xdp.repository.BiddingDocumentRepository;
import com.xdp.repository.EvaluationCriteriaV2Repository;
import com.xdp.repository.EvaluationFormV2Repository;
import com.xdp.repository.EvaluationTypeV2Repository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.EvaluationCriteriaType;
import com.xdp.utils.enums.EvaluationType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class EvaluationFormV2Service {
    @Value("${nspace.service.tenantVendor:ebiding-public-tenant}")
    private String tenantVendor;

    EvaluationFormV2Repository evaluationFormV2Repository;
    EvaluationTypeV2Repository evaluationTypeV2Repository;
    EvaluationCriteriaV2Repository evaluationCriteriaV2Repository;
    BiddingDocumentRepository biddingDocumentRepository;


    SystemConfigService systemConfigService;
    TenantManager tm;


    public EvaluationFormV2Service(@Value("${nspace.service.tenantVendor:ebiding-public-tenant}") String tenantVendor, EvaluationFormV2Repository evaluationFormV2Repository, EvaluationTypeV2Repository evaluationTypeV2Repository, EvaluationCriteriaV2Repository evaluationCriteriaV2Repository, BiddingDocumentRepository biddingDocumentRepository, SystemConfigService systemConfigService, TenantManager tm) {
        this.tenantVendor = tenantVendor;
        this.evaluationFormV2Repository = evaluationFormV2Repository;
        this.evaluationTypeV2Repository = evaluationTypeV2Repository;
        this.evaluationCriteriaV2Repository = evaluationCriteriaV2Repository;
        this.biddingDocumentRepository = biddingDocumentRepository;
        this.systemConfigService = systemConfigService;
        this.tm = tm;
    }

    /**
     * Tạo bộ tiêu chí gán cho hồ sơ mua sắm(biddingDocument) hoặc đánh giá nhà cung cấp(EvaluationVendorProcess)
     * @param cid companyCode
     * @param uid  userId
     * @param refId Id hồ sơ mua sắm(biddingDocument) hoặc Id đánh giá nhà cung cấp(EvaluationVendorProcess)
     * */
    public void createForm(Long cid, String uid, Long refId, EvaluationFormV2Command cmd, EvaluationCriteriaType evaluationCriteriaType) {
        // Bước 1: Tạo form và lưu để lấy ID
        // Set thông tin cho Bộ tiêu chí
        EvaluationFormV2 evaluationFormV2Insert = new EvaluationFormV2();
        evaluationFormV2Insert.setRefEvaluationFormIdMd(cmd.getRefEvaluationFormIdMd());
        evaluationFormV2Insert.setCode(cmd.getCode());
        evaluationFormV2Insert.setName(cmd.getName());
        evaluationFormV2Insert.setType(EvaluationType.fromCodeToValue(cmd.getType()));
        evaluationFormV2Insert.setRefId(refId);
        evaluationFormV2Insert.setCompanyId(cid);
        evaluationFormV2Insert.setCreateBy(uid);
        evaluationFormV2Insert.setEvaluationCriteriaType(evaluationCriteriaType);
        evaluationFormV2Insert.setUpdateBy(uid);
        String evaluationFormId = evaluationFormV2Repository.save(evaluationFormV2Insert).getId();

        // Bước 2: Chuẩn bị list loại tiêu chí và map tạm theo index
        List<EvaluationTypeV2> evaluationTypeV2Inserts = new ArrayList<>();
        Map<Integer, List<EvaluationCriteriaV2Command>> typeCriteriaMap = new HashMap<>();

        int index = 0;
        for (EvaluationTypeV2Command typeDto : cmd.getEvaluationTypes()) {
            // Set thông tin cho EvaluationTypeV2 (loại tiêu chí)
            EvaluationTypeV2 evaluationTyeV2Inserts = new EvaluationTypeV2();
            evaluationTyeV2Inserts.setCode(typeDto.getCode());
            evaluationTyeV2Inserts.setName(typeDto.getName());
            evaluationTyeV2Inserts.setEvaluationFormV2Id(evaluationFormId);
            evaluationTyeV2Inserts.setRefEvaluationTypeIdMd(typeDto.getRefEvaluationIdMd());
            evaluationTyeV2Inserts.setEvaluationMethod(typeDto.getEvaluationMethod());
            evaluationTyeV2Inserts.setCompanyId(cid);
            evaluationTyeV2Inserts.setCreateBy(uid);
            evaluationTyeV2Inserts.setUpdateBy(uid);
            evaluationTypeV2Inserts.add(evaluationTyeV2Inserts);

            // lấy index làm  giá trị tham chiếu để map sau khi lưu EvaluationTypeV2
            typeCriteriaMap.put(index, typeDto.getEvaluationCriteria());
            index++;
        }

        // Bước 3: Lưu tất cả loại tiêu chí
        evaluationTypeV2Inserts = evaluationTypeV2Repository.saveAll(evaluationTypeV2Inserts);

//        // Bước 4: Tạo danh sach' tiêu chí và gán đúng EvaluationTypeV2Id
        List<EvaluationCriteriaV2> criteriaList = new ArrayList<>();
        for (int i = 0; i < evaluationTypeV2Inserts.size(); i++) {
            EvaluationTypeV2 savedType = evaluationTypeV2Inserts.get(i);
            // lấy ra danh sach tiêu chí ứng với loại tiêu chí theo tham chiếu là index
            List<EvaluationCriteriaV2Command> criteriaDTOs = typeCriteriaMap.get(i);
            if (criteriaDTOs == null) continue;

            for (EvaluationCriteriaV2Command cDto : criteriaDTOs) {
                EvaluationCriteriaV2 c = new EvaluationCriteriaV2();
                c.setCode(cDto.getCode());
                c.setName(cDto.getName());
                c.setRefEvaluationCriteriaIdMd(cDto.getRefEvaluationCriteriaIdMd());
                c.setDescription(cDto.getDescription());
                c.setRequestDetail(cDto.getRequestDetail());
                c.setPercent(cDto.getPercentScore());
                c.setMinScore(cDto.getMinScore());
                c.setMaxScore(cDto.getMaxScore());
                c.setIsPass(cDto.getIsPass());
                c.setEvaluationTypeV2Id(savedType.getId());
                c.setCompanyId(cid);
                c.setCreateBy(uid);
                c.setUpdateBy(uid);
                criteriaList.add(c);
            }
        }

        // Bước 5: Lưu tất cả tiêu chí
        evaluationCriteriaV2Repository.saveAll(criteriaList);
    }

    public EvaluationFormV2Command getDetailByEvaluationFormV2Id(Long cid, String id) {
        // Tìm  bộ tiêu chí theo hồ sơ
        EvaluationFormV2 formExit = evaluationFormV2Repository.findByCompanyIdAndId(cid, id).orElseThrow(() ->
                new BusinessException("evaluation_form_not_exist"));

        // Tìm danh sach loại tiêu chí theo bộ tiêu chí
        List<EvaluationTypeV2> typeExits = evaluationTypeV2Repository.findByCompanyIdAndEvaluationFormV2Id(cid, formExit.getId());

        List<String> typeIds = typeExits.stream().map(EvaluationTypeV2::getId).toList();

        // Tìm danh sach tiêu chí theo loại tiêu chí
        List<EvaluationCriteriaV2> criteriaExits = evaluationCriteriaV2Repository.findByCompanyIdAndEvaluationTypeV2IdIn(cid, typeIds);

        // Nhóm danh sách tiêu thí theo loại tiêu chí
        Map<String, List<EvaluationCriteriaV2>> typeCriteriaMap = criteriaExits.stream().collect(Collectors.groupingBy(EvaluationCriteriaV2::getEvaluationTypeV2Id));

        EvaluationFormV2Command result = new EvaluationFormV2Command();
        result.setId(formExit.getId());
        result.setCode(formExit.getCode());
        result.setName(formExit.getName());
        result.setRefEvaluationFormIdMd(formExit.getRefEvaluationFormIdMd());
        result.setRefId(formExit.getRefId());
        result.setType(EvaluationType.fromValueToCode(formExit.getType()));
        result.setEvaluationCriteriaType(formExit.getEvaluationCriteriaType());

        List<EvaluationTypeV2Command> evaluationTypesCommands = new ArrayList<>();

        typeExits.forEach(type -> {
            List<EvaluationCriteriaV2Command> evaluationCriteriaCommands = new ArrayList<>();

            EvaluationTypeV2Command typeCmd = new EvaluationTypeV2Command();
            typeCmd.setId(type.getId());
            typeCmd.setCode(type.getCode());
            typeCmd.setName(type.getName());
            typeCmd.setEvaluationFormV2Id(type.getEvaluationFormV2Id());
            typeCmd.setRefEvaluationIdMd(type.getRefEvaluationTypeIdMd());
            typeCmd.setEvaluationMethod(type.getEvaluationMethod());

            // Lấy danh sách tiêu chí theo id loại tiêu chí từ map
            List<EvaluationCriteriaV2> criteriaByType = typeCriteriaMap.get(type.getId());

            if (criteriaByType != null) {
                criteriaByType.forEach(criteria -> {
                    EvaluationCriteriaV2Command criteriaCmd = new EvaluationCriteriaV2Command();
                    criteriaCmd.setId(criteria.getId());
                    criteriaCmd.setCode(criteria.getCode());
                    criteriaCmd.setName(criteria.getName());
                    criteriaCmd.setRefEvaluationCriteriaIdMd(criteria.getRefEvaluationCriteriaIdMd());
                    criteriaCmd.setDescription(criteria.getDescription());
                    criteriaCmd.setRequestDetail(criteria.getRequestDetail());
                    criteriaCmd.setPercentScore(criteria.getPercent());
                    criteriaCmd.setMinScore(criteria.getMinScore());
                    criteriaCmd.setMaxScore(criteria.getMaxScore());
                    criteriaCmd.setIsPass(criteria.getIsPass());
                    criteriaCmd.setEvaluationTypeV2Id(criteria.getEvaluationTypeV2Id());
                    evaluationCriteriaCommands.add(criteriaCmd);
                });
            }
            typeCmd.setEvaluationCriteria(evaluationCriteriaCommands);

            evaluationTypesCommands.add(typeCmd);
        });
        result.setEvaluationTypes(evaluationTypesCommands);
        return result;
    }

    public void switchTenant(String tenant) {
        for (Object t : tm.getTenantList()) {
            if (t.toString().equals(tenantVendor)) {
                tm.getCurrentTenant().set(tenantVendor);
                break;
            }
        }
    }


    //Lấy bộ tiêu chí theo gói thầu
    public List<EvaluationFormV2Command> getByBiddingCode(Long cid, String biddingCode) {
        switchTenant(tenantVendor);
        cid = systemConfigService.getSourceCompanyConfig(cid, "system");
        // lấy ra hồ sơ mua sắm ứng với gói thầu
        Optional<BiddingDocument> biddingDocumentOptional = biddingDocumentRepository.findByBiddingCodeAndStateInAndStatus(biddingCode,
                Set.of(Constants.APPROVED), Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        // lấy ra bộ tiêu chí
        Long finalCid = cid;
        List<EvaluationFormV2Command> results = new ArrayList<>();
        getEvaluationFormByRefId(cid, biddingDocumentOptional.get().getId()).forEach(exitForm -> {
            EvaluationFormV2Command detail = getDetailByEvaluationFormV2Id(finalCid, exitForm.getId());
            results.add(detail);
        });
        return results;
    }

    public String update(Long cid, String uid, EvaluationFormV2Command cmd) {
        EvaluationFormV2 formExit = evaluationFormV2Repository.findByCompanyIdAndId(cid, cmd.getId()).orElseThrow(() ->
                new BusinessException("evaluation_form_not_exist"));
        formExit.setName(cmd.getName());
        formExit.setUpdateBy(uid);
        return evaluationFormV2Repository.save(formExit).getId();
    }

    /**
     *  Xoá bộ tiêu chí theo loại (ứng với hồ sơ mua sắm(biddingDocument) hoặc đánh giá nhà cung cấp(EvaluationVendorProcess))
     *
     *  @param refId Id hồ sơ mua sắm(biddingDocument) hoặc Id đánh giá nhà cung cấp(EvaluationVendorProcess)
     * */
    public void deleteForm(Long cid, Long refId) {
        // Tìm  bộ tiêu chí theo hồ sơ
        getEvaluationFormByRefId(cid, refId).forEach(formExit -> {

            // Tìm danh sach loại tiêu chí theo bộ tiêu chí
            List<EvaluationTypeV2> typeExits = evaluationTypeV2Repository.findByCompanyIdAndEvaluationFormV2Id(cid, formExit.getId());

            List<String> typeIds = typeExits.stream().map(EvaluationTypeV2::getId).toList();

            // Tìm danh sach tiêu chí theo loại tiêu chí
            List<EvaluationCriteriaV2> criteriaExits = evaluationCriteriaV2Repository.findByCompanyIdAndEvaluationTypeV2IdIn(cid, typeIds);

            evaluationCriteriaV2Repository.deleteAll(criteriaExits);

            evaluationTypeV2Repository.deleteAll(typeExits);

            evaluationFormV2Repository.delete(formExit);
        });

    }

    /**
     *  Tìm kiếm bộ tiêu chí theo loại (ứng với hồ sơ mua sắm hoặc đánh giá nhà cung cấp)
     *
     *  @param refId Id hồ sơ mua sắm(biddingDocument) hoặc Id đánh giá nhà cung cấp(EvaluationVendorProcess)
     * */
    public List<EvaluationFormV2> getEvaluationFormByRefId(Long cid, Long refId) {
        return evaluationFormV2Repository.findByCompanyIdAndRefId(cid, refId);
    }

    public EvaluationFormV2 getEvaluationFormByRefIdAndType(Long cid, Long refId, EvaluationCriteriaType type) {
        return evaluationFormV2Repository.findByCompanyIdAndRefIdAndEvaluationCriteriaType(cid, refId, type)
                .orElseThrow(() -> new BusinessException("evaluation_form_not_exist"));
    }
}
