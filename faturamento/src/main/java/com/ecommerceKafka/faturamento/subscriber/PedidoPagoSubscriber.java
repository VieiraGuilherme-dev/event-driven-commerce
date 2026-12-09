package com.ecommerceKafka.faturamento.subscriber;

import com.ecommerceKafka.faturamento.mapper.PedidoMapper;
import com.ecommerceKafka.faturamento.publisher.FaturamentoPublisher;
import com.ecommerceKafka.faturamento.service.GeradorNotaFiscal;
import com.ecommerceKafka.faturamento.subscriber.representation.DetalhePedidoRepresentation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoPagoSubscriber {

    private final ObjectMapper objectMapper;
    private final PedidoMapper pedidoMapper;
    private final GeradorNotaFiscal geradorNotaFiscal;
    private final FaturamentoPublisher faturamentoPublisher;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${icompras.config.kafka.topics.pedidos-pagos}")
    public void listen(String json) {
        try {
            var representation = objectMapper.readValue(json, DetalhePedidoRepresentation.class);
            var pedido = pedidoMapper.map(representation);
            log.info("Pedido pago {} recebido para faturamento", pedido.codigo());

            var urlNotaFiscal = geradorNotaFiscal.gerar(pedido);
            faturamentoPublisher.publicar(pedido, urlNotaFiscal);
        } catch (JacksonException e) {
            log.error("Erro ao ler mensagem de pedido pago: {}", json, e);
        } catch (Exception e) {
            log.error("Erro ao faturar pedido pago: {}", json, e);
        }
    }
}
