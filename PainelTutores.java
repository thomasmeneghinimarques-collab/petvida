package gui;

import modelo.Tutor;
import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Aba de tutores: cadastro, alteração, remoção, busca por nome e listagem. */
class PainelTutores extends JPanel implements Atualizavel {

    private final Clinica clinica;
    private final JTextField campoCodigo = new JTextField(6);
    private final JTextField campoNome = new JTextField(22);
    private final JTextField campoCpf = new JTextField(14);
    private final JTextField campoTelefone = new JTextField(14);
    private final JTextField campoBusca = new JTextField(16);
    private final Tabela tabela = new Tabela("Código", "Nome", "CPF", "Telefone", "Animais");

    PainelTutores(Clinica clinica) {
        super(new BorderLayout(10, 10));
        this.clinica = clinica;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formulario(
                new String[]{"Código:", "Nome:", "CPF (11 dígitos):", "Telefone:"},
                new JComponent[]{campoCodigo, campoNome, campoCpf, campoTelefone});
        form.setBorder(BorderFactory.createTitledBorder("Dados do tutor"));

        JButton cadastrar = new JButton("Cadastrar");
        JButton alterar = new JButton("Alterar nome/telefone");
        JButton remover = new JButton("Remover selecionado");
        JButton limpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(cadastrar);
        botoes.add(alterar);
        botoes.add(remover);
        botoes.add(limpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        JButton buscar = new JButton("Buscar");
        JButton todos = new JButton("Mostrar todos");
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar por nome:"));
        busca.add(campoBusca);
        busca.add(buscar);
        busca.add(todos);

        JPanel lista = new JPanel(new BorderLayout());
        lista.setBorder(BorderFactory.createTitledBorder("Tutores cadastrados (ordem alfabética)"));
        lista.add(busca, BorderLayout.NORTH);
        lista.add(Ui.rolagem(tabela), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        // ---- ações: a tela só lê os campos e chama a Clinica ----
        cadastrar.addActionListener(e -> {
            if (Ui.executar(this, () -> clinica.cadastrarTutor(Ui.inteiro(campoCodigo, "Código"),
                    campoNome.getText(), campoCpf.getText(), campoTelefone.getText()), "Tutor cadastrado.")) {
                limpar();
            }
        });
        alterar.addActionListener(e -> {
            if (Ui.executar(this, () -> clinica.alterarTutor(Ui.inteiro(campoCodigo, "Código"),
                    campoNome.getText(), campoTelefone.getText()), "Tutor alterado.")) {
                limpar();
            }
        });
        remover.addActionListener(e -> {
            Object codigo = tabela.valorSelecionado(0);
            if (codigo == null) {
                JOptionPane.showMessageDialog(this, "Selecione um tutor na tabela.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Remover o tutor " + codigo + "?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (Ui.executar(this, () -> clinica.removerTutor(Integer.parseInt(codigo.toString())), "Tutor removido.")) {
                    limpar();
                }
            }
        });
        limpar.addActionListener(e -> limpar());
        buscar.addActionListener(e -> mostrar(clinica.buscarTutores(campoBusca.getText())));
        todos.addActionListener(e -> {
            campoBusca.setText("");
            atualizar();
        });
        tabela.getSelectionModel().addListSelectionListener(e -> preencherFormularioComSelecao());

        limpar();
    }

    private void preencherFormularioComSelecao() {
        if (tabela.valorSelecionado(0) == null) {
            return;
        }
        campoCodigo.setText(tabela.valorSelecionado(0).toString());
        campoNome.setText(tabela.valorSelecionado(1).toString());
        campoCpf.setText(tabela.valorSelecionado(2).toString());
        campoTelefone.setText(tabela.valorSelecionado(3).toString());
    }

    private void limpar() {
        campoCodigo.setText(String.valueOf(clinica.proximoCodigoTutor()));
        campoNome.setText("");
        campoCpf.setText("");
        campoTelefone.setText("");
        atualizar();
    }

    private void mostrar(List<Tutor> tutores) {
        List<Object[]> linhas = new ArrayList<>();
        for (Tutor t : tutores) {
            linhas.add(new Object[]{t.getCodigo(), t.getNome(), t.getCpf(), t.getTelefone(), t.getAnimais().size()});
        }
        tabela.preencher(linhas);
    }

    @Override
    public void atualizar() {
        mostrar(clinica.listarTutores());
    }
}
