package br.com.exemplo.producer;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

/**
 * Produtor CDI para Bean Validation.
 *
 * Esta classe resolve o problema de injeção do Validator e ValidatorFactory
 * que são necessários pelo VRaptor para validação de beans.
 *
 * O VRaptor 4 usa Bean Validation (JSR 303/349) para validar dados de entrada,
 * mas precisa que ValidatorFactory e Validator sejam disponibilizados como
 * beans CDI injetáveis.
 *
 * @author VRaptor Tutorial
 * @version 1.0
 */
@ApplicationScoped
public class ValidationProducer {

    /**
     * ValidatorFactory criada uma única vez na aplicação.
     * É thread-safe e pode ser compartilhada.
     */
    private ValidatorFactory factory;

    /**
     * Produz uma instância de ValidatorFactory para injeção CDI.
     *
     * A ValidatorFactory é criada usando a configuração padrão do
     * Hibernate Validator (implementação de referência do Bean Validation).
     *
     * Escopo: ApplicationScoped - uma única instância para toda a aplicação
     *
     * @return ValidatorFactory configurada
     */
    @Produces
    @ApplicationScoped
    public ValidatorFactory createValidatorFactory() {
        if (factory == null) {
            factory = Validation.buildDefaultValidatorFactory();
        }
        return factory;
    }

    /**
     * Produz uma instância de Validator para injeção CDI.
     *
     * O Validator é obtido a partir da ValidatorFactory e pode ser usado
     * para validar beans manualmente ou pelo VRaptor automaticamente.
     *
     * Escopo: ApplicationScoped - uma única instância reutilizável
     * (Validator é thread-safe)
     *
     * @param factory ValidatorFactory injetada pelo CDI
     * @return Validator configurado
     */
    @Produces
    @ApplicationScoped
    public Validator createValidator(ValidatorFactory factory) {
        return factory.getValidator();
    }
}
