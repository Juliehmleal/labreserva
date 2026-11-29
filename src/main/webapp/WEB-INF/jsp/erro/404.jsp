<%@ page isErrorPage="true" %>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>404 · Página não encontrada</h1>
<p>O endereço <code><c:out value="${requestScope['jakarta.servlet.error.request_uri']}"/></code> não existe
    ou o item procurado não foi encontrado.</p>
<p><a href="${ctx}/agenda">Voltar para a agenda</a></p>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
