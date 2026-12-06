package com.ecommerceKafka.faturamento.model;

import java.math.BigDecimal;

public record ItemPedido(
        Long codigoProduto,
        String nome,
        Integer quantidade,
        BigDecimal valorUnitario,
        BigDecimal total
) {
}
