<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Nova reserva</h1>

<form class="formulario" method="post" action="${ctx}/reservas/nova">
    <label>Laboratório
        <select name="lab" required>
            <c:forEach var="l" items="${laboratorios}">
                <option value="${l.id}" ${l.id.toString() == form_lab ? 'selected' : ''}>
                    <c:out value="${l.codigo} · ${l.nome} (até ${l.capacidade} pessoas)"/>
                </option>
            </c:forEach>
        </select>
    </label>

    <label>Data
        <input type="date" name="data" value="<c:out value='${form_data}'/>" required>
    </label>

    <label>Início
        <select name="inicio" required>
            <c:forEach var="h" items="${horasInicio}">
                <option ${h == form_inicio ? 'selected' : ''}>${h}</option>
            </c:forEach>
        </select>
    </label>

    <label>Fim
        <select name="fim" required>
            <c:forEach var="h" items="${horasFim}">
                <option ${h == form_fim ? 'selected' : ''}>${h}</option>
            </c:forEach>
        </select>
    </label>

    <label>Participantes
        <input type="number" name="participantes" min="1" value="<c:out value='${form_participantes}'/>" required>
    </label>

    <label>Finalidade (5 a 200 caracteres)
        <textarea name="finalidade" rows="3" maxlength="200" required><c:out value="${form_finalidade}"/></textarea>
    </label>

    <c:if test="${podeRecorrencia}">
        <fieldset>
            <legend>Recorrência</legend>
            <label class="opcao"><input type="checkbox" name="recorrente" value="sim" ${form_recorrente ? 'checked' : ''}>
                Repetir a mesma faixa toda semana</label>
            <label>Número de semanas (2 a 8)
                <input type="number" name="semanas" min="2" max="8" value="<c:out value='${form_semanas}'/>">
            </label>
        </fieldset>
    </c:if>

    <button class="principal" type="submit">Reservar</button>
</form>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
