/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.drgestao.view;

import br.com.drgestao.model.LogOperacao;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Diz para a tabela do Log o que mostrar: uma linha por registro.
 *
 * @author rafa_
 */
public class LogTableModel extends AbstractTableModel {

    private final String[] colunas = {"Data e hora", "Operador", "Operação", "Descrição"};
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<LogOperacao> lista = new ArrayList<>();

    public void setLista(List<LogOperacao> lista) {
        this.lista = lista;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return lista.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public boolean isCellEditable(int linha, int coluna) {
        return false;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        LogOperacao log = lista.get(linha);
        switch (coluna) {
            case 0:
                return log.getDataHora().format(formato);
            case 1:
                if (log.getNomeUsuario() == null) {
                    return "—";
                }
                return log.getNomeUsuario();
            case 2:
                return log.getOperacao();
            case 3:
                return log.getDescricao();
            default:
                return "";
        }
    }
}
