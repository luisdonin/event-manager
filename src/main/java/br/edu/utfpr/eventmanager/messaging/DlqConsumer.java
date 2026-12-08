package br.edu.utfpr.eventmanager.messaging;

import br.edu.utfpr.eventmanager.config.RabbitConfig;
import br.edu.utfpr.eventmanager.domain.StatusCompra;
import br.edu.utfpr.eventmanager.service.CompraStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DlqConsumer {

    private static final Logger log = LoggerFactory.getLogger(DlqConsumer.class);

    private final CompraStatusService statusService;

    public DlqConsumer(CompraStatusService statusService) {
        this.statusService = statusService;
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_DLQ)
    public void receber(Message mensagem) {
        Object compraId = mensagem.getMessageProperties().getHeader("x-compra-id");
        if (compraId == null) {
            log.warn("Mensagem na DLQ sem identificador de compra");
            return;
        }
        log.info("Compra {} recusada (evento vindo da DLQ de pagamento)", compraId);
        statusService.atualizarStatus(compraId.toString(), StatusCompra.RECUSADA);
    }
}
