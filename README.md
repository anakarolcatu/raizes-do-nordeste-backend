# Raízes do Nordeste — Backend API

API REST desenvolvida em **Java 25** e **Spring Boot 4.2.1** para gestão de unidades, catálogo de produtos, controle de estoque por unidade, processamento de pedidos multicanal, simulação de pagamento e auditoria.

## Tecnologias Utilizadas
- Java 25 & Spring Boot 4.2.1
- Spring Data JPA / Hibernate 7
- PostgreSQL 16 & Flyway (migrations `V1` e `V2`)
- Spring Security + JWT + BCrypt
- Springdoc OpenAPI / Swagger UI
- JUnit 5 + Mockito

## Pré-requisitos
- JDK 25
- Maven 3.9+
- PostgreSQL 16 rodando localmente

## Configuração do Ambiente
1. Crie o banco de dados no PostgreSQL:
   ```sql
   CREATE USER raizes_user WITH PASSWORD 'raizes_pass';
   CREATE DATABASE raizes_nordeste OWNER raizes_user;
   ```
2. Copie o arquivo `.env.example` para `.env` na raiz do projeto e preencha as variáveis (o `JWT_SECRET` deverá ter no mínimo 32 caracteres).
3. Inicie a aplicação pela classe `RaizesBackendApplication` ou via terminal:
    ```
   ./mvnw spring-boot:run
   ```
   O Flyway aplicará automaticamente o schema (V1) e os dados iniciais (V2), e o `DataInitializer` criará os usuários de teste.
## Documentação e Testes (Swagger)
Com a aplicação rodando, acesse:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

### Usuários de Teste (senha padrão: `123456`)
| Perfil | E-mail | Escopo |
| :--- | :--- | :--- |
| `ADMIN` | `admin@raizes.com` | Acesso total |
| `GERENTE_UNIDADE` | `gerente@raizes.com` | Gerencia apenas a Unidade 1 |
| `CLIENTE` | `cliente@raizes.com` | Cria e consulta os próprios pedidos |

### Mock de Pagamento (`PAYMENT_MOCK_MODE`)
- `AUTO` *(padrão)*: aprova pagamentos normais (`PIX`, `CARTAO_CREDITO`) e recusa quando `formaPagamento` for `CARTAO_RECUSADO`.
- `APROVADO` / `RECUSADO` / `FALHA_INTEGRACAO`: força o resultado correspondente para todas as requisições.

## Testes Automatizados
```bash
./mvnw test
```