# VOLTEX Energy - Sistema Corporativo de Pagamentos de Energia

O **VOLTEX Energy** é um ecossistema de microserviços de nível corporativo projetado para gerenciar ciclos de faturamento de utilidade pública (eletricidade), desde a leitura do medidor até a liquidação financeira, utilizando a **Arquitetura Orientada a Eventos** e o **Padrão Saga (Orquestração)**.

---

## 🏗️ Arquitetura do Sistema

O sistema foi construído seguindo os princípios de design de microserviços distribuídos, utilizando o **Apache Kafka** como backbone de mensagens e o **Spring Cloud Gateway** como ponto único de entrada.

### Diagrama de Fluxo (Saga de Pagamento)

```mermaid
sequenceDiagram
    participant MR as Meter Reading Service
    participant B as Billing Service
    participant I as Invoice Service
    participant O as Saga Orchestrator
    participant P as Payment Service
    participant F as Fraud Detection
    participant N as Notification Service

    MR->>B: MeterReadingRegisteredEvent (Kafka)
    B->>I: BillingComputedEvent (Kafka)
    Note over I: Gera Fatura & Boleto
    I-->>O: PaymentInitiatedEvent (Saga Start)
    O->>P: PaymentCommand
    P-->>O: PaymentResponse
    O->>F: FraudCheckCommand
    F-->>O: FraudCheckResponse
    O->>I: UpdateStatus(PAID)
    O->>N: SendNotification
```

### Principais Componentes:
- **API Gateway (Porta 8080):** Ponto de entrada centralizado.
- **Saga Orchestrator:** Coordena transações distribuídas (Saga de Pagamento e Suspensão).
- **Serviços de Domínio:** Leitura, Faturamento, Invoicing, Pagamento, Fraude.
- **Serviços de Suporte:** Notificação (E-mail via MailHog), Cobrança, Suspensão de Serviço.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java 17
- **Framework:** Spring Boot 3.2.3 / Spring Cloud
- **Mensageria:** Apache Kafka (KRaft mode)
- **Banco de Dados:** PostgreSQL 16 (Bancos isolados por serviço)
- **Migrações:** Flyway DB
- **Observabilidade:** Zipkin (Distributed Tracing), Spring Actuator (Healthchecks)
- **Orquestração:** Docker & Docker Compose

---

## 🚀 Como Executar o Sistema

### Pré-requisitos
- Docker e Docker Compose instalados.
- Java 17 e Maven (para build local).

### Passo 1: Build dos Artefatos
No diretório raiz, execute:
```bash
mvn clean install -DskipTests
```

### Passo 2: Subir o Ambiente Docker
Execute o comando para iniciar os 16 containers (infraestrutura + microserviços):
```bash
docker compose up --build -d
```

### Passo 3: Verificar Saúde do Sistema
Aguarde cerca de 90-120 segundos para a inicialização completa. Você pode verificar o status em:
- **Zipkin (Tracing):** `http://localhost:9411`
- **Kafka UI:** `http://localhost:9080`
- **MailHog (E-mails):** `http://localhost:8025`

---

## 🧪 Realizando Testes de Ponta a Ponta (Saga)

Utilize o arquivo `voltex_api_tests.http` (requer extensão REST Client no VS Code) ou os comandos `curl` abaixo:

### 1. Registrar Leitura do Medidor
Submete uma leitura de 350kWh para a instalação `UC-001`.
```bash
curl -X POST http://localhost:8080/api/readings \
  -H "Content-Type: application/json" \
  -d '{"installationId":"UC-001","currentReadingKwh":350,"period":"2026-03"}'
```

### 2. Verificar Geração de Fatura
Aguarde 10 segundos para o processamento assíncrono.
```bash
curl -X GET "http://localhost:8080/api/invoices?clientId=C001&period=2026-03"
```
*Copie o `id` da fatura retornado para o próximo passo.*

### 3. Iniciar Pagamento (Gatilho da Saga)
```bash
curl -X POST http://localhost:8080/api/invoices/{ID_DA_FATURA}/pay \
  -H "Content-Type: application/json" \
  -d '{"paymentMethod":"CREDIT_CARD"}'
```

### 4. Consultar Status Final
Verifique se a fatura mudou para o status `PAID`.
```bash
curl -X GET "http://localhost:8080/api/invoices?clientId=C001&period=2026-03"
```

---

## 📈 Observabilidade e Monitoramento

Todos os serviços estão configurados com **Sleuth/Zipkin**. Ao realizar uma requisição, você pode rastrear o fluxo completo entre os microserviços no Zipkin buscando pelo `traceId` presente nos logs.

**Logs Centralizados:**
```bash
docker compose logs -f [service-name]
```
