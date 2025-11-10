package br.com.exemplo.dao;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import javax.inject.Inject;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.List;

/**
 * Classe base genérica para acesso a dados usando Hibernate.
 *
 * Esta classe demonstra:
 * - Padrão DAO (Data Access Object) genérico
 * - Uso de Generics do Java
 * - Operações CRUD básicas reutilizáveis
 * - Injeção de dependência com CDI (@Inject)
 * - Uso da API Criteria do Hibernate
 *
 * Exemplo de uso:
 * public class ProdutoDao extends HibernateDao<Produto> {
 *     // Métodos específicos de Produto
 * }
 *
 * @param <T> Tipo da entidade (deve ser uma classe JPA @Entity)
 * @author VRaptor Tutorial
 * @version 1.0
 */
public abstract class HibernateDao<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Sessão do Hibernate injetada pelo HibernateInterceptor.
     * A sessão é gerenciada por requisição (request-scoped).
     */
    @Inject
    private Session session;

    /**
     * Classe da entidade, descoberta automaticamente em tempo de execução
     * usando Reflection e Generics.
     */
    private Class<T> classe;

    /**
     * Construtor que descobre automaticamente a classe da entidade.
     * Usa Reflection para obter o tipo genérico T.
     */
    @SuppressWarnings("unchecked")
    public HibernateDao() {
        this.classe = (Class<T>) ((ParameterizedType) getClass()
                .getGenericSuperclass()).getActualTypeArguments()[0];
    }

    /**
     * Retorna a sessão atual do Hibernate.
     *
     * @return Session do Hibernate
     */
    protected Session getSession() {
        return session;
    }

    /**
     * Salva uma nova entidade no banco de dados.
     *
     * Demonstra:
     * - Método persist() do Hibernate
     * - A entidade passa a ser gerenciada (managed)
     *
     * @param entidade Entidade a ser salva
     */
    public void salva(T entidade) {
        session.persist(entidade);
    }

    /**
     * Atualiza uma entidade existente no banco de dados.
     *
     * Demonstra:
     * - Método merge() do Hibernate
     * - Sincroniza o estado da entidade com o banco
     *
     * @param entidade Entidade a ser atualizada
     * @return Entidade atualizada e gerenciada
     */
    public T atualiza(T entidade) {
        return (T) session.merge(entidade);
    }

    /**
     * Remove uma entidade do banco de dados.
     *
     * Demonstra:
     * - Método delete() do Hibernate
     * - Remove a entidade permanentemente
     *
     * @param entidade Entidade a ser removida
     */
    public void remove(T entidade) {
        session.delete(entidade);
    }

    /**
     * Remove uma entidade pelo seu ID.
     *
     * Demonstra:
     * - Busca primeiro, depois remove
     * - Evita LazyInitializationException
     *
     * @param id ID da entidade a ser removida
     */
    public void removePorId(Long id) {
        T entidade = buscaPorId(id);
        if (entidade != null) {
            remove(entidade);
        }
    }

    /**
     * Busca uma entidade pelo seu ID.
     *
     * Demonstra:
     * - Método get() do Hibernate
     * - Retorna null se não encontrar
     *
     * @param id ID da entidade
     * @return Entidade encontrada ou null
     */
    public T buscaPorId(Long id) {
        return session.get(classe, id);
    }

    /**
     * Lista todas as entidades do banco de dados.
     *
     * Demonstra:
     * - API Criteria do Hibernate
     * - Busca sem restrições (WHERE)
     * - Ordenação por ID
     *
     * @return Lista de todas as entidades
     */
    @SuppressWarnings("unchecked")
    public List<T> listaTodos() {
        Criteria criteria = session.createCriteria(classe);
        criteria.addOrder(Order.asc("id"));
        return criteria.list();
    }

    /**
     * Conta o total de registros da entidade.
     *
     * Demonstra:
     * - HQL (Hibernate Query Language)
     * - Consulta de agregação (COUNT)
     *
     * @return Número total de registros
     */
    public Long contaTodos() {
        String hql = "SELECT COUNT(e) FROM " + classe.getSimpleName() + " e";
        return (Long) session.createQuery(hql).uniqueResult();
    }

    /**
     * Busca entidades por um campo específico.
     *
     * Demonstra:
     * - API Criteria com restrições
     * - Método eq() para igualdade
     * - Busca dinâmica por qualquer campo
     *
     * Exemplo:
     * List<Produto> produtos = dao.buscaPorCampo("nome", "Notebook");
     *
     * @param nomeCampo Nome do campo/atributo
     * @param valor Valor a ser buscado
     * @return Lista de entidades encontradas
     */
    @SuppressWarnings("unchecked")
    public List<T> buscaPorCampo(String nomeCampo, Object valor) {
        Criteria criteria = session.createCriteria(classe);
        criteria.add(Restrictions.eq(nomeCampo, valor));
        return criteria.list();
    }

    /**
     * Busca entidades por uma string contida em um campo (LIKE).
     *
     * Demonstra:
     * - Busca parcial com ilike (case-insensitive)
     * - Útil para campos de texto
     *
     * Exemplo:
     * List<Produto> produtos = dao.buscaPorTexto("nome", "note");
     * // Retorna produtos com "note", "Note", "NOTE" no nome
     *
     * @param nomeCampo Nome do campo/atributo
     * @param texto Texto a ser buscado
     * @return Lista de entidades encontradas
     */
    @SuppressWarnings("unchecked")
    public List<T> buscaPorTexto(String nomeCampo, String texto) {
        Criteria criteria = session.createCriteria(classe);
        criteria.add(Restrictions.ilike(nomeCampo, "%" + texto + "%"));
        return criteria.list();
    }

    /**
     * Verifica se existe alguma entidade com determinado valor em um campo.
     *
     * Demonstra:
     * - Uso de COUNT para verificar existência (mais eficiente)
     *
     * @param nomeCampo Nome do campo/atributo
     * @param valor Valor a ser verificado
     * @return true se existe, false caso contrário
     */
    public boolean existe(String nomeCampo, Object valor) {
        String hql = "SELECT COUNT(e) FROM " + classe.getSimpleName() +
                     " e WHERE e." + nomeCampo + " = :valor";
        Long count = (Long) session.createQuery(hql)
                .setParameter("valor", valor)
                .uniqueResult();
        return count > 0;
    }

    /**
     * Recarrega uma entidade do banco de dados.
     * Útil quando precisa atualizar o estado da entidade.
     *
     * @param entidade Entidade a ser recarregada
     */
    public void refresh(T entidade) {
        session.refresh(entidade);
    }

    /**
     * Força a sincronização das alterações com o banco de dados.
     * Por padrão, Hibernate faz flush automaticamente.
     */
    public void flush() {
        session.flush();
    }

    /**
     * Limpa o cache de primeiro nível (session cache).
     * Útil para testes ou quando precisa limpar memória.
     */
    public void clear() {
        session.clear();
    }
}
