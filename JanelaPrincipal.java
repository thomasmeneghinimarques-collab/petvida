package gui;

import servico.Clinica;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

/** Janela principal com uma aba para cada parte do sistema. */
public class JanelaPrincipal extends JFrame {

    private final List<Atualizavel> abas;

    public JanelaPrincipal(Clinica clinica) {
        super("PetVida - Clínica Veterinária");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));

        PainelTutores tutores = new PainelTutores(clinica);
        PainelAnimais animais = new PainelAnimais(clinica);
        PainelVeterinarios vets = new PainelVeterinarios(clinica);
        PainelAgenda agenda = new PainelAgenda(clinica);
        PainelConta conta = new PainelConta(clinica);
        abas = List.of(tutores, animais, vets, agenda, conta);

        JTabbedPane abasVisuais = new JTabbedPane();
        abasVisuais.addTab("Tutores", tutores);
        abasVisuais.addTab("Animais", animais);
        abasVisuais.addTab("Veterinários", vets);
        abasVisuais.addTab("Agenda", agenda);
        abasVisuais.addTab("Conta do tutor", conta);
        // ao trocar de aba, ela recarrega os dados (ex.: animal novo aparece na agenda)
        abasVisuais.addChangeListener(e -> abas.get(abasVisuais.getSelectedIndex()).atualizar());

        JLabel status = new JLabel("Os dados são salvos automaticamente na pasta \"dados\" (arquivos CSV).");
        status.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        add(abasVisuais, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);

        List<String> avisos = clinica.getAvisosDaCarga();
        if (!avisos.isEmpty()) {
            JOptionPane.showMessageDialog(this, String.join("\n", avisos), "Avisos ao carregar os dados",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
