package app;

import excecao.RegraNegocioException;
import modelo.Agendavel;
import modelo.Animal;
import modelo.Tutor;
import persistencia.RepositorioCsv;
import servico.Clinica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * E3 - Teste pelo console da persistência em arquivos CSV.
 * Trabalha numa pasta temporária ("dados_teste"), sem mexer na pasta "dados" real.
 *
 *  1. Começa sem arquivos (arquivo ausente).
 *  2. Cadastra dados -> a Clinica grava os CSV.
 *  3. Cria uma NOVA Clinica lendo os mesmos arquivos -> os dados voltam.
 *  4. Corrompe os arquivos de propósito -> o sistema carrega o que é válido e avisa.
 */
public class TestePersistencia {

    private static final Path PASTA = Path.of("dados_teste");

    public static void main(String[] args) {
        try {
            limparPasta();

            titulo("1. Abrindo sem nenhum arquivo (arquivo ausente)");
            Clinica primeira = new Clinica(new RepositorioCsv(PASTA));
            imprimirAvisos(primeira);
            resumo(primeira);

            titulo("2. Cadastrando dados (cada operação grava os CSV)");
            LocalDate dia = LocalDate.now().plusDays(1);
            if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
                dia = dia.plusDays(1);
            }
            primeira.cadastrarVeterinario("GO-1234", "Paulo Nunes", "Clínica geral");
            primeira.cadastrarTutor(1, "Ana Souza", "12345678901", "(62) 99999-1111");
            primeira.cadastrarTutor(2, "Bruno Lima", "98765432100", "(62) 98888-2222");
            primeira.cadastrarAnimal(1, "Rex", "Cão", "Labrador", 5, "G", 1);
            primeira.cadastrarAnimal(2, "Mia", "Gato", "", 3, "P", 1);
            primeira.cadastrarAnimal(3, "Thor", "Cão", "Bulldog", 2, "M", 2);
            primeira.agendarConsulta(1, dia.atTime(9, 0), 1, "GO-1234", false);
            primeira.agendarVacinacao(2, dia.atTime(10, 0), 2, "GO-1234", "V4 Felina", 1, 90.0);
            primeira.agendarCirurgia(3, dia.atTime(13, 0), 3, "GO-1234", "Castração", 1.5, 120.0);
            primeira.agendarBanhoTosa(4, dia.atTime(15, 0), 1, true);
            resumo(primeira);
            mostrarArquivo("tutores.csv");
            mostrarArquivo("animais.csv");
            mostrarArquivo("agendamentos.csv");

            titulo("3. Nova Clinica lendo os mesmos arquivos (simula fechar e abrir o programa)");
            Clinica segunda = new Clinica(new RepositorioCsv(PASTA));
            imprimirAvisos(segunda);
            resumo(segunda);
            for (Tutor t : segunda.listarTutores()) {
                System.out.println("  " + t);
            }
            for (Agendavel a : segunda.listarAgendamentos()) {
                System.out.println("  " + a); // o objeto certo foi recriado: Consulta, Vacinacao, Cirurgia, BanhoTosa
            }
            System.out.printf("  Total da conta de Ana (recalculado depois de recarregar): R$ %.2f%n",
                    segunda.gerarConta(1).calcularTotal());

            titulo("4. Arquivos corrompidos de propósito");
            acrescentar("animais.csv", "9;Bolt;Cão");                                   // colunas faltando
            acrescentar("animais.csv", "10;Nina;Gato;SRD;2;XL;1");                       // porte inválido
            acrescentar("animais.csv", "11;Fred;Cão;SRD;4;M;99");                        // tutor inexistente
            acrescentar("agendamentos.csv", "CONSULTA;5;amanha;1;GO-1234;false");        // data inválida
            acrescentar("agendamentos.csv", "EXAME;6;2026-12-10T09:00;1;GO-1234");       // tipo desconhecido
            acrescentar("tutores.csv", "abc;Fulano;11111111111;(62) 90000-0000");       // código não numérico
            Files.deleteIfExists(PASTA.resolve("veterinarios.csv"));                     // arquivo apagado
            Clinica terceira = new Clinica(new RepositorioCsv(PASTA));
            imprimirAvisos(terceira);
            resumo(terceira);
            System.out.println("  -> O programa abriu normalmente e carregou tudo o que era válido.");

        } catch (RegraNegocioException | IOException e) {
            System.out.println("ERRO inesperado no teste: " + e.getMessage());
        } finally {
            titulo("Fim do teste (arquivos de teste ficaram em " + PASTA.toAbsolutePath() + ")");
        }
    }

    private static void resumo(Clinica c) {
        List<Animal> animais = c.listarAnimais();
        System.out.printf("  Carregado: %d veterinário(s), %d tutor(es), %d animal(is), %d agendamento(s)%n",
                c.listarVeterinarios().size(), c.listarTutores().size(), animais.size(), c.listarAgendamentos().size());
    }

    private static void imprimirAvisos(Clinica c) {
        if (c.getAvisosDaCarga().isEmpty()) {
            System.out.println("  (nenhum aviso)");
        }
        for (String aviso : c.getAvisosDaCarga()) {
            System.out.println("  AVISO: " + aviso);
        }
    }

    private static void mostrarArquivo(String nome) throws IOException {
        System.out.println("  --- " + nome + " ---");
        for (String linha : Files.readAllLines(PASTA.resolve(nome), StandardCharsets.UTF_8)) {
            System.out.println("  " + linha);
        }
    }

    private static void acrescentar(String arquivo, String linha) throws IOException {
        Files.writeString(PASTA.resolve(arquivo), linha + System.lineSeparator(), StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.APPEND);
    }

    private static void limparPasta() throws IOException {
        for (String arq : new String[]{"tutores.csv", "animais.csv", "veterinarios.csv", "agendamentos.csv"}) {
            Files.deleteIfExists(PASTA.resolve(arq));
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }
}
