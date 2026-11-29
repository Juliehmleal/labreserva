package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Usuario;

import javax.sql.DataSource;
import java.util.Optional;

/** S01: login por e-mail e senha. */
public class AuthServiceImpl implements AuthService {

    /** Mesma mensagem para e-mail inexistente e senha errada: não revela quais e-mails existem. */
    public static final String MENSAGEM_FALHA = "E-mail ou senha inválidos.";

    /** Usado quando o e-mail não existe, para que o tempo de resposta seja parecido nos dois casos. */
    private static final String HASH_REFERENCIA = SenhaHasher.gerar("senha-indisponivel");

    private final DataSource ds;

    public AuthServiceImpl(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public UsuarioSessao login(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank())
            throw new DadosInvalidosException("Informe e-mail e senha.");

        Optional<Usuario> encontrado = Transacao.executar(ds,
                con -> new UsuarioDAO(con).buscarPorEmail(email.trim().toLowerCase()));

        String hash = encontrado.map(Usuario::getSenhaHash).orElse(HASH_REFERENCIA);
        boolean senhaOk = SenhaHasher.confere(senha, hash);
        if (encontrado.isEmpty() || !senhaOk)
            throw new NaoAutenticadoException(MENSAGEM_FALHA);

        Usuario u = encontrado.get();
        return new UsuarioSessao(u.getId(), u.getNome(), u.getPerfil());
    }
}
