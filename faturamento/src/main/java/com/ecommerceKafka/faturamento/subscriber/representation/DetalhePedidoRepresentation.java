package com.ecommerceKafka.faturamento.subscriber.representation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DetalhePedidoRepresentation(
        Long codigo,
        Long codigoCliente,
        String nome,
        String cpf,
        String logradouro,
        String numero,
        String bairro,
        String email,
        String telefone,
        LocalDateTime dataPedido,
        BigDecimal total,
        String status,
        List<DetalheItemPedidoRepresentation> itens
) {
}
