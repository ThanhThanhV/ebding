package com.xdp.api;


import com.xdp.dto.SupplierPreQualificationFormDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.AttachmentService;
import com.xdp.service.SupplierPreQualificationFormService;
import com.xdp.utils.MapUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/form")
public class SupplierPreQualificationFormApi {

    SupplierPreQualificationFormService service;
    AttachmentService attachmentService;
    @PostMapping("create")
    @ActionMapping(action = Permission.CREATE)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> create(
            @Parameter(description = "Param File") @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @Parameter(description = "Param Json Data") @RequestPart(value = "jsonData") String jsonData
    ) {
        try {
            SupplierPreQualificationFormDto request = MapUtils.convertMapToClass(jsonData, SupplierPreQualificationFormDto.class);
            return ResponseUtils.handlerSuccess(service.create(request, files));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = Permission.CREATE)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> getDetail(@PathVariable("id") Long id
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.getDetailById(id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @GetMapping("/attachments/{id}")
    @ActionMapping(action = Permission.CREATE)
    @Parameter(
            in = ParameterIn.HEADER,
            description = "Addition Key to bypass authen",
            name = "key",
            schema = @Schema(implementation = String.class)
    )
    ResponseEntity<?> getAttachments(@PathVariable("id") Long id
    ) {
        try {
            return ResponseUtils.handlerSuccess(attachmentService.getAttachmentByRefId(id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
