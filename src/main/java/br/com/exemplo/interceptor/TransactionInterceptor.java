package br.com.exemplo.interceptor;

import javax.enterprise.context.RequestScoped;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.caelum.vraptor.Intercepts;
import br.com.caelum.vraptor.controller.ControllerMethod;
import br.com.caelum.vraptor.core.InterceptorStack;
import br.com.caelum.vraptor.interceptor.Interceptor;
import br.com.exemplo.util.HibernateUtil;

/**
 * Interceptor que gerencia transações do Hibernate.
 *
 * - Inicia transação antes do controller
 * - Faz commit em caso de sucesso
 * - Faz rollback em caso de exceção
 *
 * @author VRaptor Tutorial
 */
@RequestScoped
@Intercepts(after = HibernateInterceptor.class)
public class TransactionInterceptor implements Interceptor {

    private static final Logger logger = LoggerFactory.getLogger(TransactionInterceptor.class);

    @Override
    public boolean accepts(ControllerMethod method) {
        // Intercepta todos os métodos
        return true;
    }

    @Override
    public void intercept(InterceptorStack stack, ControllerMethod method, Object controllerInstance) {
        Transaction transaction = null;
        boolean success = false;

        try {
            Session session = HibernateUtil.currentSession();

            if (session != null && !session.getTransaction().isActive()) {
                logger.debug("Iniciando transação do Hibernate");
                transaction = session.beginTransaction();
            }

            // Executa o controller
            stack.next(method, controllerInstance);

            success = true;

        } catch (Exception e) {
            success = false;
            logger.error("Erro durante execução, será feito rollback", e);
            throw e;

        } finally {
            finalizaTransacao(transaction, success);
        }
    }

    private void finalizaTransacao(Transaction transaction, boolean success) {
        if (transaction == null || !transaction.isActive()) {
            return;
        }

        try {
            if (success) {
                logger.debug("Fazendo commit da transação");
                transaction.commit();
            } else {
                logger.debug("Fazendo rollback da transação");
                transaction.rollback();
            }
        } catch (Exception e) {
            logger.error("Erro ao finalizar transação", e);
            if (success && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackException) {
                    logger.error("Erro ao fazer rollback", rollbackException);
                }
            }
        }
    }
}
