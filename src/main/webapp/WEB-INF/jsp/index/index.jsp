<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<jsp:include page="../layout/header.jsp">
    <jsp:param name="titulo" value="Dashboard"/>
    <jsp:param name="active" value="home"/>
</jsp:include>

<!-- Hero Section -->
<div class="jumbotron bg-light p-5 rounded-3 mb-4 shadow-sm">
    <h1 class="display-4">
        <i class="bi bi-house-door-fill text-primary"></i>
        Bem-vindo ao VRaptor CRUD
    </h1>
    <p class="lead">
        Sistema de exemplo demonstrando todas as funcionalidades do VRaptor 4 + Hibernate.
        Projeto educacional para aprendizado de desenvolvimento web com Java.
    </p>
    <hr class="my-4">
    <p>
        Este sistema implementa um CRUD completo com validações, relacionamentos,
        interceptors, conversores customizados e muito mais!
    </p>
    <p class="lead">
        <a class="btn btn-primary btn-lg me-2" href="${pageContext.request.contextPath}/grupos" role="button">
            <i class="bi bi-folder"></i> Ver Grupos
        </a>
        <a class="btn btn-success btn-lg" href="${pageContext.request.contextPath}/produtos" role="button">
            <i class="bi bi-box-seam"></i> Ver Produtos
        </a>
    </p>
</div>

<!-- Cards de Estatísticas -->
<div class="row mb-4">
    <!-- Total de Grupos -->
    <div class="col-md-3 mb-3">
        <div class="card text-white bg-primary shadow-sm">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="card-title text-uppercase mb-0">Total de Grupos</h6>
                        <h2 class="mb-0">${totalGrupos != null ? totalGrupos : 0}</h2>
                    </div>
                    <div class="fs-1">
                        <i class="bi bi-folder-fill"></i>
                    </div>
                </div>
            </div>
            <div class="card-footer bg-primary bg-opacity-25">
                <small>
                    <a href="${pageContext.request.contextPath}/grupos" class="text-white text-decoration-none">
                        Ver detalhes <i class="bi bi-arrow-right"></i>
                    </a>
                </small>
            </div>
        </div>
    </div>

    <!-- Total de Produtos -->
    <div class="col-md-3 mb-3">
        <div class="card text-white bg-success shadow-sm">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="card-title text-uppercase mb-0">Total de Produtos</h6>
                        <h2 class="mb-0">${totalProdutos != null ? totalProdutos : 0}</h2>
                    </div>
                    <div class="fs-1">
                        <i class="bi bi-box-seam-fill"></i>
                    </div>
                </div>
            </div>
            <div class="card-footer bg-success bg-opacity-25">
                <small>
                    <a href="${pageContext.request.contextPath}/produtos" class="text-white text-decoration-none">
                        Ver detalhes <i class="bi bi-arrow-right"></i>
                    </a>
                </small>
            </div>
        </div>
    </div>

    <!-- Valor Total -->
    <div class="col-md-3 mb-3">
        <div class="card text-white bg-info shadow-sm">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="card-title text-uppercase mb-0">Valor Total</h6>
                        <h2 class="mb-0">
                            <fmt:formatNumber value="${valorTotal != null ? valorTotal : 0}"
                                              type="currency"
                                              currencySymbol="R$"/>
                        </h2>
                    </div>
                    <div class="fs-1">
                        <i class="bi bi-cash-stack"></i>
                    </div>
                </div>
            </div>
            <div class="card-footer bg-info bg-opacity-25">
                <small>Soma de todos os produtos</small>
            </div>
        </div>
    </div>

    <!-- Valor Médio -->
    <div class="col-md-3 mb-3">
        <div class="card text-white bg-warning shadow-sm">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="card-title text-uppercase mb-0">Valor Médio</h6>
                        <h2 class="mb-0">
                            <fmt:formatNumber value="${valorMedio != null ? valorMedio : 0}"
                                              type="currency"
                                              currencySymbol="R$"/>
                        </h2>
                    </div>
                    <div class="fs-1">
                        <i class="bi bi-calculator"></i>
                    </div>
                </div>
            </div>
            <div class="card-footer bg-warning bg-opacity-25">
                <small>Média de preços</small>
            </div>
        </div>
    </div>
</div>

<!-- Produtos em Destaque -->
<div class="row">
    <div class="col-md-6 mb-4">
        <div class="card shadow-sm">
            <div class="card-header bg-primary text-white">
                <h5 class="mb-0">
                    <i class="bi bi-star-fill"></i> Produtos em Destaque
                </h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${not empty produtosDestaque}">
                        <div class="list-group list-group-flush">
                            <c:forEach items="${produtosDestaque}" var="produto" varStatus="status">
                                <a href="${pageContext.request.contextPath}/produtos/${produto.id}"
                                   class="list-group-item list-group-item-action">
                                    <div class="d-flex w-100 justify-content-between">
                                        <h6 class="mb-1">
                                            <span class="badge bg-secondary">${status.count}</span>
                                            ${produto.nome}
                                        </h6>
                                        <strong class="text-primary">
                                            <fmt:formatNumber value="${produto.valor}"
                                                              type="currency"
                                                              currencySymbol="R$"/>
                                        </strong>
                                    </div>
                                    <small class="text-muted">
                                        <i class="bi bi-folder"></i> ${produto.grupo.nome}
                                    </small>
                                </a>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted text-center mb-0">
                            <i class="bi bi-inbox"></i> Nenhum produto cadastrado
                        </p>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="card-footer">
                <a href="${pageContext.request.contextPath}/produtos"
                   class="btn btn-sm btn-outline-primary">
                    <i class="bi bi-box-seam"></i> Ver todos os produtos
                </a>
            </div>
        </div>
    </div>

    <!-- Grupos Recentes -->
    <div class="col-md-6 mb-4">
        <div class="card shadow-sm">
            <div class="card-header bg-success text-white">
                <h5 class="mb-0">
                    <i class="bi bi-clock-history"></i> Grupos Recentes
                </h5>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${not empty gruposRecentes}">
                        <div class="list-group list-group-flush">
                            <c:forEach items="${gruposRecentes}" var="grupo">
                                <a href="${pageContext.request.contextPath}/grupos/${grupo.id}"
                                   class="list-group-item list-group-item-action">
                                    <div class="d-flex w-100 justify-content-between">
                                        <h6 class="mb-1">
                                            <i class="bi bi-folder"></i> ${grupo.nome}
                                        </h6>
                                        <small class="text-muted">#${grupo.id}</small>
                                    </div>
                                    <c:if test="${not empty grupo.descricao}">
                                        <p class="mb-1 text-muted small">${grupo.descricao}</p>
                                    </c:if>
                                    <small class="text-muted">
                                        ${grupo.quantidadeProdutos} produto(s)
                                    </small>
                                </a>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted text-center mb-0">
                            <i class="bi bi-inbox"></i> Nenhum grupo cadastrado
                        </p>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="card-footer">
                <a href="${pageContext.request.contextPath}/grupos"
                   class="btn btn-sm btn-outline-success">
                    <i class="bi bi-folder"></i> Ver todos os grupos
                </a>
            </div>
        </div>
    </div>
</div>

<!-- Ações Rápidas -->
<div class="row">
    <div class="col-12">
        <div class="card shadow-sm">
            <div class="card-header bg-secondary text-white">
                <h5 class="mb-0">
                    <i class="bi bi-lightning-charge-fill"></i> Ações Rápidas
                </h5>
            </div>
            <div class="card-body">
                <div class="row text-center">
                    <div class="col-md-3 mb-3">
                        <a href="${pageContext.request.contextPath}/grupos/novo"
                           class="btn btn-outline-primary btn-lg w-100">
                            <i class="bi bi-plus-circle fs-1 d-block mb-2"></i>
                            Novo Grupo
                        </a>
                    </div>
                    <div class="col-md-3 mb-3">
                        <a href="${pageContext.request.contextPath}/produtos/novo"
                           class="btn btn-outline-success btn-lg w-100">
                            <i class="bi bi-plus-circle fs-1 d-block mb-2"></i>
                            Novo Produto
                        </a>
                    </div>
                    <div class="col-md-3 mb-3">
                        <a href="${pageContext.request.contextPath}/grupos"
                           class="btn btn-outline-info btn-lg w-100">
                            <i class="bi bi-list-ul fs-1 d-block mb-2"></i>
                            Listar Grupos
                        </a>
                    </div>
                    <div class="col-md-3 mb-3">
                        <a href="${pageContext.request.contextPath}/produtos"
                           class="btn btn-outline-warning btn-lg w-100">
                            <i class="bi bi-list-ul fs-1 d-block mb-2"></i>
                            Listar Produtos
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="../layout/footer.jsp"/>
