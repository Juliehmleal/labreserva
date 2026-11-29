package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;

import java.util.List;

/** L01: contrato de cadastro e consulta de laboratórios. */
public interface LaboratorioService {

    /** Todos os laboratórios (somenteAtivos = false) ou só os que recebem reservas. */
    List<Laboratorio> listar(boolean somenteAtivos);

    Laboratorio buscar(long id);

    Laboratorio buscarPorCodigo(String codigo);

    /** Somente ADMIN. Devolve o laboratório com o id gerado. */
    Laboratorio cadastrar(UsuarioSessao usuario, Laboratorio laboratorio);

    /** Somente ADMIN. Edita os dados e a ativação. */
    Laboratorio atualizar(UsuarioSessao usuario, Laboratorio laboratorio);
}
