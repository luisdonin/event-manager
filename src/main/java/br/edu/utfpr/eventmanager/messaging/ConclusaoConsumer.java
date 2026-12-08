package br.edu.utfpr.eventmanager.messaging;

import br.edu.utfpr.eventmanager.config.RabbitConfig;
import br.edu.utfpr.eventmanager.domain.StatusCompra;
import br.edu.utfpr.eventmanager.service.CompraStatusService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConclusaoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ConclusaoConsumer.class);

    private final CompraStatusService statusService;
    private final ObjectMapper objectMapper;

    public ConclusaoConsumer(CompraStatusService statusService, ObjectMapper objectMapper) {
        this.statusService = statusService;
        this.objectMapper = objectMapper;
    }

    public record ConfirmacaoEtapa(Long compraId, String etapa) {
    }

    @RabbitListener(queues = RabbitConfig.FILA_COMPRA_CONCLUIDA)
    public void receber(String mensagem) {
        try {
            ConfirmacaoEtapa confirmacao = objectMapper.readValue(mensagem, ConfirmacaoEtapa.class);
            String compraId = confirmacao.compraId().toString();
            statusService.registrarEtapa(compraId, confirmacao.etapa());
            log.info("Etapa {} registrada para a compra {}", confirmacao.etapa(), compraId);
            if (statusService.compraCompleta(compraId)) {
                statusService.atualizarStatus(compraId, StatusCompra.CONCLUIDA);
            }
        } catch (Exception e) {
            log.error("Erro ao registrar conclusao da compra", e);
            throw new IllegalStateException(e);
        }
    }
}
