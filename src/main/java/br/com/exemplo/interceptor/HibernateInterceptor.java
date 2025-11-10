package br.com.exemplo.interceptor;

import br.com.caelum.vraptor.AroundCall;
import br.com.caelum.vraptor.Intercepts;
import br.com.caelum.vraptor.interceptor.SimpleInterceptorStack;
import br.com.exemplo.util.HibernateUtil;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Interceptor que gerencia o ciclo de vida da Session do Hibernate.
 *
 * Este interceptor demonstra:
 * - Padrão "Session-per-Request" (uma Session por requisição HTTP)
 * - Abertura automática da Session antes do controller
 * - Fechamento automático da Session após o controller
 * - Garantia de liberação de recursos mesmo em caso de erro
 * - Uso de interceptors do VRaptor
 *
 * Fluxo de execução:
 * 1. Requisição HTTP chega
 * 2. HibernateInterceptor abre a Session
 * 3. Controller é executado (usa a Session)
 * 4. HibernateInterceptor fecha a Session
 * 5. Response é enviado
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@Intercepts
public class HibernateInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(HibernateInterceptor.class);

    /**
     * HibernateUtil injetado para gerenciar Sessions.
     */
    @Inject
    private HibernateUtil hibernateUtil;

    /**
     * Método interceptor que envolve a execução do controller.
     *
     * Demonstra:
     * - @AroundCall: executa código antes e depois do controller
     * - SimpleInterceptorStack: permite chamar o próximo na cadeia
     * - Try-finally: garante fechamento mesmo com exceção
     *
     * @param stack Pilha de interceptors
     */
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        Session session = null;

        try {
            // ANTES do controller: abre a Session
            logger.debug("Abrindo Session do Hibernate para a requisição");
            session = hibernateUtil.abreSession();

            // Continua a cadeia de interceptors e executa o controller
            stack.next();

        } catch (Exception e) {
            // Em caso de erro, propaga a exceção
            logger.error("Erro durante execução da requisição", e);
            throw e;

        } finally {
            // DEPOIS do controller: fecha a Session
            // Este bloco SEMPRE é executado, mesmo se houver exceção
            try {
                if (session != null && session.isOpen()) {
                    logger.debug("Fechando Session do Hibernate");
                    hibernateUtil.fechaSession();
                }
            } catch (Exception e) {
                logger.error("Erro ao fechar Session do Hibernate", e);
            }
        }
    }
}
