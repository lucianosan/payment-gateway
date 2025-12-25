# Gateway de Pagamentos (Payment Gateway)

Este é um microsserviço robusto e escalável para processamento de pagamentos, desenvolvido seguindo os princípios da **Arquitetura Hexagonal (Ports and Adapters)** e **SOLID**. O projeto foi desenhado para ser agnóstico a frameworks em seu núcleo (domínio) e facilmente extensível para múltiplas integrações de pagamento (PayPal, MercadoPago, etc.).

## 🚀 Tecnologias Utilizadas

*   **Java 17**: Linguagem moderna e LTS.
*   **Spring Boot 3.4.1**: Framework para criação de aplicações stand-alone de nível de produção.
*   **Apache Kafka**: Plataforma de streaming de eventos distribuída para comunicação assíncrona.
*   **H2 Database**: Banco de dados em memória para desenvolvimento e testes rápidos (facilmente substituível por PostgreSQL/MySQL).
*   **Docker & Docker Compose**: Para orquestração de containers (Kafka, Zookeeper).
*   **Maven**: Gerenciamento de dependências e build.

## 🏗️ Arquitetura

O projeto segue estritamente a **Arquitetura Hexagonal**, garantindo que a lógica de negócio (Domínio) não dependa de detalhes de infraestrutura.

### Estrutura de Pastas

```
src/main/java/com/ionic/payment/
├── domain/                      # O NÚCLEO DA APLICAÇÃO (Sem dependências de framework)
│   ├── model/                   # Entidades e Objetos de Valor (Payment, PaymentStatus)
│   ├── ports/                   # Interfaces que definem as entradas e saídas do hexágono
│   │   ├── in/                  # Portas de Entrada (Use Cases)
│   │   └── out/                 # Portas de Saída (Repositórios, Eventos, Integrações)
│   └── service/                 # Implementação dos Casos de Uso (Lógica de Negócio Pura)
│
└── infrastructure/              # ADAPTADORES (Onde o Spring, Banco e Kafka vivem)
    ├── adapters/
    │   ├── input/               # Quem chama a aplicação
    │   │   └── rest/            # Controladores REST
    │   └── output/              # Quem a aplicação chama
    │       ├── event/           # Produtores Kafka
    │       ├── gateway/         # Integrações com PayPal/MercadoPago
    │       └── persistence/     # Implementação de Repositórios (JPA/Hibernate)
    └── config/                  # Configuração de Injeção de Dependência (Spring Beans)
```

## ⚙️ Pré-requisitos

*   Java JDK 17+ instalado.
*   Maven instalado.
*   Docker e Docker Compose instalados (para rodar o Kafka).

## 🏃‍♂️ Como Executar

### 1. Subir a Infraestrutura (Kafka)

Utilize o Docker Compose para iniciar o Zookeeper, Kafka e Kafdrop (interface visual do Kafka).

```bash
docker-compose up -d
```

*   **Kafka**: `localhost:9092`
*   **Kafdrop**: `http://localhost:9000`

### 2. Executar a Aplicação

Na raiz do projeto:

```bash
mvn spring-boot:run
```

A aplicação iniciará na porta `8081`.

## � Segurança (JWT)

A API é protegida utilizando **JSON Web Tokens (JWT)**. Para acessar os endpoints protegidos (como criar pagamentos), você deve primeiro se autenticar e obter um token.

### Credenciais Padrão (Em Memória)
*   **Usuário**: `user@example.com`
*   **Senha**: `password`

### Como Autenticar

**POST** `/api/auth/login`

**Body:**
```json
{
  "email": "user@example.com",
  "password": "password"
}
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### Acessando Endpoints Protegidos

Inclua o token no header `Authorization` de todas as requisições subsequentes:

```
Authorization: Bearer <seu_token_aqui>
```

## �🔌 API Endpoints

### Criar um Pagamento (Requer Autenticação)


**POST** `/api/payments`

```json
{
  "amount": 150.50,
  "currency": "BRL",
  "description": "Assinatura Premium",
  "method": "PAYPAL"
}
```

*   **Métodos suportados**: `PAYPAL`, `MERCADOPAGO`, `CREDIT_CARD`.

### Consultar um Pagamento

**GET** `/api/payments/{id}`

## 📨 Eventos (Kafka)

O sistema publica automaticamente eventos nos seguintes tópicos:

*   `payment-created-topic`: Quando um pagamento é iniciado.
*   `payment-status-topic`: Quando o status de um pagamento muda (ex: Aprovado, Rejeitado).

Você pode visualizar esses eventos em tempo real acessando o **Kafdrop** em [http://localhost:9000](http://localhost:9000).

## 🧪 Extensibilidade

Para adicionar um novo método de pagamento (ex: Stripe):
1.  Adicione o tipo no Enum/Validação.
2.  Implemente a lógica no `ExternalPaymentGatewayAdapter`.
3.  O núcleo da aplicação (Domínio) permanece intocado!

---
Desenvolvido com foco em qualidade, desacoplamento e manutenibilidade.
