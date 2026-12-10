package gui;

import javax.swing.JComboBox;

/**
 * Item de uma caixa de seleção: guarda a chave (código ou CRMV) e o texto exibido.
 * Usar este record evita cast ao ler o item escolhido.
 */
record Opcao(String chave, String rotulo) {

    @Override
    public String toString() {
        return rotulo;
    }

    /** Chave do item escolhido, ou null se a caixa estiver vazia. */
    static String chaveSelecionada(JComboBox<Opcao> combo) {
        int i = combo.getSelectedIndex();
        return i < 0 ? null : combo.getItemAt(i).chave();
    }
}
