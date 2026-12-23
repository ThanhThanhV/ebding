package com.xdp.service;

import com.xdp.command.PoGrIntegrationConfigCommand;
import com.xdp.dto.PoGrIntegrationConfigDto;
import com.xdp.dto.PoGrIntegrationConfigHistoryDto;
import com.xdp.dto.UserInfoDto;
import com.xdp.extern.UserExternService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.model.PoGrIntegrationConfig;
import com.xdp.model.PoGrIntegrationConfigHistory;
import com.xdp.repository.PoGrIntegrationConfigHistoryRepository;
import com.xdp.repository.PoGrIntegrationConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Cấu hình mô hình xử lý E-Bidding: E-Bidding độc lập (0) / E-Bidding tích hợp PO-GR ERP (1).
 */
@Slf4j
@Service
public class PoGrIntegrationConfigService extends BaseService<PoGrIntegrationConfig, String, PoGrIntegrationConfigRepository> {

    public static final int STANDALONE = 0;   // E-Bidding độc lập
    public static final int INTEGRATED = 1;   // E-Bidding tích hợp PO-GR
    public static final int DEFAULT_VALUE = STANDALONE;
    public static final int DIRECT_PO_NOT_ALLOWED = 0; // Không cho phép tạo PO trực tiếp (mặc định)
    public static final int DIRECT_PO_ALLOWED = 1;     // Cho phép tạo PO trực tiếp
    /** Hình thức mua hợp lệ của PR scm-po (ApplicationConstants.PurchaseType bên scm-po). */
    public static final Set<String> SCM_PURCHASE_TYPES = Set.of("centralized", "decentralized");

    private final PoGrIntegrationConfigHistoryRepository historyRepository;
    private final UserExternService userExternService;

    public PoGrIntegrationConfigService(PoGrIntegrationConfigRepository repository,
                                        PoGrIntegrationConfigHistoryRepository historyRepository,
                                        UserExternService userExternService) {
        super(repository);
        this.historyRepository = historyRepository;
        this.userExternService = userExternService;
    }

    public static String label(Integer value) {
        if (value == null) return null;
        return value == INTEGRATED ? "Tích hợp PO-GR" : "E-Bidding độc lập";
    }

    public static String allowDirectPoLabel(Integer value) {
        if (value == null) return null;
        return value == DIRECT_PO_ALLOWED ? "Cho phép" : "Không cho phép";
    }

    /** Lấy cấu hình hiện tại, chưa cấu hình thì trả về mặc định E-Bidding độc lập (chưa lưu DB). */
    @Transactional(readOnly = true)
    public PoGrIntegrationConfigDto getConfig(Long companyId) {
        return repository.findFirstByCompanyId(companyId)
                .map(this::toDto)
                .orElseGet(() -> PoGrIntegrationConfigDto.builder()
                        .companyId(companyId)
                        .integratePoGr(DEFAULT_VALUE)
                        .integratePoGrLabel(label(DEFAULT_VALUE))
                        .allowDirectPo(DIRECT_PO_NOT_ALLOWED)
                        .build());
    }

    /** Dùng cho các nghiệp vụ khác: có sinh dữ liệu PO-GR ERP sau khi hoàn tất E-Bidding hay không. */
    @Transactional(readOnly = true)
    public boolean isIntegratePoGr(Long companyId) {
        return repository.findFirstByCompanyId(companyId)
                .map(c -> Objects.equals(c.getIntegratePoGr(), INTEGRATED))
                .orElse(false);
    }

    /** Cấu hình đã lưu của công ty (chưa cấu hình thì rỗng). */
    @Transactional(readOnly = true)
    public Optional<PoGrIntegrationConfig> findConfig(Long companyId) {
        return repository.findFirstByCompanyId(companyId);
    }

    @Transactional
    public PoGrIntegrationConfigDto save(Long companyId, String uid, PoGrIntegrationConfigCommand command) {
        Integer newValue = command.getIntegratePoGr();
        if (newValue == null || (newValue != STANDALONE && newValue != INTEGRATED)) {
            throw new BusinessException("Giá trị cấu hình tích hợp PO-GR chỉ nhận 0 hoặc 1");
        }
        String note = StringUtils.trimToNull(command.getNote());
        // null = giữ nguyên giá trị đang lưu (FE cũ chỉ gửi integratePoGr)
        String scmType = StringUtils.trimToNull(command.getDefaultScmType());
        String scmPurchaseType = StringUtils.trimToNull(command.getDefaultScmPurchaseType());
        if (scmPurchaseType != null && !SCM_PURCHASE_TYPES.contains(scmPurchaseType)) {
            throw new BusinessException("Hình thức mua scm-po chỉ nhận centralized hoặc decentralized");
        }
        Integer allowDirectPo = command.getAllowDirectPo();
        if (allowDirectPo != null && allowDirectPo != DIRECT_PO_NOT_ALLOWED && allowDirectPo != DIRECT_PO_ALLOWED) {
            throw new BusinessException("Cờ cho phép tạo PO trực tiếp chỉ nhận 0 hoặc 1");
        }

        PoGrIntegrationConfig config = repository.findFirstByCompanyId(companyId).orElse(null);
        Integer oldValue = config != null ? config.getIntegratePoGr() : null;
        boolean integrateChanged = config == null || !Objects.equals(oldValue, newValue);
        boolean scmDefaultsChanged = config != null
                && ((scmType != null && !scmType.equals(config.getDefaultScmType()))
                || (scmPurchaseType != null && !scmPurchaseType.equals(config.getDefaultScmPurchaseType())));
        // Tạo PO trực tiếp chỉ áp dụng khi tích hợp PO-GR: E-Bidding độc lập thì cờ luôn = 0
        Integer currentAllowDirectPo = config != null ? effectiveAllowDirectPo(config) : Integer.valueOf(DIRECT_PO_NOT_ALLOWED);
        Integer newAllowDirectPo = allowDirectPo != null ? allowDirectPo : currentAllowDirectPo;
        if (newValue == STANDALONE) {
            newAllowDirectPo = DIRECT_PO_NOT_ALLOWED;
        }
        boolean allowDirectPoChanged = !newAllowDirectPo.equals(currentAllowDirectPo);

        if (!integrateChanged && !scmDefaultsChanged && !allowDirectPoChanged) {
            throw new BusinessException("po_gr_config_not_changed");
        }

        if (config == null) {
            config = new PoGrIntegrationConfig();
            config.setCompanyId(companyId);
            config.setCreateBy(uid);
        }
        config.setIntegratePoGr(newValue);
        config.setNote(note);
        if (scmType != null) {
            config.setDefaultScmType(scmType);
        }
        if (scmPurchaseType != null) {
            config.setDefaultScmPurchaseType(scmPurchaseType);
        }
        config.setAllowDirectPo(newAllowDirectPo);
        config.setUpdateBy(uid);
        config.setModifiedDate(Instant.now());
        config = repository.save(config);

        // Lịch sử theo dõi việc đổi mô hình tích hợp và cờ cho phép tạo PO trực tiếp
        if (!integrateChanged && !allowDirectPoChanged) {
            return toDto(config);
        }

        // Ghi lịch sử thay đổi
        UserInfoDto performer = findUser(companyId, uid);
        PoGrIntegrationConfigHistory history = new PoGrIntegrationConfigHistory();
        history.setCompanyId(companyId);
        history.setConfigId(config.getId());
        history.setActionTime(Instant.now());
        history.setPerformerUid(uid);
        history.setPerformerName(performer != null && StringUtils.isNotBlank(performer.getFullName())
                ? performer.getFullName()
                : (performer != null ? performer.getUsername() : uid));
        history.setPerformerEmail(performer != null ? performer.getEmail() : null);
        // Lần cấu hình đầu tiên: giá trị cũ là giá trị mặc định đang áp dụng
        Integer historyOldValue = oldValue != null ? oldValue : DEFAULT_VALUE;
        history.setOldValue(historyOldValue);
        history.setOldValueLabel(label(historyOldValue));
        history.setNewValue(newValue);
        history.setNewValueLabel(label(newValue));
        history.setOldAllowDirectPo(currentAllowDirectPo);
        history.setNewAllowDirectPo(newAllowDirectPo);
        history.setNote(note);
        history.setCreateBy(uid);
        history.setUpdateBy(uid);
        historyRepository.save(history);

        return toDto(config);
    }

    @Transactional(readOnly = true)
    public Page<PoGrIntegrationConfigHistoryDto> getHistory(Long companyId, Pageable pageable) {
        return historyRepository.findAllByCompanyIdOrderByActionTimeDesc(companyId, pageable)
                .map(h -> PoGrIntegrationConfigHistoryDto.builder()
                        .id(h.getId())
                        .configId(h.getConfigId())
                        .actionTime(h.getActionTime())
                        .performerUid(h.getPerformerUid())
                        .performerName(h.getPerformerName())
                        .performerEmail(h.getPerformerEmail())
                        .oldValue(h.getOldValue())
                        .oldValueLabel(h.getOldValueLabel())
                        .newValue(h.getNewValue())
                        .newValueLabel(h.getNewValueLabel())
                        .oldAllowDirectPo(h.getOldAllowDirectPo())
                        .oldAllowDirectPoLabel(allowDirectPoLabel(h.getOldAllowDirectPo()))
                        .newAllowDirectPo(h.getNewAllowDirectPo())
                        .newAllowDirectPoLabel(allowDirectPoLabel(h.getNewAllowDirectPo()))
                        .note(h.getNote())
                        .build());
    }

    /** Cờ tạo PO trực tiếp đang có hiệu lực: chỉ = 1 khi đang tích hợp PO-GR và cờ được bật (null ở bản ghi cũ = 0). */
    private static Integer effectiveAllowDirectPo(PoGrIntegrationConfig c) {
        return Objects.equals(c.getIntegratePoGr(), INTEGRATED) && Objects.equals(c.getAllowDirectPo(), DIRECT_PO_ALLOWED)
                ? DIRECT_PO_ALLOWED : DIRECT_PO_NOT_ALLOWED;
    }

    private UserInfoDto findUser(Long companyId, String uid) {
        if (StringUtils.isBlank(uid)) return null;
        try {
            return userExternService.getUserInfoByUserId(companyId, uid);
        } catch (Exception e) {
            log.warn("PoGrIntegrationConfig: cannot load user info uid={} cid={}", uid, companyId, e);
            return null;
        }
    }

    private PoGrIntegrationConfigDto toDto(PoGrIntegrationConfig c) {
        return PoGrIntegrationConfigDto.builder()
                .id(c.getId())
                .companyId(c.getCompanyId())
                .integratePoGr(c.getIntegratePoGr())
                .integratePoGrLabel(label(c.getIntegratePoGr()))
                .note(c.getNote())
                .defaultScmType(c.getDefaultScmType())
                .defaultScmPurchaseType(c.getDefaultScmPurchaseType())
                .allowDirectPo(effectiveAllowDirectPo(c))
                .updateBy(c.getUpdateBy())
                .modifiedDate(c.getModifiedDate())
                .build();
    }
}
