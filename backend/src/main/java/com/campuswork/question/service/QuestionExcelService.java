package com.campuswork.question.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.campuswork.common.exception.BusinessException;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.question.Difficulty;
import com.campuswork.question.QuestionType;
import com.campuswork.question.dto.QuestionImportResult;
import com.campuswork.question.dto.QuestionOptionView;
import com.campuswork.question.dto.QuestionSaveRequest;
import com.campuswork.question.dto.QuestionView;

/**
 * 题库 Excel（.xlsx）导入导出。导入仅解析第一个工作表，第一行必须是表头。
 */
@Service
public class QuestionExcelService {

    private static final String[] HEADERS = {
            "题型", "题干", "难度", "知识点", "默认分值",
            "选项A", "选项B", "选项C", "选项D", "选项E", "选项F",
            "标准答案", "编程语言"
    };
    private static final int MAX_IMPORT_ROWS = 500;
    private static final int COL_TYPE = 0;
    private static final int COL_TITLE = 1;
    private static final int COL_DIFFICULTY = 2;
    private static final int COL_KNOWLEDGE = 3;
    private static final int COL_SCORE = 4;
    private static final int COL_OPTION_A = 5;
    private static final int COL_OPTION_B = 6;
    private static final int COL_OPTION_C = 7;
    private static final int COL_OPTION_D = 8;
    private static final int COL_ANSWER = 11;
    private static final int COL_LANGUAGE = 12;

    private final QuestionService questionService;

    public QuestionExcelService(QuestionService questionService) {
        this.questionService = questionService;
    }

    public byte[] export(String type, String difficulty, String keyword) {
        List<QuestionView> questions = questionService.listAll(type, difficulty, keyword);
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("题库");
            writeHeader(workbook, sheet);
            int rowIndex = 1;
            for (QuestionView question : questions) {
                Row row = sheet.createRow(rowIndex++);
                QuestionType questionType = QuestionType.parse(question.type());
                row.createCell(COL_TYPE).setCellValue(questionType.getLabel());
                row.createCell(COL_TITLE).setCellValue(question.title());
                row.createCell(COL_DIFFICULTY)
                        .setCellValue(Difficulty.parseOrDefault(question.difficulty()).getLabel());
                row.createCell(COL_KNOWLEDGE).setCellValue(nullToEmpty(question.knowledgePoint()));
                row.createCell(COL_SCORE).setCellValue(
                        question.defaultScore() == null ? 0 : question.defaultScore().doubleValue());
                for (QuestionOptionView option : question.options()) {
                    String key = option.key() == null ? "" : option.key().trim().toUpperCase(Locale.ROOT);
                    if (key.length() == 1) {
                        int offset = key.charAt(0) - 'A';
                        if (offset >= 0 && offset <= 5) {
                            row.createCell(COL_OPTION_A + offset).setCellValue(option.text());
                        }
                    }
                }
                row.createCell(COL_ANSWER).setCellValue(nullToEmpty(question.standardAnswer()));
                row.createCell(COL_LANGUAGE).setCellValue(nullToEmpty(question.programmingLanguage()));
            }
            setColumnWidths(sheet);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new BusinessException("题库导出失败");
        }
    }

    public byte[] template() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("题库导入模板");
            writeHeader(workbook, sheet);
            Row example = sheet.createRow(1);
            example.createCell(COL_TYPE).setCellValue("单选题");
            example.createCell(COL_TITLE).setCellValue("示例：以下哪种数据结构是先进先出的？（导入前请删除本行）");
            example.createCell(COL_DIFFICULTY).setCellValue("简单");
            example.createCell(COL_KNOWLEDGE).setCellValue("数据结构");
            example.createCell(COL_SCORE).setCellValue(5);
            example.createCell(COL_OPTION_A).setCellValue("栈");
            example.createCell(COL_OPTION_B).setCellValue("队列");
            example.createCell(COL_OPTION_C).setCellValue("树");
            example.createCell(COL_OPTION_D).setCellValue("图");
            example.createCell(COL_ANSWER).setCellValue("B");
            setColumnWidths(sheet);

            Sheet notes = workbook.createSheet("填写说明");
            String[] lines = {
                    "1. 第一行表头请勿修改；从第二行开始填写题目，示例行请在导入前删除。",
                    "2. 题型：单选题 / 多选题 / 判断题 / 填空题 / 简答题 / 编程题（也可填写英文枚举，如 SINGLE_CHOICE）。",
                    "3. 难度：简单 / 中等 / 困难（或 EASY / MEDIUM / HARD），留空默认为中等。",
                    "4. 默认分值：正数，留空默认 5。",
                    "5. 选择题：选项A~选项F至少填写两个；标准答案填选项字母，多选题用英文逗号分隔（如 A,C）。",
                    "6. 判断题：标准答案填 正确 / 错误（也支持 true / false、对 / 错）。",
                    "7. 填空题：多个可接受答案用 | 分隔，判分时忽略大小写。",
                    "8. 简答题：标准答案作为批改参考，可留空。",
                    "9. 编程题：编程语言可填 java / python / cpp / javascript，留空默认 java。",
                    "10. 单次最多导入 500 道题；某一行出错不会影响其他行，导入结果会列出失败原因。"
            };
            for (int i = 0; i < lines.length; i++) {
                notes.createRow(i).createCell(0).setCellValue(lines[i]);
            }
            notes.setColumnWidth(0, 110 * 256);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new BusinessException("模板生成失败");
        }
    }

    public QuestionImportResult importExcel(MultipartFile file, UserInfo user) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!filename.endsWith(".xlsx")) {
            throw new BusinessException("请上传 .xlsx 格式的 Excel 文件");
        }
        int successCount = 0;
        int failedCount = 0;
        List<String> errors = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (InputStream in = file.getInputStream(); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getLastRowNum() < 1) {
                throw new BusinessException("Excel 中没有可导入的数据");
            }
            Row header = sheet.getRow(0);
            if (header == null
                    || !"题型".equals(cellText(header.getCell(COL_TYPE), formatter))
                    || !"题干".equals(cellText(header.getCell(COL_TITLE), formatter))) {
                throw new BusinessException("模板格式不正确：第一行表头需包含「题型」「题干」，请下载最新模板");
            }
            if (sheet.getLastRowNum() > MAX_IMPORT_ROWS) {
                throw new BusinessException("单次最多导入 " + MAX_IMPORT_ROWS + " 道题");
            }
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, formatter)) {
                    continue;
                }
                try {
                    QuestionSaveRequest request = parseRow(row, formatter);
                    questionService.create(request, user);
                    successCount++;
                } catch (BusinessException ex) {
                    failedCount++;
                    errors.add("第 " + (rowIndex + 1) + " 行：" + ex.getMessage());
                } catch (Exception ex) {
                    failedCount++;
                    errors.add("第 " + (rowIndex + 1) + " 行：数据格式错误，无法导入");
                }
            }
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("Excel 解析失败，请确认文件是有效的 .xlsx 文件");
        }
        if (successCount == 0 && failedCount == 0) {
            throw new BusinessException("Excel 中没有可导入的数据");
        }
        return new QuestionImportResult(successCount, failedCount, errors);
    }

    private QuestionSaveRequest parseRow(Row row, DataFormatter formatter) {
        String rawType = cellText(row.getCell(COL_TYPE), formatter);
        String title = cellText(row.getCell(COL_TITLE), formatter);
        if (rawType.isEmpty()) {
            throw new BusinessException("题型不能为空");
        }
        if (title.isEmpty()) {
            throw new BusinessException("题干不能为空");
        }
        String type = parseType(rawType);
        String difficulty = parseDifficulty(cellText(row.getCell(COL_DIFFICULTY), formatter));
        String knowledgePoint = cellText(row.getCell(COL_KNOWLEDGE), formatter);
        BigDecimal defaultScore = parseScore(cellText(row.getCell(COL_SCORE), formatter));

        List<QuestionOptionView> options = new ArrayList<>();
        for (int i = 0; i <= 5; i++) {
            String text = cellText(row.getCell(COL_OPTION_A + i), formatter);
            if (!text.isEmpty()) {
                options.add(new QuestionOptionView(String.valueOf((char) ('A' + i)), text));
            }
        }
        String answer = cellText(row.getCell(COL_ANSWER), formatter);
        String language = cellText(row.getCell(COL_LANGUAGE), formatter);
        return new QuestionSaveRequest(
                type,
                title,
                difficulty,
                knowledgePoint.isEmpty() ? null : knowledgePoint,
                defaultScore,
                options.isEmpty() ? null : options,
                answer.isEmpty() ? null : answer,
                language.isEmpty() ? null : language);
    }

    private String parseType(String raw) {
        return switch (raw.trim()) {
            case "SINGLE_CHOICE", "单选题", "单选" -> QuestionType.SINGLE_CHOICE.name();
            case "MULTIPLE_CHOICE", "多选题", "多选" -> QuestionType.MULTIPLE_CHOICE.name();
            case "TRUE_FALSE", "判断题", "判断" -> QuestionType.TRUE_FALSE.name();
            case "FILL_BLANK", "填空题", "填空" -> QuestionType.FILL_BLANK.name();
            case "SHORT_ANSWER", "简答题", "简答" -> QuestionType.SHORT_ANSWER.name();
            case "PROGRAMMING", "编程题", "编程" -> QuestionType.PROGRAMMING.name();
            default -> throw new BusinessException("不支持的题型：" + raw);
        };
    }

    private String parseDifficulty(String raw) {
        if (raw.isBlank()) {
            return Difficulty.MEDIUM.name();
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "EASY", "简单" -> Difficulty.EASY.name();
            case "MEDIUM", "中等" -> Difficulty.MEDIUM.name();
            case "HARD", "困难" -> Difficulty.HARD.name();
            default -> throw new BusinessException("不支持的难度：" + raw);
        };
    }

    private BigDecimal parseScore(String raw) {
        if (raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("默认分值格式不正确：" + raw);
        }
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        for (int i = 0; i < HEADERS.length; i++) {
            if (!cellText(row.getCell(i), formatter).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String cellText(Cell cell, DataFormatter formatter) {
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell).trim();
    }

    private void writeHeader(Workbook workbook, Sheet sheet) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        Row header = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(style);
        }
    }

    private void setColumnWidths(Sheet sheet) {
        int[] widths = {12, 48, 10, 16, 10, 20, 20, 20, 20, 20, 20, 24, 14};
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i] * 256);
        }
    }

    private String nullToEmpty(String value) {
        return StringUtils.hasText(value) ? value : "";
    }
}
