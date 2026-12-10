package br.edu.utfpr.eventmanager.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_PAGAMENTO = "fila.pagamento";
    public static final String FILA_PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String FILA_COMPRA_CONCLUIDA = "fila.compra.concluida";
    public static final String FILA_EMAIL = "fila.email";

    @Bean
    public Queue filaPagamento() {
        return new Queue(FILA_PAGAMENTO, true);
    }

    @Bean
    public Queue filaPagamentoDlq() {
        return new Queue(FILA_PAGAMENTO_DLQ, true);
    }

    @Bean
    public Queue filaCompraConcluida() {
        return new Queue(FILA_COMPRA_CONCLUIDA, true);
    }

    @Bean
    public Queue filaEmail() {
        return new Queue(FILA_EMAIL, true);
    }
}
