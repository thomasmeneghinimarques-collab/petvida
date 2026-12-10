package modelo;

import java.time.LocalDateTime;

/** Aplicação de vacina: valor da vacina + taxa fixa de aplicação. */
public class Vacinacao extends Atendimento {

    private static final double TAXA_APLICACAO = 30.0;

    private final String nomeVacina;
    private final int dose;
    private final double valorVacina;

    public Vacinacao(int codigo, LocalDateTime dataHora, Animal animal, Veterinario veterinario,
                     String nomeVacina, int dose, double valorVacina) {
        super(codigo, dataHora, animal, veterinario);
        if (nomeVacina == null || nomeVacina.isBlank()) {
            throw new IllegalArgumentException("Nome da vacina é obrigatório.");
        }
        if (dose < 1) {
            throw new IllegalArgumentException("Dose deve ser 1 ou mais.");
        }
        if (valorVacina < 0) {
            throw new IllegalArgumentException("Valor da vacina não pode ser negativo.");
        }
        this.nomeVacina = nomeVacina.trim();
        this.dose = dose;
        this.valorVacina = valorVacina;
    }

    public String getNomeVacina() { return nomeVacina; }
    public int getDose() { return dose; }

    @Override
    public double calcularValor() {
        return valorVacina + TAXA_APLICACAO;
    }

    @Override
    public int getDuracaoMinutos() {
        return 15;
    }

    @Override
    public String paraLinhaCsv() {
        return "VACINACAO;" + camposCsvComuns() + ";" + nomeVacina.replace(";", ",") + ";" + dose + ";" + valorVacina;
    }

    @Override
    protected String getTipo() {
        return "Vacinação";
    }

    @Override
    public String getDescricao() {
        return super.getDescricao() + " (" + nomeVacina + ", " + dose + "ª dose)";
    }
}
