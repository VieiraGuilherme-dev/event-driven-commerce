package com.ecommerceKafka.faturamento.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record Pedido(
        Long codigo,
        Cliente cliente,
        LocalDateTime dataPedido,
        BigDecimal total,
        List<ItemPedido> itens
) {
}
