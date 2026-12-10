package gui;

import modelo.ContaTutor;
import modelo.ItemConta;
import modelo.Tutor;
import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/** Aba da conta: escolhe o tutor e mostra os itens cobrados e o total. */
class PainelConta extends JPanel implements Atualizavel {

    private final Clinica clinica;
    private final JComboBox<Opcao> campoTutor = new JComboBox<>();
    private final Tabela tabela = new Tabela("Item", "Valor");
    private final JLabel rotuloTotal = new JLabel("Total: -");

    PainelConta(Clinica clinica) {
        super(new BorderLayout(10, 10));
        this.clinica = clinica;
        tabela.larguras(600, 120);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton gerar = new JButton("Fechar conta");
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.setBorder(BorderFactory.createTitledBorder("Conta do tutor"));
        topo.add(new JLabel("Tutor:"));
        topo.add(campoTutor);
        topo.add(gerar);

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 18f));
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(rotuloTotal);

        JPanel lista = new JPanel(new BorderLayout());
        lista.setBorder(BorderFactory.createTitledBorder("Itens cobrados (todos os serviços dos animais do tutor)"));
        lista.add(Ui.rolagem(tabela), BorderLayout.CENTER);
        lista.add(rodape, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        gerar.addActionListener(e -> fecharConta());
        atualizar();
    }

    private void fecharConta() {
        String codigo = Opcao.chaveSelecionada(campoTutor);
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Não há tutores cadastrados.");
            return;
        }
        tabela.preencher(new ArrayList<>());
        rotuloTotal.setText("Total: -");
        Ui.executar(this, () -> {
            ContaTutor conta = clinica.gerarConta(Integer.parseInt(codigo));
            List<Object[]> linhas = new ArrayList<>();
            for (ItemConta item : conta.getItens()) {
                linhas.add(new Object[]{item.getDescricao(), Ui.moeda(item.getValor())});
            }
            tabela.preencher(linhas);
            rotuloTotal.setText("Total: " + Ui.moeda(conta.calcularTotal()));
        }, null);
    }

    @Override
    public void atualizar() {
        campoTutor.removeAllItems();
        for (Tutor t : clinica.listarTutores()) {
            campoTutor.addItem(new Opcao(String.valueOf(t.getCodigo()), t.getCodigo() + " - " + t.getNome()));
        }
    }
}
