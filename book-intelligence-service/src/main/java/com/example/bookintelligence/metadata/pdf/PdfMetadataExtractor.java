package com.example.bookintelligence.metadata.pdf;

import com.example.bookintelligence.config.BookIntelligenceProperties;
import com.example.bookintelligence.dto.ApiDtos.MetadataExtractionResponse;
import com.example.bookintelligence.exception.BookIntelligenceException;
import com.example.bookintelligence.metadata.BookMetadataExtractor;
import com.example.bookintelligence.util.IsbnUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
class PdfMetadataExtractor implements BookMetadataExtractor {
    private final BookIntelligenceProperties properties;

    PdfMetadataExtractor(BookIntelligenceProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean supports(MultipartFile file) {
        String name = file.getOriginalFilename();
        return name != null && name.toLowerCase().endsWith(".pdf");
    }

    @Override
    public MetadataExtractionResponse extract(MultipartFile file) {
        List<String> warnings = new ArrayList<>();
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDDocumentInformation info = document.getDocumentInformation();
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(Math.min(properties.upload().maxProbePages(), document.getNumberOfPages()));
            String firstPages = stripper.getText(document);
            String isbn = IsbnUtils.findFirstValid(join(info.getTitle(), info.getAuthor(), info.getSubject(), firstPages, file.getOriginalFilename()))
                    .orElse(null);
            double confidence = score(info.getTitle(), info.getAuthor(), isbn);
            if (isbn == null) {
                warnings.add("No valid ISBN was detected in PDF metadata, first pages, or filename.");
            }
            return new MetadataExtractionResponse(
                    blankToNull(info.getTitle()),
                    info.getAuthor() == null ? List.of() : List.of(info.getAuthor()),
                    blankToNull(info.getProducer()),
                    null,
                    isbn != null && IsbnUtils.isValidIsbn10(isbn) ? isbn : null,
                    isbn != null && IsbnUtils.isValidIsbn13(isbn) ? isbn : null,
                    document.getNumberOfPages(),
                    "PDF",
                    confidence,
                    warnings
            );
        } catch (IOException ex) {
            throw new BookIntelligenceException(HttpStatus.UNPROCESSABLE_ENTITY, "PDF extraction failed", "Unable to extract metadata from the PDF file.");
        }
    }

    private static String join(String... values) {
        return String.join(" ", java.util.Arrays.stream(values).filter(v -> v != null).toList());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static double score(String title, String author, String isbn) {
        double score = 0.2;
        if (title != null && !title.isBlank()) score += 0.25;
        if (author != null && !author.isBlank()) score += 0.2;
        if (isbn != null) score += 0.35;
        return Math.min(1.0, score);
    }
}
