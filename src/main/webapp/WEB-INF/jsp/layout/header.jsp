<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">

    <title>${param.titulo != null ? param.titulo : 'VRaptor CRUD'} - Sistema de Exemplo</title>

    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"
          rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM"
          crossorigin="anonymous">

    <!-- Bootstrap Icons -->
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">

    <!-- jQuery UI CSS (para autocomplete) -->
    <link rel="stylesheet"
          href="https://code.jquery.com/ui/1.13.2/themes/base/jquery-ui.css">

    <!-- CSS Customizado -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <!-- Favicon -->
    <link rel="icon" type="image/x-icon" href="${pageContext.request.contextPath}/favicon.ico">
</head>
<body>
    <!-- Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
        <div class="container-fluid">
            <!-- Logo/Brand -->
            <a class="navbar-brand" href="${pageContext.request.contextPath}/">
                <i class="bi bi-gear-fill"></i> VRaptor CRUD
            </a>

            <!-- Botão Toggle para Mobile -->
            <button class="navbar-toggler" type="button"
                    data-bs-toggle="collapse"
                    data-bs-target="#navbarNav"
                    aria-controls="navbarNav"
                    aria-expanded="false"
                    aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>

            <!-- Menu de Navegação -->
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav me-auto">
                    <!-- Home -->
                    <li class="nav-item">
                        <a class="nav-link ${param.active == 'home' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/">
                            <i class="bi bi-house-door"></i> Início
                        </a>
                    </li>

                    <!-- Grupos -->
                    <li class="nav-item">
                        <a class="nav-link ${param.active == 'grupos' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/grupos">
                            <i class="bi bi-folder"></i> Grupos
                        </a>
                    </li>

                    <!-- Produtos -->
                    <li class="nav-item">
                        <a class="nav-link ${param.active == 'produtos' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/produtos">
                            <i class="bi bi-box-seam"></i> Produtos
                        </a>
                    </li>

                    <!-- Dropdown de Relatórios (exemplo) -->
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle"
                           href="#"
                           id="navbarDropdown"
                           role="button"
                           data-bs-toggle="dropdown"
                           aria-expanded="false">
                            <i class="bi bi-bar-chart"></i> Relatórios
                        </a>
                        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/produtos">
                                    <i class="bi bi-card-list"></i> Produtos por Grupo
                                </a>
                            </li>
                            <li><hr class="dropdown-divider"></li>
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/produtos/json">
                                    <i class="bi bi-file-earmark-code"></i> API JSON
                                </a>
                            </li>
                        </ul>
                    </li>
                </ul>

                <!-- Busca (exemplo) -->
                <form class="d-flex me-2" action="${pageContext.request.contextPath}/produtos/buscar" method="get">
                    <input class="form-control form-control-sm me-2"
                           type="search"
                           placeholder="Buscar produto..."
                           aria-label="Buscar"
                           name="q"
                           style="width: 200px;">
                    <button class="btn btn-outline-light btn-sm" type="submit">
                        <i class="bi bi-search"></i>
                    </button>
                </form>

                <!-- Informações do Usuário (placeholder) -->
                <ul class="navbar-nav">
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle"
                           href="#"
                           id="userDropdown"
                           role="button"
                           data-bs-toggle="dropdown"
                           aria-expanded="false">
                            <i class="bi bi-person-circle"></i> Usuário
                        </a>
                        <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="userDropdown">
                            <li><a class="dropdown-item" href="#"><i class="bi bi-gear"></i> Configurações</a></li>
                            <li><hr class="dropdown-divider"></li>
                            <li><a class="dropdown-item" href="#"><i class="bi bi-box-arrow-right"></i> Sair</a></li>
                        </ul>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Container Principal -->
    <div class="container-fluid mt-4">
        <!-- Mensagens de Sucesso -->
        <c:if test="${not empty mensagem}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="bi bi-check-circle"></i> ${mensagem}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- Mensagens de Erro -->
        <c:if test="${not empty erro}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="bi bi-exclamation-triangle"></i> ${erro}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- Mensagens de Aviso -->
        <c:if test="${not empty aviso}">
            <div class="alert alert-warning alert-dismissible fade show" role="alert">
                <i class="bi bi-exclamation-circle"></i> ${aviso}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- Erros de Validação do VRaptor -->
        <c:if test="${not empty errors}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="bi bi-exclamation-triangle"></i> <strong>Erros de validação:</strong>
                <ul class="mb-0 mt-2">
                    <c:forEach items="${errors}" var="error">
                        <li>${error.category}: ${error.message}</li>
                    </c:forEach>
                </ul>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>
