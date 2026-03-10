# ADOPET – Sistema Web de Solicitações de Adoção

Este repositório contém um sistema web CRUD completo desenvolvido em **Java 21** utilizando **Spring Boot**, **Spring MVC** e **Thymeleaf**.

O sistema gerencia **solicitações de adoção de pets**, permitindo criar, listar, editar, aprovar, rejeitar e cancelar solicitações através de uma interface web.

O projeto foi desenvolvido com foco em:

* modularidade
* robustez
* tratamento adequado de falhas
* testes automatizados avançados
* alta cobertura de código

---

# Objetivo do Sistema

O sistema permite gerenciar **solicitações de adoção** de forma segura e confiável, garantindo:

* validação rigorosa de dados
* tratamento adequado de erros
* respostas claras ao usuário
* simulação de falhas externas
* testes automatizados cobrindo cenários críticos

O objetivo principal é demonstrar **boas práticas de engenharia de software**, incluindo:

* arquitetura modular
* código coeso e desacoplado
* validação robusta de entradas
* testes abrangentes
* simulação de cenários adversos

---

# Tecnologias Utilizadas

* **Java 21**
* **Maven**
* **Spring Boot**
* **Spring MVC**
* **Thymeleaf**
* **Jakarta Bean Validation**
* **JUnit 5**
* **Mockito**
* **Selenium WebDriver**
* **WebDriverManager**
* **JaCoCo**

---

# Arquitetura do Projeto

O sistema foi organizado em camadas com responsabilidades bem definidas.

```text
src/main/java
  application/
  domain/
  exception/
  gateway/
  infrastructure/
    memory/
  web/
    controller/
    dto/
```

## Camadas

### Domain

Contém as regras de negócio e objetos do domínio.

Principais classes:

* `AdoptionRequest`
* `ApplicantName`
* `ApplicantEmail`
* `ApplicantPhone`
* `ApplicantDocument`
* `ReasonText`
* `HousingType`
* `AdoptionRequestStatus`
* `EligibilityAnalysis`

Essas classes implementam validações e regras essenciais do sistema.

---

### Application

Contém os **casos de uso da aplicação**, organizados no estilo **Command/Query Separation**.

Principais componentes:

* `CreateAdoptionRequestCommandHandler`
* `UpdateAdoptionRequestCommandHandler`
* `ApproveAdoptionRequestCommandHandler`
* `RejectAdoptionRequestCommandHandler`
* `CancelAdoptionRequestCommandHandler`
* `RetryEligibilityAnalysisCommandHandler`
* `ListAdoptionRequestsQuery`
* `GetAdoptionRequestDetailsQuery`

Essa camada coordena as operações do sistema.

---

### Gateway

Define **interfaces que abstraem dependências externas**, permitindo desacoplamento entre regras de negócio e infraestrutura.

Exemplos:

* `AdoptionRequestGateway`
* `EligibilityAnalysisGateway`
* `NotificationGateway`

---

### Infrastructure

Contém implementações concretas dessas interfaces.

Implementações atuais:

* `InMemoryAdoptionRequestGateway`
* `ProgrammableEligibilityAnalysisGateway`
* `ProgrammableNotificationGateway`

---

### Web

Contém a interface web da aplicação.

Inclui:

* controllers
* DTOs de formulários
* integração com templates Thymeleaf

---

# Funcionalidades Implementadas

O sistema permite:

* criar uma solicitação de adoção
* listar solicitações
* visualizar detalhes
* editar solicitações
* cancelar solicitações
* aprovar solicitações
* rejeitar solicitações
* filtrar solicitações
* executar nova análise automática
* simular falhas em serviços externos

---

# Modelo de Domínio

A entidade principal é:

```text
AdoptionRequest
```

Principais campos:

* `Long id`
* `Long petId`
* `Long shelterId`
* `ApplicantName applicantName`
* `ApplicantEmail applicantEmail`
* `ApplicantPhone applicantPhone`
* `ApplicantDocument applicantDocument`
* `HousingType housingType`
* `boolean hasOtherPets`
* `ReasonText reason`
* `AdoptionRequestStatus status`
* `EligibilityAnalysis eligibilityAnalysis`
* `LocalDateTime createdAt`
* `LocalDateTime updatedAt`

---

# Serviços Externos Simulados

Para demonstrar robustez do sistema, dois serviços externos são simulados.

## Serviço de Análise de Elegibilidade

Classe:

```
ProgrammableEligibilityAnalysisGateway
```

Responsável por simular a análise automática da solicitação.

---

## Serviço de Notificação

Classe:

```
ProgrammableNotificationGateway
```

Responsável por simular o envio de notificações ao solicitante.

---

## Modos de Simulação

Os serviços podem operar em diferentes cenários:

* `SUCCESS`
* `TIMEOUT`
* `NETWORK_ERROR`
* `SERVICE_UNAVAILABLE`
* `INVALID_RESPONSE`
* `UNEXPECTED_FAILURE`

Isso permite testar o comportamento do sistema diante de falhas externas.

---

# Fail Early e Fail Gracefully

## Fail Early

O sistema valida entradas o mais cedo possível.

Exemplos:

* id do pet inválido
* id do abrigo inválido
* campos obrigatórios vazios
* email inválido
* telefone inválido
* documento inválido
* motivo muito curto

Essas validações ocorrem principalmente nos **Value Objects**.

---

## Fail Gracefully

Falhas externas não interrompem a operação principal do sistema.

Exemplos:

* falha na análise automática → solicitação continua com resultado `UNAVAILABLE`
* falha na notificação → operação continua e apenas a notificação falha
* erros inesperados não são expostos ao usuário

---

# Fluxo de Status

Status possíveis de uma solicitação:

* `PENDING`
* `UNDER_REVIEW`
* `APPROVED`
* `REJECTED`
* `CANCELLED`

Resultados possíveis da análise automática:

* `ELIGIBLE`
* `NOT_ELIGIBLE`
* `REQUIRES_MANUAL_REVIEW`
* `UNAVAILABLE`
* `NOT_REQUESTED`

Regras principais:

* `ELIGIBLE` → `UNDER_REVIEW`
* `REQUIRES_MANUAL_REVIEW` → `PENDING`
* `UNAVAILABLE` → `PENDING`
* `NOT_ELIGIBLE` → `REJECTED`

---

# Interface Web

A interface possui telas para:

* página inicial
* listagem de solicitações
* criação de solicitação
* edição
* visualização de detalhes

A listagem também exibe:

* modo atual da simulação de análise
* modo atual da simulação de notificação
* mensagens de sucesso das operações

---

# Testes Automatizados

O projeto inclui múltiplos níveis de testes.

## Testes de Domínio

Validam:

* regras da entidade
* validação de value objects
* transições de status
* equals e hashCode

---

## Testes da Camada Application

Validam:

* command handlers
* queries
* cenários de sucesso
* cenários de falha
* duplicidade de solicitações
* fallback em falhas externas

---

## Testes de Infraestrutura

Validam:

* persistência em memória
* filtros de consulta
* comportamento das simulações externas

---

## Testes Web com MockMvc

Validam:

* rotas HTTP
* validação de formulários
* binding de dados
* redirecionamentos
* mensagens exibidas ao usuário

---

## Testes Selenium

Simulam a interação real do usuário com a interface.

Validam:

* preenchimento de formulários
* submissão de dados
* navegação entre páginas
* ações de aprovação, rejeição e cancelamento
* feedback visual na interface

---

## Testes Parametrizados

Utilizados para validar múltiplos cenários de entrada com menor duplicação de código.

---

## Fuzz Testing

O projeto inclui testes de **fuzz testing**, gerando entradas aleatórias para:

* nomes
* emails
* telefones
* documentos
* tipos de moradia
* motivos de adoção

Objetivo:

garantir que entradas inesperadas ou maliciosas não causem falhas inesperadas no sistema.

---

# Como Executar a Aplicação

## Compilar o projeto

```
mvn clean compile
```

---

## Executar a aplicação

```
mvn spring-boot:run
```

Acesse no navegador:

```
http://localhost:8080
```

---

# Como Executar os Testes

Executar todos os testes:

```
mvn test
```

Executar apenas testes unitários:

```
mvn -Dtest="*Test" test
```

Executar testes Selenium:

```
mvn -Dtest="*SeleniumTest,*CrudTest,*ValidationTest,*SimulationTest" test
```

---

# Relatório de Cobertura de Código

Para gerar o relatório de cobertura com JaCoCo:

```
mvn clean test jacoco:report
```

O relatório será gerado em:

```
target/site/jacoco/index.html
```

---

# Cobertura de Testes

O projeto foi desenvolvido para atingir alta cobertura de código, com foco especial em:

* branch coverage
* validação de decisões
* caminhos de falha
* tratamento de exceções
* robustez contra entradas inválidas

A exigência mínima de cobertura é **85%**, e o projeto foi projetado para ficar significativamente acima desse valor.

---

# Demonstração das Simulações

Na tela de listagem é possível alterar o modo de simulação dos serviços externos.

## Simulação da análise

Pode ser configurada para:

* SUCCESS
* TIMEOUT
* NETWORK_ERROR
* SERVICE_UNAVAILABLE

---

## Simulação da notificação

Pode ser configurada para:

* SUCCESS
* TIMEOUT
* NETWORK_ERROR
* UNEXPECTED_FAILURE

---

## Demonstração sugerida

1. criar solicitação com análise em SUCCESS
2. observar mensagem de análise bem sucedida
3. alterar análise para TIMEOUT
4. criar nova solicitação
5. observar fallback para UNAVAILABLE
6. alterar notificação para NETWORK_ERROR
7. aprovar ou rejeitar solicitação
8. observar que a operação principal continua funcionando

---

# Segurança e Mensagens ao Usuário

O sistema foi desenvolvido para:

* exibir mensagens claras
* evitar exposição de stacktrace
* impedir vazamento de informações sensíveis
* responder corretamente mesmo diante de entradas inválidas

---

# Estrutura do Projeto

```text
src/main/java
├── application
├── domain
├── exception
├── gateway
├── infrastructure
│   └── memory
└── web
    ├── controller
    └── dto

src/main/resources
└── templates

src/test/java
├── application
├── domain
├── web
└── selenium
```

---

# Considerações Finais

Este projeto demonstra a construção de um sistema web robusto utilizando boas práticas de engenharia de software, incluindo:

* arquitetura modular
* separação clara de responsabilidades
* tratamento robusto de falhas
* simulação de serviços externos
* testes automatizados extensivos
* interface web funcional


# Evolução do projeto

## TP1

Versão inicial com:

* arquitetura em camadas
* interface **console**
* persistência **in-memory**
* separação entre **Commands e Queries**
* modelagem inicial do domínio
* validações básicas de entrada
* primeiros testes unitários

---

## TP2

Evolução com:

* introdução de **interface web**
* uso de **Spring Boot**
* templates com **Thymeleaf**
* **validação de formulários**
* **tratamento global de erros**
* testes **MVC (MockMvc)**
* testes **end-to-end com Selenium**
* **importação e exportação CSV**
* melhoria na organização do código e separação de responsabilidades

---

## TP3

Criação de um **novo sistema CRUD web completo** para gerenciamento de **solicitações de adoção**, desenvolvido do zero com foco em robustez, modularidade e testes avançados.

Principais evoluções:

* novo domínio de **solicitações de adoção**
* CRUD completo de solicitações
* arquitetura modular baseada em **domain / application / gateway / infrastructure / web**
* uso de **Command/Query Separation (CQS)** na camada de aplicação
* validações de domínio utilizando **Value Objects**
* simulação de **serviços externos** (análise de elegibilidade e envio de notificações)
* suporte a **cenários de falha** como timeout, erro de rede e indisponibilidade de serviço
* aplicação de técnicas de **fail early** e **fail gracefully**
* mensagens de erro claras e seguras ao usuário
* testes automatizados cobrindo:

  * domínio
  * camada de aplicação
  * infraestrutura
  * controllers web
* testes de interface com **Selenium**
* **testes parametrizados** para múltiplos cenários de entrada
* **fuzz testing** para validação de entradas aleatórias e potencialmente maliciosas
* geração de relatório de **cobertura de código com JaCoCo**

O sistema foi projetado para ser compacto, eficiente e resiliente, garantindo que falhas esperadas e inesperadas sejam tratadas de forma segura e previsível.
