package com.ecommerceKafka.faturamento.service;

import com.ecommerceKafka.faturamento.bucket.BucketFile;
import com.ecommerceKafka.faturamento.bucket.BucketService;
import com.ecommerceKafka.faturamento.model.Cliente;
import com.ecommerceKafka.faturamento.model.ItemPedido;
import com.ecommerceKafka.faturamento.model.Pedido;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class NotaFiscalService {

    private static final String TEMPLATE = "reports/nota-fiscal.jrxml";

    private final BucketService bucketService;
    private final JasperReport relatorio;

    public NotaFiscalService(BucketService bucketService) {
        this.bucketService = bucketService;
        this.relatorio = compilarTemplate();
    }

    /**
     * Gera o PDF da nota fiscal do pedido, envia para o bucket e devolve a URL de acesso.
     */
    public String gerar(Pedido pedido) {
        byte[] pdf = gerarPdf(pedido);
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

    /**
     * Preenche o template da nota fiscal com os dados do pedido e devolve o PDF em bytes.
     */
    public byte[] gerarPdf(Pedido pedido) {
        try {
            JasperPrint print = JasperFillManager.fillReport(
                    relatorio,
                    parametros(pedido),
                    new JRMapCollectionDataSource(itens(pedido.itens()))
            );
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException e) {
            throw new IllegalStateException("Erro ao gerar nota fiscal do pedido " + pedido.codigo(), e);
        }
    }

    private JasperReport compilarTemplate() {
        try (InputStream is = new ClassPathResource(TEMPLATE).getInputStream()) {
            JasperReport report = JasperCompileManager.compileReport(is);
            log.info("Template de nota fiscal {} compilado", TEMPLATE);
            return report;
        } catch (IOException | JRException e) {
            throw new IllegalStateException("Erro ao compilar template de nota fiscal " + TEMPLATE, e);
        }
    }

    private Map<String, Object> parametros(Pedido pedido) {
        Map<String, Object> params = new HashMap<>();
        params.put("CODIGO_PEDIDO", pedido.codigo());
        params.put("DATA_PEDIDO", pedido.dataPedido());
        params.put("TOTAL", pedido.total());

        Cliente cliente = pedido.cliente();
        if (cliente != null) {
            params.put("NOME", cliente.nome());
            params.put("CPF", cliente.cpf());
            params.put("EMAIL", cliente.email());
            params.put("TELEFONE", cliente.telefone());
            params.put("LOGRADOURO", cliente.logradouro());
            params.put("NUMERO", cliente.numero());
            params.put("BAIRRO", cliente.bairro());
        }
        return params;
    }

    private List<Map<String, ?>> itens(List<ItemPedido> itens) {
        if (itens == null) {
            return List.of();
        }
        return itens.stream()
                .<Map<String, ?>>map(item -> {
                    Map<String, Object> linha = new HashMap<>();
                    linha.put("codigoProduto", item.codigoProduto());
                    linha.put("nome", item.nome());
                    linha.put("quantidade", item.quantidade());
                    linha.put("valorUnitario", item.valorUnitario());
                    linha.put("total", item.total());
                    return linha;
                })
                .toList();
    }
}
