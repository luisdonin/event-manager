package br.edu.utfpr.eventmanager.stream;

import br.edu.utfpr.eventmanager.config.RabbitConfig;
import br.edu.utfpr.eventmanager.domain.Compra;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import com.mongodb.client.model.changestream.FullDocument;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class CompraChangeStreamWatcher {

    private static final Logger log = LoggerFactory.getLogger(CompraChangeStreamWatcher.class);

    private final MongoTemplate mongoTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CompraChangeStreamWatcher(MongoTemplate mongoTemplate, RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.mongoTemplate = mongoTemplate;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        executor.submit(this::observar);
    }

    private void observar() {
        MongoCollection<Document> colecao = mongoTemplate.getCollection("compras");
        while (true) {
            try {
                colecao.watch()
                        .fullDocument(FullDocument.UPDATE_LOOKUP)
                        .forEach(this::processar);
            } catch (Exception e) {
                log.error("Falha no change stream, reiniciando em 5s", e);
                dormir();
            }
        }
    }

    private void processar(ChangeStreamDocument<Document> evento) {
        try {
            Document documento = evento.getFullDocument();
            if (documento == null || !"AGUARDANDO_PAGAMENTO".equals(documento.getString("status"))) {
                return;
            }
            Compra compra = mongoTemplate.getConverter().read(Compra.class, documento);
            String corpo = objectMapper.writeValueAsString(compra);
            log.info("Compra {} detectada no change stream, publicando em {}", compra.getId(), RabbitConfig.FILA_PAGAMENTO);
            rabbitTemplate.convertAndSend(RabbitConfig.FILA_PAGAMENTO, corpo);
            String emailConfirmacao = objectMapper.writeValueAsString(Map.of(
                    "tipo", "CONFIRMACAO_COMPRA",
                    "compraId", compra.getId(),
                    "mensagem", "Compra registrada com sucesso"));
            rabbitTemplate.convertAndSend(RabbitConfig.FILA_EMAIL, emailConfirmacao);
        } catch (Exception e) {
            log.error("Erro ao processar evento da compra", e);
        }
    }

    private void dormir() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
