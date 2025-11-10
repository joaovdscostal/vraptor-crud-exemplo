# CLAUDE.md

Este arquivo fornece orientações para o Claude Code (claude.ai/code) ao trabalhar com código neste repositório.

## Visão Geral do Projeto

Esta é uma aplicação educacional de CRUD com VRaptor 4 + Hibernate que demonstra uma aplicação web completa com:
- **VRaptor 4.2.0-RC2**: Framework MVC brasileiro
- **Hibernate 5.6.10**: ORM para persistência de dados
- **MySQL 8**: Banco de dados relacional
- **CDI (Weld 2.1.2)**: Injeção de dependências
- **Bootstrap 5**: Frontend responsivo

A aplicação gerencia duas entidades: **Grupos** (categorias de produtos) e **Produtos** com relacionamento um-para-muitos.

## Comandos de Build e Execução

### Compilar o projeto
```bash
mvn clean install
```

### Executar com plugin Maven do Tomcat
```bash
mvn tomcat7:run
```
Acessar em: http://localhost:8080

### Empacotar WAR para deploy
```bash
mvn package
```
Arquivo WAR estará em: `target/vraptor-crud-exemplo.war`

### Configurar banco de dados
```bash
mysql -u root -p < database.sql
```

## Configuração

### Conexão com Banco de Dados
Edite `src/main/resources/hibernate.cfg.xml`:
- Padrão: `jdbc:mysql://localhost:3306/vraptor_crud`
- Usuário: `root`
- Senha: `mysql` (altere conforme necessário)

## Arquitetura

### Fluxo de Processamento de Requisições

O VRaptor usa um padrão de **cadeia de interceptors** para processar requisições:

1. **Requisição HTTP chega**
2. **HibernateInterceptor** (`src/main/java/br/com/exemplo/interceptor/HibernateInterceptor.java`)
   - Abre a Session do Hibernate (padrão Session-per-Request)
   - Session é armazenada no CDI e injetada nos DAOs
3. **TransactionInterceptor** (`src/main/java/br/com/exemplo/interceptor/TransactionInterceptor.java`)
   - Inicia transação de banco de dados
   - Envolve a execução do controller
4. **Controller** executa lógica de negócio
5. **TransactionInterceptor** faz commit (sucesso) ou rollback (exceção)
6. **HibernateInterceptor** fecha a Session do Hibernate
7. **Response** é renderizado

Isso garante gerenciamento adequado de recursos e tratamento automático de transações.

### Padrão DAO Genérico

O projeto usa um padrão de **classe base DAO genérica**:

- `HibernateDao<T>` (`src/main/java/br/com/exemplo/dao/HibernateDao.java`): Classe base abstrata com operações CRUD comuns
  - Usa Generics do Java e Reflection para determinar tipo da entidade em tempo de execução
  - Session é injetada via CDI (`@Inject private Session session`)
  - Fornece: `salva()`, `atualiza()`, `remove()`, `buscaPorId()`, `listaTodos()`, `buscaPorCampo()`, `buscaPorTexto()`

DAOs específicos estendem essa classe base e adicionam métodos específicos da entidade.

### Convenção de Roteamento do VRaptor

VRaptor usa **convenção sobre configuração** para roteamento de URLs:

- Nome da classe Controller determina caminho base: `GrupoController` → `/grupos`
- Nome do método determina ação: `index()` → `/grupos`, `novo()` → `/grupos/novo`
- Parâmetros do método viram parâmetros de URL: `edita(Long id)` → `/grupos/{id}`
- Métodos HTTP mapeados via anotações: `@Get`, `@Post`, `@Put`, `@Delete`

### CDI e Injeção de Dependências

A aplicação usa CDI para injeção de dependências:
- `beans.xml` em `WEB-INF/` habilita CDI
- Listener do Weld em `web.xml` inicializa container CDI
- Use `@Inject` para injeção de dependências
- Session do Hibernate tem escopo de requisição e é gerenciada por interceptors

### Resolução de Views

VRaptor resolve views por convenção:
- Controller: `GrupoController.index()` → View: `/WEB-INF/jsp/grupos/index.jsp`
- Views ficam em `src/main/webapp/WEB-INF/jsp/{controller}/{action}.jsp`
- Layouts compartilhados em `src/main/webapp/WEB-INF/jsp/layout/`

## Padrões Principais Utilizados

### Interceptors
Localizados em `src/main/java/br/com/exemplo/interceptor/`:
- **HibernateInterceptor**: Gerencia ciclo de vida da Session (abrir/fechar)
- **TransactionInterceptor**: Gerencia transações de banco de dados (begin/commit/rollback)
- **LogInterceptor**: Registra informações de requisição/resposta
- **AuthInterceptor**: Autenticação/autorização (se implementado)

Interceptors usam anotações `@Intercepts` e `@AroundCall`.

### Converters
Localizados em `src/main/java/br/com/exemplo/converter/`:
- Conversores de tipo customizados para binding de parâmetros de requisição
- Exemplo: `BigDecimalConverter` trata formatação decimal com suporte a locale

### Entidades do Modelo
Localizadas em `src/main/java/br/com/exemplo/model/`:
- Entidades JPA com anotações Hibernate
- Usam Lombok `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` para reduzir boilerplate
- Relacionamentos definidos com `@ManyToOne`, `@OneToMany`, etc.

## Notas Importantes

### Configuração do Hibernate
- Usa **Criteria API depreciada** (estilo pré-JPA 2.0) - intencional para fins educacionais
- `hibernate.hbm2ddl.auto` definido como `update` - mudanças nas entidades atualizarão schema automaticamente
- Connection pooling C3P0 configurado em `hibernate.cfg.xml`

### Gerenciamento de Session
- Session tem **escopo de requisição** (uma session por requisição HTTP)
- Session é gerenciada pelo HibernateInterceptor, nunca abra/feche manualmente em DAOs ou Controllers
- Session é injetada via CDI: `@Inject private Session session`

### Gerenciamento de Transações
- Transações são **automáticas** via TransactionInterceptor
- Todos os métodos de controller rodam dentro de uma transação
- Exceções disparam rollback automático

### Dicas de Desenvolvimento
- Ao adicionar novas entidades, classes são auto-descobertas pelo Hibernate (não precisa mapeamento manual em hibernate.cfg.xml)
- Controllers devem focar em questões HTTP e delegar para DAOs o acesso a dados
- Use objeto `Result` (injetado em controllers) para redirects e dados de view
- Para respostas JSON, use serialização JSON integrada do VRaptor ou Gson
