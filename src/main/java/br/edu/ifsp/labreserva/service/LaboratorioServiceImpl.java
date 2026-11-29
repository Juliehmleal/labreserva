package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class LaboratorioServiceImpl implements LaboratorioService {

    private final DataSource ds;
    private final LaboratorioValidator validator = new LaboratorioValidator();

    public LaboratorioServiceImpl(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Laboratorio> listar(boolean somenteAtivos) {
        return Transacao.executar(ds, con -> somenteAtivos
                ? new LaboratorioDAO(con).listarAtivos()
                : new LaboratorioDAO(con).listarTodos());
    }

    @Override
    public Laboratorio buscar(long id) {
        return Transacao.executar(ds, con -> new LaboratorioDAO(con).buscarPorId(id))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
    }

    @Override
    public Laboratorio buscarPorCodigo(String codigo) {
        String c = codigo == null ? "" : codigo.trim().toUpperCase();
        return Transacao.executar(ds, con -> new LaboratorioDAO(con).buscarPorCodigo(c))
                .orElseThrow(() -> new NaoEncontradoException("Laboratório não encontrado."));
    }

    @Override
    public Laboratorio cadastrar(UsuarioSessao usuario, Laboratorio lab) {
        exigirAdmin(usuario);
        normalizar(lab);
        validar(lab);
        return Transacao.executar(ds, con -> {
            LaboratorioDAO dao = new LaboratorioDAO(con);
            if (dao.buscarPorCodigo(lab.getCodigo()).isPresent())
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            return dao.inserir(lab);
        });
    }

    @Override
    public Laboratorio atualizar(UsuarioSessao usuario, Laboratorio lab) {
        exigirAdmin(usuario);
        if (lab.getId() == null)
            throw new DadosInvalidosException("Informe o laboratório a editar.");
        normalizar(lab);
        validar(lab);
        return Transacao.executar(ds, con -> {
            LaboratorioDAO dao = new LaboratorioDAO(con);
            if (dao.buscarPorId(lab.getId()).isEmpty())
                throw new NaoEncontradoException("Laboratório não encontrado.");
            Optional<Laboratorio> mesmoCodigo = dao.buscarPorCodigo(lab.getCodigo());
            if (mesmoCodigo.isPresent() && !mesmoCodigo.get().getId().equals(lab.getId()))
                throw new DadosInvalidosException("Já existe um laboratório com o código " + lab.getCodigo() + ".");
            dao.atualizar(lab);
            return lab;
        });
    }

    private void validar(Laboratorio lab) {
        List<String> erros = validator.validar(lab);
        if (!erros.isEmpty())
            throw new DadosInvalidosException(String.join(" ", erros));
    }

    private static void normalizar(Laboratorio lab) {
        if (lab.getCodigo() != null) lab.setCodigo(lab.getCodigo().trim().toUpperCase());
        if (lab.getNome() != null) lab.setNome(lab.getNome().trim());
        if (lab.getRecursos() != null && lab.getRecursos().isBlank()) lab.setRecursos(null);
    }

    private static void exigirAdmin(UsuarioSessao u) {
        if (u == null || u.getPerfil() != Perfil.ADMIN)
            throw new AcessoNegadoException("Apenas administradores gerenciam laboratórios.");
    }
}
