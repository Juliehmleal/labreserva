<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Dashboard</h1>
<p>Semana de <strong>${dash.semanaInicio}</strong> a <strong>${dash.semanaFim}</strong></p>

<div class="cartoes">
    <div class="cartao">
        <div>Usuários on-line</div>
        <div class="numero">${dash.usuariosOnline}</div>
    </div>
    <div class="cartao">
        <div>Horário de maior procura</div>
        <div class="numero">${empty dash.horarioMaiorProcura ? '—' : dash.horarioMaiorProcura.faixa}</div>
        <c:if test="${not empty dash.horarioMaiorProcura}"><small>${dash.horarioMaiorProcura.reservas} reservas ativas</small></c:if>
    </div>
    <c:forEach var="s" items="${dash.reservasPorStatus}">
        <div class="cartao">
            <div class="status ${s.key}">${s.key}</div>
            <div class="numero">${s.value}</div>
        </div>
    </c:forEach>
</div>

<h2>Ocupação da semana por laboratório</h2>
<table>
    <thead><tr><th>Laboratório</th><th>Horas reservadas</th><th>Ocupação (de 80 h)</th></tr></thead>
    <tbody>
    <c:forEach var="o" items="${dash.ocupacaoSemana}">
        <tr>
            <td><c:out value="${o.codigo} · ${o.nome}"/></td>
            <td>${o.horasReservadas}</td>
            <td>
                <div class="barra"><span style="width: ${o.percentual > 100 ? 100 : o.percentual}%"></span></div>
                ${o.percentual}%
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<h2>Laboratórios mais usados</h2>
<c:choose>
    <c:when test="${empty dash.laboratoriosMaisUsados}"><p>Ainda não há reservas confirmadas.</p></c:when>
    <c:otherwise>
        <ol>
            <c:forEach var="u" items="${dash.laboratoriosMaisUsados}">
                <li><c:out value="${u.codigo} · ${u.nome}"/>: ${u.horas} h em ${u.reservas} reserva(s) confirmada(s)</li>
            </c:forEach>
        </ol>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
