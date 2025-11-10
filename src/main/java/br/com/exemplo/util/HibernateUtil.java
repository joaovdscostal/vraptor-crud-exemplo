package br.com.exemplo.util;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

/**
 * Classe utilitária para gerenciar o Hibernate.
 *
 * Esta classe demonstra:
 * - Padrão Singleton para SessionFactory
 * - Producer Method do CDI (@Produces)
 * - Gerenciamento de ciclo de vida com @ApplicationScoped
 * - Session por requisição HTTP
 * - Tratamento de erros e logging
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@ApplicationScoped
public class HibernateUtil {

    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);

    /**
     * Chave para armazenar a Session no Request.
     * Garante que cada requisição HTTP tenha sua própria Session.
     */
    private static final String HIBERNATE_SESSION_KEY = "hibernateSession";

    /**
     * SessionFactory é thread-safe e deve ser criada apenas uma vez.
     * É responsável por criar Sessions (conexões com o banco).
     */
    private SessionFactory sessionFactory;

    /**
     * HttpServletRequest injetado pelo CDI.
     * Usado para armazenar a Session como atributo da requisição.
     */
    @Inject
    private HttpServletRequest request;

    /**
     * Construtor padrão.
     */
    public HibernateUtil() {
    }

    /**
     * Método executado após a construção do bean (inicialização).
     * Cria a SessionFactory lendo o arquivo hibernate.cfg.xml
     *
     * Demonstra:
     * - @PostConstruct: executado automaticamente pelo CDI
     * - Inicialização única da SessionFactory
     * - Tratamento de erros na configuração
     */
    @PostConstruct
    public void init() {
        try {
            logger.info("Inicializando Hibernate SessionFactory...");

            // Cria a Configuration lendo hibernate.cfg.xml
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            // Constrói a SessionFactory
            this.sessionFactory = configuration.buildSessionFactory();

            logger.info("Hibernate SessionFactory criada com sucesso!");

        } catch (Throwable ex) {
            logger.error("Erro ao criar SessionFactory do Hibernate", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Método executado antes da destruição do bean (finalização).
     * Fecha a SessionFactory liberando recursos.
     *
     * Demonstra:
     * - @PreDestroy: executado automaticamente pelo CDI
     * - Liberação adequada de recursos
     */
    @PreDestroy
    public void destroy() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            logger.info("Fechando Hibernate SessionFactory...");
            sessionFactory.close();
            logger.info("Hibernate SessionFactory fechada com sucesso!");
        }
    }

    /**
     * Retorna a SessionFactory.
     *
     * @return SessionFactory do Hibernate
     */
    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Producer Method que fornece uma Session do Hibernate para injeção.
     *
     * Demonstra:
     * - @Produces: permite que Session seja injetada com @Inject
     * - Padrão "Session por Requisição" (Session-per-Request)
     * - Armazena Session como atributo da requisição HTTP
     * - Garante que a mesma Session é usada durante toda a requisição
     *
     * IMPORTANTE:
     * - A Session deve ser aberta pelo HibernateInterceptor
     * - Este método apenas recupera a Session existente
     *
     * @return Session do Hibernate
     * @throws IllegalStateException se Session não foi aberta
     */
    @Produces
    public Session getSession() {
        // Tenta recuperar a Session do request
        Session session = (Session) request.getAttribute(HIBERNATE_SESSION_KEY);

        // Se não existe, lança exceção (interceptor deve abrir antes)
        if (session == null) {
            throw new IllegalStateException(
                "Nenhuma Session do Hibernate foi aberta para esta requisição. " +
                "Certifique-se de que o HibernateInterceptor está configurado corretamente."
            );
        }

        return session;
    }

    /**
     * Abre uma nova Session e armazena no Request.
     * Deve ser chamado pelo HibernateInterceptor no início de cada requisição.
     *
     * Demonstra:
     * - Abertura de Session
     * - Armazenamento no Request para reutilização
     *
     * @return Session aberta
     */
    public Session abreSession() {
        // Verifica se já existe uma Session aberta
        Session session = (Session) request.getAttribute(HIBERNATE_SESSION_KEY);

        if (session == null || !session.isOpen()) {
            logger.debug("Abrindo nova Session do Hibernate");
            session = sessionFactory.openSession();
            request.setAttribute(HIBERNATE_SESSION_KEY, session);
        }

        return session;
    }

    /**
     * Fecha a Session armazenada no Request.
     * Deve ser chamado pelo HibernateInterceptor no final de cada requisição.
     *
     * Demonstra:
     * - Fechamento adequado da Session
     * - Liberação de recursos
     * - Tratamento de erros
     */
    public void fechaSession() {
        Session session = (Session) request.getAttribute(HIBERNATE_SESSION_KEY);

        if (session != null && session.isOpen()) {
            try {
                logger.debug("Fechando Session do Hibernate");
                session.close();
            } catch (Exception e) {
                logger.error("Erro ao fechar Session do Hibernate", e);
            } finally {
                // Remove do request
                request.removeAttribute(HIBERNATE_SESSION_KEY);
            }
        }
    }

    /**
     * Verifica se existe uma Session aberta para a requisição atual.
     *
     * @return true se existe Session aberta, false caso contrário
     */
    public boolean temSessionAberta() {
        Session session = (Session) request.getAttribute(HIBERNATE_SESSION_KEY);
        return session != null && session.isOpen();
    }
}
