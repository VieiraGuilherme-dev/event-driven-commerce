package com.ecommerceKafka.pedidos.subscriber;

import com.ecommerceKafka.pedidos.service.PedidoService;
import com.ecommerceKafka.pedidos.subscriber.representation.AtualizacaoStatusPedidoRepresentation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoFaturadoSubscriber {

    private final ObjectMapper objectMapper;
    private final PedidoService pedidoService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${icompras.config.kafka.topics.pedidos-faturados}")
    public void listen(String json) {
        try {
            var representation = objectMapper.readValue(json, AtualizacaoStatusPedidoRepresentation.class);
            log.info("Pedido faturado {} recebido", representation.codigo());

            pedidoService.atualizarPedidoFaturado(representation.codigo(), representation.status(), representation.urlNotaFiscal());
        } catch (JacksonException e) {
            log.error("Erro ao ler mensagem de pedido faturado: {}", json, e);
        } catch (Exception e) {
            log.error("Erro ao atualizar pedido faturado: {}", json, e);
        }
    }
}
