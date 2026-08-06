# BTG Pactual — Order Management Microservice

Microserviço desenvolvido como solução para o **Desafio Backend do BTG Pactual**, utilizando **Java + Spring Boot**, com processamento assíncrono de pedidos através do **RabbitMQ** e persistência no **MongoDB**.

O projeto demonstra conceitos importantes de desenvolvimento backend e arquitetura de microsserviços, incluindo mensageria, integração com banco NoSQL, agregações, DTOs, logs e containerização.

---

## 🚀 Tecnologias

* **Java 21**
* **Spring Boot**
* **Spring Web**
* **Spring Data MongoDB**
* **Spring AMQP**
* **RabbitMQ**
* **MongoDB**
* **Docker / Docker Compose**
* **Lombok**
* **SLF4J**
* **Maven**

---

## 🎯 Objetivo do Desafio

O objetivo é construir um microserviço capaz de **consumir pedidos enviados através de uma fila RabbitMQ**, armazená-los no MongoDB e disponibilizar informações sobre os pedidos através de uma API REST.

O fluxo principal da aplicação é:

```text
                    ┌──────────────┐
                    │   Produtor   │
                    │    Pedido    │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │   RabbitMQ   │
                    │    Queue     │
                    └──────┬───────┘
                           │
                           ▼
                 ┌────────────────────┐
                 │   Spring Boot     │
                 │ RabbitMQ Listener  │
                 └─────────┬──────────┘
                           │
                           ▼
                    ┌──────────────┐
                    │   MongoDB    │
                    │   Orders     │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │   REST API   │
                    │   Consulta   │
                    └──────────────┘
```

---

## 📋 Funcionalidades

### 📥 Consumo de pedidos

* Consumo de mensagens através do RabbitMQ
* Desserialização das mensagens para objetos Java
* Mapeamento de `Order` e `OrderItem`
* Persistência dos pedidos no MongoDB
* Logs do processamento utilizando SLF4J

### 📊 Consulta de pedidos

A API permite consultar:

* Lista de pedidos realizados por um cliente
* Valor total dos pedidos de um cliente
* Quantidade de pedidos realizados por um cliente
* Valor total de um pedido

### 🗄️ MongoDB

O projeto utiliza MongoDB para armazenamento dos pedidos e Spring Data MongoDB para:

* Mapeamento das collections
* Persistência dos documentos
* Consultas
* Aggregations
* Cálculos diretamente no banco de dados

### 🐇 RabbitMQ

O RabbitMQ é utilizado como mecanismo de mensageria para realizar o processamento assíncrono dos pedidos.

O Spring Boot possui um listener responsável por consumir as mensagens da fila e encaminhá-las para a camada responsável pela persistência.

---

## 🏗️ Estrutura do projeto

```text
src
└── main
    ├── java
    │   └── com.btgpactual.orderms
    │       ├── config
    │       ├── controller
    │       │   └── dto
    │       ├── entity
    │       ├── repository
    │       ├── service
    │       └── listener
    │
    └── resources
        └── application.yml
```

A aplicação segue uma separação de responsabilidades entre:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
MongoDB
```

Enquanto o processamento assíncrono segue:

```text
RabbitMQ
    ↓
Listener
    ↓
Service
    ↓
Repository
    ↓
MongoDB
```

---

## 🐳 Executando a infraestrutura

O projeto utiliza Docker para executar o MongoDB e o RabbitMQ.

### Pré-requisitos

Antes de executar o projeto, certifique-se de possuir:

* Java 21+
* Maven
* Docker
* Docker Compose

Verifique as instalações:

```bash
java -version
mvn -version
docker --version
docker compose version
```

---

## ▶️ Subindo MongoDB e RabbitMQ

Execute:

```bash
docker compose up -d
```

Para verificar os containers:

```bash
docker ps
```

Para visualizar os logs:

```bash
docker compose logs -f
```

Para desligar a infraestrutura:

```bash
docker compose down
```

---

## ⚙️ Configuração

As configurações da aplicação estão localizadas em:

```text
src/main/resources/application.yml
```

Exemplo de configuração do MongoDB:

```yaml
spring:
  data:
    mongodb:
      host: localhost
      port: 27017
      database: btgpactualdb
      username: admin
      password: 123
      authentication-database: admin
      auto-index-creation: true
```

A aplicação também possui configuração para conexão com o RabbitMQ e criação da fila utilizada no processamento dos pedidos.

---

## 🐇 Fluxo do RabbitMQ

O fluxo de processamento de um pedido funciona da seguinte maneira:

```text
Mensagem JSON
     │
     ▼
RabbitMQ Queue
     │
     ▼
@RabbitListener
     │
     ▼
Order
     │
     ▼
OrderService
     │
     ▼
MongoRepository
     │
     ▼
MongoDB
```

O listener recebe a mensagem da fila e realiza o processamento do pedido.

Exemplo conceitual:

```java
@RabbitListener(queues = "orders")
public void receive(Order order) {
    orderService.save(order);
}
```

---

## 📦 Modelo de dados

Um pedido possui informações do cliente e seus respectivos itens.

Exemplo:

```json
{
  "orderId": 1,
  "customerId": 1001,
  "items": [
    {
      "product": "Notebook",
      "quantity": 1,
      "price": 4500.00
    },
    {
      "product": "Mouse",
      "quantity": 2,
      "price": 150.00
    }
  ]
}
```

A partir dessas informações é possível calcular:

```text
Valor do pedido =
quantidade × preço de cada item
```

---

## 🌐 API REST

A API disponibiliza informações relacionadas aos pedidos de um cliente.

### Buscar pedidos de um cliente

```http
GET /orders/{customerId}
```

Retorna a lista de pedidos realizados pelo cliente.

---

### Quantidade de pedidos

```http
GET /orders/{customerId}/count
```

Retorna a quantidade de pedidos realizados pelo cliente.

---

### Valor total dos pedidos

```http
GET /orders/{customerId}/total
```

Retorna o valor total de todos os pedidos realizados pelo cliente.

---

## 🔎 MongoDB Aggregations

Uma das funcionalidades importantes do projeto é a utilização de **MongoDB Aggregation** através do Spring Data MongoDB.

As aggregations são utilizadas para realizar operações como:

* Soma do valor dos pedidos
* Contagem de pedidos
* Agrupamento por cliente
* Cálculo do valor total dos itens

Exemplo conceitual:

```text
Orders
   │
   ▼
$match
   │
   ▼
$unwind
   │
   ▼
$group
   │
   ▼
$sum
   │
   ▼
Resultado
```

Isso permite que cálculos sejam realizados diretamente no MongoDB, evitando trazer todos os documentos para a aplicação desnecessariamente.

---

## 📝 Logs

O projeto utiliza **SLF4J** para registrar informações importantes durante a execução.

Exemplos de eventos registrados:

```text
Pedido recebido do RabbitMQ
Pedido processado
Pedido salvo no MongoDB
Erro durante processamento
```

Os logs auxiliam no monitoramento e na identificação de problemas durante o processamento assíncrono.

---

## 🧪 Testando o fluxo

O fluxo completo pode ser validado seguindo os passos:

### 1. Subir infraestrutura

```bash
docker compose up -d
```

### 2. Executar a aplicação

```bash
mvn spring-boot:run
```

### 3. Enviar um pedido para o RabbitMQ

O pedido deve ser publicado na fila configurada.

### 4. Verificar o listener

A aplicação deverá receber e processar a mensagem.

### 5. Verificar o MongoDB

O pedido deverá ser persistido na collection correspondente.

### 6. Consultar a API

Utilize os endpoints disponibilizados para verificar:

* Pedidos do cliente
* Quantidade de pedidos
* Valor total

---

## 📚 O que foi desenvolvido

### Introdução

* [x] Entendimento do desafio
* [x] Definição do fluxo da aplicação

### Comunicação com banco de dados e mensageria

* [x] Criação do projeto Java
* [x] Configuração do Spring Web
* [x] Configuração do Spring Data MongoDB
* [x] Configuração do RabbitMQ
* [x] Configuração do MongoDB via Docker
* [x] Configuração da comunicação Spring Boot → MongoDB
* [x] Configuração da fila RabbitMQ

### Consumo de pedidos

* [x] Mapeamento das entidades `Order` e `OrderItem`
* [x] Criação do listener RabbitMQ
* [x] Persistência dos pedidos no MongoDB
* [x] Teste do fluxo RabbitMQ → Spring Boot → MongoDB

### API

* [x] Estruturação dos DTOs
* [x] Endpoint para listagem de pedidos
* [x] Serviço de consulta de pedidos
* [x] Cálculo do valor total dos pedidos
* [x] Contagem de pedidos por cliente
* [x] MongoDB Aggregations
* [x] Testes da API

---

## 🔄 Fluxo completo

```text
                    PEDIDO
                      │
                      ▼
               ┌─────────────┐
               │  RabbitMQ   │
               └──────┬──────┘
                      │
                      │ Message
                      ▼
               ┌─────────────┐
               │  Listener   │
               └──────┬──────┘
                      │
                      ▼
               ┌─────────────┐
               │   Service   │
               └──────┬──────┘
                      │
                      ▼
               ┌─────────────┐
               │  MongoDB    │
               └──────┬──────┘
                      │
             Aggregations
                      │
                      ▼
               ┌─────────────┐
               │  REST API   │
               └──────┬──────┘
                      │
                      ▼
                   CLIENTE
```

---

## 🎓 Conceitos praticados

Durante o desenvolvimento deste projeto são praticados conceitos como:

* Microserviços
* Spring Boot
* REST API
* RabbitMQ
* Message Broker
* Processamento assíncrono
* MongoDB
* Spring Data MongoDB
* MongoDB Aggregation
* Docker
* DTOs
* Repository Pattern
* Service Layer
* Dependency Injection
* SLF4J
* JSON
* Integração entre serviços