package br.com.exemplo.interceptor;

import javax.enterprise.context.RequestScoped;
import javax.enterprise.event.Observes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.caelum.vraptor.Intercepts;
import br.com.caelum.vraptor.controller.ControllerMethod;
import br.com.caelum.vraptor.core.InterceptorStack;
import br.com.caelum.vraptor.events.RequestSucceded;
import br.com.caelum.vraptor.interceptor.Interceptor;
import br.com.exemplo.util.HibernateUtil;

/**
 * Interceptor que gerencia o ciclo de vida da Session do Hibernate.
 *
 * Padrão Session-per-Request:
 * - Abre Session antes do controller
 * - Fecha Session após o controller (via evento RequestSucceded)
 *
 * @author VRaptor Tutorial
 */
@RequestScoped
@Intercepts
public class HibernateInterceptor implements Interceptor {

    private static final Logger logger = LoggerFactory.getLogger(HibernateInterceptor.class);

    @Override
    public boolean accepts(ControllerMethod method) {
        // Intercepta todos os métodos
        return true;
    }

    @Override
    public void intercept(InterceptorStack stack, ControllerMethod method, Object controllerInstance) {
        try {
            logger.debug("Abrindo Session do Hibernate");
            HibernateUtil.openSession();
            stack.next(method, controllerInstance);
        } catch (Exception e) {
            logger.error("Erro durante execução da requisição", e);
            throw e;
        }
    }

    /**
     * Fecha a Session após a requisição ser concluída com sucesso.
     * Executado automaticamente pelo VRaptor via evento.
     */
    public void after(@Observes RequestSucceded event) {
        try {
            logger.debug("Fechando Session do Hibernate");
            HibernateUtil.closeCurrentSession();
        } catch (Exception e) {
            logger.error("Erro ao fechar Session do Hibernate", e);
        }
    }
}
