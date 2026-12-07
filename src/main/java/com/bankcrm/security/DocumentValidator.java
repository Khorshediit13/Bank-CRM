package com.bankcrm.security;

import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.*;
import org.springframework.stereotype.Component;

@Component
public class DocumentValidator {
  public record Validated(byte[] bytes, String contentType, String filename) {}

  public Validated validate(String original, byte[] bytes) {
    if (original == null
        || original.isBlank()
        || original.length() > 180
        || original.contains("/")
        || original.contains("\\")
        || original.codePoints().anyMatch(Character::isISOControl))
      throw new IllegalArgumentException(
          "Choose a filename without paths or control characters, up to 180 characters");
    if (bytes.length == 0 || bytes.length > 5 * 1024 * 1024)
      throw new IllegalArgumentException("Choose a document up to 5 MB");
    String ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    String safe = original.replaceAll("[^a-zA-Z0-9._ -]", "_");
    try {
      if (ext.equals("pdf")) {
        if (bytes.length < 5
            || !new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"))
          throw new IOException();
        try (var pdf = Loader.loadPDF(bytes)) {
          if (pdf.isEncrypted() || pdf.getNumberOfPages() < 1 || pdf.getNumberOfPages() > 200)
            throw new IOException();
          inspect(
              pdf.getDocumentCatalog().getCOSObject(),
              Collections.newSetFromMap(new IdentityHashMap<>()),
              0);
        }
        return new Validated(bytes, "application/pdf", safe);
      }
      if (!Set.of("png", "jpg", "jpeg").contains(ext)) throw new IOException();
      try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
        var readers = ImageIO.getImageReaders(stream);
        if (!readers.hasNext()) throw new IOException();
        var reader = readers.next();
        try {
          reader.setInput(stream, true, true);
          String format = reader.getFormatName().toLowerCase(Locale.ROOT);
          if (!(ext.equals("png") ? format.equals("png") : Set.of("jpeg", "jpg").contains(format)))
            throw new IOException();
          int width = reader.getWidth(0), height = reader.getHeight(0);
          if (width < 1 || height < 1 || (long) width * height > 16000000L) throw new IOException();
          var image = reader.read(0);
          var output = new ByteArrayOutputStream();
          if (!ImageIO.write(image, ext.equals("png") ? "png" : "jpg", output))
            throw new IOException();
          byte[] clean = output.toByteArray();
          if (clean.length > 5 * 1024 * 1024) throw new IOException();
          return new Validated(clean, ext.equals("png") ? "image/png" : "image/jpeg", safe);
        } finally {
          reader.dispose();
        }
      }
    } catch (IOException | RuntimeException e) {
      throw new IllegalArgumentException(
          "Upload a valid PDF, PNG or JPEG matching its extension. Encrypted/active PDFs and"
              + " oversized images are not accepted");
    }
  }

  private void inspect(COSBase value, Set<COSBase> seen, int depth) throws IOException {
    if (value == null || !seen.add(value)) return;
    if (depth > 100 || seen.size() > 50000) throw new IOException();
    if (value instanceof COSObject object) {
      inspect(object.getObject(), seen, depth + 1);
      return;
    }
    if (value instanceof COSDictionary dict) {
      for (var entry : dict.entrySet()) {
        if (Set.of(
                "AA", "OpenAction", "JavaScript", "JS", "EmbeddedFiles", "EF", "RichMedia", "XFA")
            .contains(entry.getKey().getName())) throw new IOException();
        if (entry.getKey().equals(COSName.S)
            && entry.getValue() instanceof COSName name
            && Set.of("JavaScript", "Launch", "SubmitForm", "ImportData", "GoToR", "GoToE")
                .contains(name.getName())) throw new IOException();
        inspect(entry.getValue(), seen, depth + 1);
      }
    } else if (value instanceof COSArray array)
      for (COSBase child : array) inspect(child, seen, depth + 1);
  }
}
