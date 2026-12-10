package modelo;

import excecao.RegraNegocioException;
import servico.Agenda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Conta de um tutor: reúne os itens cobrados e calcula o total. */
public class ContaTutor {

    private final Tutor tutor;                                  // associação
    private final List<ItemConta> itens = new ArrayList<>();    // composição
    private boolean fechada;

    public ContaTutor(Tutor tutor) {
        if (tutor == null) {
            throw new IllegalArgumentException("A conta precisa de um tutor.");
        }
        this.tutor = tutor;
    }

    /** Cria o ItemConta aqui dentro (composição) a partir de qualquer Agendavel (polimorfismo). */
    public void adicionarItem(Agendavel agendavel) throws RegraNegocioException {
        if (fechada) {
            throw new RegraNegocioException("A conta de " + tutor.getNome() + " já está fechada.");
        }
        itens.add(new ItemConta(agendavel.getDescricao(), agendavel.calcularValor()));
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemConta item : itens) {
            total += item.getValor();
        }
        return total;
    }

    /**
     * DEPENDÊNCIA: a Agenda só é usada como parâmetro, não fica guardada como atributo.
     * Busca na agenda tudo o que foi feito para os animais do tutor e fecha a conta.
     */
    public void fechar(Agenda agenda) throws RegraNegocioException {
        if (fechada) {
            throw new RegraNegocioException("A conta de " + tutor.getNome() + " já está fechada.");
        }
        List<Agendavel> doTutor = agenda.buscarPorTutor(tutor);
        if (doTutor.isEmpty() && itens.isEmpty()) {
            throw new RegraNegocioException("Não há atendimentos para cobrar de " + tutor.getNome() + ".");
        }
        for (Agendavel a : doTutor) {
            adicionarItem(a);
        }
        fechada = true;
    }

    public Tutor getTutor() { return tutor; }
    public boolean isFechada() { return fechada; }

    public List<ItemConta> getItens() {
        return Collections.unmodifiableList(itens);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Conta de ").append(tutor.getNome())
          .append(fechada ? " [FECHADA]" : " [ABERTA]").append('\n');
        for (ItemConta item : itens) {
            sb.append("  ").append(item).append('\n');
        }
        sb.append(String.format("  %-45s R$ %8.2f", "TOTAL", calcularTotal()));
        return sb.toString();
    }
}
