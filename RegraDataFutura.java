package servico.regras;

import excecao.RegraNegocioException;
import modelo.Agendavel;

import java.time.LocalDateTime;
import java.util.List;

/** Não é permitido agendar em data/hora que já passou. */
public class RegraDataFutura implements RegraAgendamento {

    @Override
    public void validar(Agendavel novo, List<Agendavel> existentes) throws RegraNegocioException {
        if (novo.getDataHora().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Não é possível agendar em data/hora passada.");
        }
    }
}
