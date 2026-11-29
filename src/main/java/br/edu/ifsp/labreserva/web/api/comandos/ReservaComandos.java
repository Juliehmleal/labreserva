package br.edu.ifsp.labreserva.web.api.comandos;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;
import java.util.List;

/** Commands de /api/reservas. Todos só traduzem JSON em chamadas ao ReservaService e vice-versa. */
public final class ReservaComandos {

    private ReservaComandos() {}

    /** GET /api/reservas[?status=&lab=]: usuário vê as suas; ADMIN vê todas, com filtros. */
    public static class Listar implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            StatusReserva status = status(ctx.parametro("status"));
            Long labId = laboratorio(ctx, ctx.parametro("lab"));
            ctx.ok(Montador.reservas(ctx.servicos().reservas().listar(ctx.usuario(), status, labId)));
        }

        private static StatusReserva status(String valor) {
            if (valor == null) return null;
            try {
                return StatusReserva.valueOf(valor.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new DadosInvalidosException("Status inválido: " + valor + ". Use PENDENTE, CONFIRMADA, RECUSADA ou CANCELADA.");
            }
        }

        /** Aceita o id numérico ou o código (LAB01). */
        private static Long laboratorio(ContextoApi ctx, String valor) {
            if (valor == null) return null;
            if (valor.chars().allMatch(Character::isDigit)) return Long.valueOf(valor);
            return ctx.servicos().laboratorios().buscarPorCodigo(valor).getId();
        }
    }

    /** POST /api/reservas: 201, 400, 409 ou 422. */
    public static class Criar implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            ReservaEntradaDTO in = ctx.corpo(ReservaEntradaDTO.class);
            Reserva criada = ctx.servicos().reservas().reservar(ctx.usuario(), Montador.paraEntidade(in));
            ctx.criado(Montador.paraDTO(criada));
        }
    }

    /** POST /api/reservas/recorrentes (PROFESSOR/ADMIN): 201, 400, 403, 409 ou 422. */
    public static class CriarRecorrente implements Comando {
        @Override
        public void executar(ContextoApi ctx) throws IOException {
            ReservaEntradaDTO in = ctx.corpo(ReservaEntradaDTO.class);
            if (in.semanas == null) throw new DadosInvalidosException("Informe o número de semanas (2 a 8).");
            List<Reserva> criadas = ctx.servicos().reservas()
                    .reservarRecorrente(ctx.usuario(), Montador.paraEntidade(in), in.semanas);
            ctx.criado(Montador.reservas(criadas));
        }
    }

    /** DELETE /api/reservas/{id} (dono ou ADMIN): cancela; 204, 403, 404 ou 422. */
    public static class Cancelar implements Comando {
        @Override
        public void executar(ContextoApi ctx) {
            ctx.servicos().reservas().cancelar(ctx.usuario(), ctx.idDaRota("id"));
            ctx.semConteudo();
        }
    }

    /** PATCH /api/reservas/{id}/aprovar (ADMIN): 204, 403, 404 ou 409. */
    public static class Aprovar implements Comando {
        @Override
        public void executar(ContextoApi ctx) {
            ctx.servicos().reservas().aprovar(ctx.usuario(), ctx.idDaRota("id"));
            ctx.semConteudo();
        }
    }

    /** PATCH /api/reservas/{id}/recusar (ADMIN): 204, 403 ou 404. */
    public static class Recusar implements Comando {
        @Override
        public void executar(ContextoApi ctx) {
            ctx.servicos().reservas().recusar(ctx.usuario(), ctx.idDaRota("id"));
            ctx.semConteudo();
        }
    }
}
