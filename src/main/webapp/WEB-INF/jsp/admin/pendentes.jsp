<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Reservas pendentes</h1>

<c:choose>
    <c:when test="${empty reservas}">
        <p>Nenhuma reserva aguardando aprovação.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr><th>#</th><th>Laboratório</th><th>Data</th><th>Horário</th><th>Solicitante</th><th>Participantes</th><th>Finalidade</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${reservas}">
                <tr>
                    <td>${r.id}</td>
                    <td><c:out value="${r.codigoLaboratorio}"/></td>
                    <td>${r.data}</td>
                    <td>${r.horaInicio}–${r.horaFim}</td>
                    <td><c:out value="${r.nomeUsuario}"/></td>
                    <td>${r.participantes}</td>
                    <td><c:out value="${r.finalidade}"/></td>
                    <td>
                        <form class="inline" method="post" action="${ctx}/admin/pendentes">
                            <input type="hidden" name="id" value="${r.id}">
                            <button class="principal" type="submit" name="acao" value="aprovar">Aprovar</button>
                            <button class="perigo" type="submit" name="acao" value="recusar">Recusar</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
