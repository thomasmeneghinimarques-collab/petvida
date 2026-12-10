package app;

import excecao.RegraNegocioException;
import persistencia.RepositorioCsv;
import servico.Clinica;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Cria a pasta "dados" com registros de exemplo (mais de 10), passando por
 * TODAS as regras de negócio, como se fossem digitados na tela.
 * ATENÇÃO: apaga os CSV que já existirem na pasta "dados".
 */
public class GerarDadosExemplo {

    public static void main(String[] args) throws IOException {
        Path pasta = Path.of("dados");
        for (String arq : new String[]{"tutores.csv", "animais.csv", "veterinarios.csv", "agendamentos.csv"}) {
            Files.deleteIfExists(pasta.resolve(arq));
        }
        Clinica c = new Clinica(new RepositorioCsv(pasta));
        LocalDate d1 = diaUtil(LocalDate.now().plusDays(1));
        LocalDate d2 = diaUtil(d1.plusDays(1));
        LocalDate d3 = diaUtil(d2.plusDays(1));
        try {
            c.cadastrarVeterinario("GO-1234", "Paulo Nunes", "Clínica geral");
            c.cadastrarVeterinario("GO-5678", "Júlia Castro", "Cirurgia");
            c.cadastrarVeterinario("GO-9012", "Marcos Teixeira", "Dermatologia");

            c.cadastrarTutor(1, "Ana Souza", "12345678901", "(62) 99999-1111");
            c.cadastrarTutor(2, "Bruno Lima", "98765432100", "(62) 98888-2222");
            c.cadastrarTutor(3, "Carla Mendes", "11122233344", "(62) 97777-3333");
            c.cadastrarTutor(4, "Diego Rocha", "55566677788", "(62) 96666-4444");
            c.cadastrarTutor(5, "Elisa Prado", "22233344455", "(62) 95555-5555");

            c.cadastrarAnimal(1, "Rex", "Cão", "Labrador", 5, "G", 1);
            c.cadastrarAnimal(2, "Mia", "Gato", "", 3, "P", 1);
            c.cadastrarAnimal(3, "Thor", "Cão", "Bulldog", 2, "M", 2);
            c.cadastrarAnimal(4, "Luna", "Cão", "", 7, "M", 3);
            c.cadastrarAnimal(5, "Pipoca", "Coelho", "Mini Lop", 1, "P", 4);
            c.cadastrarAnimal(6, "Bidu", "Cão", "Golden Retriever", 4, "G", 5);
            c.cadastrarAnimal(7, "Frajola", "Gato", "Siamês", 6, "P", 5);

            c.agendarConsulta(1, d1.atTime(9, 0), 1, "GO-1234", false);
            c.agendarVacinacao(2, d1.atTime(10, 0), 2, "GO-1234", "V4 Felina", 1, 90.0);
            c.agendarBanhoTosa(3, d1.atTime(14, 0), 1, true);
            c.agendarCirurgia(4, d2.atTime(8, 0), 3, "GO-5678", "Castração", 1.5, 120.0);
            c.agendarConsulta(5, d2.atTime(9, 0), 4, "GO-1234", true);
            c.agendarBanhoTosa(6, d2.atTime(15, 0), 4, false);
            c.agendarConsulta(7, d2.atTime(11, 0), 6, "GO-9012", false);
            c.agendarVacinacao(8, d3.atTime(9, 30), 6, "GO-1234", "V10", 2, 85.0);
            c.agendarBanhoTosa(9, d3.atTime(10, 30), 7, true);
            c.agendarConsulta(10, d3.atTime(16, 0), 5, "GO-1234", false);
            c.agendarCirurgia(11, d3.atTime(13, 0), 2, "GO-5678", "Remoção de tártaro", 1.0, 80.0);
            System.out.println("Dados de exemplo gravados em " + pasta.toAbsolutePath());
        } catch (RegraNegocioException e) {
            System.out.println("Erro ao gerar dados: " + e.getMessage());
        }
    }

    private static LocalDate diaUtil(LocalDate dia) {
        return dia.getDayOfWeek() == DayOfWeek.SUNDAY ? dia.plusDays(1) : dia;
    }
}
