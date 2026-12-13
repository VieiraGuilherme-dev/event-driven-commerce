package com.ecommerceKafka.pedidos.subscriber;

import com.ecommerceKafka.pedidos.service.AtualizacaoStatusPedidoService;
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
public class AtualizacaoStatusPedidoSubscriber {

    private final ObjectMapper objectMapper;
    private final AtualizacaoStatusPedidoService service;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = {
                    "${icompras.config.kafka.topics.pedidos-faturados}",
                    "${icompras.config.kafka.topics.pedidos-enviados}"
            })
    public void listen(String json) {
        try {
            var representation = objectMapper.readValue(json, AtualizacaoStatusPedidoRepresentation.class);
            log.info("Atualização de status recebida para o pedido {}: {}", representation.codigo(), representation.status());

            service.atualizarStatus(
                    representation.codigo(),
                    representation.status(),
                    representation.urlNotaFiscal(),
                    representation.codigoRastreio());
        } catch (JacksonException e) {
            log.error("Erro ao ler mensagem de atualização de status: {}", json, e);
        } catch (Exception e) {
            log.error("Erro ao atualizar status do pedido: {}", json, e);
        }
    }
}
