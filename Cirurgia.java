package modelo;

import java.time.LocalDateTime;

/** Procedimento cirúrgico: valor base + valor por hora + taxa de anestesia. */
public class Cirurgia extends Atendimento {

    private static final double VALOR_BASE = 500.0;
    private static final double VALOR_HORA = 200.0;

    private final String tipo;
    private final double duracaoHoras;
    private final double taxaAnestesia;

    public Cirurgia(int codigo, LocalDateTime dataHora, Animal animal, Veterinario veterinario,
                    String tipo, double duracaoHoras, double taxaAnestesia) {
        super(codigo, dataHora, animal, veterinario);
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo da cirurgia é obrigatório.");
        }
        if (duracaoHoras <= 0 || duracaoHoras > 12) {
            throw new IllegalArgumentException("Duração da cirurgia deve ser entre 0 e 12 horas.");
        }
        if (taxaAnestesia < 0) {
            throw new IllegalArgumentException("Taxa de anestesia não pode ser negativa.");
        }
        this.tipo = tipo.trim();
        this.duracaoHoras = duracaoHoras;
        this.taxaAnestesia = taxaAnestesia;
    }

    public double getDuracaoHoras() { return duracaoHoras; }

    @Override
    public double calcularValor() {
        return VALOR_BASE + VALOR_HORA * duracaoHoras + taxaAnestesia;
    }

    @Override
    public int getDuracaoMinutos() {
        return (int) Math.round(duracaoHoras * 60);
    }

    @Override
    public String paraLinhaCsv() {
        return "CIRURGIA;" + camposCsvComuns() + ";" + tipo.replace(";", ",") + ";" + duracaoHoras + ";" + taxaAnestesia;
    }

    @Override
    protected String getTipo() {
        return "Cirurgia";
    }

    @Override
    public String getDescricao() {
        return super.getDescricao() + " (" + tipo + ")";
    }
}
