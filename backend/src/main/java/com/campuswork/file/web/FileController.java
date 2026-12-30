package com.campuswork.file.web;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.campuswork.common.api.ApiResponse;
import com.campuswork.file.dto.FileAssetView;
import com.campuswork.file.service.FileService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;
    private final AuthService authService;

    public FileController(FileService fileService, AuthService authService) {
        this.fileService = fileService;
        this.authService = authService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<FileAssetView> upload(@RequestParam("file") MultipartFile file,
                                             Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(fileService.store(file, user));
    }

    @GetMapping
    public ApiResponse<List<FileAssetView>> list(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(fileService.list(user));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        FileService.FileDownload download = fileService.download(id, user);
        String encodedName = URLEncoder.encode(download.originalName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .body(download.resource());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        fileService.delete(id, user);
        return ApiResponse.ok();
    }
}
