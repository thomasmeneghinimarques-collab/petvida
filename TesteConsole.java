package app;

import excecao.RegraNegocioException;
import modelo.Agendavel;
import modelo.Animal;
import modelo.BanhoTosa;
import modelo.Cirurgia;
import modelo.Consulta;
import modelo.ContaTutor;
import modelo.Tutor;
import modelo.Vacinacao;
import modelo.Veterinario;
import servico.Agenda;
import servico.CadastroTutores;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Teste pelo console (criado na E2) do núcleo do domínio da Clínica Veterinária PetVida.
 * Cada bloco demonstra um requisito técnico. Nenhum erro termina com stack trace:
 * todas as exceções são capturadas e a mensagem é exibida.
 */
public class TesteConsole {

    private static final CadastroTutores cadastro = new CadastroTutores();
    private static final Agenda agenda = new Agenda();

    public static void main(String[] args) {
        titulo("PetVida - Teste do núcleo do domínio (E2)");

        // Datas sempre no futuro, para o teste funcionar em qualquer dia
        // (pula o domingo, porque a clínica não abre - regra criada na E4)
        LocalDate amanha = proximoDiaUtil(LocalDate.now().plusDays(1));
        LocalDate depois = proximoDiaUtil(amanha.plusDays(1));

        try {
            // ---------------- R1 / R7: cadastro de tutores ----------------
            titulo("1. Cadastro de tutores (CRUD)");
            Tutor ana = new Tutor(1, "Ana Souza", "12345678901", "(62) 99999-1111");
            Tutor bruno = new Tutor(2, "bruno lima", "98765432100", "(62) 98888-2222");
            Tutor carla = new Tutor(3, "Carla Mendes", "11122233344", "(62) 97777-3333");
            Tutor diego = new Tutor(4, "Diego Rocha", "55566677788", "(62) 96666-4444");
            cadastro.cadastrar(ana);
            cadastro.cadastrar(bruno);
            cadastro.cadastrar(carla);
            cadastro.cadastrar(diego);
            imprimir(cadastro.listar());

            // ---------------- R2: sobrecarga de construtor ----------------
            titulo("2. Animais (construtor sobrecarregado: com e sem raça)");
            Animal rex = new Animal(1, "Rex", "Cão", "Labrador", 5, "G", ana);
            Animal mia = new Animal(2, "Mia", "Gato", 3, "P", ana);          // sem raça -> SRD
            Animal thor = new Animal(3, "Thor", "Cão", "Bulldog", 2, "M", bruno);
            Animal luna = new Animal(4, "Luna", "Cão", 7, "M", carla);       // sem raça -> SRD
            imprimir(List.of(rex, mia, thor, luna));

            Veterinario drPaulo = new Veterinario("GO-1234", "Paulo Nunes", "Clínica geral");
            Veterinario draJulia = new Veterinario("GO-5678", "Júlia Castro", "Cirurgia");
            System.out.println(drPaulo);
            System.out.println(draJulia);

            // ---------------- R4 / R5: herança + interface ----------------
            titulo("3. Agendamentos (Consulta, Vacinação, Cirurgia e BanhoTosa)");
            agenda.agendar(new Consulta(1, amanha.atTime(9, 0), rex, drPaulo));
            agenda.agendar(new Vacinacao(2, amanha.atTime(10, 0), mia, drPaulo, "V4 Felina", 1, 90.0));
            agenda.agendar(new Cirurgia(3, depois.atTime(8, 0), thor, draJulia, "Castração", 1.5, 120.0));
            agenda.agendar(new BanhoTosa(4, amanha.atTime(14, 0), rex, true));
            agenda.agendar(new Consulta(5, amanha.atTime(9, 0), luna, drPaulo, true)); // retorno
            agenda.agendar(new BanhoTosa(6, depois.atTime(15, 0), luna, false));
            System.out.println("6 agendamentos realizados.");

            // ---------------- R7: relatório ordenado ----------------
            titulo("4. Relatório ordenado por data/hora (Comparator)");
            imprimir(agenda.listarOrdenadoPorData());

            // ---------------- R6: polimorfismo ----------------
            titulo("5. Polimorfismo: calcularValor() em uma List<Agendavel>");
            for (Agendavel a : agenda.listar()) {
                // a variável é do tipo da INTERFACE; o método executado é o da classe real
                System.out.printf("%-40s -> R$ %8.2f%n", a.getDescricao(), a.calcularValor());
            }
            System.out.printf("Faturamento previsto: R$ %.2f%n", agenda.calcularFaturamentoTotal());
            System.out.printf("Total previsto para %s: R$ %.2f%n", ana.getNome(), agenda.calcularTotalDoTutor(ana));

            // ---------------- R7: buscas (sobrecarga + sem diferenciar maiúsculas) ----------------
            titulo("6. Buscas");
            System.out.println("buscar(\"BRUNO\") em tutores:  " + cadastro.buscar("BRUNO"));
            System.out.println("buscar(\"rEx\") na agenda:");
            imprimir(agenda.buscar("rEx"));
            System.out.println("buscar(" + depois + ") na agenda:");
            imprimir(agenda.buscar(depois));
            System.out.println("buscar(3) em tutores: " + cadastro.buscar(3));

            titulo("7. Alterar e remover tutor; relatório ordenado por nome");
            cadastro.alterar(2, "Bruno Lima", "(62) 98888-0000");
            cadastro.remover(4); // Diego não tem animais: pode ser removido
            imprimir(cadastro.listarOrdenadoPorNome());

            // ---------------- Composição + dependência ----------------
            titulo("8. Fechamento da conta (composição ContaTutor -> ItemConta)");
            ContaTutor contaAna = new ContaTutor(ana);
            contaAna.fechar(agenda); // dependência: usa a Agenda só como parâmetro
            System.out.println(contaAna);

            // ---------------- R8: regras de negócio violadas ----------------
            titulo("9. Regras de negócio violadas (exceções tratadas)");
            testar("Agendar Rex em horário que conflita com a consulta das 9h",
                    () -> agenda.agendar(new Vacinacao(7, amanha.atTime(9, 15), rex, drPaulo, "V10", 2, 80.0)));
            testar("Agendar no passado",
                    () -> agenda.agendar(new Consulta(8, LocalDateTime.now().minusDays(1), thor, drPaulo)));
            testar("Cadastrar tutor com CPF repetido",
                    () -> cadastro.cadastrar(new Tutor(9, "Outra Ana", "12345678901", "(62) 91111-1111")));
            testar("Remover tutor que ainda tem animais",
                    () -> cadastro.remover(1));
            testar("Adicionar item em conta já fechada",
                    () -> contaAna.adicionarItem(new BanhoTosa(10, amanha.atTime(16, 0), mia, false)));
            testar("Agendar fora do horário de funcionamento (regra nova da E4)",
                    () -> agenda.agendar(new Consulta(14, amanha.atTime(21, 0), luna, drPaulo)));
            testar("Buscar tutor inexistente",
                    () -> cadastro.buscar(99));
            testar("Criar animal com porte inválido (validação no construtor)",
                    () -> new Animal(11, "Bolt", "Cão", 2, "XL", bruno));
            testar("Criar tutor com nome vazio (validação no construtor)",
                    () -> new Tutor(12, "   ", "99988877766", "(62) 90000-0000"));

            // Mostra que um agendamento SEM conflito com outro animal no mesmo horário é aceito
            titulo("10. Mesmo horário, animais diferentes: permitido");
            agenda.agendar(new Consulta(13, amanha.atTime(10, 0), thor, drPaulo));
            System.out.println("OK: Thor agendado às 10h (Mia também está às 10h, mas é outro animal).");

        } catch (RegraNegocioException | IllegalArgumentException e) {
            System.out.println("ERRO inesperado no roteiro de teste: " + e.getMessage());
        } finally {
            titulo("Fim do teste");
        }
    }

    // ---------- utilitários ----------

    private static LocalDate proximoDiaUtil(LocalDate dia) {
        return dia.getDayOfWeek() == java.time.DayOfWeek.SUNDAY ? dia.plusDays(1) : dia;
    }

    /** Ação de teste que pode lançar a exceção checked do sistema. */
    @FunctionalInterface
    private interface Acao {
        void executar() throws RegraNegocioException;
    }

    private static void testar(String descricao, Acao acao) {
        System.out.println("> " + descricao);
        try {
            acao.executar();
            System.out.println("  (nenhum erro - não era o esperado)");
        } catch (RegraNegocioException e) {
            System.out.println("  RegraNegocioException: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  Dado inválido: " + e.getMessage());
        }
    }

    private static void imprimir(List<?> itens) {
        if (itens.isEmpty()) {
            System.out.println("  (nenhum resultado)");
        }
        for (Object o : itens) {
            System.out.println("  " + o);
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }
}
