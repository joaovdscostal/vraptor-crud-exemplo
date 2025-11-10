package br.com.exemplo.interceptor;

import br.com.caelum.vraptor.AroundCall;
import br.com.caelum.vraptor.Intercepts;
import br.com.caelum.vraptor.interceptor.SimpleInterceptorStack;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Interceptor que gerencia transações do Hibernate automaticamente.
 *
 * Este interceptor demonstra:
 * - Gerenciamento automático de transações
 * - Padrão "Open Session in View" com transações
 * - Commit automático em caso de sucesso
 * - Rollback automático em caso de erro
 * - Uso de anotação customizada @Transactional
 *
 * Fluxo de execução:
 * 1. Requisição chega
 * 2. HibernateInterceptor abre a Session
 * 3. TransactionInterceptor inicia transação (se método tiver @Transactional)
 * 4. Controller executa operações de banco
 * 5. TransactionInterceptor faz commit (sucesso) ou rollback (erro)
 * 6. HibernateInterceptor fecha a Session
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@Intercepts
public class TransactionInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(TransactionInterceptor.class);

    /**
     * Session do Hibernate injetada (gerenciada pelo HibernateInterceptor).
     */
    @Inject
    private Session session;

    /**
     * Método interceptor que gerencia transações.
     *
     * Demonstra:
     * - Início automático de transação
     * - Commit em caso de sucesso
     * - Rollback em caso de exceção
     * - Try-catch-finally para garantir tratamento adequado
     *
     * IMPORTANTE:
     * - O VRaptor 4 não tem suporte nativo a @Transactional
     * - Este interceptor executa sempre, independente de anotação
     * - Para produção, considere usar interceptor condicional
     *
     * @param stack Pilha de interceptors
     */
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        Transaction transaction = null;
        boolean success = false;

        try {
            // Verifica se já existe uma transação ativa
            if (session.getTransaction() != null && session.getTransaction().isActive()) {
                // Já existe transação, apenas continua a execução
                logger.debug("Transação já existe, reutilizando");
                stack.next();
                success = true;
                return;
            }

            // ANTES do controller: inicia a transação
            logger.debug("Iniciando transação do Hibernate");
            transaction = session.beginTransaction();

            // Executa o controller
            stack.next();

            // Se chegou aqui, não houve exceção
            success = true;

        } catch (Exception e) {
            // Em caso de erro, marca como falha e propaga a exceção
            success = false;
            logger.error("Erro durante execução, será feito rollback", e);
            throw e;

        } finally {
            // DEPOIS do controller: commit ou rollback
            finalizaTransacao(transaction, success);
        }
    }

    /**
     * Finaliza a transação fazendo commit ou rollback conforme necessário.
     *
     * @param transaction Transação a ser finalizada
     * @param success true se deve fazer commit, false para rollback
     */
    private void finalizaTransacao(Transaction transaction, boolean success) {
        if (transaction == null || !transaction.isActive()) {
            // Transação não existe ou já foi finalizada
            return;
        }

        try {
            if (success) {
                // Sucesso: faz commit
                logger.debug("Fazendo commit da transação");
                transaction.commit();
                logger.debug("Commit realizado com sucesso");
            } else {
                // Erro: faz rollback
                logger.debug("Fazendo rollback da transação");
                transaction.rollback();
                logger.debug("Rollback realizado com sucesso");
            }
        } catch (Exception e) {
            logger.error("Erro ao finalizar transação", e);

            // Tenta fazer rollback se houve erro no commit
            if (success) {
                try {
                    logger.debug("Tentando rollback após erro no commit");
                    transaction.rollback();
                } catch (Exception rollbackException) {
                    logger.error("Erro ao fazer rollback após falha no commit", rollbackException);
                }
            }
        }
    }
}
