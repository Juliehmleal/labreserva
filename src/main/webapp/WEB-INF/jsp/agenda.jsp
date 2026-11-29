<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Agenda</h1>

<c:choose>
    <c:when test="${empty laboratorios}">
        <p>Nenhum laboratório ativo.</p>
    </c:when>
    <c:otherwise>
        <form class="filtros" method="get" action="${ctx}/agenda">
            <label>Laboratório
                <select name="lab" onchange="this.form.submit()">
                    <c:forEach var="l" items="${laboratorios}">
                        <option value="${l.id}" ${l.id == laboratorio.id ? 'selected' : ''}>
                            <c:out value="${l.codigo} · ${l.nome}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <input type="hidden" name="semana" value="${grade.segunda}">
            <noscript><button type="submit">Ver</button></noscript>
        </form>

        <p>
            <a href="${ctx}/agenda?lab=${laboratorio.id}&amp;semana=${grade.semanaAnterior}">&larr; Semana anterior</a>
            · Semana de <strong>${grade.segunda}</strong> a <strong>${grade.sexta}</strong> ·
            <a href="${ctx}/agenda?lab=${laboratorio.id}&amp;semana=${grade.proximaSemana}">Próxima semana &rarr;</a>
        </p>
        <p>
            <c:out value="${laboratorio.nome}"/> · capacidade ${laboratorio.capacidade}
            <c:if test="${not empty laboratorio.recursos}"> · <c:out value="${laboratorio.recursos}"/></c:if>
        </p>

        <table class="grade">
            <thead>
            <tr>
                <th>Horário</th>
                <c:forEach var="d" items="${grade.rotulosDias}"><th>${d}</th></c:forEach>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="linha" items="${grade.linhas}">
                <tr>
                    <th>${linha.faixa}</th>
                    <c:forEach var="cel" items="${linha.celulas}">
                        <td class="${cel.status}">
                            <c:choose>
                                <c:when test="${cel.livre}">
                                    <a href="${ctx}/reservas/nova?lab=${laboratorio.id}&amp;data=${cel.data}&amp;inicio=${cel.inicio}&amp;fim=${cel.fim}">livre</a>
                                </c:when>
                                <c:otherwise>
                                    ${cel.status == 'PENDENTE' ? 'Pendente' : 'Confirmada'}
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
