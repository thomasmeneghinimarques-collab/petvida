package gui;

import modelo.Veterinario;
import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Aba de veterinários: cadastro, remoção e listagem. */
class PainelVeterinarios extends JPanel implements Atualizavel {

    private final Clinica clinica;
    private final JTextField campoCrmv = new JTextField(10);
    private final JTextField campoNome = new JTextField(22);
    private final JTextField campoEspecialidade = new JTextField(18);
    private final Tabela tabela = new Tabela("CRMV", "Nome", "Especialidade");

    PainelVeterinarios(Clinica clinica) {
        super(new BorderLayout(10, 10));
        this.clinica = clinica;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formulario(new String[]{"CRMV:", "Nome:", "Especialidade:"},
                new JComponent[]{campoCrmv, campoNome, campoEspecialidade});
        form.setBorder(BorderFactory.createTitledBorder("Dados do veterinário"));

        JButton cadastrar = new JButton("Cadastrar");
        JButton remover = new JButton("Remover selecionado");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(cadastrar);
        botoes.add(remover);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        JPanel lista = new JPanel(new BorderLayout());
        lista.setBorder(BorderFactory.createTitledBorder("Veterinários"));
        lista.add(Ui.rolagem(tabela), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        cadastrar.addActionListener(e -> {
            if (Ui.executar(this, () -> clinica.cadastrarVeterinario(campoCrmv.getText(), campoNome.getText(),
                    campoEspecialidade.getText()), "Veterinário cadastrado.")) {
                campoCrmv.setText("");
                campoNome.setText("");
                campoEspecialidade.setText("");
                atualizar();
            }
        });
        remover.addActionListener(e -> {
            Object crmv = tabela.valorSelecionado(0);
            if (crmv == null) {
                JOptionPane.showMessageDialog(this, "Selecione um veterinário na tabela.");
                return;
            }
            Ui.executar(this, () -> clinica.removerVeterinario(crmv.toString()), "Veterinário removido.");
            atualizar();
        });
        atualizar();
    }

    @Override
    public void atualizar() {
        List<Object[]> linhas = new ArrayList<>();
        for (Veterinario v : clinica.listarVeterinarios()) {
            linhas.add(new Object[]{v.getCrmv(), v.getNome(), v.getEspecialidade()});
        }
        tabela.preencher(linhas);
    }
}
