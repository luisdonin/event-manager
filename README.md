# event-manager

Gerenciador de Eventos do Projeto Prático 2 (TSIN36B).

Componente orquestrador responsável por:

- Observar a coleção `compras` do MongoDB via **Change Stream** e, ao detectar uma nova compra com status `AGUARDANDO_PAGAMENTO`, publicar o evento em `fila.pagamento` (início da coreografia) e enviar o e-mail de confirmação da compra.
- Consumir `fila.pagamento.dlq` e atualizar o status da compra para `RECUSADA` quando o pagamento falhar (valor negativo).
- Consumir `fila.compra.concluida`, aguardando as confirmações de ESTOQUE e FISCAL antes de marcar a compra como `CONCLUIDA`.

## Endpoint REST

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/compras` | Lista todas as compras e seus status |
| GET | `/compras/{id}` | Status de uma compra |

## Requisito de infraestrutura

O MongoDB precisa rodar como **replica set** para o Change Stream funcionar.

Porta: `8081`
