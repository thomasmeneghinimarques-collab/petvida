package modelo;

import java.time.LocalDateTime;

/** Consulta clínica comum ou retorno (retorno tem 50% de desconto). */
public class Consulta extends Atendimento {

    private static final double VALOR_BASE = 150.0;
    private final boolean retorno;

    public Consulta(int codigo, LocalDateTime dataHora, Animal animal, Veterinario veterinario, boolean retorno) {
        super(codigo, dataHora, animal, veterinario);
        this.retorno = retorno;
    }

    /** SOBRECARGA: sem informar, é uma consulta normal (não retorno). */
    public Consulta(int codigo, LocalDateTime dataHora, Animal animal, Veterinario veterinario) {
        this(codigo, dataHora, animal, veterinario, false);
    }

    public boolean isRetorno() { return retorno; }

    @Override
    public double calcularValor() {
        return retorno ? VALOR_BASE * 0.5 : VALOR_BASE;
    }

    @Override
    public int getDuracaoMinutos() {
        return 30;
    }

    @Override
    public String paraLinhaCsv() {
        return "CONSULTA;" + camposCsvComuns() + ";" + retorno;
    }

    @Override
    protected String getTipo() {
        return retorno ? "Retorno" : "Consulta";
    }
}
