package com.campuswork.question.web;

import java.nio.charset.StandardCharsets;

import jakarta.validation.Valid;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.common.api.ApiResponse;
import com.campuswork.common.api.PageResult;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;
import com.campuswork.question.dto.QuestionImportResult;
import com.campuswork.question.dto.QuestionSaveRequest;
import com.campuswork.question.dto.QuestionView;
import com.campuswork.question.service.QuestionExcelService;
import com.campuswork.question.service.QuestionService;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final QuestionService questionService;
    private final QuestionExcelService questionExcelService;
    private final AuthService authService;

    public QuestionController(QuestionService questionService,
                              QuestionExcelService questionExcelService,
                              AuthService authService) {
        this.questionService = questionService;
        this.questionExcelService = questionExcelService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<PageResult<QuestionView>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(questionService.list(type, difficulty, keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<QuestionView> get(@PathVariable long id) {
        return ApiResponse.ok(questionService.get(id));
    }

    @PostMapping
    public ApiResponse<QuestionView> create(@Valid @RequestBody QuestionSaveRequest request,
                                            Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(questionService.create(request, user));
    }

    @PutMapping("/{id}")
    public ApiResponse<QuestionView> update(@PathVariable long id,
                                            @Valid @RequestBody QuestionSaveRequest request,
                                            Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(questionService.update(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id, Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        UserInfo user = authService.currentUser(authentication);
        questionService.delete(id, user);
        return ApiResponse.ok();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String type,
                                         @RequestParam(required = false) String difficulty,
                                         @RequestParam(required = false) String keyword,
                                         Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        byte[] data = questionExcelService.export(type, difficulty, keyword);
        return xlsxResponse(data, "题库导出.xlsx");
    }

    @GetMapping("/import/template")
    public ResponseEntity<byte[]> importTemplate(Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        byte[] data = questionExcelService.template();
        return xlsxResponse(data, "题库导入模板.xlsx");
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<QuestionImportResult> importExcel(@RequestParam("file") MultipartFile file,
                                                         Authentication authentication) {
        AuthUtils.requireAnyRole(authentication,
                AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN, AuthUtils.ROLE_TEACHER);
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(questionExcelService.importExcel(file, user));
    }

    private ResponseEntity<byte[]> xlsxResponse(byte[] data, String fileName) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(data);
    }
}
