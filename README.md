# Bouncer Mock Service

API mock minimalista para demonstrar load balancing e circuit breaker do gateway. Um único codebase deployado 3 vezes no Zeabur com a variável de ambiente `INSTANCE_ID` diferente em cada instância (A, B, C).

## Endpoints

| Endpoint | Descrição | Comportamento |
|---|---|---|
| `GET /api/hello` | Identificação da instância | Retorna `{"instance":"A","timestamp":...}` |
| `GET /api/slow` | Resposta com delay | Delay aleatório 100–800ms — demonstra latência real no dashboard |
| `GET /api/fail` | Falha intencional | Sempre retorna 500 — usado para acionar o circuit breaker |
| `GET /actuator/health` | Health check | Usado pelo gateway para excluir instâncias unhealthy da rotação |

## Por que 3 instâncias?

O gateway rotaciona requisições para `/mock/**` entre `MOCK_A_URL`, `MOCK_B_URL` e `MOCK_C_URL` usando Round-Robin. Cada instância responde com seu `INSTANCE_ID` no corpo, tornando o load balancing **visível ao vivo** na resposta — você vê A→B→C→A→B→C ao chamar `/mock/api/hello` em sequência.

## Rotas no gateway

O gateway mapeia `/mock/**` para os 3 backends. A requisição `GET /mock/api/hello` chega ao gateway, que reescreve o path para `/api/hello` antes de encaminhar ao mock selecionado.

## Variáveis de Ambiente

| Variável | Descrição |
|---|---|
| `INSTANCE_ID` | Identificador da instância: `A`, `B` ou `C` |
| `SERVER_PORT` | Porta HTTP (padrão: `8080`) |

## Build e execução local

```bash
cd backend/mock-service

# Build
./mvnw clean package -DskipTests

# Instância A
INSTANCE_ID=A java -jar target/mock-service-*.jar

# Instância B (outra porta)
INSTANCE_ID=B SERVER_PORT=8082 java -jar target/mock-service-*.jar
```

## Stack

- Java 17
- Spring Boot 3.3.5 (Tomcat — MVC síncrono, sem necessidade de WebFlux)
- Lombok
- Docker (1 Dockerfile, 3 deploys Zeabur com INSTANCE_ID diferente)
