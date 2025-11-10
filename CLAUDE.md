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

### Empacotar WAR para deploy
```bash
mvn package
```
Arquivo WAR estará em: `target/vraptor-crud-exemplo.war`

### Deploy no Tomcat
Copie o WAR para `$CATALINA_HOME/webapps/` e inicie o Tomcat.

### Configurar banco de dados
```bash
mysql -u root -p < database.sql
```

## Configuração

### Banco de Dados
Edite `src/main/resources/hibernate.cfg.xml`:
- URL: `jdbc:mysql://localhost:3306/vraptor_crud`
- Usuário: `root`
- Senha: `mysql`

### Estrutura de Diretórios
O projeto usa a estrutura padrão Maven:
- **Código Java**: `src/main/java/`
- **Recursos**: `src/main/resources/`
- **Web**: `src/main/webapp/`
- **WEB-INF**: `src/main/webapp/WEB-INF/`

## Arquitetura

### Fluxo de Processamento de Requisições

1. **Requisição HTTP chega** → VRaptor Filter
2. **VRaptorInitialized Event** → `HibernateUtil.init()` inicializa SessionFactory (apenas na primeira vez)
3. **HibernateInterceptor.intercept()** → Abre Session via `HibernateUtil.openSession()`
4. **TransactionInterceptor.intercept()** → Inicia transação
5. **Controller** executa lógica de negócio
6. **TransactionInterceptor** → Commit (sucesso) ou Rollback (exceção)
7. **RequestSucceded Event** → `HibernateInterceptor.after()` fecha Session via `HibernateUtil.closeCurrentSession()`

### VRaptor 4 - Configuração Importante

**VRaptor 4.2.0-RC2 se auto-registra via Servlet 3.0+**. O `web.xml` deve conter APENAS:
- Listener do Weld: `org.jboss.weld.environment.servlet.Listener`
- Parâmetros de configuração do VRaptor

**NÃO adicione** filtro manual do VRaptor no web.xml - ele se registra automaticamente!

### Padrão de Interceptors (VRaptor 4)

Interceptors no VRaptor 4 devem:
- Implementar interface `br.com.caelum.vraptor.interceptor.Interceptor`
- Usar anotação `@Intercepts`
- Ter escopo `@RequestScoped`
- Implementar `accepts()` e `intercept()`

**Exemplo correto:**
```java
@RequestScoped
@Intercepts
public class HibernateInterceptor implements Interceptor {
    @Override
    public boolean accepts(ControllerMethod method) {
        return true;
    }

    @Override
    public void intercept(InterceptorStack stack, ControllerMethod method, Object controllerInstance) {
        HibernateUtil.openSession();
        stack.next(method, controllerInstance);
    }

    public void after(@Observes RequestSucceded event) {
        HibernateUtil.closeCurrentSession();
    }
}
```

**Ordem de execução:** Use `@Intercepts(after = OutroInterceptor.class)` para controlar ordem.

### HibernateUtil - Padrão ThreadLocal

O `HibernateUtil` usa **ThreadLocal** para armazenar a Session:

```java
@ApplicationScoped
public class HibernateUtil {
    private static SessionFactory sessionFactory;
    private static ThreadLocal<Session> sessions = new ThreadLocal<>();

    public void init(@Observes VRaptorInitialized event) {
        // Inicializa SessionFactory quando VRaptor inicia
    }

    public static Session openSession() {
        // Abre ou retorna Session da thread atual
    }

    public static void closeCurrentSession() {
        // Fecha Session da thread atual
    }

    public static Session currentSession() {
        // Retorna Session da thread atual
    }
}
```

**DAOs obtêm Session via:** `HibernateUtil.currentSession()` (não via injeção `@Inject`)

### Padrão DAO Genérico

```java
public abstract class HibernateDao<T> {
    private Session getSession() {
        return HibernateUtil.currentSession();
    }

    public void salva(T entidade) {
        getSession().persist(entidade);
    }
    // ... outros métodos CRUD
}
```

DAOs específicos estendem `HibernateDao<Entidade>`.

### CDI e Eventos

O projeto usa eventos CDI para gerenciar ciclo de vida:
- **VRaptorInitialized**: Inicializa SessionFactory
- **RequestSucceded**: Fecha Session após requisição bem-sucedida

## Dependências Críticas

### JBoss Logging - Conflito de Versões

**IMPORTANTE**: Hibernate 5.6 requer jboss-logging 3.3.1+, mas Weld 2.1.2 traz versão antiga.

**Solução**: Excluir jboss-logging de todas as dependências e adicionar versão explícita:

```xml
<!-- Em weld-servlet-core, weld-core-impl, hibernate-core, hibernate-c3p0 -->
<exclusions>
    <exclusion>
        <artifactId>jboss-logging</artifactId>
        <groupId>org.jboss.logging</groupId>
    </exclusion>
</exclusions>

<!-- Adicionar versão explícita -->
<dependency>
    <groupId>org.jboss.logging</groupId>
    <artifactId>jboss-logging</artifactId>
    <version>3.3.1.Final</version>
</dependency>
```

### Bean Validation

Use `hibernate-validator-cdi` (não `hibernate-validator`):
```xml
<dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-validator-cdi</artifactId>
    <version>5.1.1.Final</version>
</dependency>
```

A versão CDI já fornece integração automática com CDI, eliminando necessidade de producers manuais.

### Hibernate C3P0

Hibernate 5.6+ detecta C3P0 automaticamente. **NÃO configure** `hibernate.connection.provider_class` no hibernate.cfg.xml.

Apenas adicione a dependência:
```xml
<dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-c3p0</artifactId>
    <version>${hibernate.version}</version>
</dependency>
```

## Troubleshooting

### Erro: "Dependencies were not set. Do you have a Weld/CDI listener setup?"

**Causa**: VRaptor não encontrou listener do Weld no web.xml.

**Solução**: Verificar web.xml tem:
```xml
<listener>
    <listener-class>org.jboss.weld.environment.servlet.Listener</listener-class>
</listener>
```

### Erro: "NoSuchMethodError: org.jboss.logging.Logger.debugf"

**Causa**: Conflito de versão do jboss-logging.

**Solução**: Adicionar exclusões e versão explícita 3.3.1.Final (veja seção Dependências Críticas).

### Erro: "Unable to create requested service [ConnectionProvider]"

**Causa**: Classe antiga do C3P0 configurada no hibernate.cfg.xml.

**Solução**: Remover linha `<property name="hibernate.connection.provider_class">` - detectado automaticamente.

### Erro: "Unsatisfied dependencies for type Validator"

**Causa**: Usando `hibernate-validator` ao invés de `hibernate-validator-cdi`.

**Solução**: Trocar dependência para `hibernate-validator-cdi` versão 5.1.1.Final.

## Convenções de Roteamento

- `GrupoController` → `/grupos`
- `index()` → `/grupos`
- `novo()` → `/grupos/novo`
- `edita(Long id)` → `/grupos/{id}`
- Anotações: `@Get`, `@Post`, `@Put`, `@Delete`

## Resolução de Views

- Controller: `GrupoController.index()`
- View: `/WEB-INF/jsp/grupos/index.jsp`
- Layouts: `/WEB-INF/jsp/layout/`

## Dicas Importantes

1. **Nunca adicione filtro do VRaptor manualmente** no web.xml - ele se auto-registra
2. **Session é ThreadLocal** - obtida via `HibernateUtil.currentSession()`
3. **Interceptors implementam interface** `Interceptor` (não usam `@AroundCall`)
4. **Fechamento de Session** via evento `@Observes RequestSucceded`
5. **Dependências do Weld e Hibernate** devem excluir jboss-logging
6. **Use hibernate-validator-cdi** para Bean Validation com CDI
7. **C3P0 é auto-detectado** no Hibernate 5.6+ (não configure provider_class)
8. **Estrutura de pastas** deve seguir padrão Maven (`src/main/webapp`, não `WebContent`)
