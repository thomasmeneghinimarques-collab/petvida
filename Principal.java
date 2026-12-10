package app;

import gui.JanelaPrincipal;
import persistencia.RepositorioClinica;
import persistencia.RepositorioCsv;
import servico.Clinica;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

/** Ponto de entrada do sistema: abre a interface gráfica. */
public class Principal {

    public static void main(String[] args) {
        // DIP: aqui é o ÚNICO lugar que sabe que os dados ficam em CSV
        RepositorioClinica repositorio = new RepositorioCsv(Path.of("dados"));
        Clinica clinica = new Clinica(repositorio);

        SwingUtilities.invokeLater(() -> {
            usarVisualNimbus();
            new JanelaPrincipal(clinica).setVisible(true);
        });
    }

    private static void usarVisualNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // se o visual Nimbus não existir, segue com o padrão do Java
        }
    }
}
