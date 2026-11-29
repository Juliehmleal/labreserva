package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;

/** L01: contrato de autenticação, usado pela web, pela API e pelo importador. */
public interface AuthService {

    /**
     * Confere e-mail e senha e devolve o usuário autenticado (sem a senha).
     * @throws DadosInvalidosException  se e-mail ou senha vierem vazios
     * @throws NaoAutenticadoException  se o e-mail não existir ou a senha estiver errada
     */
    UsuarioSessao login(String email, String senha);
}
