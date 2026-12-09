package com.ecommerceKafka.pedidos.subscriber.representation;

import com.ecommerceKafka.pedidos.model.enums.StatusPedido;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AtualizacaoStatusPedidoRepresentation(
        Long codigo,
        StatusPedido status,
        String urlNotaFiscal,
        String codigoRastreio
) {
}
