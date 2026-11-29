package br.edu.ifsp.labreserva.cli;

import br.edu.ifsp.labreserva.dto.UsuarioSessao;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.service.LabReservaException;
import br.edu.ifsp.labreserva.service.Servicos;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * L05: importa as reservas do semestre a partir de um CSV, fora do Tomcat.
 *
 * Uso: java ... br.edu.ifsp.labreserva.cli.ImportadorReservas arquivo.csv email-do-admin [senha]
 * Se a senha não for passada, ela é pedida no console, sem eco.
 *
 * Formato do CSV (UTF-8, com cabeçalho, separado por vírgula; aspas permitidas na finalidade):
 *   laboratorio,data,inicio,fim,participantes,finalidade,semanas
 *   LAB01,2026-12-07,08:00,10:00,20,"Aula de redes, turma A",1
 * A coluna semanas é opcional: 1 (ou vazia) cria uma reserva avulsa; de 2 a 8, uma recorrente.
 *
 * Cada linha é criada pela mesma operação de serviço usada pela web e pela API
 * (ReservaService.reservar ou reservarRecorrente), com todas as regras da seção 2.
 * O resultado de cada linha é informado, e o importador continua após erros.
 */
public class ImportadorReservas {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: ImportadorReservas <arquivo.csv> <email-admin> [senha]");
            System.exit(2);
        }
        Path arquivo = Path.of(args[0]);
        String email = args[1];
        String senha = args.length >= 3 ? args[2] : lerSenha();

        DataSourceLinhaDeComando ds = DataSourceLinhaDeComando.doAmbiente();
        System.out.println("Banco: " + ds.getUrl());
        Servicos servicos = new Servicos(ds);

        UsuarioSessao admin;
        try {
            admin = servicos.auth().login(email, senha);
        } catch (LabReservaException e) {
            System.err.println("Falha no login: " + e.getMessage());
            System.exit(1);
            return;
        }
        if (!admin.isAdmin()) {
            System.err.println("O importador exige as credenciais de um administrador.");
            System.exit(1);
        }

        Resumo resumo = new ImportadorReservas(servicos, admin).importar(arquivo);
        System.out.printf("%nConcluído: %d linha(s) importada(s), %d com erro.%n", resumo.ok, resumo.erros);
        System.exit(resumo.erros == 0 ? 0 : 1);
    }

    private final Servicos servicos;
    private final UsuarioSessao admin;

    public ImportadorReservas(Servicos servicos, UsuarioSessao admin) {
        this.servicos = servicos;
        this.admin = admin;
    }

    public static final class Resumo {
        public int ok;
        public int erros;
    }

    public Resumo importar(Path arquivo) {
        Resumo resumo = new Resumo();
        try (BufferedReader in = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numero = 0;
            while ((linha = in.readLine()) != null) {
                numero++;
                if (numero == 1 && linha.toLowerCase().startsWith("laboratorio")) continue; // cabeçalho
                if (linha.isBlank() || linha.startsWith("#")) continue;
                try {
                    String resultado = importarLinha(linha);
                    resumo.ok++;
                    System.out.printf("Linha %d: OK - %s%n", numero, resultado);
                } catch (LabReservaException | IllegalArgumentException | DateTimeParseException e) {
                    resumo.erros++;
                    System.out.printf("Linha %d: ERRO - %s%n", numero, e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Não foi possível ler " + arquivo + ": " + e.getMessage());
            resumo.erros++;
        }
        return resumo;
    }

    private String importarLinha(String linha) {
        List<String> c = separar(linha);
        if (c.size() < 6)
            throw new IllegalArgumentException("esperadas ao menos 6 colunas, encontradas " + c.size());

        Laboratorio lab = servicos.laboratorios().buscarPorCodigo(c.get(0));
        Reserva r = new Reserva();
        r.setLaboratorioId(lab.getId());
        r.setData(LocalDate.parse(c.get(1).trim()));
        r.setHoraInicio(LocalTime.parse(c.get(2).trim()));
        r.setHoraFim(LocalTime.parse(c.get(3).trim()));
        r.setParticipantes(Integer.parseInt(c.get(4).trim()));
        r.setFinalidade(c.get(5));

        int semanas = c.size() > 6 && !c.get(6).isBlank() ? Integer.parseInt(c.get(6).trim()) : 1;
        if (semanas > 1) {
            List<Reserva> criadas = servicos.reservas().reservarRecorrente(admin, r, semanas);
            return criadas.size() + " reservas recorrentes em " + lab.getCodigo() + " a partir de " + r.getData();
        }
        Reserva criada = servicos.reservas().reservar(admin, r);
        return "reserva #" + criada.getId() + " em " + lab.getCodigo() + " " + criada.getData()
                + " " + criada.getHoraInicio() + "-" + criada.getHoraFim();
    }

    /** Divide uma linha CSV por vírgulas, respeitando campos entre aspas (duas aspas viram uma). */
    static List<String> separar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char ch = linha.charAt(i);
            if (entreAspas) {
                if (ch == '"' && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"');
                    i++;
                } else if (ch == '"') {
                    entreAspas = false;
                } else {
                    atual.append(ch);
                }
            } else if (ch == '"') {
                entreAspas = true;
            } else if (ch == ',') {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(ch);
            }
        }
        campos.add(atual.toString());
        return campos;
    }

    private static String lerSenha() {
        Console console = System.console();
        if (console == null) {
            System.err.println("Sem console disponível: passe a senha como terceiro argumento.");
            System.exit(2);
        }
        return new String(console.readPassword("Senha do administrador: "));
    }
}
