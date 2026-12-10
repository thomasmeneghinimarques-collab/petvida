package modelo;

import java.time.LocalDateTime;

/**
 * INTERFACE (capacidade): tudo o que pode ser agendado e cobrado.
 * Implementada por Atendimento e por BanhoTosa, que NÃO são da mesma hierarquia.
 */
public interface Agendavel {

    int getCodigo();

    LocalDateTime getDataHora();

    int getDuracaoMinutos();

    Animal getAnimal();

    double calcularValor();

    String getDescricao();

    /**
     * Linha de texto para o arquivo CSV. Cada classe sabe se representar,
     * então o repositório salva qualquer Agendavel sem instanceof nem cast.
     */
    String paraLinhaCsv();

    /** Quem executa o serviço. Por padrão, a equipe de estética. */
    default String getResponsavel() {
        return "Equipe de estética";
    }

    /** Por padrão, um agendamento não envolve veterinário (ex.: banho e tosa). */
    default boolean envolveVeterinario(String crmv) {
        return false;
    }

    /** Horário de término, calculado a partir do início e da duração. */
    default LocalDateTime getDataHoraFim() {
        return getDataHora().plusMinutes(getDuracaoMinutos());
    }

    /** Dois agendamentos conflitam se os intervalos [início, fim) se sobrepõem. */
    default boolean conflitaCom(Agendavel outro) {
        return getDataHora().isBefore(outro.getDataHoraFim())
                && outro.getDataHora().isBefore(getDataHoraFim());
    }
}
