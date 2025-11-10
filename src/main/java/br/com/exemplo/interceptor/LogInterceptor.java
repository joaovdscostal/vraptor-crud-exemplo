package br.com.exemplo.interceptor;

import br.com.caelum.vraptor.AroundCall;
import br.com.caelum.vraptor.Intercepts;
import br.com.caelum.vraptor.controller.ControllerMethod;
import br.com.caelum.vraptor.interceptor.SimpleInterceptorStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * Interceptor que registra logs de todas as requisições.
 *
 * Este interceptor demonstra:
 * - Logging automático de requisições HTTP
 * - Captura de informações do controller e método
 * - Medição de tempo de execução
 * - Logging de parâmetros da requisição
 * - Uso de SLF4J para logging
 *
 * Informações registradas:
 * - Método HTTP (GET, POST, etc)
 * - URI da requisição
 * - Controller e método executados
 * - Parâmetros recebidos
 * - Tempo total de execução
 * - Exceções (se houver)
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@Intercepts
public class LogInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LogInterceptor.class);

    /**
     * HttpServletRequest injetado para acessar informações da requisição.
     */
    @Inject
    private HttpServletRequest request;

    /**
     * ControllerMethod injetado para acessar informações do controller/método.
     */
    @Inject
    private ControllerMethod controllerMethod;

    /**
     * Método interceptor que loga informações da requisição.
     *
     * Demonstra:
     * - Captura de informações antes da execução
     * - Medição de tempo com System.currentTimeMillis()
     * - Logging estruturado
     * - Tratamento de exceções para logging
     *
     * @param stack Pilha de interceptors
     */
    @AroundCall
    public void intercept(SimpleInterceptorStack stack) {
        long startTime = System.currentTimeMillis();

        // Informações da requisição
        String metodoHttp = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();

        // Informações do controller
        String nomeController = controllerMethod.getController().getType().getSimpleName();
        String nomeMetodo = controllerMethod.getMethod().getName();

        // Monta a URI completa com query string
        String uriCompleta = uri;
        if (queryString != null && !queryString.isEmpty()) {
            uriCompleta += "?" + queryString;
        }

        // Log ANTES da execução
        logger.info(">>> Iniciando requisição: {} {} - {}.{}()",
                metodoHttp, uriCompleta, nomeController, nomeMetodo);

        // Loga parâmetros da requisição (se houver)
        logaParametros();

        try {
            // Executa o controller
            stack.next();

            // Calcula tempo de execução
            long tempoExecucao = System.currentTimeMillis() - startTime;

            // Log DEPOIS da execução (sucesso)
            logger.info("<<< Requisição finalizada com SUCESSO: {} {} - {}.{}() - Tempo: {}ms",
                    metodoHttp, uri, nomeController, nomeMetodo, tempoExecucao);

        } catch (Exception e) {
            // Calcula tempo de execução
            long tempoExecucao = System.currentTimeMillis() - startTime;

            // Log DEPOIS da execução (erro)
            logger.error("<<< Requisição finalizada com ERRO: {} {} - {}.{}() - Tempo: {}ms - Erro: {}",
                    metodoHttp, uri, nomeController, nomeMetodo, tempoExecucao, e.getMessage());

            // Propaga a exceção
            throw e;
        }
    }

    /**
     * Loga os parâmetros da requisição HTTP.
     *
     * Demonstra:
     * - Iteração sobre parâmetros do request
     * - Logging de arrays de valores
     * - Tratamento de múltiplos valores para o mesmo parâmetro
     */
    private void logaParametros() {
        if (request.getParameterMap().isEmpty()) {
            return;
        }

        StringBuilder params = new StringBuilder();
        params.append("Parâmetros: {");

        request.getParameterMap().forEach((nome, valores) -> {
            params.append(nome).append("=");

            if (valores.length == 1) {
                params.append(valores[0]);
            } else {
                params.append(Arrays.toString(valores));
            }

            params.append(", ");
        });

        // Remove a última vírgula
        if (params.length() > 14) {
            params.setLength(params.length() - 2);
        }

        params.append("}");

        logger.debug(params.toString());
    }

    /**
     * Método auxiliar para obter informações do usuário logado.
     * (Placeholder - implementar quando houver autenticação)
     *
     * @return Nome do usuário ou "Anônimo"
     */
    private String getUsuarioLogado() {
        // TODO: Implementar quando houver sistema de autenticação
        // Exemplo: return (String) request.getSession().getAttribute("usuarioLogado");
        return "Anônimo";
    }
}
