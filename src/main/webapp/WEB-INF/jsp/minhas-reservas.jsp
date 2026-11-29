<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Minhas reservas</h1>

<c:choose>
    <c:when test="${empty reservas}">
        <p>Você ainda não tem reservas. <a href="${ctx}/reservas/nova">Fazer uma reserva</a>.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr><th>Laboratório</th><th>Data</th><th>Horário</th><th>Participantes</th><th>Finalidade</th><th>Status</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${reservas}">
                <tr>
                    <td><c:out value="${r.codigoLaboratorio}"/></td>
                    <td>${r.data}</td>
                    <td>${r.horaInicio}–${r.horaFim}</td>
                    <td>${r.participantes}</td>
                    <td><c:out value="${r.finalidade}"/><c:if test="${not empty r.grupoRecorrencia}"> <small>(recorrente)</small></c:if></td>
                    <td class="status ${r.status}">${r.status}</td>
                    <td>
                        <c:if test="${cancelaveis.contains(r.id)}">
                            <form class="inline" method="post" action="${ctx}/minhas-reservas">
                                <input type="hidden" name="id" value="${r.id}">
                                <button class="perigo" type="submit">Cancelar</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
