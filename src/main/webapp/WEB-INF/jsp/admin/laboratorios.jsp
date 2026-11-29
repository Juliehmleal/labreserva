<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Laboratórios</h1>

<table>
    <thead>
    <tr><th>Código</th><th>Nome</th><th>Capacidade</th><th>Recursos</th><th>Situação</th><th></th></tr>
    </thead>
    <tbody>
    <c:forEach var="l" items="${laboratorios}">
        <tr>
            <td><c:out value="${l.codigo}"/></td>
            <td><c:out value="${l.nome}"/></td>
            <td>${l.capacidade}</td>
            <td><c:out value="${l.recursos}"/></td>
            <td>${l.ativo ? 'Ativo' : 'Inativo'}</td>
            <td>
                <a href="${ctx}/admin/laboratorios?id=${l.id}">Editar</a>
                <form class="inline" method="post" action="${ctx}/admin/laboratorios">
                    <input type="hidden" name="acao" value="alternar">
                    <input type="hidden" name="id" value="${l.id}">
                    <button type="submit">${l.ativo ? 'Desativar' : 'Ativar'}</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<h2>${empty form.id ? 'Novo laboratório' : 'Editar laboratório'}</h2>
<form class="formulario" method="post" action="${ctx}/admin/laboratorios">
    <input type="hidden" name="acao" value="salvar">
    <input type="hidden" name="id" value="${form.id}">
    <label>Código (ex.: LAB05)
        <input name="codigo" maxlength="20" value="<c:out value='${form.codigo}'/>" required>
    </label>
    <label>Nome
        <input name="nome" maxlength="100" value="<c:out value='${form.nome}'/>" required>
    </label>
    <label>Capacidade
        <input type="number" name="capacidade" min="1" value="${form.capacidade}" required>
    </label>
    <label>Recursos
        <input name="recursos" maxlength="255" value="<c:out value='${form.recursos}'/>">
    </label>
    <label class="opcao"><input type="checkbox" name="ativo" value="sim" ${form.ativo ? 'checked' : ''}> Ativo (recebe reservas)</label>
    <div>
        <button class="principal" type="submit">Salvar</button>
        <c:if test="${not empty form.id}"><a href="${ctx}/admin/laboratorios">Cancelar edição</a></c:if>
    </div>
</form>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
