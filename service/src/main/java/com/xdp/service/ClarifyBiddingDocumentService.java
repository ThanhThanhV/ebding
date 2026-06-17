package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.AppraisalBuyerCommand;
import com.xdp.command.AppraisalVendorCommand;
import com.xdp.command.ClarifyBiddingDocumentCreateCommand;
import com.xdp.command.ReceiveEOfficeCommand;
import com.xdp.dto.*;
import com.xdp.event.PushFirebaseNoticeEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BiddingPackageVendorRepository;
import com.xdp.repository.ClarifyBiddingDocumentRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.ClarifyDocumentEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.time.Instant;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;


@Service
@Slf4j
public class ClarifyBiddingDocumentService extends BaseService<ClarifyBiddingDocument, Long, ClarifyBiddingDocumentRepository>  {

    private final StateService stateService;
    private final EventService eventService;
//    private final PortalService portalService;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;

    private final BiddingPackageRepository biddingPackageRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private RedisCacheManager redisCacheManager;
    private Map<Long, Long> cacheGroup;

    @PostConstruct
    public void init() {
        cacheGroup = new HashMap<>();
    }

    @Value("${nspace.database:ebidding_service}")
    public String database;

    @Value("${nspace.schema:ebidding_service}")
    public String schema;

    @Value("${spring.datasource.url:ebidding_service}")
    public String url;

    @Value("${spring.datasource.username:ebidding_service}")
    public String username;

    @Value("${spring.datasource.password:ebidding_service}")
    public String password;

    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;

    public ClarifyBiddingDocumentService(ClarifyBiddingDocumentRepository repository, StateService stateService, EventService eventService, BiddingPackageVendorRepository biddingPackageVendorRepository, BiddingPackageRepository biddingPackageRepository, ApplicationEventPublisher applicationEventPublisher, RedisCacheManager redisCacheManager, DataProcessAutoCallRepo dataProcessAutoCallRepo, WorkflowService workflowService) {
        super(repository);
        this.stateService = stateService;
        this.eventService = eventService;
        this.biddingPackageVendorRepository = biddingPackageVendorRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.redisCacheManager = redisCacheManager;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.workflowService = workflowService;
    }

    @Transactional
    public ClarifyBiddingDocument createClarify(Long cid, String uid, ClarifyBiddingDocumentCreateCommand command) {

        ClarifyBiddingDocument clarifyBiddingDocument = ClarifyBiddingDocument.builder()
                .type(command.getType())
                .number(genCode(command.getType(), command.getBiddingCode()))
                .companyId(cid)
                .createBy(uid)
                .biddingCode(command.getBiddingCode())
                .biddingName(command.getBiddingName())
                .bidSubmissionDate(command.getBidSubmissionDate())
                .requiredLocationDocument(command.getRequiredLocationDocument())
                .question(command.getQuestion())
                .vendorId(command.getVendorId())
                .state(ClarifyDocumentEnum.NEW.getValue())
                .contentFileId(command.getContentFileId())
                .contentEvaluate(command.getContentEvaluate())
                .contentProfile(command.getContentProfile())
                .build();
        if (command.getType().equals("HSDT")) {
            clarifyBiddingDocument.setState(ClarifyDocumentEnum.RECIEVE.getValue());
            clarifyBiddingDocument.setResponseDate(command.getResponseDate());
        }

        ClarifyBiddingDocument ncr = repository.save(clarifyBiddingDocument);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                ClarifyBiddingDocument.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(ncr).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), ncr.getId(), entityName, entityName, clarifyBiddingDocument.getBiddingCode(), variables);

        return ncr;
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyVendor(Long cid, String uid, Long id, ClarifyBiddingDocumentCreateCommand command) {
        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals(Constants.HSDT)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of(ClarifyDocumentEnum.RECIEVE_PORTAL.getValue(), ClarifyDocumentEnum.PENDING_PORTAL.getValue()));
        } else if (command.getType().equals(Constants.HSMT) || command.getType().equals(Constants.HSYC)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of(ClarifyDocumentEnum.NEW.getValue()));
        } else check = null;

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.clarify_vendor_is_not_exist);
        }

        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu hỏi
        if (clarifyBiddingDocument.getType().equals(Constants.HSMT) || clarifyBiddingDocument.getType().equals(Constants.HSYC)) {
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
            clarifyBiddingDocument.setContentFileId(command.getContentFileId());
            clarifyBiddingDocument.setContentProfile(command.getContentProfile());
        }//nếu là HSDT thì thực hiện sửa câu trả lời
        else if (clarifyBiddingDocument.getType().equals(Constants.HSDT)) {
            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
            clarifyBiddingDocument.setState(ClarifyDocumentEnum.PENDING_PORTAL.getValue());
            clarifyBiddingDocument.setContentFileId(command.getContentFileId());
            clarifyBiddingDocument.setContentEvaluate(command.getContentEvaluate());
            clarifyBiddingDocument.setContentProfile(command.getContentProfile());
        }

        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument updateClarifyBuyer(Long cid, String uid, Long id, ClarifyBiddingDocumentCreateCommand command) {

        Optional<ClarifyBiddingDocument> check;
        if (command.getType().equals(Constants.HSDT)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(), Set.of(ClarifyDocumentEnum.NEW.getValue(),
                    ClarifyDocumentEnum.RECIEVE.getValue(), ClarifyDocumentEnum.REJECT.getValue(), ClarifyDocumentEnum.CANCELED_EOFFICE.getValue()));
        } else if (command.getType().equals(Constants.HSMT) || command.getType().equals(Constants.HSYC)) {
            check = repository.findByIdAndTypeAndStateIn(id, command.getType(),
                    Set.of(ClarifyDocumentEnum.RECIEVE.getValue(), ClarifyDocumentEnum.PENDING.getValue(),
                            ClarifyDocumentEnum.REJECT.getValue(), ClarifyDocumentEnum.CANCELED_EOFFICE.getValue()));
        } else check = null;

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.clarify_vendor_is_not_exist);
        }

        ClarifyBiddingDocument clarifyBiddingDocument = check.get();
        //nếu là HSMT thì thực hiện sửa câu trả lời
        if (clarifyBiddingDocument.getType().equals(Constants.HSMT) || clarifyBiddingDocument.getType().equals(Constants.HSYC)) {

            StringBuilder sameQuestion = new StringBuilder();
            for (String a : command.getSameQuestion()) {
                sameQuestion.append(a).append(";");
            }

            StringBuilder tags = new StringBuilder();
            if (!(command.getTag() == null || command.getTag().size() == 0)) {
                if (!(command.getTag().get(0) == null)) {
                    Collections.sort(command.getTag());
                    for (String a : command.getTag()) {
                        tags.append(a).append(";");
                    }
                }
            }

            clarifyBiddingDocument.setAnswer(command.getAnswer());
            clarifyBiddingDocument.setNote(command.getNote());
            clarifyBiddingDocument.setTag(String.valueOf(tags));
            clarifyBiddingDocument.setSameQuestion(String.valueOf(sameQuestion));
            clarifyBiddingDocument.setState(ClarifyDocumentEnum.PENDING.getValue());
            clarifyBiddingDocument.setContentFileId(command.getContentFileId());
            //nếu là HSDT thì thực hiện sửa câu hỏi
        } else if (clarifyBiddingDocument.getType().equals(Constants.HSDT)) {
            clarifyBiddingDocument.setResponseDate(command.getResponseDate());
            clarifyBiddingDocument.setContentFileId(command.getContentFileId());
            clarifyBiddingDocument.setQuestion(command.getQuestion());
            clarifyBiddingDocument.setVendorId(command.getVendorId());
//            clarifyBiddingDocument.setState(ClarifyDocumentEnum.PENDING.getValue());
            clarifyBiddingDocument.setRequiredLocationDocument(command.getRequiredLocationDocument());
            clarifyBiddingDocument.setContentProfile(command.getContentProfile());
            clarifyBiddingDocument.setContentEvaluate(command.getContentEvaluate());
        }

        return repository.save(clarifyBiddingDocument);
    }

    @Transactional
    public ClarifyBiddingDocument deleteById(Long cid, String uid, Long id) {
        Optional<ClarifyBiddingDocument> check1 = repository.findByIdAndTypeInAndStateIn(id, Set.of(Constants.HSMT, Constants.HSYC), Set.of(ClarifyDocumentEnum.NEW.getValue()));
        Optional<ClarifyBiddingDocument> check2 = repository.findByIdAndTypeInAndStateIn(id, Set.of(Constants.HSDT), Set.of(ClarifyDocumentEnum.RECIEVE.getValue()));
        if (check1.isEmpty() && check2.isEmpty()) {
            throw new BusinessException(BusinessCode.cannot_delete_clarify_bidding_document);
        }
        repository.deleteById(id);
        return new ClarifyBiddingDocument();
    }

    @Transactional
    public String sendFromBuyer(Long cid, String uid, Set<Long> ids, String type) {
        //gửi câu hỏi cho vendor
        if (type.equals(Constants.HSDT)) {
            repository.sendQuestionBuyer(ClarifyDocumentEnum.RECIEVE_PORTAL.getValue(), ids, ClarifyDocumentEnum.APPROVED.getValue());
            return "success";

            //gửi câu trả lời cho vendor
        } else if (type.equals(Constants.HSMT) || type.equals(Constants.HSYC)) {
            repository.sendAnswer(ClarifyDocumentEnum.COMPLETE.getValue(), ids, Set.of(ClarifyDocumentEnum.APPROVED.getValue()));
            return "success";

        } else
            return "fail";
    }

    @Transactional
    public String sendFromVendor(Long cid, String uid, Set<Long> ids, String type) {
        //gửi câu trả lời cho buyer
        Long companyId = getCacheCompanyByCompanyId(cid);
        if (type.equals(Constants.HSDT)) {
            repository.sendAnswer(ClarifyDocumentEnum.COMPLETE.getValue(), ids, Set.of(ClarifyDocumentEnum.PENDING_PORTAL.getValue()));
            List<ClarifyBiddingDocument> clarifyBiddingDocuments = repository.findByIdIn(ids);
            //PREPARE NOTICE
            //get template notice
            if (clarifyBiddingDocuments.size() > 0) {
                Optional<BiddingPackageVendor> biddingPackageVendor = biddingPackageVendorRepository.findByBiddingPackageCodeAndCodeAndState
                        (clarifyBiddingDocuments.get(0).getBiddingCode(), clarifyBiddingDocuments.get(0).getVendorId(), "APPROVED");
                FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
                dataNoti.setAction("SEND_ANSWER_VENDOR");
                dataNoti.setApplication("ebidding-bsr-service");
                dataNoti.setCollapseKey("SEND_ANSWER_VENDOR");
                dataNoti.setEvent("SEND_ANSWER_VENDOR");
                dataNoti.setCode("bsr.notiSendAnswerVendor");
                Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageVendor.get().getBiddingPackageCode(), ENTITY_ACTIVE);
                // prepare data

                if (biddingPackageOptional.isPresent()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("vendorName", biddingPackageVendor.get().getFormalName());
                    map.put("biddingPackageCode", biddingPackageVendor.get().getBiddingPackageCode());
                    map.put("biddingPackageName", biddingPackageOptional.get().getName());
                    //send notice
//                    eventService.prepareNotice(cid, uid, dataNoti, map);
                    FirebaseDto dto = new FirebaseDto();
                    dto.setCid(companyId);
                    dto.setUid(biddingPackageOptional.get().getCreateBy());
                    dto.setDataNoti(dataNoti);
                    dto.setMap(map);
                    applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));
                }
            }
            return "success";

            //gửi câu hỏi cho buyer
        } else if (type.equals(Constants.HSMT) || type.equals(Constants.HSYC)) {
            repository.sendQuestionVendor(ClarifyDocumentEnum.RECIEVE.getValue(), ids, ClarifyDocumentEnum.NEW.getValue(), Instant.now());
            List<ClarifyBiddingDocument> clarifyBiddingDocuments = repository.findByIdIn(ids);
            //PREPARE NOTICE
            //get template notice
            if (clarifyBiddingDocuments.size() > 0) {
                Optional<BiddingPackageVendor> biddingPackageVendor = biddingPackageVendorRepository.findByBiddingPackageCodeAndCode
                        (clarifyBiddingDocuments.get(0).getBiddingCode(), clarifyBiddingDocuments.get(0).getVendorId());
                FirebaseDataNotiDTO dataNoti = new FirebaseDataNotiDTO();
                dataNoti.setAction("SEND_QUESTION_VENDOR");
                dataNoti.setApplication("ebidding-bsr-service");
                dataNoti.setCollapseKey("SEND_QUESTION_VENDOR");
                dataNoti.setEvent("SEND_QUESTION_VENDOR");
                dataNoti.setCode("bsr.notiSendQuestionVendor");
                Optional<BiddingPackage> biddingPackageOptional = biddingPackageRepository.findByCodeAndStatus(biddingPackageVendor.get().getBiddingPackageCode(), ENTITY_ACTIVE);
                // prepare data
                if (biddingPackageOptional.isPresent()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("vendorName", biddingPackageVendor.get().getFormalName());
                    map.put("biddingPackageCode", biddingPackageVendor.get().getBiddingPackageCode());
                    map.put("biddingPackageName", biddingPackageOptional.get().getName());
                    //send notice
//                    eventService.prepareNotice(cid, uid, dataNoti, map);
                    FirebaseDto dto = new FirebaseDto();
                    dto.setCid(companyId);
                    dto.setUid(biddingPackageOptional.get().getCreateBy());
                    dto.setDataNoti(dataNoti);
                    dto.setMap(map);
                    applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(new Object(), companyId, 1, null, dto));
                }
            }
            return "success";
        } else
            return "fail";
    }

    public Page getClarifyVendor(Long cid, String uid, String type, String biddingCode, AppraisalVendorCommand command, String letter, Pageable pageable) {
        Page list;

        List<ClarifyBiddingDocumentDto> result = new ArrayList<>();
        if (type.equals("HSMT")) {

            list = repository.findByBiddingCodeAndTypeAndVendorIdHSMT(letter, command.getState(),
                    biddingCode, type, command.getVendorId(), pageable);
            for (int i = 0; i < list.getNumberOfElements(); i++) {

                ClarifyBiddingDocumentDto item = MapperUtils.map(list.getContent().get(i), ClarifyBiddingDocumentDto.class);
                if (!item.getState().equals("COMPLETE")) {
                    item.setAnswer(null);
                    item.setTag(null);
                    item.setNote(null);
                    item.setSameQuestion(null);
                }
                result.add(item);
            }
        } else {
            list = repository.findByBiddingCodeAndTypeAndVendorIdHSDT(letter, command.getState(),
                    List.of(ClarifyDocumentEnum.RECIEVE_PORTAL.getValue(),
                            ClarifyDocumentEnum.PENDING_PORTAL.getValue(),
                            ClarifyDocumentEnum.COMPLETE.getValue()),
                    biddingCode, type, command.getVendorId(), pageable);

            for (int i = 0; i < list.getNumberOfElements(); i++) {
                ClarifyBiddingDocumentDto item = MapperUtils.map(list.getContent().get(i), ClarifyBiddingDocumentDto.class);

                if (item.getResponseDate() != null
                        && item.getResponseDate().isBefore(Instant.now().minus(1, ChronoUnit.DAYS))
                        && List.of("RECIEVE_PORTAL", "PENDING_PORTAL").contains(item.getState())) {
                    item.setExpired(true);
                } else {
                    item.setExpired(false);
                }
                result.add(item);
            }
        }
        return new PageImpl(result, pageable, list.getTotalElements());
    }

    public Page getClarifyBuyer(Long cid, String uid, String type, String biddingCode, AppraisalBuyerCommand command, String letter, String contentFileId, Pageable pageable) {
        List<String> ids = new ArrayList<>();
        List<ClarifyBiddingDocumentDto> dtos = new ArrayList<>();

        Integer count = 0;
        try {
            Class.forName("org.postgresql.Driver");
            Connection con = DriverManager.getConnection(url, username, password);
            Statement stmt = con.createStatement();
            if (letter == null) {
                letter = "";
            }


            String sql0 = "SELECT d.* ";
            String sqlCount = "SELECT count(*) as total ";
//            String sql1 = "from " + database + "." + schema + ".clarify_bidding_document d " + //old
            String sql1 = "from " + schema + ".clarify_bidding_document d " +
                    "where ((lower(d.required_location_document) like concat ('%', lower('" + letter + "'), '%') or COALESCE('" + letter + "', '#') = '#') " +
                    "   OR (lower(d.question) like concat ('%', lower('" + letter + "'), '%') or COALESCE('" + letter + "', '#') = '#') " +
                    "   OR (lower(d.answer) like concat ('%', lower('" + letter + "'), '%') or COALESCE('" + letter + "', '#') = '#') " +
                    "   OR (lower(d.note) like concat ('%', lower('" + letter + "'), '%') or COALESCE('" + letter + "', '#') = '#')) " +
                    "and d.bidding_code = '" + biddingCode + "' " +
                    "and d.status = " + "1" + " " +
                    "and d.type = '" + type + "' ";
            if (contentFileId != null) {
                sql1 = sql1 + "and d.content_file_id = '" + contentFileId + "' ";
            }
            // kiểm tra xem state có rỗng không để format
            String states = "";
            if (command.getState().size() == 0) {
                states = null;
            } else {
                for (String i : command.getState()) {
                    states = states + "'" + i + "',";
                }
                states = StringUtils.substring(states, 0, states.length() - 1);
            }
            // kiểm tra xem vendorId có rỗng không để format
            String vendorIds = "";
            if (command.getVendorId().size() == 0) {
                vendorIds = null;
            } else {
                for (String i : command.getVendorId()) {
                    vendorIds = vendorIds + "'" + i + "',";
                }
                vendorIds = StringUtils.substring(vendorIds, 0, vendorIds.length() - 1);
            }

            String sql2 = "and (d.state IN (" + states + ") OR COALESCE(" + states + ", '#') = '#') ";
            if (type.equals("HSMT")) {
                sql2 = sql2 + "and state <> 'NEW' ";
            }

            sql2 = sql2 + "and (d.vendor_id IN (" + vendorIds + ") OR COALESCE(" + vendorIds + ", '#') = '#') ";
            // kiểm tra xem tag có rỗng không để format
            String tags = "";
            if (command.getTag().size() == 0) {
                tags = "";
            } else {
                List<String> tag = new ArrayList<>(command.getTag());
                for (int i = 0; i < tag.size(); i++) {
                    if (i == 0) {
                        tags = tags + " and ";
                    }
                    if (i > 0) {
                        tags = tags + " OR ";
                    }
                    tags = tags + "(lower(d.tag) like concat ('%', lower('" + tag.get(i) + "'), '%') or COALESCE('" + tag.get(i) + "', '#') = '#') ";
                }
            }
            // kiểm tra xem same question có không để format
            String sameQuestions = "";
            if (command.getVendorId().size() == 0) {
                sameQuestions = "";
            } else {
                List<String> question = new ArrayList<>(command.getSameQuestion());
                for (int i = 0; i < question.size(); i++) {
                    if (i == 0) {
                        sameQuestions = sameQuestions + " and ";
                    }
                    if (i > 0) {
                        sameQuestions = sameQuestions + " OR ";
                    }
                    sameQuestions = sameQuestions + "(lower(d.same_question) like concat ('%', lower('" + question.get(i) + "'), '%') or COALESCE('" + question.get(i) + "', '#') = '#') ";
                }
            }
            String sqlGroupBy = " GROUP BY d.id ";
            String sqlFinal = " order by d.create_date desc " +
                    "OFFSET " + pageable.getPageSize() * pageable.getPageNumber() + " ROWS FETCH NEXT " + pageable.getPageSize() + " ROWS ONLY" +
                    "";

            String sql = sql0 + sql1 + sql2 + tags + sameQuestions + sqlFinal;
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
//                rs.getStatement();

                Instant responseDate = null;

                Timestamp timestamp = rs.getTimestamp("response_date");

                if (timestamp != null) {
                    responseDate = timestamp.toInstant();
                }

                ClarifyBiddingDocumentDto i = ClarifyBiddingDocumentDto.builder()
                        .id(rs.getString("id"))
                        .type(rs.getString("type"))
                        .biddingCode(rs.getString("bidding_code"))
                        .biddingName(rs.getString("bidding_name"))
                        .vendorId(rs.getString("vendor_id"))
                        .bidSubmissionDate(
                                rs.getTimestamp("bid_submission_date") != null
                                        ? rs.getTimestamp("bid_submission_date").toInstant()
                                        : null
                        )
                        .requiredLocationDocument(rs.getString("required_location_document"))
                        .question(rs.getString("question"))
                        .answer(rs.getString("answer"))
                        .note(rs.getString("note"))
                        .number(rs.getString("number"))
                        .state(rs.getString("state"))
                        .letterCode(rs.getString("letter_code"))
                        .signDate(
                                rs.getTimestamp("sign_date") != null
                                        ? rs.getTimestamp("sign_date").toInstant()
                                        : null
                        )
                        .sendQuestionTime(
                                rs.getTimestamp("send_question_time") != null
                                        ? rs.getTimestamp("send_question_time").toInstant()
                                        : null
                        )
                        .contentEvaluate(rs.getString("content_evaluate"))
                        .contentProfile(rs.getString("content_profile"))
                        .responseDate(responseDate)
                        .cbdState(rs.getString("cbd_state"))
                        .processInstanceId(rs.getLong("process_instance_id"))
                        .build();
                if (rs.getString("same_question") != null) {
                    i.setSameQuestion(List.of(rs.getString("same_question").split(";")));
                }
                if (rs.getString("tag") != null) {
                    i.setTag(List.of(rs.getString("tag").split(";")));
                }
                dtos.add(i);
            }
            String sqlCountTotal = sqlCount + sql1 + sql2 + tags + sameQuestions;
            ResultSet rsCount = stmt.executeQuery(sqlCountTotal);
            while (rsCount.next()) {
                count = rsCount.getInt("total");
            }
            con.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return new PageImpl(dtos, pageable, count);
    }

    public ClarifyBiddingDocumentDto getClarifyBiddingDocumentById(Long cid, String uid, Long id) {
        ClarifyBiddingDocumentDto result;
        Optional<ClarifyBiddingDocument> check = repository.findById(id);
        if (check.isEmpty()) {
            return new ClarifyBiddingDocumentDto();
        }
        result = MapperUtils.map(check.get(), ClarifyBiddingDocumentDto.class);
        if (check.get().getTag() != null) {
            result.setTag(List.of(check.get().getTag().split(";")));
        }
        if (check.get().getSameQuestion() != null) {
            result.setSameQuestion(List.of(check.get().getSameQuestion().split(";")));
        }
        result.buildConfigWorkflow();
        return result;
    }

    public List<ClarifyBiddingDocumentDto> getClarifyBiddingDocumentByIds(Long cid, String uid, Set<Long> ids) {
        List<ClarifyBiddingDocumentDto> result = new ArrayList<>();
        List<ClarifyBiddingDocument> check = repository.findByIdIn(ids);
        if (check.isEmpty()) {
            return new ArrayList<>();
        }
        for (ClarifyBiddingDocument i : check) {
            ClarifyBiddingDocumentDto item = MapperUtils.map(i, ClarifyBiddingDocumentDto.class);
            if (i.getTag() != null) {
                item.setTag(List.of(i.getTag().split(";")));
            }
            if (i.getSameQuestion() != null) {
                item.setSameQuestion(List.of(i.getSameQuestion().split(";")));
            }
            result.add(item);
        }

        return result;
    }

    @Transactional
    public List<ClarifyBiddingDocument> changeStateByObjects(Long cid, String uid, List<ClarifyBiddingDocument> clarifyBiddingDocuments, String state) {
        if (clarifyBiddingDocuments.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        boolean states = stateService.checkNextState(Constants.CLARIFY_DOCUMENT, Constants.CLARIFY_DOCUMENT, state, clarifyBiddingDocuments.get(0).getState());
        if (states) {
            for (ClarifyBiddingDocument i : clarifyBiddingDocuments) {
                i.setState(state);
            }

        } else {
            throw new BusinessException(BusinessCode.bidding_document_cannot_change_state);
        }
        return repository.saveAll(clarifyBiddingDocuments);
    }

    public List<ClarifyBiddingDocument> changeStateByContentFile(Long cid, String uid, Set<String> contentFileIds,
                                                                 String state, ReceiveEOfficeCommand documentAction) {

        List<ClarifyBiddingDocument> clarifyBiddingDocuments = repository.findByContentFileIdInAndTypeInAndStateIn(
                contentFileIds, Set.of(Constants.HSMT, Constants.HSDT),
                Set.of(ClarifyDocumentEnum.PENDING.getValue(),
                        ClarifyDocumentEnum.REJECT.getValue(),
                        ClarifyDocumentEnum.SIGNING.getValue(),
                        ClarifyDocumentEnum.RECIEVE.getValue()));

        List<ClarifyBiddingDocument> updatedClarifyBiddingDocuments = changeStateByObjects(cid, uid, clarifyBiddingDocuments, state);

        // update decision after sign off
        if (documentAction != null && state.equals(ClarifyDocumentEnum.APPROVED.getValue())) {
            updatedClarifyBiddingDocuments.forEach(item -> {
                item.setLetterCode(
                        documentAction.getPromulgateNumber() == null ? documentAction.getSymbol() : documentAction.getPromulgateNumber());
                item.setSignDate(documentAction.getApprovedDate());
            });
        }
        return repository.saveAll(updatedClarifyBiddingDocuments);
    }

    public List<ClarifyBiddingDocument> changeState(Long cid, String uid, Set<Long> ids, String state) {
        List<ClarifyBiddingDocument> clarifyBiddingDocuments = repository.findByIdInAndTypeInAndStateIn(
                ids, Set.of(Constants.HSMT, Constants.HSDT), Set.of(ClarifyDocumentEnum.PENDING.getValue(),
                        ClarifyDocumentEnum.REJECT.getValue(), ClarifyDocumentEnum.SIGNING.getValue(),
                        ClarifyDocumentEnum.RECIEVE.getValue()));

        return changeStateByObjects(cid, uid, clarifyBiddingDocuments, state);
    }

    private Long genCode(String type, String biddingCode) {
        Long check = repository.findByType(type, biddingCode);

        if (check == null || check == 0) {
            return 1L;
        } else return check + 1L;
    }

    @Transactional
    public Instant updateResponseDate(String biddingCode, ResponseDateClarifyDto cmd) {
        //update ngày phản hồi --> chỉ update cho các content file ids in list
        repository.updateResponseDateHSDT(biddingCode, cmd.getResponseDate(), cmd.getContentFileIds(), Constants.HSDT,
                Set.of(ClarifyDocumentEnum.APPROVED.getValue()));
        return cmd.getResponseDate();
    }

    public Instant getResponseDate(String biddingCode) {
        //get  ngày phản hồi
        ClarifyBiddingDocument result = repository.getLastResponseDate(Constants.HSDT, biddingCode);
        if (result == null) {
            return null;
        } else return result.getResponseDate();
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason, List<Document> docs, ReceiveEOfficeCommand documentAction) {
        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = ClarifyDocumentEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = ClarifyDocumentEnum.CANCELED_EOFFICE.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = ClarifyDocumentEnum.CANCELED_EOFFICE.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = ClarifyDocumentEnum.SIGNING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = ClarifyDocumentEnum.REJECT.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = ClarifyDocumentEnum.REJECT.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            Set<String> contentFileIds = new HashSet<>();
            for (Document doc : docs) {
                contentFileIds.add(doc.getContentId());
            }
            if (contentFileIds.size() > 0) {
                changeStateByContentFile(companyId, null, contentFileIds, nexState, documentAction);
            }
        }
    }

    public Long getCacheCompanyByCompanyId(Long companyId) {
        //set cache
        if (!cacheGroup.containsKey(companyId)) {
            try {
                Long response = switchCompany(companyId);
                if (response != null) {
                    cacheGroup.put(companyId, response);
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return cacheGroup.get(companyId);
    }

    public Long switchCompany(Long cid) {
        // nếu chưa có cached:
        SystemConfigContentDto config = MapperUtils.map(getConfig(cid), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), cid)) {
            return config.getDestination();
        } else {
            return config.getSource();
        }
    }

    private Object getConfig(Long cid) {
        SystemConfigDto config = StaticContextAccessor.getBean(SystemConfigService.class).getData(cid, "system", Constants.SYSTEM_CONFIG_COMPANY);
        return config.getContent();
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.CANCELED , req); // 3 phê duyệt
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, com.xdp.lib.utils.Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new ClarifyBiddingDocument());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setCbdState(stage);
        repository.save(pr);
    }
}
