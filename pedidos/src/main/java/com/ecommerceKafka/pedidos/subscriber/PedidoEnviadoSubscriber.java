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
public class PedidoEnviadoSubscriber {

    private final ObjectMapper objectMapper;
    private final PedidoService pedidoService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${icompras.config.kafka.topics.pedidos-enviados}")
    public void listen(String json) {
        try {
            var representation = objectMapper.readValue(json, AtualizacaoStatusPedidoRepresentation.class);
            log.info("Pedido enviado {} recebido", representation.codigo());

            pedidoService.atualizarPedidoEnviado(representation.codigo(), representation.status(), representation.codigoRastreio());
        } catch (JacksonException e) {
            log.error("Erro ao ler mensagem de pedido enviado: {}", json, e);
        } catch (Exception e) {
            log.error("Erro ao atualizar pedido enviado: {}", json, e);
        }
    }
}
