<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Entrar no LabReserva</h1>

<form class="formulario" method="post" action="${ctx}/login">
    <label>E-mail
        <input type="email" name="email" value="<c:out value='${form_email}'/>" autocomplete="username" required autofocus>
    </label>
    <label>Senha
        <input type="password" name="senha" autocomplete="current-password" required>
    </label>
    <label class="opcao"><input type="checkbox" name="lembrar" value="sim" ${form_lembrar ? 'checked' : ''}> Lembrar meu e-mail neste navegador (30 dias)</label>
    <button class="principal" type="submit">Entrar</button>
</form>
<p><a href="${ctx}/api/publico/agenda?lab=LAB01">Agenda pública (sem login, em JSON)</a></p>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
