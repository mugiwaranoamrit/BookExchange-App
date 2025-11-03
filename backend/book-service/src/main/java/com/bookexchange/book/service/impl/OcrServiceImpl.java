package com.bookexchange.book.service.impl;

import com.bookexchange.book.dto.BookDraft;
import com.bookexchange.book.service.OcrService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class OcrServiceImpl implements OcrService {

    @Value("${ocr.tessdata}")
    private String tessdataPath;

    @Value("${ocr.language:eng}")
    private String language;

    private ITesseract tesseract;

    @PostConstruct
    void init() {
        Tesseract t = new Tesseract();
        t.setDatapath(tessdataPath);
        t.setLanguage(language);
        // optional: t.setOcrEngineMode(1);
        this.tesseract = t;
    }

    @Override
    public BookDraft extract(MultipartFile image) {
        if (image.isEmpty()) {
            return BookDraft.builder().notes("Empty file").build();
        }

        Path temp = null;
        try {
            String ext = guessExt(image.getOriginalFilename());
            temp = Files.createTempFile("ocr_", ext);
            Files.write(temp, image.getBytes());

            String text = tesseract.doOCR(temp.toFile());
            String title = findTitle(text);
            String author = findAuthor(text);
            String isbn = findIsbn(text);

            return BookDraft.builder()
                    .title(title)
                    .author(author)
                    .isbn(isbn)
                    .notes("chars=" + text.length())
                    .build();

        } catch (IOException | TesseractException e) {
            return BookDraft.builder().notes("OCR failed: " + e.getMessage()).build();
        } finally {
            if (temp != null) try { Files.deleteIfExists(temp); } catch (IOException ignored) {}
        }
    }

    private String findIsbn(String text) {
        // tolerant ISBN 10/13
        Pattern p = Pattern.compile("(?:ISBN(?:-1[03])?:?\\s*)?((?:97[89][- ]?)?\\d{1,5}[- ]?\\d{1,7}[- ]?\\d{1,7}[- ]?[\\dX])",
                Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(1).replaceAll("[^\\dX]", "");
        }
        return null;
    }

    private String findAuthor(String text) {

        for (String line : text.split("\\R")) {
            String l = line.trim();
            if (l.matches("(?i)^by\\s+.+")) {
                return l.replaceFirst("(?i)^by\\s+", "").trim();
            }
        }
        return null;
    }

    private String findTitle(String text) {
        for (String line : text.split("\\R")) {
            String l = line.trim();
            if (l.isEmpty()) continue;
            if (l.toLowerCase().startsWith("by ")) continue;
            if (l.toUpperCase().contains("ISBN")) continue;
            if (l.length() > 2) return l;
        }
        return null;
    }

    private String guessExt(String name) {
        if (name == null) return ".tmp";
        String lower = name.toLowerCase();
        if (lower.endsWith(".png")) return ".png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ".jpg";
        return ".tmp";
    }
}
