package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CLASSE ABSTRATA: não existe "atendimento genérico"; ele é sempre
 * Consulta, Vacinacao ou Cirurgia. Guarda o que é comum a todos.
 */
public abstract class Atendimento implements Agendavel {

    protected static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    protected final int codigo;
    protected LocalDateTime dataHora;
    protected final Animal animal;
    protected final Veterinario veterinario;

    public Atendimento(int codigo, LocalDateTime dataHora, Animal animal, Veterinario veterinario) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do atendimento deve ser positivo.");
        }
        if (dataHora == null || animal == null || veterinario == null) {
            throw new IllegalArgumentException("Data/hora, animal e veterinário são obrigatórios.");
        }
        this.codigo = codigo;
        this.dataHora = dataHora;
        this.animal = animal;
        this.veterinario = veterinario;
    }

    // ---- Métodos ABSTRATOS: cada subclasse implementa do seu jeito ----
    @Override
    public abstract double calcularValor();

    @Override
    public abstract int getDuracaoMinutos();

    /** Nome do tipo de atendimento ("Consulta", "Vacinação", "Cirurgia"). */
    protected abstract String getTipo();

    // ---- Métodos concretos, comuns a todos ----
    @Override
    public int getCodigo() { return codigo; }

    @Override
    public LocalDateTime getDataHora() { return dataHora; }

    @Override
    public Animal getAnimal() { return animal; }

    public Veterinario getVeterinario() { return veterinario; }

    @Override
    public String getResponsavel() {
        return veterinario.getNome();
    }

    /** Atendimentos clínicos sobrescrevem: envolvem o veterinário responsável. */
    @Override
    public boolean envolveVeterinario(String crmv) {
        return veterinario.getCrmv().equalsIgnoreCase(crmv);
    }

    /** Campos comuns a todos os atendimentos no CSV: código;dataHora;animal;crmv. */
    protected String camposCsvComuns() {
        return codigo + ";" + dataHora + ";" + animal.getCodigo() + ";" + veterinario.getCrmv();
    }

    @Override
    public String getDescricao() {
        return getTipo() + " - " + animal.getNome();
    }

    @Override
    public String toString() {
        return String.format("#%d %-10s | %s | %-6s | %s | %3d min | R$ %8.2f",
                codigo, getTipo(), dataHora.format(FORMATO), animal.getNome(),
                veterinario.getNome(), getDuracaoMinutos(), calcularValor());
    }
}
