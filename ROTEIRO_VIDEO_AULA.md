# Roteiro para Vídeo-Aula: VRaptor 4 + Hibernate CRUD Completo

## Informações Gerais

- **Duração Estimada**: 60-90 minutos
- **Nível**: Intermediário
- **Pré-requisitos**: Java básico, conhecimento de SQL, conceitos de MVC

## Objetivos da Aula

Ao final desta aula, o aluno será capaz de:
1. Configurar um projeto VRaptor 4 do zero
2. Integrar Hibernate para persistência de dados
3. Criar um CRUD completo com relacionamentos
4. Implementar interceptors e conversores customizados
5. Criar views responsivas com Bootstrap
6. Desenvolver uma API RESTful básica

---

## Estrutura da Vídeo-Aula

### Módulo 1: Introdução (5 minutos)

#### 1.1. Apresentação do Projeto
- Mostrar a aplicação funcionando
- Demonstrar as principais funcionalidades (CRUD de grupos e produtos)
- Apresentar a arquitetura geral

#### 1.2. Tecnologias Utilizadas
- VRaptor 4 (Framework MVC brasileiro)
- Hibernate 5 (ORM)
- MySQL 8 (Banco de dados)
- Bootstrap 5 (Frontend)
- CDI/Weld (Injeção de dependências)

#### 1.3. O que Vamos Construir
- Sistema de gestão de produtos e grupos
- CRUD completo
- Dashboard com estatísticas
- API RESTful

---

### Módulo 2: Configuração do Ambiente (10 minutos)

#### 2.1. Pré-requisitos
```bash
# Verificar instalações
java -version    # JDK 8+
mvn -version     # Maven 3.6+
mysql --version  # MySQL 8+
```

#### 2.2. Criar Estrutura do Projeto
```bash
# Criar diretórios
mkdir vraptor-crud-exemplo
cd vraptor-crud-exemplo
```

#### 2.3. Configurar pom.xml
- Mostrar dependências principais:
  - VRaptor 4.2.0-RC2
  - Hibernate 5.6.10
  - MySQL Connector 8.0.24
  - Weld (CDI)
  - Bootstrap (via CDN)

**Pontos Importantes:**
- Explicar o que é cada dependência
- Mostrar versões compatíveis
- Explicar o escopo das dependências (provided, compile)

#### 2.4. Configurar Banco de Dados
```sql
-- Executar database.sql
CREATE DATABASE vraptor_crud;
USE vraptor_crud;
-- Criar tabelas grupo e produto
```

**Pontos Importantes:**
- Explicar o modelo de dados
- Mostrar relacionamento 1:N entre Grupo e Produto
- Explicar índices criados

---

### Módulo 3: Camada de Modelo (10 minutos)

#### 3.1. Criar Entidade Grupo
```java
@Entity
@Table(name = "grupo")
@Data // Lombok
public class Grupo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    @Size(max = 100)
    private String nome;

    @Size(max = 500)
    private String descricao;

    @OneToMany(mappedBy = "grupo")
    private List<Produto> produtos;
}
```

**Explicar:**
- Anotações JPA (@Entity, @Table, @Id)
- Estratégia de geração de ID (IDENTITY)
- Validações Bean Validation (@NotEmpty, @Size)
- Relacionamento OneToMany
- Lombok para reduzir código boilerplate

#### 3.2. Criar Entidade Produto
```java
@Entity
@Table(name = "produto")
@Data
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    @Size(min = 3, max = 200)
    private String nome;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal valor;

    @Size(max = 1000)
    private String descricao;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "grupo_id")
    private Grupo grupo;
}
```

**Explicar:**
- Por que usar BigDecimal para valores monetários
- Relacionamento ManyToOne
- Validações de valor mínimo/máximo
- Foreign key com @JoinColumn

---

### Módulo 4: Camada DAO (12 minutos)

#### 4.1. Configurar Hibernate
```xml
<!-- hibernate.cfg.xml -->
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/vraptor_crud
</property>
<property name="hibernate.show_sql">true</property>
<property name="hibernate.hbm2ddl.auto">update</property>
```

**Explicar:**
- Propriedades de conexão
- show_sql para debug
- hbm2ddl.auto (validate, update, create)
- Dialeto MySQL8

#### 4.2. Criar HibernateUtil
```java
@ApplicationScoped
public class HibernateUtil {
    private SessionFactory sessionFactory;

    @PostConstruct
    public void init() {
        // Criar SessionFactory
    }

    @Produces
    public Session getSession() {
        // Retornar Session do request
    }
}
```

**Explicar:**
- Pattern Singleton para SessionFactory
- @ApplicationScoped do CDI
- @Produces para injetar Session
- Session-per-Request pattern

#### 4.3. Criar HibernateDao Genérico
```java
public abstract class HibernateDao<T> {
    @Inject
    private Session session;

    public void salva(T entidade) { }
    public T atualiza(T entidade) { }
    public void remove(T entidade) { }
    public T buscaPorId(Long id) { }
    public List<T> listaTodos() { }
}
```

**Explicar:**
- Vantagens de DAO genérico
- Uso de Generics Java
- Reflection para descobrir tipo T
- Métodos CRUD reutilizáveis

#### 4.4. Criar GrupoDao e ProdutoDao
```java
@RequestScoped
public class GrupoDao extends HibernateDao<Grupo> {
    public List<Grupo> listaOrdenadoPorNome() { }
    public boolean existeGrupoComNome(String nome) { }
}
```

**Explicar:**
- Extensão da classe base
- Métodos específicos de negócio
- @RequestScoped para nova instância por requisição
- Criteria API do Hibernate

---

### Módulo 5: Interceptors (10 minutos)

#### 5.1. HibernateInterceptor
```java
@Intercepts
public class HibernateInterceptor {
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        // Abrir session
        stack.next();
        // Fechar session
    }
}
```

**Explicar:**
- O que são interceptors
- @Intercepts do VRaptor
- @AroundCall para envolver execução
- Padrão Session-per-Request

#### 5.2. TransactionInterceptor
```java
@Intercepts
public class TransactionInterceptor {
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        Transaction tx = session.beginTransaction();
        try {
            stack.next();
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            throw e;
        }
    }
}
```

**Explicar:**
- Gerenciamento automático de transações
- Commit em sucesso
- Rollback em erro
- Try-catch-finally

#### 5.3. LogInterceptor
```java
@Intercepts
public class LogInterceptor {
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        long start = System.currentTimeMillis();
        logger.info(">>> Iniciando: {}", request.getURI());

        stack.next();

        long time = System.currentTimeMillis() - start;
        logger.info("<<< Finalizado em: {}ms", time);
    }
}
```

**Explicar:**
- Log de todas as requisições
- Medição de tempo de execução
- Informações úteis para debug

---

### Módulo 6: Converters (5 minutos)

#### 6.1. BigDecimalConverter
```java
@Convert(BigDecimal.class)
@ApplicationScoped
public class BigDecimalConverter implements Converter<BigDecimal> {
    @Override
    public BigDecimal convert(String value) {
        // Aceita 1.234,56 ou 1234.56
        // Converte para BigDecimal
    }
}
```

**Explicar:**
- Converter do VRaptor
- Conversão de string para BigDecimal
- Suporte a formato brasileiro (1.234,56)
- @ApplicationScoped para reutilização

---

### Módulo 7: Controllers (15 minutos)

#### 7.1. IndexController
```java
@Controller
public class IndexController {
    @Inject
    private Result result;

    @Path("/")
    public void index() {
        // Buscar estatísticas
        result.include("totalGrupos", totalGrupos);
        result.include("totalProdutos", totalProdutos);
    }
}
```

**Explicar:**
- @Controller do VRaptor
- @Path para definir rotas
- @Inject do CDI
- Result para passar dados para view

#### 7.2. GrupoController - Listar
```java
@Controller
@Path("/grupos")
public class GrupoController {
    @Get("")
    public void index() {
        List<Grupo> grupos = dao.listaTodos();
        result.include("grupos", grupos);
    }
}
```

**Explicar:**
- @Get para método HTTP
- Convenção sobre configuração (view automática)
- Inclusão de dados no Result

#### 7.3. GrupoController - Cadastrar
```java
@Post("")
public void adiciona(@Valid Grupo grupo) {
    validator.onErrorRedirectTo(this).novo();

    dao.salva(grupo);
    result.include("mensagem", "Grupo cadastrado!");
    result.redirectTo(this).index();
}
```

**Explicar:**
- @Post para criar
- @Valid para validação automática
- validator.onErrorRedirectTo()
- Mensagens de sucesso
- Redirecionamento após salvar

#### 7.4. GrupoController - Editar
```java
@Get("/{id}")
public void edita(Long id) {
    Grupo grupo = dao.buscaPorId(id);
    result.include("grupo", grupo);
}

@Put("/{grupo.id}")
public void atualiza(@Valid Grupo grupo) {
    validator.onErrorRedirectTo(this).edita(grupo.getId());
    dao.atualiza(grupo);
    result.redirectTo(this).index();
}
```

**Explicar:**
- Path parameters {id}
- @Put para atualizar
- Binding automático de objetos
- Reutilização do formulário

#### 7.5. GrupoController - Excluir
```java
@Delete("/{id}")
public void remove(Long id) {
    Grupo grupo = dao.buscaPorId(id);

    if (grupo.getQuantidadeProdutos() > 0) {
        validator.add(new SimpleMessage("erro", "Grupo tem produtos"));
        validator.onErrorRedirectTo(this).index();
    }

    dao.remove(grupo);
    result.redirectTo(this).index();
}
```

**Explicar:**
- @Delete para remover
- Validação de regra de negócio
- Mensagens de erro

#### 7.6. GrupoController - API JSON
```java
@Get("/json")
public void json() {
    List<Grupo> grupos = dao.listaTodos();
    result.use(Results.json())
          .from(grupos)
          .serialize();
}
```

**Explicar:**
- API RESTful
- Results.json() para serialização
- Serialização automática de objetos

#### 7.7. ProdutoController
```java
@Controller
@Path("/produtos")
public class ProdutoController {
    // Mesma estrutura do GrupoController
    // + filtro por grupo
    // + busca por nome
}
```

**Explicar:**
- Reutilização da mesma estrutura
- Filtros adicionais
- Query parameters

---

### Módulo 8: Views JSP (12 minutos)

#### 8.1. Layout - Header
```jsp
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <!-- Menu de navegação -->
</nav>
```

**Explicar:**
- JSTL core taglib
- Bootstrap navbar
- Includes reutilizáveis
- Mensagens de sucesso/erro

#### 8.2. Layout - Footer
```jsp
<footer class="footer">
    <!-- Rodapé comum -->
</footer>
<script src="...bootstrap.bundle.min.js"></script>
```

**Explicar:**
- Scripts no final (performance)
- Bootstrap JS
- JavaScript customizado

#### 8.3. Index - Dashboard
```jsp
<jsp:include page="../layout/header.jsp"/>

<!-- Cards de estatísticas -->
<div class="card">
    <h2>${totalGrupos}</h2>
</div>

<jsp:include page="../layout/footer.jsp"/>
```

**Explicar:**
- Includes de layout
- Expression Language ${variavel}
- Cards responsivos

#### 8.4. Grupos - Listagem
```jsp
<c:forEach items="${grupos}" var="grupo">
    <tr>
        <td>${grupo.id}</td>
        <td>${grupo.nome}</td>
        <td>
            <a href="${pageContext.request.contextPath}/grupos/${grupo.id}">
                Editar
            </a>
        </td>
    </tr>
</c:forEach>
```

**Explicar:**
- c:forEach para iterar
- EL para acessar propriedades
- pageContext.request.contextPath
- Links dinâmicos

#### 8.5. Grupos - Formulário
```jsp
<form action="${grupo != null ? '/grupos/'.concat(grupo.id) : '/grupos'}"
      method="POST">

    <c:if test="${grupo != null}">
        <input type="hidden" name="_method" value="PUT">
    </c:if>

    <input type="text" name="grupo.nome" value="${grupo.nome}">
    <textarea name="grupo.descricao">${grupo.descricao}</textarea>

    <button type="submit">Salvar</button>
</form>
```

**Explicar:**
- Reutilização de formulário (novo/editar)
- c:if para condicionais
- _method hidden para PUT
- Binding de objetos (grupo.nome)
- Bootstrap form classes

#### 8.6. Produtos - Formulário com Dropdown
```jsp
<select name="produto.grupo.id">
    <option value="">Selecione...</option>
    <c:forEach items="${grupos}" var="grupo">
        <option value="${grupo.id}"
                ${produto.grupo.id == grupo.id ? 'selected' : ''}>
            ${grupo.nome}
        </option>
    </c:forEach>
</select>
```

**Explicar:**
- Select com dados dinâmicos
- Opção pré-selecionada
- Binding de relacionamento

---

### Módulo 9: CSS e Frontend (5 minutos)

#### 9.1. Bootstrap CDN
```html
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
```

**Explicar:**
- CDN vs local
- Vantagens do Bootstrap
- Classes principais (btn, card, table, etc)

#### 9.2. CSS Customizado
```css
.card:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}
```

**Explicar:**
- Transições CSS
- Hover effects
- Responsividade
- Variáveis CSS

#### 9.3. JavaScript
```javascript
function confirmarExclusao() {
    return confirm('Tem certeza?');
}
```

**Explicar:**
- Confirmação de exclusão
- Validações client-side
- Auto-dismiss de alertas

---

### Módulo 10: Testando a Aplicação (8 minutos)

#### 10.1. Executar Aplicação
```bash
mvn clean install
mvn tomcat7:run
```

#### 10.2. Testar CRUD de Grupos
1. Acessar /grupos
2. Criar novo grupo "Eletrônicos"
3. Editar grupo
4. Tentar excluir (mostrar validação)
5. Ver em JSON (/grupos/json)

#### 10.3. Testar CRUD de Produtos
1. Criar produto "Notebook"
2. Associar ao grupo "Eletrônicos"
3. Editar valor (mostrar conversão de moeda)
4. Filtrar por grupo
5. Buscar por nome
6. Ver em JSON

#### 10.4. Testar Dashboard
1. Ver estatísticas atualizadas
2. Produtos em destaque
3. Grupos recentes

#### 10.5. Testar Validações
1. Tentar salvar sem nome (validação)
2. Tentar salvar sem grupo (validação)
3. Tentar salvar valor inválido
4. Excluir grupo com produtos

---

### Módulo 11: Conclusão (3 minutos)

#### 11.1. Recapitular
- Configuração do VRaptor 4
- Integração com Hibernate
- CRUD completo
- Interceptors e Converters
- Views responsivas
- API RESTful

#### 11.2. Próximos Passos
- Autenticação e autorização
- Paginação
- Upload de arquivos
- Testes unitários
- Deploy em produção

#### 11.3. Recursos Adicionais
- Documentação VRaptor: vraptor.org
- GitHub do projeto
- Canal do YouTube
- Grupo/Fórum de discussão

---

## Dicas para Gravação

### Antes da Gravação
- [ ] Testar todo o código
- [ ] Preparar banco com dados limpos
- [ ] Fechar aplicações desnecessárias
- [ ] Configurar resolução de tela (1920x1080)
- [ ] Ajustar fonte do editor (tamanho 16-18)
- [ ] Testar microfone e áudio

### Durante a Gravação
- [ ] Falar devagar e claramente
- [ ] Pausar entre tópicos importantes
- [ ] Mostrar código E resultado no navegador
- [ ] Explicar o "porquê", não apenas o "como"
- [ ] Usar zoom quando necessário
- [ ] Destacar pontos importantes com marcador

### Após a Gravação
- [ ] Editar erros e pausas longas
- [ ] Adicionar marcações de tempo (timestamps)
- [ ] Criar miniaturas atrativas
- [ ] Escrever descrição completa
- [ ] Adicionar links úteis na descrição
- [ ] Criar timestamps nos comentários

---

## Timestamps Sugeridos

```
00:00 - Introdução
05:00 - Configuração do Ambiente
15:00 - Camada de Modelo (Entidades)
25:00 - Camada DAO (Persistência)
37:00 - Interceptors
42:00 - Converters
47:00 - Controllers (CRUD)
62:00 - Views JSP
74:00 - CSS e Frontend
79:00 - Testando a Aplicação
87:00 - Conclusão e Próximos Passos
```

---

## Checklist Final

Antes de publicar, verificar:
- [ ] Código está no GitHub
- [ ] README.md está completo
- [ ] database.sql funciona
- [ ] Aplicação compila sem erros
- [ ] Todos os CRUDs funcionam
- [ ] Validações estão funcionando
- [ ] Views estão responsivas
- [ ] API JSON está funcionando
- [ ] Logs estão sendo gerados
- [ ] Documentação está clara

---

## Materiais Complementares

### Para Disponibilizar
1. **Código-fonte completo** - GitHub
2. **Slides da apresentação** - PDF
3. **Script SQL** - database.sql
4. **Lista de dependências** - pom.xml
5. **Cheat sheet** - Comandos principais

### Links Úteis
- VRaptor: http://www.vraptor.org/
- Hibernate: https://hibernate.org/
- Bootstrap: https://getbootstrap.com/
- MySQL: https://dev.mysql.com/

---

Boa gravação e bom ensino! 🎥👨‍🏫
