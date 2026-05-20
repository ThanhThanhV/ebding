package com.xdp.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.xdp.command.ReceiveEOfficeCommand;
import com.xdp.dto.EOStepDto;
import com.xdp.dto.PayloadSignResponseDto;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.utils.enums.EOStateEnum;
import io.vertx.core.json.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.beans.BeanUtils;

import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "request_history")
@SQLDelete(sql = "UPDATE {h-schema}request_history  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
@Slf4j
public class RequestHistory extends PersistableEntity<String> {
    @Id
    private String id;
    private String application;
    private String requester;
    private String responder;
    private String refType;
    @Column(columnDefinition = "varchar(1000)")
    private String title;
    @Column(columnDefinition = "text")
    private String content;
    private String authorLevel;
    private String biddingPackageCode;
    private String refId;
    private String state;
    private String type; // SIGN_EOFFICE / MOVE FILE --> RequestHistoryTypeEnum
    @Column(columnDefinition = "text")
    private String requestContent;
    @Column(columnDefinition = "text")
    private String responseContent;
    @Column(columnDefinition = "varchar(1000)")
    private String notes;
    private String filterOption; // tùy chọn cho việc lọc
    private String refOption; // tùy chọn
    private String signMethod; // self_approval, remote --> SignMethodEnum
    private String refSession; // trỏ tới session cũ khi ở trạng thái trả lại, thu hồi

    public void mapResponseContent(String content) {
        if (this.responseContent == null) {
            this.responseContent = content;
        } else {
            this.responseContent += "\n" + content;
        }
    }

    private Long calculateDuration(Instant oldDate, Instant newDate) {

        if (oldDate == null || newDate == null) {
            return 0L;
        }
        return Duration.between(oldDate, newDate).getSeconds();
    }

    public void adjustEOfficeStep(ReceiveEOfficeCommand res) {
        if (res == null) return;
        List<EOStepDto> stepProgres = new ArrayList<>();
        if (this.notes != null) {
            try {
                stepProgres = Stream.concat(
                        stepProgres.stream(),
                        Arrays.asList(new Gson().fromJson(this.notes, EOStepDto[].class)).stream()
                ).collect(Collectors.toList());
            } catch (Exception ex) {
                log.error(ex.getMessage());
            }
        }
        HashMap<String, EOStepDto> mapSteps = new HashMap<>();

        if (res.getCurrentStepId() != null) {
            EOStepDto currentStep = EOStepDto.builder()
                    .step(res.getCurrentStepId())
                    .date(res.getCurrentStepDate())
                    .name(res.getCurrentStepName())
                    .state(res.getStepState())
                    .duration(0L)
                    .allState(res.getStatus())
                    .reason(res.getReason())
                    .build();
            mapSteps.put(res.getCurrentStepId(), currentStep);
        } else {
            // nếu ở bước 2 là ban hành , kiểm trả đk
            if (stepProgres.size() > 0 && Objects.equals(res.getStatus(), EOStateEnum.APPROVED.getValue())) {
                EOStepDto lastStep = stepProgres.get(stepProgres.size() - 1);
                lastStep.setState(EOStateEnum.APPROVED.getValue());
                lastStep.setDate(res.getApprovedDate());
                lastStep.setAllState(EOStateEnum.APPROVED.getValue());

                mapSteps.put(lastStep.getStep(), lastStep);
            }
        }

        if (res.getNextStepId() != null) {
            EOStepDto nextStep = EOStepDto.builder()
                    .step(res.getNextStepId())
                    .date(res.getCurrentStepDate())
                    .name(res.getNextStepName())
                    .state(EOStateEnum.DRAFT.getValue())
                    .duration(0L)
                    .build();
            mapSteps.put(res.getNextStepId(), nextStep);
        }

        for(EOStepDto item: stepProgres) {
            if (mapSteps.containsKey(item.getStep())) {
                Long seconds = calculateDuration(item.getDate(), mapSteps.get(item.getStep()).getDate());

                BeanUtils.copyProperties(mapSteps.get(item.getStep()), item, "history", "duration");

//                ArrayList<Object> historyList = new ArrayList<Object>(Arrays.asList(item.getHistory()));
//                historyList.add(mapSteps.get(item.getStep()));
//                item.setHistory(historyList.toArray());

                item.setDuration(item.getDuration() + seconds); // seconds from start state to end state

                mapSteps.remove(item.getStep());
            }
        }

        // update previous of steps
        // ngoại lệ: khi ban hành, thì trạng thải chuyển bước ban hành lại là trạng thái draft
        if (stepProgres.size() >= 2) {
            int lastIndex = stepProgres.size() - 1;
            for (int i = 0; i <= lastIndex - 1 ; i++) {
                EOStepDto lastStep = stepProgres.get(i + 1);
                EOStepDto preLastStep = stepProgres.get(i);

                if (!Objects.equals(preLastStep.getState(), EOStateEnum.APPROVED.getValue())) {
                    // !Objects.equals(lastStep.getState(), EOStateEnum.DRAFT.getValue())
                    // ví dụ: mảng có 3 phần tử 0,1,2 -> nếu i <= lastIndex - 2, hoặc trạng thái cuối khác draft
                    if (i <= lastIndex - 2 || !Objects.equals(lastStep.getState(), EOStateEnum.DRAFT.getValue())) {
                        preLastStep.setState(EOStateEnum.APPROVED.getValue());
                        preLastStep.setDuration(preLastStep.getDuration() + calculateDuration(preLastStep.getDate(), lastStep.getDate()));
                        preLastStep.setDate(lastStep.getDate());
                    }
                }
            }
        }

        if (!mapSteps.isEmpty()) {
            for(String key: mapSteps.keySet()) {
                stepProgres.add(mapSteps.get(key));
            }
        }

        this.notes = new Gson().toJson(stepProgres);
    }
}
