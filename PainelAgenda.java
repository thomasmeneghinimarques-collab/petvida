package gui;

import modelo.Agendavel;
import modelo.Animal;
import modelo.Veterinario;
import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Aba da agenda: agendar os 4 tipos de serviço, cancelar, buscar e listar por data. */
class PainelAgenda extends JPanel implements Atualizavel {

    private static final String CONSULTA = "Consulta";
    private static final String VACINACAO = "Vacinação";
    private static final String CIRURGIA = "Cirurgia";
    private static final String BANHO = "Banho e tosa";

    private final Clinica clinica;

    private final JComboBox<String> campoTipo = new JComboBox<>(new String[]{CONSULTA, VACINACAO, CIRURGIA, BANHO});
    private final JTextField campoCodigo = new JTextField(6);
    private final JTextField campoDataHora = new JTextField(14);
    private final JComboBox<Opcao> campoAnimal = new JComboBox<>();
    private final JComboBox<Opcao> campoVet = new JComboBox<>();

    // campos específicos de cada tipo (trocados com CardLayout)
    private final JCheckBox campoRetorno = new JCheckBox("É retorno (50% de desconto)");
    private final JTextField campoVacina = new JTextField(14);
    private final JTextField campoDose = new JTextField(4);
    private final JTextField campoValorVacina = new JTextField(8);
    private final JTextField campoTipoCirurgia = new JTextField(14);
    private final JTextField campoHoras = new JTextField(5);
    private final JTextField campoAnestesia = new JTextField(8);
    private final JCheckBox campoTosa = new JCheckBox("Incluir tosa (+ R$ 40,00)");
    private final CardLayout cartoes = new CardLayout();
    private final JPanel especificos = new JPanel(cartoes);

    private final JTextField campoBusca = new JTextField(14);
    private final Tabela tabela = new Tabela("Código", "Serviço", "Início", "Fim", "Tutor", "Responsável", "Valor");
    private final JLabel rotuloTotal = new JLabel();

    PainelAgenda(Clinica clinica) {
        super(new BorderLayout(10, 10));
        this.clinica = clinica;
        tabela.larguras(55, 290, 120, 55, 120, 140, 90);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel comuns = Ui.formulario(
                new String[]{"Tipo:", "Código:", "Data/hora (dd/mm/aaaa hh:mm):", "Animal:", "Veterinário:"},
                new JComponent[]{campoTipo, campoCodigo, campoDataHora, campoAnimal, campoVet});
        comuns.setBorder(BorderFactory.createTitledBorder("Novo agendamento"));

        especificos.add(painelSimples(campoRetorno), CONSULTA);
        especificos.add(Ui.formulario(new String[]{"Vacina:", "Dose:", "Valor da vacina (R$):"},
                new JComponent[]{campoVacina, campoDose, campoValorVacina}), VACINACAO);
        especificos.add(Ui.formulario(new String[]{"Tipo de cirurgia:", "Duração (horas):", "Taxa de anestesia (R$):"},
                new JComponent[]{campoTipoCirurgia, campoHoras, campoAnestesia}), CIRURGIA);
        especificos.add(painelSimples(campoTosa), BANHO);
        especificos.setBorder(BorderFactory.createTitledBorder("Dados do tipo escolhido"));

        JButton agendar = new JButton("Agendar");
        JButton cancelar = new JButton("Cancelar selecionado");
        JButton limpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(agendar);
        botoes.add(cancelar);
        botoes.add(limpar);

        JPanel formulario = new JPanel(new BorderLayout(10, 0));
        formulario.add(comuns, BorderLayout.CENTER);
        formulario.add(especificos, BorderLayout.EAST);
        formulario.add(botoes, BorderLayout.SOUTH);

        JButton buscar = new JButton("Buscar");
        JButton todos = new JButton("Mostrar todos");
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar por nome do animal:"));
        busca.add(campoBusca);
        busca.add(buscar);
        busca.add(todos);

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD));
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(rotuloTotal);

        JPanel lista = new JPanel(new BorderLayout());
        lista.setBorder(BorderFactory.createTitledBorder("Agenda (ordenada por data e hora)"));
        lista.add(busca, BorderLayout.NORTH);
        lista.add(Ui.rolagem(tabela), BorderLayout.CENTER);
        lista.add(rodape, BorderLayout.SOUTH);

        add(formulario, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);

        campoTipo.addActionListener(e -> trocarTipo());
        agendar.addActionListener(e -> agendar());
        cancelar.addActionListener(e -> cancelar());
        limpar.addActionListener(e -> limpar());
        buscar.addActionListener(e -> mostrar(clinica.buscarAgendamentos(campoBusca.getText())));
        todos.addActionListener(e -> {
            campoBusca.setText("");
            mostrar(clinica.listarAgendamentos());
        });

        limpar();
    }

    private static JPanel painelSimples(JComponent componente) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(componente);
        return p;
    }

    /** Mostra os campos do tipo escolhido. Banho e tosa não usa veterinário. */
    private void trocarTipo() {
        String tipo = String.valueOf(campoTipo.getSelectedItem());
        cartoes.show(especificos, tipo);
        campoVet.setEnabled(!BANHO.equals(tipo));
    }

    /** A tela escolhe QUAL método chamar; as regras (conflito, horário, data) ficam na Clinica/Agenda. */
    private void agendar() {
        String tipo = String.valueOf(campoTipo.getSelectedItem());
        String animal = Opcao.chaveSelecionada(campoAnimal);
        String crmv = Opcao.chaveSelecionada(campoVet);
        if (animal == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um animal antes de agendar.");
            return;
        }
        if (crmv == null && !BANHO.equals(tipo)) {
            JOptionPane.showMessageDialog(this, "Cadastre um veterinário antes de agendar este serviço.");
            return;
        }
        boolean ok = Ui.executar(this, () -> {
            int codigo = Ui.inteiro(campoCodigo, "Código");
            int codAnimal = Integer.parseInt(animal);
            switch (tipo) {
                case CONSULTA -> clinica.agendarConsulta(codigo, Ui.dataHora(campoDataHora), codAnimal, crmv,
                        campoRetorno.isSelected());
                case VACINACAO -> clinica.agendarVacinacao(codigo, Ui.dataHora(campoDataHora), codAnimal, crmv,
                        campoVacina.getText(), Ui.inteiro(campoDose, "Dose"), Ui.decimal(campoValorVacina, "Valor da vacina"));
                case CIRURGIA -> clinica.agendarCirurgia(codigo, Ui.dataHora(campoDataHora), codAnimal, crmv,
                        campoTipoCirurgia.getText(), Ui.decimal(campoHoras, "Duração"), Ui.decimal(campoAnestesia, "Taxa de anestesia"));
                default -> clinica.agendarBanhoTosa(codigo, Ui.dataHora(campoDataHora), codAnimal, campoTosa.isSelected());
            }
        }, "Agendamento realizado.");
        if (ok) {
            limpar();
        }
    }

    private void cancelar() {
        Object codigo = tabela.valorSelecionado(0);
        if (codigo == null) {
            JOptionPane.showMessageDialog(this, "Selecione um agendamento na tabela.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Cancelar o agendamento " + codigo + "?", "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            Ui.executar(this, () -> clinica.cancelarAgendamento(Integer.parseInt(codigo.toString())),
                    "Agendamento cancelado.");
            limpar();
        }
    }

    private void limpar() {
        campoCodigo.setText(String.valueOf(clinica.proximoCodigoAgendamento()));
        LocalDate dia = LocalDate.now().plusDays(1);
        if (dia.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dia = dia.plusDays(1);
        }
        campoDataHora.setText(dia.atTime(9, 0).format(Ui.DATA_HORA));
        campoRetorno.setSelected(false);
        campoVacina.setText("");
        campoDose.setText("1");
        campoValorVacina.setText("");
        campoTipoCirurgia.setText("");
        campoHoras.setText("1");
        campoAnestesia.setText("");
        campoTosa.setSelected(false);
        trocarTipo();
        atualizar();
    }

    private void mostrar(List<Agendavel> agendamentos) {
        List<Object[]> linhas = new ArrayList<>();
        for (Agendavel a : agendamentos) {
            // polimorfismo: descrição, responsável e valor vêm do objeto real
            linhas.add(new Object[]{a.getCodigo(), a.getDescricao(), a.getDataHora().format(Ui.DATA_HORA),
                    a.getDataHoraFim().toLocalTime().toString(), a.getAnimal().getTutor().getNome(),
                    a.getResponsavel(), Ui.moeda(a.calcularValor())});
        }
        tabela.preencher(linhas);
        rotuloTotal.setText("Faturamento previsto da agenda: " + Ui.moeda(clinica.faturamentoPrevisto()));
    }

    @Override
    public void atualizar() {
        campoAnimal.removeAllItems();
        for (Animal a : clinica.listarAnimais()) {
            campoAnimal.addItem(new Opcao(String.valueOf(a.getCodigo()),
                    a.getCodigo() + " - " + a.getNome() + " (" + a.getTutor().getNome() + ")"));
        }
        campoVet.removeAllItems();
        for (Veterinario v : clinica.listarVeterinarios()) {
            campoVet.addItem(new Opcao(v.getCrmv(), v.getNome() + " - " + v.getEspecialidade()));
        }
        mostrar(clinica.listarAgendamentos());
    }
}
