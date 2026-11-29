package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.Perfil;

import java.io.Serializable;

/**
 * S03: único objeto guardado na sessão. Só id, nome e perfil, nunca a senha
 * nem a entidade Usuario inteira.
 */
public class UsuarioSessao implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioSessao(Long id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }

    public boolean isAdmin() { return perfil == Perfil.ADMIN; }
}
