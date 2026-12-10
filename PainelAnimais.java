package gui;

import modelo.Animal;
import modelo.Tutor;
import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Aba de animais: cadastro vinculado a um tutor, remoção, busca e listagem. */
class PainelAnimais extends JPanel implements Atualizavel {

    private final Clinica clinica;
    private final JTextField campoCodigo = new JTextField(6);
    private final JTextField campoNome = new JTextField(18);
    private final JComboBox<String> campoEspecie = new JComboBox<>(new String[]{"Cão", "Gato", "Ave", "Coelho", "Outro"});
    private final JTextField campoRaca = new JTextField(18);
    private final JTextField campoIdade = new JTextField(4);
    private final JComboBox<String> campoPorte = new JComboBox<>(new String[]{"P", "M", "G"});
    private final JComboBox<Opcao> campoTutor = new JComboBox<>();
    private final JTextField campoBusca = new JTextField(16);
    private final Tabela tabela = new Tabela("Código", "Nome", "Espécie", "Raça", "Idade", "Porte", "Tutor");

    PainelAnimais(Clinica clinica) {
        super(new BorderLayout(10, 10));
        this.clinica = clinica;
        tabela.larguras(55, 140, 90, 160, 50, 50, 160);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        campoEspecie.setEditable(true);

        JPanel form = Ui.formulario(
                new String[]{"Código:", "Nome:", "Espécie:", "Raça (vazio = SRD):", "Idade (anos):", "Porte:", "Tutor:"},
                new JComponent[]{campoCodigo, campoNome, campoEspecie, campoRaca, campoIdade, campoPorte, campoTutor});
        form.setBorder(BorderFactory.createTitledBorder("Dados do animal"));

        JButton cadastrar = new JButton("Cadastrar");
        JButton remover = new JButton("Remover selecionado");
        JButton limpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(cadastrar);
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
        lista.setBorder(BorderFactory.createTitledBorder("Animais cadastrados"));
        lista.add(busca, BorderLayout.NORTH);
        lista.add(Ui.rolagem(tabela), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        cadastrar.addActionListener(e -> {
            String tutor = Opcao.chaveSelecionada(campoTutor);
            if (tutor == null) {
                JOptionPane.showMessageDialog(this, "Cadastre um tutor antes de cadastrar animais.");
                return;
            }
            if (Ui.executar(this, () -> clinica.cadastrarAnimal(
                    Ui.inteiro(campoCodigo, "Código"), campoNome.getText(),
                    String.valueOf(campoEspecie.getEditor().getItem()), campoRaca.getText(),
                    Ui.inteiro(campoIdade, "Idade"), String.valueOf(campoPorte.getSelectedItem()),
                    Integer.parseInt(tutor)), "Animal cadastrado.")) {
                limpar();
            }
        });
        remover.addActionListener(e -> {
            Object codigo = tabela.valorSelecionado(0);
            if (codigo == null) {
                JOptionPane.showMessageDialog(this, "Selecione um animal na tabela.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Remover o animal " + codigo + "?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                Ui.executar(this, () -> clinica.removerAnimal(Integer.parseInt(codigo.toString())), "Animal removido.");
                limpar();
            }
        });
        limpar.addActionListener(e -> limpar());
        buscar.addActionListener(e -> mostrar(clinica.buscarAnimais(campoBusca.getText())));
        todos.addActionListener(e -> {
            campoBusca.setText("");
            mostrar(clinica.listarAnimais());
        });

        limpar();
    }

    private void limpar() {
        campoCodigo.setText(String.valueOf(clinica.proximoCodigoAnimal()));
        campoNome.setText("");
        campoRaca.setText("");
        campoIdade.setText("");
        atualizar();
    }

    private void mostrar(List<Animal> animais) {
        List<Object[]> linhas = new ArrayList<>();
        for (Animal a : animais) {
            linhas.add(new Object[]{a.getCodigo(), a.getNome(), a.getEspecie(), a.getRaca(), a.getIdade(),
                    a.getPorte(), a.getTutor().getNome()});
        }
        tabela.preencher(linhas);
    }

    @Override
    public void atualizar() {
        campoTutor.removeAllItems();
        for (Tutor t : clinica.listarTutores()) {
            campoTutor.addItem(new Opcao(String.valueOf(t.getCodigo()), t.getCodigo() + " - " + t.getNome()));
        }
        mostrar(clinica.listarAnimais());
    }
}
