package com.example.bookintelligence.metadata.epub;

import com.example.bookintelligence.dto.ApiDtos.MetadataExtractionResponse;
import com.example.bookintelligence.exception.BookIntelligenceException;
import com.example.bookintelligence.metadata.BookMetadataExtractor;
import com.example.bookintelligence.util.IsbnUtils;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

@Component
class EpubMetadataExtractor implements BookMetadataExtractor {

    @Override
    public boolean supports(MultipartFile file) {
        String name = file.getOriginalFilename();
        return name != null && name.toLowerCase().endsWith(".epub");
    }

    @Override
    public MetadataExtractionResponse extract(MultipartFile file) {
        List<String> warnings = new ArrayList<>();
        try (InputStream input = file.getInputStream(); ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().endsWith(".opf")) {
                    Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(zip);
                    String title = text(document, "dc:title");
                    String creator = text(document, "dc:creator");
                    String publisher = text(document, "dc:publisher");
                    String language = text(document, "dc:language");
                    String identifier = text(document, "dc:identifier");
                    String isbn = IsbnUtils.findFirstValid(identifier + " " + file.getOriginalFilename()).orElse(null);
                    if (isbn == null) {
                        warnings.add("No valid ISBN was detected in EPUB package metadata or filename.");
                    }
                    double confidence = (title == null ? 0.2 : 0.45) + (creator == null ? 0 : 0.2) + (isbn == null ? 0 : 0.35);
                    return new MetadataExtractionResponse(
                            title,
                            creator == null ? List.of() : List.of(creator),
                            publisher,
                            language,
                            isbn != null && IsbnUtils.isValidIsbn10(isbn) ? isbn : null,
                            isbn != null && IsbnUtils.isValidIsbn13(isbn) ? isbn : null,
                            null,
                            "EPUB",
                            Math.min(1.0, confidence),
                            warnings
                    );
                }
            }
            warnings.add("No OPF package metadata file was found inside the EPUB.");
            return new MetadataExtractionResponse(null, List.of(), null, null, null, null, null, "EPUB", 0.1, warnings);
        } catch (Exception ex) {
            throw new BookIntelligenceException(HttpStatus.UNPROCESSABLE_ENTITY, "EPUB extraction failed", "Unable to extract metadata from the EPUB file.");
        }
    }

    private static String text(Document document, String tagName) {
        NodeList nodes = document.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        return Optional.ofNullable(nodes.item(0).getTextContent()).map(String::trim).filter(s -> !s.isBlank()).orElse(null);
    }
}
