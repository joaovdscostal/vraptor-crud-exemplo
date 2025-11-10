<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
    </div> <!-- Fecha container principal -->

    <!-- Footer -->
    <footer class="footer mt-5 py-3 bg-light border-top">
        <div class="container-fluid">
            <div class="row">
                <div class="col-md-6 text-center text-md-start">
                    <span class="text-muted">
                        <i class="bi bi-c-circle"></i> 2024 VRaptor CRUD Exemplo
                        - Sistema Educacional
                    </span>
                </div>
                <div class="col-md-6 text-center text-md-end">
                    <span class="text-muted">
                        Desenvolvido com
                        <i class="bi bi-heart-fill text-danger"></i>
                        usando VRaptor 4 + Hibernate
                    </span>
                </div>
            </div>
            <div class="row mt-2">
                <div class="col-12 text-center">
                    <small class="text-muted">
                        <i class="bi bi-info-circle"></i>
                        Versão 1.0.0 | Ambiente: Desenvolvimento
                        <span class="ms-3">
                            <i class="bi bi-github"></i>
                            <a href="https://github.com/caelum/vraptor4" target="_blank" class="text-decoration-none">
                                VRaptor no GitHub
                            </a>
                        </span>
                    </small>
                </div>
            </div>
        </div>
    </footer>

    <!-- Bootstrap 5 JS Bundle (inclui Popper) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- jQuery (necessário para jQuery UI) -->
    <script src="https://code.jquery.com/jquery-3.7.0.min.js"
            integrity="sha256-2Pmvv0kuTBOenSvLm6bvfBSSHrUJ+3A7x6P5Ebd07/g="
            crossorigin="anonymous"></script>

    <!-- jQuery UI (para autocomplete) -->
    <script src="https://code.jquery.com/ui/1.13.2/jquery-ui.min.js"
            integrity="sha256-lSjKY0/srUM9BE3dPm+c4fBo1dky2v27Gdjm2uoZaL0="
            crossorigin="anonymous"></script>

    <!-- Script customizado -->
    <script>
        // Auto-dismiss de alertas após 5 segundos
        document.addEventListener('DOMContentLoaded', function() {
            // Encontra todos os alertas
            var alerts = document.querySelectorAll('.alert');

            alerts.forEach(function(alert) {
                // Auto-dismiss após 5 segundos
                setTimeout(function() {
                    // Usa Bootstrap 5 para fechar o alerta
                    var bsAlert = new bootstrap.Alert(alert);
                    bsAlert.close();
                }, 5000);
            });
        });

        // Confirmação de exclusão
        function confirmarExclusao(mensagem) {
            return confirm(mensagem || 'Tem certeza que deseja excluir este registro?');
        }

        // Formata valor monetário em campos input
        function formatarMoeda(input) {
            let valor = input.value.replace(/\D/g, '');
            valor = (valor / 100).toFixed(2);
            valor = valor.replace('.', ',');
            valor = valor.replace(/(\d)(?=(\d{3})+(?!\d))/g, '$1.');
            input.value = valor;
        }

        // Máscara de moeda para campos de valor
        document.addEventListener('DOMContentLoaded', function() {
            var camposMoeda = document.querySelectorAll('.campo-moeda');

            camposMoeda.forEach(function(campo) {
                campo.addEventListener('blur', function() {
                    formatarMoeda(this);
                });
            });
        });

        // Tooltip do Bootstrap
        document.addEventListener('DOMContentLoaded', function() {
            var tooltipTriggerList = [].slice.call(
                document.querySelectorAll('[data-bs-toggle="tooltip"]')
            );
            tooltipTriggerList.map(function(tooltipTriggerEl) {
                return new bootstrap.Tooltip(tooltipTriggerEl);
            });
        });

        // Popover do Bootstrap
        document.addEventListener('DOMContentLoaded', function() {
            var popoverTriggerList = [].slice.call(
                document.querySelectorAll('[data-bs-toggle="popover"]')
            );
            popoverTriggerList.map(function(popoverTriggerEl) {
                return new bootstrap.Popover(popoverTriggerEl);
            });
        });

        // Função para fazer requisições DELETE via formulário
        // (navegadores não suportam DELETE em forms HTML)
        function enviarDelete(url) {
            var form = document.createElement('form');
            form.method = 'POST';
            form.action = url;

            var input = document.createElement('input');
            input.type = 'hidden';
            input.name = '_method';
            input.value = 'DELETE';

            form.appendChild(input);
            document.body.appendChild(form);
            form.submit();
        }

        // Log de informações de debug (apenas em desenvolvimento)
        console.log('%c VRaptor CRUD Exemplo ', 'background: #0d6efd; color: white; font-size: 16px; padding: 5px;');
        console.log('Sistema educacional demonstrando VRaptor 4 + Hibernate');
        console.log('Versão: 1.0.0');
    </script>

    <!-- Analytics, Monitoring, etc (adicione aqui se necessário) -->
    <!-- Google Analytics, Sentry, etc -->

</body>
</html>
