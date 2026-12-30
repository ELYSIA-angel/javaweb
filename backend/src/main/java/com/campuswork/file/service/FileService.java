package com.campuswork.file.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.file.dto.FileAssetView;
import com.campuswork.identity.dto.UserInfo;

/**
 * 通用文件上传/下载：文件落盘到 app.upload-dir，元数据记录在 file_asset。
 * 权限：上传者只能看到/下载/删除自己的文件，管理员可以管理全部文件。
 */
@Service
public class FileService {

    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg", "gif", "webp", "pdf",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "zip", "txt", "md", "csv", "json",
            "java", "py", "cpp", "c", "js", "sql");

    private final JdbcTemplate jdbcTemplate;
    private final Path uploadRoot;

    public FileService(JdbcTemplate jdbcTemplate,
                       @Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.jdbcTemplate = jdbcTemplate;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public FileAssetView store(MultipartFile file, UserInfo user) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过 20MB");
        }
        String originalName = sanitizeFileName(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的文件类型：" + (extension.isEmpty() ? "未知" : extension));
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        try {
            Files.createDirectories(uploadRoot);
            Path target = uploadRoot.resolve(storedName).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new BusinessException("非法的文件名");
            }
            file.transferTo(target.toFile());
        } catch (IOException ex) {
            throw new BusinessException("文件保存失败，请稍后重试");
        }

        String contentType = file.getContentType();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into file_asset (original_name, stored_name, content_type, size_bytes, uploaded_by)
                    values (?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            ps.setString(1, originalName);
            ps.setString(2, storedName);
            ps.setString(3, contentType);
            ps.setLong(4, file.getSize());
            ps.setLong(5, user.id());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("文件记录创建失败");
        }
        return get(key.longValue());
    }

    public List<FileAssetView> list(UserInfo user) {
        String sql = """
                select f.id, f.original_name, f.content_type, f.size_bytes, f.uploaded_by,
                       u.real_name as uploader_name, f.created_at
                from file_asset f
                join sys_user u on u.id = f.uploaded_by
                """;
        if (AuthUtils.isAdminRole(user.primaryRole())) {
            return jdbcTemplate.query(sql + " order by f.id desc",
                    (rs, rowNum) -> mapRow(rs));
        }
        return jdbcTemplate.query(sql + " where f.uploaded_by = ? order by f.id desc",
                (rs, rowNum) -> mapRow(rs), user.id());
    }

    public FileDownload download(long id, UserInfo user) {
        FileRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        Path path = uploadRoot.resolve(row.storedName()).normalize();
        if (!path.startsWith(uploadRoot) || !Files.exists(path)) {
            throw new BusinessException("文件不存在或已被清理");
        }
        return new FileDownload(row.originalName(), new FileSystemResource(path));
    }

    @Transactional
    public void delete(long id, UserInfo user) {
        FileRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        jdbcTemplate.update("delete from file_asset where id = ?", id);
        try {
            Files.deleteIfExists(uploadRoot.resolve(row.storedName()).normalize());
        } catch (IOException ignored) {
            // 物理文件删除失败不影响记录删除
        }
    }

    private FileAssetView get(long id) {
        List<FileAssetView> rows = jdbcTemplate.query("""
                        select f.id, f.original_name, f.content_type, f.size_bytes, f.uploaded_by,
                               u.real_name as uploader_name, f.created_at
                        from file_asset f
                        join sys_user u on u.id = f.uploaded_by
                        where f.id = ?
                        """,
                (rs, rowNum) -> mapRow(rs), id);
        if (rows.isEmpty()) {
            throw new BusinessException("文件不存在");
        }
        return rows.get(0);
    }

    private FileRow requireRow(long id) {
        List<FileRow> rows = jdbcTemplate.query(
                "select id, original_name, stored_name, uploaded_by from file_asset where id = ?",
                (rs, rowNum) -> new FileRow(
                        rs.getLong("id"),
                        rs.getString("original_name"),
                        rs.getString("stored_name"),
                        rs.getLong("uploaded_by")),
                id);
        if (rows.isEmpty()) {
            throw new BusinessException("文件不存在");
        }
        return rows.get(0);
    }

    private void ensureOwnerOrAdmin(FileRow row, UserInfo user) {
        if (AuthUtils.isAdminRole(user.primaryRole()) || row.uploadedBy() == user.id()) {
            return;
        }
        throw new BusinessException("无权操作该文件");
    }

    private FileAssetView mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new FileAssetView(
                rs.getLong("id"),
                rs.getString("original_name"),
                rs.getString("content_type"),
                rs.getLong("size_bytes"),
                rs.getLong("uploaded_by"),
                rs.getString("uploader_name"),
                rs.getObject("created_at", OffsetDateTime.class));
    }

    private String sanitizeFileName(String raw) {
        String name = raw == null ? "" : StringUtils.cleanPath(raw);
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        if (name.isEmpty()) {
            name = "未命名文件";
        }
        if (name.length() > 200) {
            name = name.substring(name.length() - 200);
        }
        return name;
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private record FileRow(long id, String originalName, String storedName, long uploadedBy) {
    }

    public record FileDownload(String originalName, Resource resource) {
    }
}
