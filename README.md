# 🍧 Açaí da Day — Sistema Web de Pedidos e Gestão

Sistema web desenvolvido como Projeto Final Integrado (Programação para Internet + Projeto de Desenvolvimento de Software — IFRN / 2026) para digitalizar os pedidos on-line, organizar a fila de atendimento e registrar o fechamento diário de caixa da **Açaí da Day**.

**Equipe:** Ana Safira, Bianca Ferreira, Emanuelly Mayara e Ingrid Vitória  
**Orientadores:** Prof. Fernando Helton e Prof. Michel de Deus

---

## 📋 1ª Entrega — Especificação de Requisitos

### Problema e Objetivo
* **Problema:** Os pedidos chegavam exclusivamente por mensagens soltas no WhatsApp, dificultando a organização nos horários de pico, o controle de adicionais e o fechamento diário do caixa.
* **Objetivo:** Centralizar o cardápio digital, a montagem de pedidos com cálculo automático de cotas/adicionais, o painel de acompanhamento da equipe e o histórico financeiro em uma única plataforma web responsiva.

### Perfis de Acesso
1. **CLIENTE:** Consulta o cardápio, monta pedidos personalizados, acompanha o status das suas solicitações e envia o resumo formatado para o WhatsApp da loja.
2. **ATENDENTE:** Visualiza a fila de pedidos por ordem de chegada, atualiza o status de preparo/entrega, controla o status de abertura/fechamento da loja e registra o fechamento do caixa.
3. **ADMIN (Administrador):** Possui acesso total, incluindo cadastro/edição/pausa de produtos e adicionais, gerenciamento de usuários/perfis e consulta ao histórico de fechamentos de caixa.

### Requisitos Funcionais (RF)
* **RF01:** Permitir o cadastro de novos clientes e o login com autenticação.
* **RF02:** Exibir o cardápio digital apenas com produtos e adicionais disponíveis, além do status em tempo real da loja (horários de funcionamento, intervalo diário das 17h às 19h e folga às terças).
* **RF03:** Permitir a montagem de pedidos no carrinho com escolha de embalagem, base, múltiplos adicionais/frutas (com cota grátis por tamanho e cobrança automática de excedentes) e cálculo do total.
* **RF04:** Registrar endereço de entrega/retirada e forma de pagamento (Pix, dinheiro com troco, cartão ou pagamento dividido).
* **RF05:** Gerar link direto para o WhatsApp da loja com o resumo formatado do pedido registrado.
* **RF06:** Permitir ao cliente acompanhar o histórico e o status de seus próprios pedidos.
* **RF07:** Permitir à equipe visualizar todos os pedidos e atualizar o status de preparo/entrega.
* **RF08:** Registrar o fechamento diário do caixa com data, valor final, observação e responsável.
* **RF09:** Permitir ao administrador cadastrar, editar e pausar produtos e adicionais.
* **RF10:** Permitir ao administrador gerenciar usuários e alterar perfis de acesso.

### Requisitos Não Funcionais (RNF)
* **RNF01 (Segurança):** Armazenar senhas criptografadas com BCrypt e restringir rotas conforme os perfis (`ADMIN`, `ATENDENTE`, `CLIENTE`) via Spring Security.
* **RNF02 (Usabilidade e Responsividade):** Interface adaptável a dispositivos móveis e computadores utilizando Bootstrap 5.
* **RNF03 (Persistência e Integridade):** Armazenamento em banco relacional MySQL com relacionamentos `1:N` e `N:N` via Spring Data JPA.

### Histórias de Usuário
* *"Como **cliente**, quero montar meu açaí escolhendo tamanho, adicionais, endereço e forma de pagamento, para finalizar meu pedido rapidamente e enviar o resumo pronto no WhatsApp da loja."*
* *"Como **atendente**, quero visualizar os pedidos recebidos por ordem de chegada e atualizar o status de preparo e entrega, para organizar a fila de atendimento e informar o cliente."*
* *"Como **administrador(a)**, quero gerenciar produtos, adicionais, perfis de acesso e registrar o fechamento diário do caixa, para manter o cardápio atualizado e controlar o movimento financeiro da loja."*

---

## 🔄 2ª Entrega — Processo de Desenvolvimento e Modelagem

### Metodologia Ágil: Kanban
A equipe adotou o método **Kanban** com quadro visual dividido em **A Fazer**, **Em Andamento** e **Concluído**, com atribuição clara de responsáveis por tarefa. A escolha justifica-se pelo fluxo contínuo de entregas incrementais e pela facilidade de sincronizar alterações de código entre as integrantes via GitHub.

### Modelagem de Dados (Entidades Principais)
* `USUARIO` (1:N com `PEDIDO` e `FECHAMENTO_CAIXA`)
* `PEDIDO` (1:N com `ITEM_PEDIDO`)
* `ITEM_PEDIDO` (N:1 com `PRODUTO` e N:N com `ADICIONAL` via `ITEM_PEDIDO_ADICIONAL`)
* `PRODUTO`, `ADICIONAL` e `FECHAMENTO_CAIXA`

---

## 🏗️ 3ª Entrega — Arquitetura do Sistema

### Diagrama da Arquitetura

```mermaid
flowchart LR
    subgraph CLIENTE["1. Camada de Apresentação (Frontend)"]
        UI["Navegador Web (PC / Celular)<br/>HTML5, CSS3, Bootstrap 5, JS e Thymeleaf"]
    end

    subgraph BACKEND["2. Servidor de Aplicação (Backend - Spring Boot)"]
        SEC["Spring Security<br/>(Autenticação BCrypt & Autorização por Perfil)"]
        CTRL["Controllers (MVC & REST)<br/>Home, ClientePedido, Painel, Admin, LojaStatus"]
        REPO["Repositories (Spring Data JPA)<br/>Usuario, Produto, Adicional, Pedido, FechamentoCaixa"]
    end

    subgraph DADOS["3. Camada de Persistência (Banco de Dados)"]
        DB[("MySQL Relacional<br/>Tabelas 1:N e N:N")]
    end

    EXT["API Externa: WhatsApp Web / App<br/>(Resumo formatado do pedido)"]

    UI <-->|"Requisições HTTP / JSON (Fetch API)"| SEC
    SEC --> CTRL
    CTRL <-->|"Objetos Java (Entities / Model)"| REPO
    REPO <-->|"SQL / Hibernate ORM"| DB
    UI -.->|"Redirecionamento wa.me"| EXT
