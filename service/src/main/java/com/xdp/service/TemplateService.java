package com.xdp.service;

import com.xdp.ebiddinglib.utils.enums.DocumentTypeEnum;
import com.xdp.command.FilterTemplateCommand;
import com.xdp.command.TemplateCreateCommand;
import com.xdp.command.TemplateFindByConditionCommand;
import com.xdp.command.TemplateUpdateCommand;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import com.xdp.repository.TemplateGroupRepository;
import com.xdp.repository.TemplateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class TemplateService extends BaseService<Template, String, TemplateRepository>  {

    public final TemplateGroupRepository templateGroupRepository;

    public TemplateService(TemplateRepository repository, TemplateGroupRepository templateGroupRepository) {
        super(repository);
        this.templateGroupRepository = templateGroupRepository;
    }

    public Page getTemplateByGroupId(Long cid, String uid, String letter, FilterTemplateCommand command, Pageable pageable) {
        Map<String, Instant> templateDate = new HashMap<>();
        List<Template> result = new ArrayList<>();
        List<Template> responseResult = new ArrayList<>();

        List<Template> inactiveTemplate = new ArrayList<>();
        List<Template> activeTemplate = new ArrayList<>();
        List<Template> expiredTemplate = new ArrayList<>();

        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant now = Instant.now();

        Instant start;
        Instant end;

        try {
            if (command.getStart() == null) {
                start = LocalDate.parse("1980-12-12")
                        .atStartOfDay(zoneId)
                        .toInstant();
            } else {
                start = command.getStart()
                        .atZone(zoneId)
                        .toLocalDate()
                        .atStartOfDay(zoneId)
                        .toInstant();
            }

            if (command.getEnd() == null) {
                end = LocalDate.parse("4000-12-12")
                        .atStartOfDay(zoneId)
                        .toInstant();
            } else {
                end = command.getEnd()
                        .atZone(zoneId)
                        .toLocalDate()
                        .atStartOfDay(zoneId)
                        .toInstant();
            }

        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage());
        }

//        if (!(command.getBiddingType() == null || command.getBiddingType().size() == 0)) {
//            command.setBiddingType(command.getBiddingType().stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new)));
//        }
//
//        StringBuilder biddingType = new StringBuilder();
//        for (String a : command.getBiddingType()) {
//            biddingType.append(a).append(";");
//        }

        Set<String> types = (command.getType() == null || command.getType().isEmpty()) ? null : command.getType();
        Set<String> forms = (command.getForm() == null || command.getForm().isEmpty()) ? null : command.getForm();
        Set<String> methods = (command.getMethod() == null || command.getMethod().isEmpty()) ? null : command.getMethod();
        String language = (command.getLanguage() == null || command.getLanguage().isEmpty()) ? null : command.getLanguage();
        String role = (command.getRole() == null || command.getRole().isEmpty()) ? null : command.getRole();
        List<Template> list = repository.getTemplateByGroupId(
                command.getId(), types, forms, methods,
                role, language, letter,
//                String.valueOf(biddingType), command.getEvaluateTechMethod(), command.getEvaluateFinanceMethod(),
                start, end);

        // loại trạng thái = 0
        Optional<TemplateGroup> templateGroupCheck = templateGroupRepository.findById(command.getId());

        // gán
        for (Template t : list) {
            String name = t.getType() + t.getForm() + t.getMethod() + t.getRole() + t.getLanguage() + t.getBiddingType() + t.getEvaluateTechMethod() + t.getEvaluateFinanceMethod();

            // lấy ngày áp dụng gần nhất với ngày hiện tại
            if (templateDate.get(name) == null && t.getStartDate().isBefore(now)) {
                templateDate.put(name, t.getStartDate());

            } else if (templateDate.get(name) != null) {

                Instant current = templateDate.get(name);
                if (current.isBefore(t.getStartDate()) && t.getStartDate().isBefore(now)) {
                    templateDate.put(name, t.getStartDate());
                }
            }
        }

        // nếu nhóm biểu mẫu không hiệu lực ==> all biểu mẫu là ko hiệu lực
        if (templateGroupCheck.get().getStatus().equals(Constants.TEMPLATE_GROUP_INACTIVE)) {
            for (int i = 0; i < list.size(); i++) {
                list.get(i).setStatus(Constants.TEMPLATE_PAST); // các biểu mẫu hết hiệu lực
                expiredTemplate.add(list.get(i));
            }
            // nhóm biểu mẫu hiệu lực
        } else {
            for (int i = 0; i < list.size(); i++) {
                String name = list.get(i).getType() + list.get(i).getForm() + list.get(i).getMethod()
                        + list.get(i).getRole() + list.get(i).getLanguage()
                        + list.get(i).getBiddingType() + list.get(i).getEvaluateTechMethod() + list.get(i).getEvaluateFinanceMethod();

                Map<String, Instant> templateFor = new HashMap<>();

                if (templateDate.get(name) == null) {
                    templateFor.put(name, Instant.now());
                } else templateFor = templateDate;

                Instant date = templateFor.get(name);

                // những template hiệu lực
                if (list.get(i).getStartDate().equals(date)) {
                    list.get(i).setStatus(Constants.TEMPLATE_NOW);
                    activeTemplate.add(list.get(i));
                }
                // những template chưa tới hạn ban hành
                else if (list.get(i).getStartDate().isAfter(date)) {
                    list.get(i).setStatus(Constants.TEMPLATE_FUTURE);
                    inactiveTemplate.add(list.get(i));
                }
                // những template hết hiệu lực
                else {
                    list.get(i).setStatus(Constants.TEMPLATE_PAST);
                    expiredTemplate.add(list.get(i));
                }
            }
        }

        if (command.getStatus() != null) {
            for (Template t : list) {
                if (t.getStatus() == command.getStatus()) {
                    result.add(t);
                }
            }
        } else
            result = Stream.of(activeTemplate, inactiveTemplate, expiredTemplate)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toList());

        int checkSum = result.size() - pageable.getPageSize() * (pageable.getPageNumber());
        if (checkSum < 0) {
            return new PageImpl(new ArrayList(), pageable, result.size());
        }
        if (result.size() > pageable.getPageSize() * (pageable.getPageNumber() + 1)) {
            for (int i = 0; i < pageable.getPageSize(); i++) {
                responseResult.add(result.get(pageable.getPageSize() * pageable.getPageNumber() + i));
            }
        } else {
            for (int i = 0; i < result.size() - pageable.getPageSize() * pageable.getPageNumber(); i++) {
                responseResult.add(result.get(pageable.getPageSize() * pageable.getPageNumber() + i));
            }
        }

        return new PageImpl(responseResult, pageable, result.size());
    }

    @Transactional
    public Template createTemplate(Long cid, String uid, TemplateCreateCommand command) {
        Template template = new Template();

        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant start = command.getStartDate();
        Instant now = Instant.now();

        LocalDate startDate = start.atZone(zoneId).toLocalDate();
        LocalDate nowDate = now.atZone(zoneId).toLocalDate();

// reset về đầu ngày
        command.setStartDate(
                startDate.atStartOfDay(zoneId).toInstant()
        );

        if (!startDate.equals(nowDate) && now.isAfter(start)) {
            throw new BusinessException("start_date_is_in_past");
        }

        if (!(command.getBiddingType() == null || command.getBiddingType().size() == 0)) {
            command.setBiddingType(command.getBiddingType().stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new)));

//        } else if ((command.getBiddingType() == null || command.getBiddingType().size() == 0)) {
//            throw new BusinessException(BusinessCode.bidding_type_is_empty);
        } else if ((command.getBiddingType() == null || command.getBiddingType().size() == 0)) {
            command.setBiddingType(null);
        }
        StringBuilder biddingType = new StringBuilder();
        if (!(command.getBiddingType() == null || command.getBiddingType().size() == 0)){
            for (String a : command.getBiddingType()) {
                biddingType.append(a).append(";");
            }
        }

        Optional<Template> checkDate = repository.checkDateOfTemplate(command.getType(), command.getForm(),
                command.getMethod(), command.getRole(),
                String.valueOf(biddingType), command.getEvaluateTechMethod(), command.getEvaluateFinanceMethod(),
                command.getLanguage(), command.getTemplateGroupId(), command.getStartDate(), null);

        if (checkDate.isPresent()) {
            throw new BusinessException("template_is_exist_in_day");
        }

        template.setName(command.getName());
        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());
        template.setTemplateGroupId(command.getTemplateGroupId());
        template.setCompanyId(cid);
        template.setStatus(Constants.ENTITY_ACTIVE);

        if (command.getType() != null && (command.getType().equals(DocumentTypeEnum.DOC_TYPE_BRIEF_TENDER_OFFER.toString()) ||
                command.getType().equals(DocumentTypeEnum.DOC_TYPE_REQUEST_DOCUMENTARY.toString()))) {
            template.setForm(null);
            template.setRole(null);
//
//            if (command.getBiddingType() == null || command.getBiddingType().size() == 0) {
//                throw new BusinessException(BusinessCode.bidding_type_is_not_null);
//            }

//            if (command.getBiddingType() == null || command.getBiddingType().size() == 0) {
//                throw new BusinessException(BusinessCode.bidding_type_is_not_null);
//            }

            if (biddingType != null){
                template.setBiddingType(String.valueOf(biddingType));
            }
            template.setEvaluateFinanceMethod(command.getEvaluateFinanceMethod());
            template.setEvaluateTechMethod(command.getEvaluateTechMethod());
        }
        return repository.save(template);
    }

    @Transactional
    public Template updateTemplate(Long cid, String uid, TemplateUpdateCommand command, String id) {
        Template template = new Template();

        Set<Integer> statusActive = new HashSet<>();
        statusActive.add(1);
        statusActive.add(2);

        Optional<Template> templateCheck = repository.findById(id);
        template = templateCheck.get();
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }

        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant start = command.getStartDate();
        Instant now = Instant.now();

        LocalDate startDate = start.atZone(zoneId).toLocalDate();
        LocalDate nowDate = now.atZone(zoneId).toLocalDate();

        command.setStartDate(
                startDate.atStartOfDay(zoneId).toInstant()
        );

        if (startDate.isBefore(nowDate)) {
            throw new BusinessException("start_date_is_in_past");
        }

        if (!(command.getBiddingType() == null || command.getBiddingType().size() == 0) &&
                (command.getType().equals(DocumentTypeEnum.DOC_TYPE_BRIEF_TENDER_OFFER.toString()) ||
                        command.getType().equals(DocumentTypeEnum.DOC_TYPE_REQUEST_DOCUMENTARY.toString()))) {
            command.setBiddingType(command.getBiddingType().stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new)));

        } else if ((command.getBiddingType() == null || command.getBiddingType().size() == 0) &&
                (command.getType().equals(DocumentTypeEnum.DOC_TYPE_BRIEF_TENDER_OFFER.toString()) ||
                        command.getType().equals(DocumentTypeEnum.DOC_TYPE_REQUEST_DOCUMENTARY.toString()))) {
            throw new BusinessException(BusinessCode.bidding_type_is_empty);
        } else if ((command.getBiddingType() == null || command.getBiddingType().size() == 0)) {
            command.setBiddingType(Set.of(""));
        }

        StringBuilder biddingType = new StringBuilder();
        for (String a : command.getBiddingType()) {
            biddingType.append(a).append(";");
        }

        Optional<Template> checkDate = repository.checkDateOfTemplate(command.getType(), command.getForm(),
                command.getMethod(), command.getRole(),
                String.valueOf(biddingType), command.getEvaluateTechMethod(), command.getEvaluateFinanceMethod(),
                command.getLanguage(), command.getTemplateGroupId(), command.getStartDate(), id);
        if (checkDate.isPresent()) {
            throw new BusinessException("template_is_exist_in_day");
        }
        template.setName(command.getName());
        template.setType(command.getType());
        template.setForm(command.getForm());
        template.setMethod(command.getMethod());
        template.setRole(command.getRole());
        template.setLanguage(command.getLanguage());
        template.setAttachmentId(command.getAttachmentId());
        template.setStartDate(command.getStartDate());
        template.setBiddingType(String.valueOf(biddingType));
        template.setEvaluateTechMethod(command.getEvaluateTechMethod());
        template.setEvaluateFinanceMethod(command.getEvaluateFinanceMethod());

        return repository.save(template);
    }

    public Boolean checkStateTemplate(Long cid, String uid, String id) {
        Template template;
        Optional<Template> templateCheck = repository.findById(id);
        if (templateCheck.isEmpty()) {
            throw new BusinessException("template_is_not_existed");
        }
        template = templateCheck.get();
        Optional<Template> templateActive = repository.checkStatusTemplate(template.getType(), template.getForm(), template.getMethod(),
                template.getBiddingType(), template.getEvaluateTechMethod(), template.getEvaluateFinanceMethod(),
                template.getRole(), template.getLanguage(), template.getTemplateGroupId());
        if (templateActive.isPresent()) {
            return true;
        } else
            return false;
    }

    public List<Template> findByCondtions(Long cid, String uid, TemplateFindByConditionCommand command) {

        List<Template> temps = repository.getByConditions(cid, Constants.ENTITY_ACTIVE, command.getGroupCode(),
                command.getGroupFunc(), command.getGroupType(), command.getTempleType(), command.getTempleForm(),
                command.getTempleMethod(), command.getTempleRole(), command.getTempleLanguage(), command.getStartDate());

        Instant now = Instant.now();
        Map<String, Instant> shortTempateList = new HashMap<>();

        for (Template t : temps) {
            String name = String.format("%s-%s-%s-%s-%s-%s", t.getTemplateGroupId(), t.getType(), t.getForm(),
                    t.getMethod(), t.getRole(), t.getLanguage());

            // nếu ngày hiệu lực lớn hơn ngày hiện tại thì bỏ qua
            if (t.getStartDate().isAfter(now)) continue;

            // lấy ngày áp dụng gần nhất với ngày hiện tại
            if (shortTempateList.get(name) == null) {
                shortTempateList.put(name, t.getStartDate());

            } else if (shortTempateList.get(name) != null) {
                if (shortTempateList.get(name).isBefore(t.getStartDate())
                        && t.getStartDate().isBefore(now)) {
                    shortTempateList.put(name, t.getStartDate());
                }
            }
        }

        List<Template> result = temps.stream().filter(t -> {
            String name = String.format("%s-%s-%s-%s-%s-%s", t.getTemplateGroupId(), t.getType(), t.getForm(),
                    t.getMethod(), t.getRole(), t.getLanguage());

            if (t.getStartDate().equals(shortTempateList.get(name))) {
                return true;
            } else {
                return false;
            }
        }).collect(Collectors.toList());

        return result;
    }
}
