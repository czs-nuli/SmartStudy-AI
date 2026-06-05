package com.example.assistant.util;

import com.example.assistant.common.BusinessException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class DocumentParseUtil {

    public static String parse(MultipartFile file) {
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = getExtension(filename);
        try {
            return switch (extension) {
                case "txt", "md" -> new String(file.getBytes(), StandardCharsets.UTF_8);
                case "pdf" -> parsePdf(file);
                default -> throw new BusinessException(400, "仅支持 TXT、MD、PDF 文件");
            };
        } catch (IOException e) {
            throw new BusinessException(500, "文件解析失败");
        }
    }

    public static String getFileType(String filename) {
        String extension = getExtension(filename);
        return extension.isBlank() ? "UNKNOWN" : extension.toUpperCase(Locale.ROOT);
    }

    private static String parsePdf(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private static String getExtension(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
