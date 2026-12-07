package com.bankcrm.controller;

import com.bankcrm.audit.AuditService;
import com.bankcrm.entity.*;
import com.bankcrm.repository.*;
import com.bankcrm.service.CrmService;
import java.nio.file.*;
import java.security.Principal;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

  private final CustomerDocumentRepository repo;
  private final CrmService service;
  private final AuditService audit;
  private final Path directory;
  private final TransactionTemplate tx;
  private final com.bankcrm.security.DocumentValidator validator;

  public DocumentController(
      CustomerDocumentRepository repo,
      CrmService service,
      AuditService audit,
      @Value("${bankcrm.storage}") String directory,
      PlatformTransactionManager manager,
      com.bankcrm.security.DocumentValidator validator) {
    this.validator = validator;
    this.repo = repo;
    this.service = service;
    this.audit = audit;
    this.directory = Path.of(directory).toAbsolutePath().normalize();
    tx = new TransactionTemplate(manager);
  }

  @GetMapping
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public List<CustomerDocument> list(@RequestParam long customerId) {
    service.get(Customer.class, customerId);
    return repo.findAll(CrmService.search(CustomerDocument.class, "", "", customerId));
  }

  @PostMapping
  @PreAuthorize("hasAuthority('DOCUMENT_MANAGE')")
  @ResponseStatus(HttpStatus.CREATED)
  public CustomerDocument upload(
      @RequestParam long customerId, @RequestParam MultipartFile file, Principal principal)
      throws Exception {

    service.get(Customer.class, customerId);
    if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
      throw new IllegalArgumentException("Choose a document up to 5 MB");

    var validated = validator.validate(file.getOriginalFilename(), file.getBytes());
    byte[] bytes = validated.bytes();
    String mime = validated.contentType();
    String name = validated.filename();

    CustomerDocument doc = new CustomerDocument();
    doc.customerId = customerId;
    doc.name = name;
    doc.contentType = mime;
    doc.size = (long) bytes.length;
    doc.storageKey = UUID.randomUUID().toString();
    doc.uploadedBy = principal.getName();

    Files.createDirectories(directory);
    Path dest = directory.resolve(doc.storageKey);
    Files.write(dest, bytes, StandardOpenOption.CREATE_NEW);

    try {
      return tx.execute(
          status -> {
            repo.saveAndFlush(doc);
            audit.recordForCustomer(
                "UPLOAD", "documents", doc.id, null, "customerId=" + customerId, customerId);
            return doc;
          });
    } catch (RuntimeException ex) {
      Files.deleteIfExists(dest);
      throw ex;
    }
  }

  @GetMapping("/{id}/download")
  @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
  public ResponseEntity<Resource> download(@PathVariable long id) {

    CustomerDocument doc = service.get(CustomerDocument.class, id);
    Path path = directory.resolve(doc.storageKey).normalize();
    if (!path.startsWith(directory)
        || Files.isSymbolicLink(path)
        || !Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
      throw new org.springframework.web.server.ResponseStatusException(
          HttpStatus.NOT_FOUND, "Document file not found");

    audit.recordForCustomer("DOWNLOAD", "documents", id, null, null, doc.customerId);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(doc.contentType))
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            ContentDisposition.attachment().filename(doc.name).build().toString())
        .header("X-Content-Type-Options", "nosniff")
        .cacheControl(CacheControl.noStore())
        .body(new FileSystemResource(path));
  }
}
