package com.ecommerceKafka.faturamento.bucket;

import com.ecommerceKafka.faturamento.config.props.MinioProps;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.Http;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BucketService {

    private static final int EXPIRACAO_URL_HORAS = 1;

    private final MinioClient client;
    private final MinioProps props;

    public void upload(BucketFile file) {
        try (InputStream is = file.is()) {
            client.putObject(PutObjectArgs.builder()
                    .bucket(props.getBucketName())
                    .object(file.name())
                    .stream(is, file.size(), -1L)
                    .contentType(file.type().toString())
                    .build());
            log.info("Arquivo {} enviado para o bucket {}", file.name(), props.getBucketName());
        } catch (Exception e) {
            throw new BucketException("Erro ao enviar arquivo " + file.name() + " para o bucket", e);
        }
    }

    public String getUrl(String fileName) {
        try {
            return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Http.Method.GET)
                    .bucket(props.getBucketName())
                    .object(fileName)
                    .expiry(EXPIRACAO_URL_HORAS, TimeUnit.HOURS)
                    .build());
        } catch (Exception e) {
            throw new BucketException("Erro ao gerar URL do arquivo " + fileName, e);
        }
    }
}
