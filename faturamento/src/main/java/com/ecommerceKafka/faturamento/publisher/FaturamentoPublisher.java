package com.ecommerceKafka.faturamento.publisher;

import com.ecommerceKafka.faturamento.model.Pedido;
import com.ecommerceKafka.faturamento.publisher.representation.AtualizacaoStatusPedido;
import com.ecommerceKafka.faturamento.publisher.representation.StatusPedido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class FaturamentoPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${icompras.config.kafka.topics.pedidos-faturados}")
    private String topico;

    public void publicar(Pedido pedido, String urlNotaFiscal) {
        try {
            var representation = new AtualizacaoStatusPedido(
                    pedido.codigo(), StatusPedido.FATURADO, urlNotaFiscal);
            var json = objectMapper.writeValueAsString(representation);
            kafkaTemplate.send(topico, String.valueOf(pedido.codigo()), json);
            log.info("Pedido faturado {} publicado no tópico {}", pedido.codigo(), topico);
        } catch (JacksonException e) {
            log.error("Erro ao serializar pedido faturado {} para Kafka", pedido.codigo(), e);
        } catch (RuntimeException e) {
            log.error("Erro ao publicar pedido faturado {} no Kafka", pedido.codigo(), e);
        }
    }
}
