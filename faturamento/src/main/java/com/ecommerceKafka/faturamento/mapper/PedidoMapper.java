package com.ecommerceKafka.faturamento.mapper;

import com.ecommerceKafka.faturamento.model.Cliente;
import com.ecommerceKafka.faturamento.model.ItemPedido;
import com.ecommerceKafka.faturamento.model.Pedido;
import com.ecommerceKafka.faturamento.subscriber.representation.DetalheItemPedidoRepresentation;
import com.ecommerceKafka.faturamento.subscriber.representation.DetalhePedidoRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapper {

    public Pedido map(DetalhePedidoRepresentation representation) {
        Cliente cliente = new Cliente(
                representation.nome(),
                representation.cpf(),
                representation.logradouro(),
                representation.numero(),
                representation.bairro(),
                representation.email(),
                representation.telefone()
        );

        List<ItemPedido> itens = representation.itens() == null
                ? List.of()
                : representation.itens().stream().map(this::map).toList();

        return new Pedido(
                representation.codigo(),
                cliente,
                representation.dataPedido(),
                representation.total(),
                itens
        );
    }

    public ItemPedido map(DetalheItemPedidoRepresentation representation) {
        return new ItemPedido(
                representation.codigoProduto(),
                representation.nome(),
                representation.quantidade(),
                representation.valorUnitario(),
                representation.total()
        );
    }
}
