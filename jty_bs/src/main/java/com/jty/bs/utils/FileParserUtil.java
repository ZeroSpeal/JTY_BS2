package com.jty.bs.utils;

import com.jty.bs.common.SystemConstant;
import com.jty.bs.exception.types.FileParseException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * File parser utility — extracts text content from uploaded files.
 * Supported formats: PDF (.pdf), Word (.doc, .docx), Plain Text (.txt).
 *
 * Content is truncated to MAX_CONTENT_LENGTH (100KB) to prevent
 * excessive database storage.
 */
@Slf4j
public final class FileParserUtil {

    private FileParserUtil() {}

    /** Supported file extensions */
    private static final String[] ALLOWED_TYPES = {"pdf", "txt", "doc", "docx"};

    /** Max content length to store (100KB) */
    private static final int MAX_LENGTH = SystemConstant.MAX_CONTENT_LENGTH;

    /**
     * Extract text from an uploaded file based on its extension.
     *
     * @param file     the uploaded MultipartFile
     * @param fileType lowercase file extension (pdf/txt/doc/docx)
     * @return extracted text content
     * @throws FileParseException if the format is unsupported or parsing fails
     */
    public static String parse(MultipartFile file, String fileType) {
        try {
            switch (fileType.toLowerCase()) {
                case "pdf":
                    return parsePdf(file.getInputStream());
                case "doc":
                    return parseDoc(file.getInputStream());
                case "docx":
                    return parseDocx(file.getInputStream());
                case "txt":
                    return parseTxt(file.getInputStream());
                default:
                    throw new FileParseException("不支持的文件格式: " + fileType);
            }
        } catch (IOException e) {
            log.error("File parsing failed: {}", e.getMessage(), e);
            throw new FileParseException("文件解析失败: " + e.getMessage(), e);
        }
    }

    /** Parse PDF using Apache PDFBox */
    private static String parsePdf(InputStream is) throws IOException {
        try (PDDocument document = PDDocument.load(is)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            return truncate(text);
        }
    }

    /** Parse .doc (legacy Word format) using Apache POI HWPF */
    private static String parseDoc(InputStream is) throws IOException {
        try (HWPFDocument document = new HWPFDocument(is)) {
            String text = document.getDocumentText();
            return truncate(text);
        }
    }

    /** Parse .docx (modern Word format) using Apache POI XWPF */
    private static String parseDocx(InputStream is) throws IOException {
        try (XWPFDocument document = new XWPFDocument(is)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph p : paragraphs) {
                if (p.getText() != null && !p.getText().trim().isEmpty()) {
                    sb.append(p.getText()).append("\n");
                }
            }
            return truncate(sb.toString());
        }
    }

    /** Parse plain text file */
    private static String parseTxt(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return truncate(sb.toString());
    }

    /** Truncate content to MAX_LENGTH */
    private static String truncate(String text) {
        if (text == null || text.isEmpty()) return "";
        if (text.length() > MAX_LENGTH) {
            log.info("Content truncated from {} to {} characters", text.length(), MAX_LENGTH);
            return text.substring(0, MAX_LENGTH) + "\n\n[内容过长，已截断...]";
        }
        return text;
    }

    /** Get file extension from original file name */
    public static String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /** Check if file type is supported */
    public static boolean isAllowedType(String fileType) {
        for (String t : ALLOWED_TYPES) {
            if (t.equalsIgnoreCase(fileType)) return true;
        }
        return false;
    }
}
