package br.com.exemplo.util;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.caelum.vraptor.events.VRaptorInitialized;

/**
 * Utilitário para gerenciar SessionFactory e Sessions do Hibernate.
 *
 * Padrão:
 * - Uma SessionFactory por aplicação (singleton)
 * - Uma Session por Thread (ThreadLocal)
 * - Inicialização via evento VRaptorInitialized
 *
 * @author VRaptor Tutorial
 */
@ApplicationScoped
public class HibernateUtil {

    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);

    private static SessionFactory sessionFactory;
    private static ThreadLocal<Session> sessions = new ThreadLocal<>();

    /**
     * Inicializa a SessionFactory quando o VRaptor inicializa.
     * Este método é chamado automaticamente pelo CDI.
     */
    public void init(@Observes VRaptorInitialized event) {
        logger.info("Inicializando Hibernate SessionFactory...");
        try {
            Configuration configuration = new Configuration();
            configuration.configure("/hibernate.cfg.xml");

            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build();

            sessionFactory = configuration.buildSessionFactory(serviceRegistry);

            logger.info("Hibernate SessionFactory inicializada com sucesso!");
        } catch (Throwable ex) {
            logger.error("Erro ao criar SessionFactory do Hibernate", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Abre uma nova Session ou retorna a existente na Thread atual.
     */
    public static Session openSession() {
        Session session = sessions.get();
        if (session == null || !session.isOpen()) {
            logger.debug("Abrindo nova Session do Hibernate");
            session = sessionFactory.openSession();
            sessions.set(session);
        }
        return session;
    }

    /**
     * Fecha a Session da Thread atual.
     */
    public static void closeCurrentSession() {
        Session session = sessions.get();
        if (session != null && session.isOpen()) {
            logger.debug("Fechando Session do Hibernate");
            session.close();
            sessions.set(null);
        }
    }

    /**
     * Retorna a Session atual da Thread.
     */
    public static Session currentSession() {
        return sessions.get();
    }

    /**
     * Fecha a SessionFactory.
     */
    public static void closeSessionFactory() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            logger.info("Fechando Hibernate SessionFactory...");
            sessionFactory.close();
        }
    }
}
