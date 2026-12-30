package com.campuswork.bootstrap;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 文件表为空时写入演示文件（真实落盘，可下载）：
 * 教师上传的教学大纲/实验指导/参考代码、学生上传的作业说明、管理员上传的课程资料压缩包。
 * 用于演示文件中心的列表权限差异（学生仅见自己的文件，管理员可见全部）。
 */
@Component
@Order(3)
public class DemoFileInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoFileInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final String uploadDir;

    public DemoFileInitializer(JdbcTemplate jdbcTemplate,
                               @Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.jdbcTemplate = jdbcTemplate;
        this.uploadDir = uploadDir;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long fileCount = jdbcTemplate.queryForObject("select count(*) from file_asset", Long.class);
        if (fileCount != null && fileCount > 0) {
            return;
        }
        Long teacher1 = userId("teacher1");
        Long student1 = userId("student1");
        Long admin = userId("admin");
        if (teacher1 == null || student1 == null || admin == null) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();
        try {
            Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);

            writeFile(root, teacher1, "数据结构教学大纲.txt", "txt", "text/plain",
                    "《数据结构》课程教学大纲\n"
                            + "学时：64（理论 48 + 实验 16）  学分：4.0\n"
                            + "一、课程目标：掌握线性表、栈与队列、树与二叉树、图、查找与排序等基本数据结构及其算法实现。\n"
                            + "二、考核方式：平时作业 20% + 实验 20% + 期中测验 20% + 期末考试 40%。\n"
                            + "三、参考教材：《数据结构（C 语言版）》严蔚敏；《算法导论》CLRS。\n",
                    now.minusDays(12));
            writeFile(root, teacher1, "实验指导书-链表与栈.md", "md", "text/markdown",
                    "# 实验指导书：链表与栈\n\n"
                            + "## 实验一 单链表基本操作\n"
                            + "1. 实现单链表的创建、插入、删除与遍历。\n"
                            + "2. 分析单链表与顺序表在插入/删除操作上的复杂度差异。\n\n"
                            + "## 实验二 栈的应用\n"
                            + "1. 利用栈判断括号串是否匹配。\n"
                            + "2. 利用栈实现中缀表达式转后缀表达式并求值。\n\n"
                            + "> 提交要求：源码 + 实验报告（PDF 或 Markdown），文件命名为 学号-姓名-实验编号。\n",
                    now.minusDays(10));
            writeFile(root, teacher1, "回文串判断-参考代码.java", "java", "text/plain",
                    "public class Palindrome {\n"
                            + "    public static boolean isPalindrome(String s) {\n"
                            + "        int i = 0, j = s.length() - 1;\n"
                            + "        while (i < j) {\n"
                            + "            if (s.charAt(i++) != s.charAt(j--)) {\n"
                            + "                return false;\n"
                            + "            }\n"
                            + "        }\n"
                            + "        return true;\n"
                            + "    }\n\n"
                            + "    public static void main(String[] args) {\n"
                            + "        System.out.println(isPalindrome(\"level\"));\n"
                            + "        System.out.println(isPalindrome(\"java\"));\n"
                            + "    }\n"
                            + "}\n",
                    now.minusDays(8));
            writeFile(root, student1, "作业提交说明.txt", "txt", "text/plain",
                    "作业提交说明\n"
                            + "1. 所有作业须在截止时间前提交，逾期系统自动收卷。\n"
                            + "2. 编程题请选择 Java 语言，代码需可在 JDK 21 下编译运行。\n"
                            + "3. 交卷后如对成绩有疑问，可在成绩发布后 7 天内提交复核申请。\n",
                    now.minusDays(5));
            writeFile(root, admin, "课程资料示例.zip", "zip", "application/zip",
                    buildZip(), now.minusDays(3));

            log.info("演示文件初始化完成：{} 个文件已写入 {}", 5, root);
        } catch (IOException ex) {
            log.warn("演示文件初始化失败：{}", ex.getMessage());
        }
    }

    private Long userId(String username) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select id from sys_user where username = ?", Long.class, username);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private void writeFile(Path root, long uploaderId, String originalName, String ext,
                           String contentType, String content, OffsetDateTime createdAt) throws IOException {
        writeFile(root, uploaderId, originalName, ext, contentType,
                content.getBytes(StandardCharsets.UTF_8), createdAt);
    }

    private void writeFile(Path root, long uploaderId, String originalName, String ext,
                           String contentType, byte[] bytes, OffsetDateTime createdAt) throws IOException {
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Files.write(root.resolve(storedName), bytes);
        jdbcTemplate.update("""
                insert into file_asset (original_name, stored_name, content_type, size_bytes, uploaded_by, created_at)
                values (?, ?, ?, ?, ?, ?)
                """, originalName, storedName, contentType, (long) bytes.length, uploaderId, createdAt);
    }

    private byte[] buildZip() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            zos.putNextEntry(new ZipEntry("说明.txt"));
            zos.write(("课程资料示例压缩包\n包含：数据结构教学大纲、实验指导书说明。\n").getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            zos.putNextEntry(new ZipEntry("课程安排.txt"));
            zos.write(("第 1-4 周：线性表\n第 5-8 周：栈与队列\n第 9-12 周：树与二叉树\n第 13-16 周：图、查找与排序\n")
                    .getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return baos.toByteArray();
    }
}
