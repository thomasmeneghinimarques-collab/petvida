package gui;

import excecao.RegraNegocioException;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitários da interface: montar formulários e tabelas, converter o texto
 * digitado e mostrar mensagens. Aqui NÃO há regra de negócio: só conversão de
 * texto e exibição. As regras ficam em servico.Clinica.
 */
final class Ui {

    static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Ui() {
    }

    /** Ação da tela que pode falhar com a exceção do sistema. */
    @FunctionalInterface
    interface Acao {
        void executar() throws RegraNegocioException;
    }

    /**
     * Executa a ação e, se der erro, mostra a mensagem numa janela.
     * O programa nunca fecha com stack trace.
     */
    static boolean executar(Component pai, Acao acao, String mensagemSucesso) {
        try {
            acao.executar();
            if (mensagemSucesso != null) {
                JOptionPane.showMessageDialog(pai, mensagemSucesso, "PetVida", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        } catch (RegraNegocioException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Regra de negócio", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Dado inválido", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    // -------------------- conversão do texto digitado --------------------

    static int inteiro(JTextField campo, String nomeCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve ser um número inteiro.");
        }
    }

    static double decimal(JTextField campo, String nomeCampo) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve ser um número (ex.: 120,50).");
        }
    }

    static LocalDateTime dataHora(JTextField campo) {
        try {
            return LocalDateTime.parse(campo.getText().trim(), DATA_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data/hora deve estar no formato dd/mm/aaaa hh:mm (ex.: 02/12/2026 09:30).");
        }
    }

    static String moeda(double valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", valor);
    }

    // -------------------- montagem de componentes --------------------

    /** Formulário em duas colunas: rótulo à esquerda, campo à direita. */
    static JPanel formulario(String[] rotulos, JComponent[] campos) {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        for (int i = 0; i < rotulos.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;
            g.anchor = GridBagConstraints.LINE_END;
            painel.add(new JLabel(rotulos[i]), g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.LINE_START;
            painel.add(campos[i], g);
        }
        return painel;
    }

    static JScrollPane rolagem(Tabela tabela) {
        return new JScrollPane(tabela);
    }
}
