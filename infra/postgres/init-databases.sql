-- Cria um banco de dados isolado por microserviço VOLTEX
-- Executado automaticamente pelo PostgreSQL na inicialização do container

CREATE DATABASE voltex_meter;
CREATE DATABASE voltex_billing;
CREATE DATABASE voltex_invoice;
CREATE DATABASE voltex_orchestrator;
CREATE DATABASE voltex_payment;
CREATE DATABASE voltex_fraud;
CREATE DATABASE voltex_collection;
CREATE DATABASE voltex_suspension;

-- Garante que o usuário voltex tem acesso a todos os bancos
GRANT ALL PRIVILEGES ON DATABASE voltex_meter TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_billing TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_invoice TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_orchestrator TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_payment TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_fraud TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_collection TO voltex;
GRANT ALL PRIVILEGES ON DATABASE voltex_suspension TO voltex;
