package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.service.PersistenciaException;
import br.edu.ifsp.labreserva.web.StatusHttp;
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
 *
 * W06: na API todo erro é JSON no formato {"erro": "..."}; as exceções da aplicação viram
 * o status do StatusHttp (L04) e qualquer outra falha vira 500 sem expor detalhes internos.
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
            erro(req, resp, outroMetodo ? 405 : 404, outroMetodo ? "Método não permitido." : "Recurso não encontrado.");
            return;
        }

        try {
            rota.get().comando().executar(new ContextoApi(req, resp, rota.get().parametros()));
        } catch (PersistenciaException e) {
            log("Falha de banco em " + metodo + " " + caminho, e);
            erro(req, resp, 500, "Falha ao acessar o banco de dados.");
        } catch (LabReservaException e) {
            erro(req, resp, StatusHttp.de(e), e.getMessage());
        } catch (RuntimeException e) {
            log("Erro inesperado em " + metodo + " " + caminho, e);
            erro(req, resp, 500, "Erro interno no servidor.");
        }
    }

    /** Resposta de erro padrão da API: {"erro": "mensagem"}. */
    public static void erro(HttpServletRequest req, HttpServletResponse resp, int status, String mensagem) throws IOException {
        if (resp.isCommitted()) return;
        resp.resetBuffer();
        new ContextoApi(req, resp, Map.of()).json(status, Map.of("erro", mensagem));
    }
}
