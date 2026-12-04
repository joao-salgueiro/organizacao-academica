package com.academica.app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import com.academica.model.AgendaAcademica;
import com.academica.model.Atividade;
import com.academica.model.Disciplina;
import com.academica.model.Estudante;
import com.academica.model.Prova;
import com.academica.model.TarefaAcademica;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // ===== Estudante =====
        System.out.println("=== Dados do estudante ===");

        String nomeEstudante = "";
        while (nomeEstudante.isEmpty()) {
            System.out.print("Nome do estudante: ");
            nomeEstudante = sc.nextLine().trim();
            if (nomeEstudante.isEmpty()) {
                System.out.println("  Nome não pode ser vazio.");
            }
        }

        String periodo = "";
        while (periodo.isEmpty()) {
            System.out.print("Período (ex: 3º semestre): ");
            periodo = sc.nextLine().trim();
            if (periodo.isEmpty()) {
                System.out.println("  Período não pode ser vazio.");
            }
        }

        Estudante estudante = new Estudante(nomeEstudante, periodo);
        AgendaAcademica agenda = new AgendaAcademica(estudante);

        // ===== Disciplinas (repete enquanto o usuário quiser) =====
        int numDisciplina = 1;
        String continuar = "s";
        while (continuar.equalsIgnoreCase("s")) {
            cadastrarDisciplina(sc, estudante, agenda, numDisciplina);
            numDisciplina++;

            continuar = "";
            while (!continuar.equalsIgnoreCase("s") && !continuar.equalsIgnoreCase("n")) {
                System.out.print("Quer cadastrar mais alguma disciplina? [s/n]: ");
                continuar = sc.nextLine().trim();
                if (!continuar.equalsIgnoreCase("s") && !continuar.equalsIgnoreCase("n")) {
                    System.out.println("  Valor inválido, digite s ou n.");
                }
            }
        }

        // ===== Relatório =====
        mostrarRelatorio(estudante, agenda);

        // ===== Comandos (atualizar / deletar disciplina) =====
        while (true) {
            System.out.println();
            System.out.println("d + codigo = deleta disciplina");
            System.out.println("u + codigo = atualiza disciplina");
            System.out.println("l = mostra esse relatório novamente");
            System.out.println("s = sair");
            System.out.print("> ");
            if (!sc.hasNextLine()) {
                break;
            }
            String comando = sc.nextLine().trim();
            if (comando.isEmpty()) {
                continue;
            }

            String letra = comando.substring(0, 1).toLowerCase();
            String codigo = comando.substring(1).trim();

            if (letra.equals("s")) {
                break;
            } else if (letra.equals("l")) {
                mostrarRelatorio(estudante, agenda);
            } else if (letra.equals("d") || letra.equals("u")) {
                Disciplina disciplina = buscarDisciplina(estudante, codigo);
                if (disciplina == null) {
                    System.out.println("  Disciplina com código \"" + codigo + "\" não encontrada.");
                } else if (letra.equals("d")) {
                    agenda.removerTarefas(disciplina.getTarefas());
                    estudante.removerDisciplina(disciplina);
                    System.out.println("Disciplina " + disciplina.getNome() + " deletada.");
                } else {
                    disciplina.setNome(lerTexto(sc, "Novo nome"));
                    disciplina.setProfessor(lerTexto(sc, "Novo professor"));
                    editarDatas(sc, disciplina);
                    System.out.println("Disciplina " + disciplina.getCodigo() + " atualizada.");
                }
            } else {
                System.out.println("  Comando inválido.");
            }
        }

        sc.close();
    }

    private static void mostrarRelatorio(Estudante estudante, AgendaAcademica agenda) {
        System.out.println("\n=== Organização Acadêmica ===\n");
        System.out.println("Disciplinas matriculadas:");
        for (Disciplina disciplina : estudante.getDisciplinas()) {
            System.out.println("- " + disciplina.getNome() + " (" + disciplina.getCodigo() + ")"
                    + " | Professor: " + disciplina.getProfessor());
        }

        System.out.println();
        agenda.listarResumo();

        System.out.println();
        System.out.println("Próximas tarefas:");
        agenda.listarProximas(3);

        System.out.println();
        System.out.println(agenda.relatorioResumo());
    }

    private static void editarDatas(Scanner sc, Disciplina disciplina) {
        List<TarefaAcademica> tarefas = disciplina.getTarefas();
        if (tarefas.isEmpty()) {
            System.out.println("Esta disciplina não tem atividades nem provas.");
            return;
        }
        while (true) {
            System.out.println("\nAtividades e provas de " + disciplina.getNome() + ":");
            for (int i = 0; i < tarefas.size(); i++) {
                TarefaAcademica t = tarefas.get(i);
                System.out.println((i + 1) + ". " + t.getTitulo() + " (" + t.getTipo() + ")");
                System.out.println("   data: " + t.getPrazoFormatado());
            }
            System.out.print("selecione o número que deseja editar (Enter para sair): ");
            String escolha = sc.nextLine().trim();
            if (escolha.isEmpty()) {
                break;
            }
            if (!escolha.matches("\\d+") || Integer.parseInt(escolha) < 1 || Integer.parseInt(escolha) > tarefas.size()) {
                System.out.println("  Número inválido.");
                continue;
            }
            TarefaAcademica tarefa = tarefas.get(Integer.parseInt(escolha) - 1);
            tarefa.setPrazo(lerPrazo(sc));
            System.out.println("  Data atualizada.");
        }
    }

    private static Disciplina buscarDisciplina(Estudante estudante, String codigo) {
        for (Disciplina disciplina : estudante.getDisciplinas()) {
            if (disciplina.getCodigo().equalsIgnoreCase(codigo)) {
                return disciplina;
            }
        }
        return null;
    }

    private static String lerTexto(Scanner sc, String rotulo) {
        String texto = "";
        while (texto.isEmpty()) {
            System.out.print(rotulo + ": ");
            texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("  " + rotulo + " não pode ser vazio.");
            }
        }
        return texto;
    }

    private static void cadastrarDisciplina(Scanner sc, Estudante estudante, AgendaAcademica agenda, int numDisciplina) {
        System.out.println("\n=== Disciplina " + numDisciplina + " ===");

        String nomeD1 = "";
        while (nomeD1.isEmpty()) {
            System.out.print("Nome: ");
            nomeD1 = sc.nextLine().trim();
            if (nomeD1.isEmpty()) {
                System.out.println("  Nome não pode ser vazio.");
            }
        }

        String codigoD1 = "";
        while (codigoD1.isEmpty()) {
            System.out.print("Código: ");
            codigoD1 = sc.nextLine().trim();
            if (codigoD1.isEmpty()) {
                System.out.println("  Código não pode ser vazio.");
            }
        }

        String professorD1 = "";
        while (professorD1.isEmpty()) {
            System.out.print("Professor: ");
            professorD1 = sc.nextLine().trim();
            if (professorD1.isEmpty()) {
                System.out.println("  Professor não pode ser vazio.");
            }
        }

        Disciplina poo = new Disciplina(nomeD1, codigoD1, professorD1);
        estudante.adicionarDisciplina(poo);

        // Atividades da disciplina (repete enquanto o usuário quiser)
        boolean maisAtividades = true;
        int numAtividade = 1;
        while (maisAtividades) {
            System.out.println("-- Atividade " + numAtividade + " --");

            String titulo = "";
            while (titulo.isEmpty()) {
                System.out.print("Título: ");
                titulo = sc.nextLine().trim();
                if (titulo.isEmpty()) {
                    System.out.println("  Título não pode ser vazio.");
                }
            }

            LocalDate prazo = lerPrazo(sc);

            String descricao = "";
            while (descricao.isEmpty()) {
                System.out.print("Descrição: ");
                descricao = sc.nextLine().trim();
                if (descricao.isEmpty()) {
                    System.out.println("  Descrição não pode ser vazia.");
                }
            }

            String textoPrioridade = "";
            while (!textoPrioridade.matches("[1-5]")) {
                System.out.print("Prioridade (1 a 5): ");
                textoPrioridade = sc.nextLine().trim();
                if (!textoPrioridade.matches("[1-5]")) {
                    System.out.println("  Prioridade deve ser um número de 1 a 5.");
                }
            }
            int prioridade = Integer.parseInt(textoPrioridade);

            Atividade atividade = new Atividade(titulo, prazo, descricao, prioridade);
            poo.adicionarTarefa(atividade);
            agenda.adicionarTarefa(atividade);
            numAtividade++;

            String resposta = "";
            while (!resposta.equalsIgnoreCase("s") && !resposta.equalsIgnoreCase("n")) {
                System.out.print("Quer adicionar mais alguma atividade? [s/n]: ");
                resposta = sc.nextLine().trim();
                if (resposta.equalsIgnoreCase("s")) {
                    maisAtividades = true;
                } else if (resposta.equalsIgnoreCase("n")) {
                    maisAtividades = false;
                } else {
                    System.out.println("  Valor inválido, digite s ou n.");
                }
            }
        }

        // Prova da disciplina (só uma)
        System.out.println("-- Prova --");

        String tituloProva = "";
        while (tituloProva.isEmpty()) {
            System.out.print("Título: ");
            tituloProva = sc.nextLine().trim();
            if (tituloProva.isEmpty()) {
                System.out.println("  Título não pode ser vazio.");
            }
        }

        LocalDate prazoProva = lerPrazo(sc);

        String descricaoProva = "";
        while (descricaoProva.isEmpty()) {
            System.out.print("Descrição: ");
            descricaoProva = sc.nextLine().trim();
            if (descricaoProva.isEmpty()) {
                System.out.println("  Descrição não pode ser vazia.");
            }
        }

        String textoPrioridadeProva = "";
        while (!textoPrioridadeProva.matches("[1-5]")) {
            System.out.print("Prioridade (1 a 5): ");
            textoPrioridadeProva = sc.nextLine().trim();
            if (!textoPrioridadeProva.matches("[1-5]")) {
                System.out.println("  Prioridade deve ser um número de 1 a 5.");
            }
        }
        int prioridadeProva = Integer.parseInt(textoPrioridadeProva);

        String conteudoProva = "";
        while (conteudoProva.isEmpty()) {
            System.out.print("Conteúdo: ");
            conteudoProva = sc.nextLine().trim();
            if (conteudoProva.isEmpty()) {
                System.out.println("  Conteúdo não pode ser vazio.");
            }
        }

        Prova prova1 = new Prova(tituloProva, prazoProva, descricaoProva, prioridadeProva, conteudoProva);
        poo.adicionarTarefa(prova1);
        agenda.adicionarTarefa(prova1);
    }

    private static LocalDate lerPrazo(Scanner sc) {
        while (true) {
            System.out.print("Prazo (dd-mm-aaaa): ");
            try {
                LocalDate prazo = LocalDate.parse(sc.nextLine().trim(), TarefaAcademica.FORMATO_DATA);
                if (!prazo.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException("O prazo deve ser posterior à data de hoje.");
                }
                return prazo;
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use o formato dd-mm-aaaa. Tente novamente.");
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage() + " Tente novamente.");
            }
        }
    }
}
