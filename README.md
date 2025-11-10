# VRaptor 4 CRUD Exemplo

Sistema completo de CRUD desenvolvido com VRaptor 4 + Hibernate para fins educacionais. Este projeto demonstra todas as principais funcionalidades do framework VRaptor e boas práticas de desenvolvimento web com Java.

## Sobre o Projeto

Este é um projeto educacional criado para demonstrar:

- ✅ **CRUD Completo** - Create, Read, Update, Delete
- ✅ **VRaptor 4.2.0** - Framework MVC brasileiro
- ✅ **Hibernate 5.6** - ORM para persistência
- ✅ **MySQL 8** - Banco de dados relacional
- ✅ **CDI (Weld)** - Injeção de dependências
- ✅ **Bean Validation** - Validação de dados
- ✅ **Bootstrap 5** - Interface responsiva
- ✅ **Interceptors** - Log, Transação, Hibernate Session
- ✅ **Converters** - Conversão customizada (BigDecimal)
- ✅ **RESTful API** - Endpoints JSON

## Modelo de Dados

### Entidades

**Grupo** (Categoria de Produtos)
- `id` - Identificador único
- `nome` - Nome do grupo (único, obrigatório)
- `descricao` - Descrição do grupo

**Produto**
- `id` - Identificador único
- `nome` - Nome do produto (obrigatório)
- `valor` - Preço do produto (BigDecimal)
- `descricao` - Descrição detalhada
- `grupo_id` - Chave estrangeira para Grupo

### Relacionamento

```
Grupo (1) ----< (N) Produto
```

Um grupo pode ter vários produtos, mas cada produto pertence a apenas um grupo.

## Tecnologias Utilizadas

### Backend
- **Java 8+** - Linguagem de programação
- **VRaptor 4.2.0-RC2** - Framework MVC
- **Hibernate 5.6.10** - ORM (Object-Relational Mapping)
- **Weld 2.1.2** - Implementação CDI
- **MySQL Connector 8.0.24** - Driver JDBC
- **Hibernate Validator** - Validação Bean Validation
- **SLF4J + Log4j** - Sistema de logging
- **Lombok** - Redução de código boilerplate
- **Gson** - Serialização JSON

### Frontend
- **JSP** - JavaServer Pages
- **JSTL** - JSP Standard Tag Library
- **Bootstrap 5.3** - Framework CSS responsivo
- **Bootstrap Icons** - Biblioteca de ícones
- **JavaScript** - Interatividade

### Ferramentas
- **Maven** - Gerenciamento de dependências
- **Tomcat 9** - Servidor de aplicação
- **MySQL 8** - Banco de dados

## Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- ☑️ **JDK 8 ou superior** - [Download](https://www.oracle.com/java/technologies/downloads/)
- ☑️ **Maven 3.6+** - [Download](https://maven.apache.org/download.cgi)
- ☑️ **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)
- ☑️ **IDE** - Eclipse, IntelliJ IDEA ou NetBeans

## Instalação e Configuração

### 1. Clone o Repositório

```bash
git clone https://github.com/seu-usuario/vraptor-crud-exemplo.git
cd vraptor-crud-exemplo
```

### 2. Configure o Banco de Dados

#### 2.1. Criar o Banco

Execute o script SQL:

```bash
mysql -u root -p < database.sql
```

Ou abra o arquivo `database.sql` no MySQL Workbench e execute.

#### 2.2. Configurar Conexão

Edite o arquivo `src/main/resources/hibernate.cfg.xml`:

```xml
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/vraptor_crud?useSSL=false&amp;serverTimezone=America/Sao_Paulo&amp;useUnicode=yes&amp;characterEncoding=UTF-8
</property>
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">sua_senha_aqui</property>
```

### 3. Compile o Projeto

```bash
mvn clean install
```

### 4. Execute a Aplicação

#### Opção 1: Maven Tomcat Plugin

```bash
mvn tomcat7:run
```

Acesse: http://localhost:8080

#### Opção 2: Deploy em Tomcat

1. Compile o projeto: `mvn package`
2. Copie o arquivo `target/vraptor-crud-exemplo.war` para `$TOMCAT_HOME/webapps/`
3. Inicie o Tomcat
4. Acesse: http://localhost:8080/vraptor-crud-exemplo

## Estrutura do Projeto

```
vraptor-crud-exemplo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/com/exemplo/
│   │   │       ├── controller/          # Controllers (MVC)
│   │   │       │   ├── IndexController.java
│   │   │       │   ├── GrupoController.java
│   │   │       │   └── ProdutoController.java
│   │   │       ├── dao/                 # Data Access Objects
│   │   │       │   ├── HibernateDao.java (base)
│   │   │       │   ├── GrupoDao.java
│   │   │       │   └── ProdutoDao.java
│   │   │       ├── model/               # Entidades JPA
│   │   │       │   ├── Grupo.java
│   │   │       │   └── Produto.java
│   │   │       ├── interceptor/         # Interceptors
│   │   │       │   ├── HibernateInterceptor.java
│   │   │       │   ├── TransactionInterceptor.java
│   │   │       │   ├── LogInterceptor.java
│   │   │       │   └── AuthInterceptor.java
│   │   │       ├── converter/           # Converters customizados
│   │   │       │   └── BigDecimalConverter.java
│   │   │       └── util/                # Utilitários
│   │   │           └── HibernateUtil.java
│   │   ├── resources/
│   │   │   ├── hibernate.cfg.xml        # Configuração Hibernate
│   │   │   └── log4j.properties         # Configuração Log4j
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── jsp/
│   │       │   │   ├── layout/          # Templates reutilizáveis
│   │       │   │   │   ├── header.jsp
│   │       │   │   │   └── footer.jsp
│   │       │   │   ├── index/           # Página inicial
│   │       │   │   │   └── index.jsp
│   │       │   │   ├── grupos/          # Views de Grupo
│   │       │   │   │   ├── index.jsp
│   │       │   │   │   └── form.jsp
│   │       │   │   └── produtos/        # Views de Produto
│   │       │   │       ├── index.jsp
│   │       │   │       └── form.jsp
│   │       │   ├── beans.xml            # Configuração CDI
│   │       │   └── web.xml              # Deployment Descriptor
│   │       └── css/
│   │           └── style.css            # Estilos customizados
├── pom.xml                              # Configuração Maven
├── database.sql                         # Script do banco
└── README.md                            # Este arquivo
```

## Funcionalidades Implementadas

### Grupos

- ✅ Listar todos os grupos
- ✅ Cadastrar novo grupo
- ✅ Editar grupo existente
- ✅ Excluir grupo (se não tiver produtos)
- ✅ Ver produtos de um grupo
- ✅ API JSON para grupos

### Produtos

- ✅ Listar todos os produtos
- ✅ Cadastrar novo produto
- ✅ Editar produto existente
- ✅ Excluir produto
- ✅ Filtrar produtos por grupo
- ✅ Buscar produtos por nome
- ✅ API JSON para produtos
- ✅ Cálculo de estatísticas (valor total, médio)

### Dashboard

- ✅ Estatísticas gerais
- ✅ Produtos em destaque
- ✅ Grupos recentes
- ✅ Ações rápidas

## Padrões e Boas Práticas

### Arquitetura

- **MVC** - Model-View-Controller
- **DAO Pattern** - Data Access Object
- **Dependency Injection** - CDI/Weld
- **RESTful** - Endpoints seguem convenções REST

### Segurança

- **Validação de Entrada** - Bean Validation
- **SQL Injection** - Prevenido pelo Hibernate (Prepared Statements)
- **XSS** - JSTL escapa HTML automaticamente
- **CSRF** - Implementação básica (pode ser melhorada)

### Performance

- **Connection Pool** - C3P0 para gerenciar conexões
- **Session per Request** - Padrão Hibernate recomendado
- **Lazy Loading** - Relacionamentos carregados sob demanda
- **Índices** - Criados nas colunas mais consultadas

## Endpoints da API

### Grupos

```
GET    /grupos           - Lista todos os grupos (HTML)
GET    /grupos/novo      - Formulário de cadastro (HTML)
POST   /grupos           - Cadastra novo grupo
GET    /grupos/{id}      - Formulário de edição (HTML)
PUT    /grupos/{id}      - Atualiza grupo
DELETE /grupos/{id}      - Remove grupo
GET    /grupos/json      - Lista grupos (JSON)
GET    /grupos/{id}/json - Busca grupo por ID (JSON)
```

### Produtos

```
GET    /produtos              - Lista todos os produtos (HTML)
GET    /produtos/novo         - Formulário de cadastro (HTML)
POST   /produtos              - Cadastra novo produto
GET    /produtos/{id}         - Formulário de edição (HTML)
PUT    /produtos/{id}         - Atualiza produto
DELETE /produtos/{id}         - Remove produto
GET    /produtos/grupo/{id}   - Lista produtos por grupo (HTML)
GET    /produtos/buscar?q=... - Busca produtos por nome (HTML)
GET    /produtos/json         - Lista produtos (JSON)
GET    /produtos/{id}/json    - Busca produto por ID (JSON)
```

## Exemplos de Uso da API

### Listar Grupos (JSON)

```bash
curl http://localhost:8080/grupos/json
```

### Buscar Produto por ID (JSON)

```bash
curl http://localhost:8080/produtos/1/json
```

### Cadastrar Grupo via API

```bash
curl -X POST http://localhost:8080/grupos \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grupo.nome=Eletrônicos&grupo.descricao=Produtos eletrônicos"
```

## Logs

Os logs são salvos em:

- **Console** - Saída padrão (stdout)
- **Arquivo** - `./logs/vraptor-crud.log` (rotação diária)

Níveis de log:
- `INFO` - Operações normais
- `DEBUG` - Informações detalhadas (desenvolvimento)
- `ERROR` - Erros e exceções

## Troubleshooting

### Erro de Conexão com Banco

```
Caused by: java.sql.SQLException: Access denied for user
```

**Solução**: Verifique usuário e senha no `hibernate.cfg.xml`

### Erro 404 - Not Found

```
HTTP Status 404 - Not Found
```

**Solução**: Verifique se o Tomcat está rodando e se a URL está correta

### Erro de CDI

```
org.jboss.weld.exceptions.DeploymentException
```

**Solução**: Verifique se o arquivo `beans.xml` existe em `WEB-INF/`

### Tabelas Não Criadas

```
Table 'vraptor_crud.grupo' doesn't exist
```

**Solução**: Execute o script `database.sql`

## Melhorias Futuras

- [ ] Paginação de resultados
- [ ] Upload de imagens de produtos
- [ ] Sistema de autenticação completo
- [ ] Relatórios em PDF
- [ ] Exportar dados para Excel
- [ ] Testes unitários e de integração
- [ ] Documentação Swagger/OpenAPI
- [ ] Cache de segundo nível (EhCache)
- [ ] Auditoria de operações

## Contribuindo

Contribuições são bem-vindas! Por favor:

1. Faça um fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/MinhaFeature`)
3. Commit suas mudanças (`git commit -m 'Adiciona MinhaFeature'`)
4. Push para a branch (`git push origin feature/MinhaFeature`)
5. Abra um Pull Request

## Licença

Este projeto é open source e está disponível sob a [Licença MIT](LICENSE).

## Autor

**VRaptor Tutorial**
- Projeto educacional para aprendizado de VRaptor 4

## Referências

- [VRaptor 4 Documentação](http://www.vraptor.org/pt/docs/)
- [Hibernate ORM](https://hibernate.org/orm/)
- [CDI (Weld)](https://weld.cdi-spec.org/)
- [Bootstrap 5](https://getbootstrap.com/)
- [MySQL](https://dev.mysql.com/doc/)

## Suporte

Para dúvidas e problemas:

- 📧 Email: contato@exemplo.com.br
- 🐛 Issues: https://github.com/seu-usuario/vraptor-crud-exemplo/issues
- 📖 Wiki: https://github.com/seu-usuario/vraptor-crud-exemplo/wiki

---

Desenvolvido com ❤️ para a comunidade Java brasileira
