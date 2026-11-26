/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.drgestao.view;

import br.com.drgestao.model.Usuario;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author rafa_
 */
public class UsuarioTableModel extends AbstractTableModel {
    private final String[] colunas = {"NOME", "LOGIN", "ÚTIMO ACESSO", "SITUAÇÃO"};
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<Usuario> lista = new ArrayList<>();

    public void setLista(List<Usuario> lista){
        this.lista = lista;
        fireTableDataChanged();
    }
    
    public Usuario getUsuario(int linha){
        return lista.get(linha);
    }
    
    @Override
    public int getRowCount(){
        return lista.size();
    }
    
    @Override
    public int getColumnCount(){
        return colunas.length;
    }
    
    @Override
    public String getColumnName(int coluna){
        return colunas[coluna];
    }
    
    @Override
    public Object getValueAt(int linha, int coluna){
        Usuario u = lista.get(linha);
        
        switch(coluna){
            case 0:
                return u.getNome();
            case 1:
                return u.getLogin();
            case 2:
                if(u.getUltimoAcesso() == null){
                    return "-";
                }
                return u.getUltimoAcesso().format(formato);
            case 3:
                if(u.getAtivo()){
                    return "Ativo";
                }
                return "Inativo";
            default:
                return "";
        }
    }
}
