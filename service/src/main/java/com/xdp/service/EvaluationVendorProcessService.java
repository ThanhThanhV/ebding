package com.xdp.service;

import com.xdp.dto.EvaluationVendorProcessDetailDto;
import com.xdp.dto.EvaluationVendorProcessDto;
import com.xdp.dto.EvaluationVendorProcessSearchDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EvaluationVendorProcess;
import com.xdp.model.EvaluationVendorProcessDetail;
import com.xdp.repository.EvaluationVendorProcessDetailRepo;
import com.xdp.repository.EvaluationVendorProcessRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluationVendorProcessService {
    private final EvaluationVendorProcessRepo repo;
    private final EvaluationFormV2Service evaluationFormV2Service;

//    public EvaluationVendorProcessDto detail(Long id, Long cid, String uid){
//        EvaluationVendorProcess evaluationVendorProcess = repo.findById(id).orElseThrow(()->new BusinessException("Not found"));
//
//        List<EvaluationVendorProcessDetail> evaluationVendorProcessDetails = evaluationVendorProcessDetailRepo.findAllByEvaluationVendorProcessId(id);
//        List<EvaluationVendorProcessDetailDto> evaluationVendorProcessDetailDtos = new ArrayList<>();
//        for(EvaluationVendorProcessDetail evaluationVendorProcessDetail : evaluationVendorProcessDetails){
//            EvaluationVendorProcessDetailDto dto = EvaluationVendorProcessDetail.toDTO(cid,uid,evaluationVendorProcessDetail);
//            evaluationVendorProcessDetailDtos.add(dto);
//        }
//
//        EvaluationVendorProcessDto evaluationVendorProcessDto = EvaluationVendorProcess.toDTO(cid,uid,evaluationVendorProcess);
//        evaluationVendorProcessDto.setEvaluationVendorProcessDetailDtos(evaluationVendorProcessDetailDtos);
//
//        return evaluationVendorProcessDto;
//
//    }
//
    public Page<EvaluationVendorProcess> search(EvaluationVendorProcessSearchDto payload, Long cid, String uid, Pageable pageable){
        String query = payload.getQuery() == null ? "#" : payload.getQuery();
        List<Integer> listStatus = !payload.getStatus().isEmpty() ? payload.getStatus() : null;
        List<Long> listEvaluationId = !payload.getVendorEvaluationId().isEmpty() ? payload.getVendorEvaluationId() : null;

        return repo.search(cid,query,listStatus, listEvaluationId, pageable);
    }


    public void validateInput(EvaluationVendorProcessDto payload){
        if(payload.getCode() == null || payload.getCode().isEmpty()){
            throw new BusinessException("evaluation_vendor_code_not null");
        }
        if(payload.getVendorId() == null || payload.getVendorId().isEmpty()){
            throw new BusinessException("vendor_not null");
        }
        if(payload.getVendorEvaluationId() == null ){
            throw new BusinessException("type_not null");
        }
        if(payload.getProjectId() == null ){
            throw new BusinessException("project_not null");
        }
        if(payload.getPeriod() == null || payload.getPeriod().isEmpty()){
            throw new BusinessException("period_not null");
        }
        if(payload.getEvaluationForm() == null){
            throw new BusinessException("evaluation_form _not null");
        }
    }

    private String generateCode() {
        Date now = Date.from(Instant.now());
        return "ĐGNCC_" + now.getTime();
    }
    public Long  create(EvaluationVendorProcessDto payload, Long cid, String uid) {
        payload.setCode(generateCode());
        validateInput(payload);
        EvaluationVendorProcess evaluationVendorProcess = MapperUtils.map(payload, EvaluationVendorProcess.class);
        evaluationVendorProcess.setCompanyId(cid);
        evaluationVendorProcess.setUpdateBy(uid);
        evaluationVendorProcess.setCreateBy(uid);
        evaluationVendorProcess = repo.save(evaluationVendorProcess);
        evaluationFormV2Service.createForm(cid, uid, evaluationVendorProcess.getId(), payload.getEvaluationForm());
        return evaluationVendorProcess.getId();
    }
//
//    public EvaluationVendorProcess update(Long id, EvaluationVendorProcessDto payload, Long cid, String uid) {
//        // 1️⃣ Tìm EvaluationVendorProcess theo ID
//        EvaluationVendorProcess existed = repo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
//
//        // 2️⃣ Cập nhật thông tin chính của EvaluationVendorProcess
//        existed.setVendorId(payload.getVendorId());
//        existed.setVendorEvaluationId(payload.getVendorEvaluationId());
//        existed.setPeriod(payload.getPeriod());
//        existed.setProjectId(payload.getProjectId());
//        existed.setType(payload.getType());
//        existed.setState(payload.getState());
//        existed.setStatus(payload.getStatus());
//        existed.setReviewGroupId(payload.getReviewGroupId());
//        // 3️⃣ Lấy danh sách EvaluationVendorProcessDetail cũ từ DB
//        List<EvaluationVendorProcessDetail> oldDetailList = evaluationVendorProcessDetailRepo.findAllByEvaluationVendorProcessId(existed.getId());
//        Map<Long, EvaluationVendorProcessDetail> oldDetailMap = oldDetailList.stream()
//                .collect(Collectors.toMap(EvaluationVendorProcessDetail::getId, d -> d));
//
//        // 4️⃣ Danh sách mới để lưu vào DB
//        List<EvaluationVendorProcessDetail> updatedDetailList = new ArrayList<>();
//
//        for (EvaluationVendorProcessDetailDto detailDto : payload.getEvaluationVendorProcessDetailDtos()) {
//            EvaluationVendorProcessDetail detail;
//
//            if (detailDto.getId() != null && oldDetailMap.containsKey(detailDto.getId())) {
//                // Nếu ID đã tồn tại → Cập nhật bản ghi cũ
//                detail = oldDetailMap.get(detailDto.getId());
//                detail.setScore(detailDto.getScore());
//                detail.setScorePercent(detailDto.getScorePercent());
//                detail.setResult(detailDto.getResult());
//                detail.setDescription(detailDto.getDescription());
//            } else {
//                // Nếu ID null hoặc không tồn tại → Tạo bản ghi mới
//                detail = new EvaluationVendorProcessDetail();
//                detail.setEvaluationVendorProcessId(existed.getId());
//                detail.setEvaluationVendorEvaluationCriteriaId(detailDto.getEvaluationVendorEvaluationCriteriaId());
//                detail.setScore(detailDto.getScore());
//                detail.setScorePercent(detailDto.getScorePercent());
//                detail.setResult(detailDto.getResult());
//                detail.setDescription(detailDto.getDescription());
//                detail.setCompanyId(cid);
//                detail.setCreateBy(uid);
//            }
//
//            updatedDetailList.add(detail);
//        }
//
//        // 5️⃣ Lưu danh sách EvaluationVendorProcessDetail đã cập nhật
//        evaluationVendorProcessDetailRepo.saveAll(updatedDetailList);
//
//        // 6️⃣ Xóa mềm các bản ghi không có trong DTO (status = 0)
//        oldDetailList.forEach(d -> {
//            if (!updatedDetailList.contains(d)) {
//                d.setStatus(0);
//            }
//        });
//        evaluationVendorProcessDetailRepo.saveAll(oldDetailList);
//
//        // 7️⃣ Lưu EvaluationVendorProcess sau khi cập nhật
//        return repo.save(existed);
//    }
//
//    public String delete(Long id, String uid, Long cid){
//        EvaluationVendorProcess existed = repo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
//        existed.setStatus(0);
//        existed.setUpdateBy(uid);
//        repo.save(existed);
//        return "success";
//    }
}
