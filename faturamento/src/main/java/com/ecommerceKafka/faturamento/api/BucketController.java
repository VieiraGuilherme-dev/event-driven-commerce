package com.ecommerceKafka.faturamento.api;

import com.ecommerceKafka.faturamento.bucket.BucketException;
import com.ecommerceKafka.faturamento.bucket.BucketFile;
import com.ecommerceKafka.faturamento.bucket.BucketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/bucket")
@RequiredArgsConstructor
@Slf4j
public class BucketController {

    private final BucketService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> upload(@RequestPart("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Arquivo vazio");
        }

        var contentType = file.getContentType() != null
                ? MediaType.parseMediaType(file.getContentType())
                : MediaType.APPLICATION_OCTET_STREAM;

        var bucketFile = new BucketFile(
                file.getOriginalFilename(),
                file.getInputStream(),
                contentType,
                file.getSize()
        );

        service.upload(bucketFile);
        return ResponseEntity.ok("Arquivo enviado com sucesso");
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> getUrl(@RequestParam String fileName) {
        try{
            String url = service.getUrl(fileName);
            return ResponseEntity.ok(Map.of("url", url));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("erro", "Erro ao obter URL do arquivo: " + e.getMessage()));
        }
    }

    @ExceptionHandler(BucketException.class)
    public ResponseEntity<String> handleBucketException(BucketException e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}
