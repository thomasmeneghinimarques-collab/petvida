package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Serviço de banho e tosa. NÃO herda de Atendimento (não tem veterinário),
 * mas implementa Agendavel: pode ser agendado e cobrado como os outros.
 */
public class BanhoTosa implements Agendavel {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final double ADICIONAL_TOSA = 40.0;

    private final int codigo;
    private final LocalDateTime dataHora;
    private final Animal animal;
    private final boolean incluiTosa;

    public BanhoTosa(int codigo, LocalDateTime dataHora, Animal animal, boolean incluiTosa) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do serviço deve ser positivo.");
        }
        if (dataHora == null || animal == null) {
            throw new IllegalArgumentException("Data/hora e animal são obrigatórios.");
        }
        this.codigo = codigo;
        this.dataHora = dataHora;
        this.animal = animal;
        this.incluiTosa = incluiTosa;
    }

    @Override
    public int getCodigo() { return codigo; }

    @Override
    public LocalDateTime getDataHora() { return dataHora; }

    @Override
    public Animal getAnimal() { return animal; }

    public boolean isIncluiTosa() { return incluiTosa; }

    @Override
    public double calcularValor() {
        double banho = switch (animal.getPorte()) {
            case "P" -> 50.0;
            case "M" -> 70.0;
            default -> 90.0; // G
        };
        return incluiTosa ? banho + ADICIONAL_TOSA : banho;
    }

    @Override
    public int getDuracaoMinutos() {
        return incluiTosa ? 90 : 60;
    }

    @Override
    public String paraLinhaCsv() {
        return "BANHO;" + codigo + ";" + dataHora + ";" + animal.getCodigo() + ";" + incluiTosa;
    }

    @Override
    public String getDescricao() {
        return (incluiTosa ? "Banho e tosa" : "Banho") + " - " + animal.getNome();
    }

    @Override
    public String toString() {
        return String.format("#%d %-10s | %s | %-6s | %s | %3d min | R$ %8.2f",
                codigo, incluiTosa ? "Banho+Tosa" : "Banho", dataHora.format(FORMATO),
                animal.getNome(), "(sem veterinário)", getDuracaoMinutos(), calcularValor());
    }
}
