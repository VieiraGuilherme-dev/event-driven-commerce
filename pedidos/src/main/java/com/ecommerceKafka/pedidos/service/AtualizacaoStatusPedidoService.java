package com.ecommerceKafka.pedidos.service;

import com.ecommerceKafka.pedidos.model.enums.StatusPedido;
import com.ecommerceKafka.pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AtualizacaoStatusPedidoService {

    private final PedidoRepository pedidoRepository;

    @Transactional
    public void atualizarStatus(Long codigoPedido, StatusPedido status, String urlNotaFiscal, String codigoRastreio) {
        var pedidoEncontrado = pedidoRepository.findById(codigoPedido);

        if (pedidoEncontrado.isEmpty()) {
            log.error("Pedido não encontrado para o código {}", codigoPedido);
            return;
        }

        var pedido = pedidoEncontrado.get();
        pedido.setStatus(status);

        if (urlNotaFiscal != null) {
            pedido.setUrlNotaFiscal(urlNotaFiscal);
        }

        if (codigoRastreio != null) {
            pedido.setCodigoRastreio(codigoRastreio);
        }

        pedidoRepository.save(pedido);
        log.info("Pedido {} atualizado para {}", codigoPedido, status);
    }
}
