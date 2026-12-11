# ⚙️ Barbearia do Gilberto — Back-end

**API REST para gerenciamento de uma plataforma de agendamento de barbearia.**

Back-end desenvolvido com Java e Spring Boot, responsável pelas regras de negócio, autenticação, autorização, gerenciamento de usuários e processamento dos agendamentos.

A aplicação utiliza arquitetura em camadas, persistência de dados com Spring Data JPA e banco de dados MySQL.

---

## 🚀 Funcionalidades

### Usuários e autenticação

- Cadastro de usuários.
- Autenticação de usuários.
- Criptografia de senhas utilizando hash.
- Geração e validação de tokens JWT.
- Controle de acesso por perfil.
- Consulta e atualização de dados do usuário.
- Proteção de operações administrativas.

### Serviços e profissionais

- Consulta de serviços.
- Consulta de profissionais.
- Associação entre profissionais e serviços, conforme configuração do sistema.

### Agendamentos

- Criação de agendamentos.
- Consulta dos agendamentos do cliente.
- Cancelamento de agendamentos.
- Reagendamento.
- Verificação de disponibilidade.
- Cálculo automático do horário de término.
- Prevenção de conflitos de horários.

### Administração

- Consulta da agenda do dia.
- Consulta de clientes.
- Contagem de novos clientes.
- Indicadores administrativos.
- Informações relacionadas ao faturamento.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot | Desenvolvimento da API |
| Spring Data JPA | Persistência de dados |
| Spring Security | Autenticação e autorização |
| JWT | Autenticação baseada em tokens |
| Hibernate | Mapeamento objeto-relacional |
| MySQL | Banco de dados relacional |
| Maven | Gerenciamento de dependências |
| Git | Controle de versão |

---

## 🏗️ Arquitetura

O projeto utiliza arquitetura em camadas para separar responsabilidades e facilitar a manutenção e evolução do código.

```mermaid
flowchart TD
    A[Requisição HTTP] --> B[Controller]
    B --> C[Service]
    C --> D[Repository]
    D --> E[(MySQL)]
    E --> D
    D --> C
    C --> B
    B --> F[Resposta HTTP]
```

### Organização das camadas

**Controller**

Recebe as requisições HTTP, processa os parâmetros e encaminha as operações para os serviços.

**Service**

Centraliza as regras de negócio, validações e operações da aplicação.

**Repository**

Responsável pelo acesso ao banco de dados utilizando Spring Data JPA.

**Model**

Representa as entidades persistidas no banco de dados.

**DTO**

Responsável por transportar dados entre as requisições, respostas e camadas da aplicação.

---

## 🔐 Segurança

A aplicação utiliza Spring Security e JWT para implementar autenticação e autorização.

Principais mecanismos:

- Autenticação baseada em tokens JWT.
- Senhas armazenadas em formato de hash.
- Controle de permissões por perfil de usuário.
- Proteção de recursos autenticados.
- Verificação de autorização para operações administrativas.
- Separação entre permissões de clientes e administradores.

---

## 📅 Regras de negócio de agendamento

O sistema possui regras para garantir a organização dos horários dos profissionais.

Entre elas:

- Cada agendamento possui um serviço, profissional e cliente associados.
- A duração do serviço determina o horário de término.
- O sistema verifica conflitos com outros agendamentos.
- Horários indisponíveis não devem ser aceitos.
- A disponibilidade é atualizada conforme os agendamentos realizados.

---

## 🗄️ Banco de dados

O projeto utiliza MySQL para armazenamento das informações.

Entre as principais entidades estão:

| Entidade | Responsabilidade |
|---|---|
| Usuario | Dados dos usuários e seus perfis |
| Agendamento | Registro dos agendamentos |
| Profissional | Dados dos profissionais |
| Servico | Serviços oferecidos |
| ProfissionalServico | Associação entre profissionais e serviços |
| HorarioTrabalho | Configuração dos horários de trabalho |

---

## ⚙️ Executando localmente

### Pré-requisitos

- Java 21 ou superior.
- Maven.
- MySQL 8 ou superior.
- Git.

### 1. Clonar o repositório

```bash
git clone https://github.com/Tiago-SilvaDev/barbearia-gilberto-backend.git
```

### 2. Acessar o projeto

```bash
cd barbearia-gilberto-backend
```

### 3. Criar o banco de dados

No MySQL, execute:

```sql
CREATE DATABASE agendafacil;
```

### 4. Configurar as variáveis de ambiente

Configure as credenciais do banco de dados e os parâmetros de segurança no ambiente da aplicação.

Exemplo de configuração:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Configure também a chave utilizada para assinar os tokens JWT.

**Importante:** nunca publique senhas, chaves JWT ou credenciais de produção no GitHub.

### 5. Executar a aplicação

```bash
mvn spring-boot:run
```

A API estará disponível na porta configurada, normalmente:

```text
http://localhost:8080
```

---

## 🌐 Deploy

O back-end está hospedado no Railway.

**API publicada:**

https://barbearia-gilberto-backend-production.up.railway.app/

---

## 🔗 Projetos relacionados

- **Front-end:** repositório Angular da Barbearia do Gilberto.

---

## 👨‍💻 Desenvolvedor

**Tiago da Silva Andrade**

Estudante de Ciência da Computação, interessado em desenvolvimento de software, arquitetura de aplicações e desenvolvimento Full Stack.

[GitHub](https://github.com/Tiago-SilvaDev)

---

<p align="center">
  Desenvolvido com Java, Spring Boot e aprendizado contínuo.
</p>
