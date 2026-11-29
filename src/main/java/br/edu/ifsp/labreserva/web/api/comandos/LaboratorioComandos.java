package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;

/** Commands de /api/laboratorios. */
public final class LaboratorioComandos {

    private LaboratorioComandos() {}

    /** GET /api/laboratorios: ADMIN vê todos (inclusive inativos); os demais, só os ativos. */
    public static class Listar implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            UsuarioSessao u = ctx.usuario();
            ctx.ok(Montador.laboratorios(ctx.servicos().laboratorios().listar(!u.isAdmin())));
        }
    }

    /** POST /api/laboratorios (ADMIN): 201, 400 ou 403. */
    public static class Criar implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            LaboratorioDTO in = ctx.corpo(LaboratorioDTO.class);
            in.id = null;
            Laboratorio criado = ctx.servicos().laboratorios().cadastrar(ctx.usuario(), Montador.paraEntidade(in));
            ctx.criado(Montador.paraDTO(criado));
        }
    }

    /** PUT /api/laboratorios/{id} (ADMIN): 200, 400, 403 ou 404. O id vem da rota, não do corpo. */
    public static class Atualizar implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            LaboratorioDTO in = ctx.corpo(LaboratorioDTO.class);
            in.id = ctx.idDaRota("id");
            Laboratorio salvo = ctx.servicos().laboratorios().atualizar(ctx.usuario(), Montador.paraEntidade(in));
            ctx.ok(Montador.paraDTO(salvo));
        }
    }
}
