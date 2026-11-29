package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;
import br.edu.ifsp.labreserva.web.StatusHttp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Página /admin/laboratorios: lista, cadastro, edição e ativação de laboratórios. */
@WebServlet("/admin/laboratorios")
public class LaboratoriosServlet extends PaginaBase {

    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = longOuNull(req.getParameter("id"));
        Laboratorio form = id == null ? novoLaboratorio() : servicos().laboratorios().buscar(id);
        mostrar(req, resp, form);
    }

    /**
     * W03 (PRG): salvar com erro volta ao formulário por forward, com mensagens e campos;
     * com sucesso, redirect para a lista e mensagem exibida uma única vez.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao u = usuario(req);
        if ("alternar".equals(req.getParameter("acao"))) {
            alternar(req, resp, u);
            return;
        }

        Laboratorio form = new Laboratorio();
        form.setId(longOuNull(req.getParameter("id")));
        form.setCodigo(req.getParameter("codigo") == null ? null : req.getParameter("codigo").trim().toUpperCase());
        form.setNome(req.getParameter("nome"));
        form.setCapacidade(intOuZero(req.getParameter("capacidade")));
        form.setRecursos(req.getParameter("recursos"));
        form.setAtivo("sim".equals(req.getParameter("ativo")));

        List<String> erros = validator.validar(form);   // W02
        if (!erros.isEmpty()) {
            voltar(req, resp, form, erros, 400);
            return;
        }
        try {
            if (form.getId() == null) {
                Laboratorio novo = servicos().laboratorios().cadastrar(u, form);
                Flash.sucesso(req, "Laboratório " + novo.getCodigo() + " cadastrado.");
            } else {
                servicos().laboratorios().atualizar(u, form);
                Flash.sucesso(req, "Laboratório " + form.getCodigo() + " atualizado.");
            }
            redirecionar(req, resp, "/admin/laboratorios");
        } catch (LabReservaException e) {
            voltar(req, resp, form, List.of(e.getMessage()), StatusHttp.de(e));
        }
    }

    private void alternar(HttpServletRequest req, HttpServletResponse resp, UsuarioSessao u) throws IOException {
        Long id = longOuNull(req.getParameter("id"));
        try {
            if (id == null) throw new DadosInvalidosException("Laboratório não informado.");
            Laboratorio lab = servicos().laboratorios().buscar(id);
            lab.setAtivo(!lab.isAtivo());
            servicos().laboratorios().atualizar(u, lab);
            Flash.sucesso(req, "Laboratório " + lab.getCodigo() + (lab.isAtivo() ? " ativado." : " desativado."));
        } catch (LabReservaException e) {
            Flash.erro(req, e.getMessage());
        }
        redirecionar(req, resp, "/admin/laboratorios");
    }

    private void voltar(HttpServletRequest req, HttpServletResponse resp, Laboratorio form, List<String> erros, int status)
            throws ServletException, IOException {
        req.setAttribute("erros", erros);
        resp.setStatus(status);
        mostrar(req, resp, form);
    }

    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, Laboratorio form)
            throws ServletException, IOException {
        req.setAttribute("laboratorios", servicos().laboratorios().listar(false));
        req.setAttribute("form", form);
        exibir(req, resp, "admin/laboratorios", "Laboratórios");
    }

    protected static Laboratorio novoLaboratorio() {
        Laboratorio l = new Laboratorio();
        l.setAtivo(true);
        l.setCapacidade(20);
        return l;
    }
}
