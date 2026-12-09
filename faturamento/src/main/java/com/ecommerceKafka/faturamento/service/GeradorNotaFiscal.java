package com.ecommerceKafka.faturamento.service;

import com.ecommerceKafka.faturamento.bucket.BucketFile;
import com.ecommerceKafka.faturamento.bucket.BucketService;
import com.ecommerceKafka.faturamento.model.Pedido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeradorNotaFiscal {

    private final NotaFiscalService notaFiscalService;
    private final BucketService bucketService;


    public String gerar(Pedido pedido) {
        byte[] pdf = notaFiscalService.gerarPdf(pedido);
        String nomeArquivo = "nota_fiscal_pedido_" + pedido.codigo() + ".pdf";

        bucketService.upload(new BucketFile(
                nomeArquivo,
                new ByteArrayInputStream(pdf),
                MediaType.APPLICATION_PDF,
                pdf.length
        ));

        String url = bucketService.getUrl(nomeArquivo);
        log.info("Nota fiscal do pedido {} gerada: {}", pedido.codigo(), nomeArquivo);
        return url;
    }
}
