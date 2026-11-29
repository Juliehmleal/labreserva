package br.edu.ifsp.labreserva.web.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * W05: Front Controller da API. Recebe tudo em /api/*, procura o Command pelo método e
 * pelo caminho e o executa. Não conhece nenhum endpoint específico.
 */
@WebServlet("/api/*")
public class FrontController extends HttpServlet {

    private RegistroComandos registro;

    @Override
    public void init() {
        registro = ComandosApi.criar();
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String metodo = req.getMethod().toUpperCase();
        String caminho = req.getPathInfo() == null ? "/" : req.getPathInfo();

        Optional<RegistroComandos.Encontrada> rota = registro.procurar(metodo, caminho);
        if (rota.isEmpty()) {
            boolean outroMetodo = registro.existeCaminho(caminho);
            new ContextoApi(req, resp, Map.of()).json(outroMetodo ? 405 : 404,
                    Map.of("erro", outroMetodo ? "Método não permitido." : "Recurso não encontrado."));
            return;
        }
        rota.get().comando().executar(new ContextoApi(req, resp, rota.get().parametros()));
    }
}
