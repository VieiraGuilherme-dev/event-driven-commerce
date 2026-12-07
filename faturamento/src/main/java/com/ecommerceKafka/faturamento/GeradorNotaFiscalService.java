package com.ecommerceKafka.faturamento;

import com.ecommerceKafka.faturamento.bucket.BucketFile;
import com.ecommerceKafka.faturamento.bucket.BucketService;
import com.ecommerceKafka.faturamento.model.ItemPedido;
import com.ecommerceKafka.faturamento.model.Pedido;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeradorNotaFiscalService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Font FONTE_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font FONTE_SECAO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font FONTE_TEXTO = FontFactory.getFont(FontFactory.HELVETICA, 10);

    private final BucketService bucketService;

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

    private byte[] gerarPdf(Pedido pedido) {
        var out = new ByteArrayOutputStream();
        var document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            var titulo = new Paragraph("NOTA FISCAL - PEDIDO " + pedido.codigo(), FONTE_TITULO);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);
            document.add(titulo);

            if (pedido.dataPedido() != null) {
                document.add(new Paragraph("Data do pedido: " + pedido.dataPedido().format(FORMATO_DATA), FONTE_TEXTO));
            }

            var cliente = pedido.cliente();
            document.add(secao("Cliente"));
            document.add(new Paragraph("Nome: " + valor(cliente.nome()), FONTE_TEXTO));
            document.add(new Paragraph("CPF: " + valor(cliente.cpf()), FONTE_TEXTO));
            document.add(new Paragraph("Endereço: " + valor(cliente.logradouro()) + ", "
                    + valor(cliente.numero()) + " - " + valor(cliente.bairro()), FONTE_TEXTO));
            document.add(new Paragraph("E-mail: " + valor(cliente.email()), FONTE_TEXTO));
            document.add(new Paragraph("Telefone: " + valor(cliente.telefone()), FONTE_TEXTO));

            document.add(secao("Itens"));
            document.add(tabelaItens(pedido));

            var total = new Paragraph("Total do pedido: " + moeda(pedido.total()), FONTE_SECAO);
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingBefore(10);
            document.add(total);
        } catch (DocumentException e) {
            throw new IllegalStateException("Erro ao gerar nota fiscal do pedido " + pedido.codigo(), e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }

        return out.toByteArray();
    }

    private PdfPTable tabelaItens(Pedido pedido) throws DocumentException {
        var tabela = new PdfPTable(new float[]{1.2f, 4f, 1.2f, 2f, 2f});
        tabela.setWidthPercentage(100);

        for (String cabecalho : new String[]{"Código", "Produto", "Qtd", "Valor unit.", "Total"}) {
            var celula = new PdfPCell(new Phrase(cabecalho, FONTE_SECAO));
            celula.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabela.addCell(celula);
        }

        for (ItemPedido item : pedido.itens()) {
            tabela.addCell(new Phrase(String.valueOf(item.codigoProduto()), FONTE_TEXTO));
            tabela.addCell(new Phrase(valor(item.nome()), FONTE_TEXTO));
            tabela.addCell(new Phrase(String.valueOf(item.quantidade()), FONTE_TEXTO));
            tabela.addCell(new Phrase(moeda(item.valorUnitario()), FONTE_TEXTO));
            tabela.addCell(new Phrase(moeda(item.total()), FONTE_TEXTO));
        }

        return tabela;
    }

    private Paragraph secao(String titulo) {
        var paragrafo = new Paragraph(titulo, FONTE_SECAO);
        paragrafo.setSpacingBefore(12);
        paragrafo.setSpacingAfter(6);
        return paragrafo;
    }

    private String valor(String texto) {
        return texto == null ? "-" : texto;
    }

    private String moeda(BigDecimal valor) {
        if (valor == null) {
            return "-";
        }
        return NumberFormat.getCurrencyInstance(Locale.of("pt", "BR")).format(valor);
    }
}
