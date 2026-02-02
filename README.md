# 🚜 Construction Rental API

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.0-green) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue) ![Status](https://img.shields.io/badge/Status-Concluído-brightgreen)

API RESTful de nível Enterprise para gestão de ativos e aluguéis de máquinas pesadas. O projeto implementa um **Motor de Decisão** para precificação dinâmica, gestão de risco (Score de Cliente) e ciclo de vida de manutenção.

## 🧠 Diferenciais Técnicos

Este não é apenas um CRUD. O sistema resolve problemas reais de negócio:
* **Pattern de State Machine:** Controle rígido de status (`AVAILABLE` -> `RENTED` -> `BROKEN` -> `MAINTENANCE`).
* **Arquitetura Hexagonal (Simplificada):** Separação clara entre Domínio (Regras), Aplicação (Serviços) e Infraestrutura (Web/Persistência).
* **DTO Pattern:** Isolamento da API externa (`RentalRequest`) da entidade de banco (`Rental`), prevenindo exposição indevida de dados.
* **Tratamento de Erros Global:** Respostas HTTP consistentes e amigáveis para o cliente.

---

## 💰 Regras de Negócio (O "Coração" do Sistema)

### 1. Precificação Dinâmica
O valor do contrato é calculado automaticamente no momento da criação, aplicando descontos cumulativos:
* **Fidelidade (VIP):** Score > 200 = **10% OFF**.
* **Volume (Atacado):**
  * 3+ máquinas: **+5% OFF**
  * 7+ máquinas: **+8% OFF**
  * 15+ máquinas: **+10% OFF**

### 2. Gestão de Risco e Danos
* **Bloqueio de Inadimplentes:** Clientes com score negativo são bloqueados automaticamente na tentativa de aluguel (Erro `422 Unprocessable Entity`).
* **Penalidade por Quebra:** Devoluções com `isBroken=true` geram:
  * Multa fixa de **R$ 500,00** (Taxa de Reparo).
  * Redução drástica de **50 pontos** no Score.
  * Bloqueio da máquina para novos aluguéis até reparo via `PATCH`.

---

## 🛠️ Tecnologias

* **Core:** Java 17, Spring Boot 3
* **Dados:** PostgreSQL, JPA/Hibernate
* **Ferramentas:** Lombok, Maven
* **Qualidade:** JUnit 5 (Testes de Integração com seed de dados), SpringDoc OpenAPI (Swagger)

---

## ⚙️ Como Executar

### Pré-requisitos
* Java 17 instalado
* PostgreSQL rodando na porta `5432`
* Banco de dados criado com o nome: `construction_rental`

### Instalação
1.  **Clone o repositório:**
    ```bash
    git clone [https://github.com/SEU-USUARIO/construction-rental.git](https://github.com/SEU-USUARIO/construction-rental.git)
    cd construction-rental
    ```
2.  **Configure o Banco (Opcional):**
  * O usuário padrão é `postgres`.
  * Para alterar, edite `src/main/resources/application.properties`.
3.  **Execute a aplicação:**
    ```bash
    mvn spring-boot:run
    ```
4.  **Acesse a Documentação Interativa:**
  * Swagger UI: `http://localhost:8080/swagger-ui/index.html`

---

## 🔌 Exemplos de Uso (Endpoints)

### 1. Criar um Aluguel (POST)
Utiliza DTO simplificado para facilitar a integração com Front-end.

**Endpoint:** `POST /rentals`
**Body:**
```json
{
  "customerId": 1,
  "machineId": 5,
  "startDate": "2026-02-10T08:00:00",
  "endDate": "2026-02-15T18:00:00"
}
Resposta (201 Created): Retorna o contrato completo com o valor total já com descontos aplicados.

2. Devolver Máquina (POST)
Finaliza o contrato e aplica as regras de pontuação/multa.

Endpoint: POST /rentals/{id}/return

Cenário Normal: .../return (Assume máquina inteira).

Cenário de Dano: .../return?isBroken=true (Aplica multa de R$ 500,00).

3. Reparar Máquina (PATCH)
Apenas máquinas BROKEN ou MAINTENANCE podem ser reparadas.

Endpoint: PATCH /machines/{id}/repair Resposta: 204 No Content (Máquina volta para AVAILABLE).

🧪 Testes
O projeto conta com uma suíte de testes de integração que valida os cenários financeiros e de exceção.

Bash
mvn test
✅ Deve aplicar 8% de desconto para cliente com 7 máquinas.

✅ Deve bloquear cliente com Score baixo.

✅ Deve cobrar taxa de reparo ao devolver máquina quebrada.