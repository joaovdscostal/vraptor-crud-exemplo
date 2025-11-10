package br.com.exemplo.controller;

import br.com.caelum.vraptor.Controller;
import br.com.caelum.vraptor.Path;
import br.com.caelum.vraptor.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Controller para a página inicial (Dashboard).
 *
 * Este controller demonstra:
 * - Anotação @Controller do VRaptor
 * - Anotação @Path para definir rotas
 * - Injeção de dependências com @Inject
 * - Uso de Result para passar dados para a view
 * - Cálculos e estatísticas simples
 *
 * Rotas:
 * - GET / -> index() - Página inicial
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@Controller
public class IndexController {

    private static final Logger logger = LoggerFactory.getLogger(IndexController.class);

    /**
     * Result para passar dados para a view.
     */
    @Inject
    private Result result;

    /**
     * Página inicial / Dashboard.
     *
     * Demonstra:
     * - Rota raiz "/"
     * - Busca de estatísticas do banco
     * - Inclusão de dados no Result
     * - Tratamento de erros
     *
     * View: /WEB-INF/jsp/index/index.jsp
     *
     * @return void (renderiza a view automaticamente)
     */
    @Path("/")
    public void index() {
    }

    /**
     * Página "Sobre" (exemplo de rota adicional).
     *
     * Demonstra:
     * - Rota customizada
     * - View simples sem dados
     *
     * View: /WEB-INF/jsp/index/sobre.jsp
     *
     * NOTA: View não implementada neste exemplo
     */
    @Path("/sobre")
    public void sobre() {
        logger.info("Acessando página Sobre");
        result.include("titulo", "Sobre o Sistema");
        result.include("descricao", "Sistema de CRUD com VRaptor 4 + Hibernate");
    }
}
