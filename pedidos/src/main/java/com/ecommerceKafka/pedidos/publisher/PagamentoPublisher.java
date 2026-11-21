package com.ecommerceKafka.pedidos.publisher;

import com.ecommerceKafka.pedidos.model.Pedido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PagamentoPublisher {

    private final DetalhesPedidoMapper mapper;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${icompras.config.kafka.topics.pedidos-pagos}")
    private String topico;

    public void publicar(Pedido pedido){
        log.info("Publicando pedido pago {}", pedido.getCodigo());

        try{
            var representation = mapper.map(pedido);
            var json = objectMapper.writeValueAsString(representation);
            kafkaTemplate.send(topico, String.valueOf(pedido.getCodigo()), json);
        }catch (JacksonException e) {
            log.error("Erro ao serializar pedido {} para Kafka", pedido.getCodigo(), e);
        }catch (RuntimeException e) {
            log.error("Erro ao publicar pedido {} no Kafka", pedido.getCodigo(), e);
        }
    }
}
