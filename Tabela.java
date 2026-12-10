package gui;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/** JTable somente leitura, com ordenação ao clicar no cabeçalho. */
class Tabela extends JTable {

    private final DefaultTableModel modelo;

    Tabela(String... colunas) {
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        setModel(modelo);
        setAutoCreateRowSorter(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(24);
        setFillsViewportHeight(true);
    }

    /** Define a largura preferida de cada coluna, na ordem. */
    void larguras(int... pixels) {
        for (int i = 0; i < pixels.length && i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setPreferredWidth(pixels[i]);
        }
    }

    void preencher(List<Object[]> linhas) {
        modelo.setRowCount(0);
        for (Object[] linha : linhas) {
            modelo.addRow(linha);
        }
    }

    /** Valor da coluna na linha selecionada (respeitando a ordenação), ou null se nada estiver selecionado. */
    Object valorSelecionado(int coluna) {
        int linha = getSelectedRow();
        if (linha < 0) {
            return null;
        }
        return modelo.getValueAt(convertRowIndexToModel(linha), coluna);
    }
}
