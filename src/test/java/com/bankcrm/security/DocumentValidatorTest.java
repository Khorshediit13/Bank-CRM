package com.bankcrm.security;

import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import org.apache.pdfbox.cos.*;
import org.apache.pdfbox.pdmodel.*;
import org.junit.jupiter.api.Test;

class DocumentValidatorTest {
  final DocumentValidator validator = new DocumentValidator();

  @Test
  void forgedSignaturesAndWrongExtensionsAreRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () -> validator.validate("test.pdf", "%PDF-1.4 fake".getBytes()));
    assertThrows(
        IllegalArgumentException.class,
        () -> validator.validate("test.html", "<script>x</script>".getBytes()));
    assertThrows(
        IllegalArgumentException.class,
        () -> validator.validate("../test.pdf", "%PDF-".getBytes()));
  }

  @Test
  void validPdfAcceptedAndActivePdfRejected() throws Exception {
    try (var doc = new PDDocument();
        var bytes = new ByteArrayOutputStream()) {
      doc.addPage(new PDPage());
      doc.save(bytes);
      assertEquals(
          "application/pdf", validator.validate("test.pdf", bytes.toByteArray()).contentType());
      var action = new COSDictionary();
      action.setItem(COSName.S, COSName.getPDFName("JavaScript"));
      action.setString("JS", "app.alert('test')");
      doc.getDocumentCatalog().getCOSObject().setItem(COSName.OPEN_ACTION, action);
      bytes.reset();
      doc.save(bytes);
      assertThrows(
          IllegalArgumentException.class,
          () -> validator.validate("test.pdf", bytes.toByteArray()));
    }
  }

  @Test
  void imageBytesAreDecodedAndRewritten() throws Exception {
    var image = new java.awt.image.BufferedImage(2, 2, java.awt.image.BufferedImage.TYPE_INT_RGB);
    var out = new ByteArrayOutputStream();
    javax.imageio.ImageIO.write(image, "png", out);
    out.write("<script>trailing</script>".getBytes());
    var result = validator.validate("photo.png", out.toByteArray());
    assertEquals("image/png", result.contentType());
    assertTrue(result.bytes().length < out.size());
    assertThrows(
        IllegalArgumentException.class, () -> validator.validate("photo.jpg", out.toByteArray()));
  }
}
