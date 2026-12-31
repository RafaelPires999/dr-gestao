/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.drgestao.dao;

import br.com.drgestao.config.ConnectionFactory;
import br.com.drgestao.model.LogOperacao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author rafa_
 */
public class LogOperacaoDAO {
    public void inserirLog(Connection con, LogOperacao log) throws SQLException {
        String sql = "INSERT INTO log_operacao(id_usuario, data_hora, operacao, descricao) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)){
            if(log.getIdUsuario() == null){
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, log.getIdUsuario());
            }
            ps.setObject(2, log.getDataHora());
            ps.setString(3, log.getOperacao());
            ps.setString(4, log.getDescricao());
            ps.executeUpdate();
        }
    }
    
    public List<LogOperacao> consultar(LocalDate data, Integer idUsuario, List<String> operacoes) throws SQLException{
        String sql = "SELECT l.id_log, l.id_usuario, u.nome, l.data_hora, l.operacao, l.descricao "
                + "FROM log_operacao l "
                + "LEFT JOIN usuario u ON u.id_usuario = l.id_usuario "
                + "WHERE 1=1";
        List<Object> valores = new ArrayList<>();
        
        // FILTRO 1: DATA
        if (data != null) {
            sql += " AND l.data_hora >= ? AND l.data_hora < ?";
            valores.add(data.atStartOfDay());
            valores.add(data.plusDays(1).atStartOfDay());
        }
        
        // FILTRO 2: OPERACAO
        if (idUsuario != null) {
            sql += " AND l.id_usuario = ?";
            valores.add(idUsuario);
        }
        
        // FILTRO 3: TIPO OPERACAO
        if (operacoes != null && !operacoes.isEmpty()) {
            sql += " AND l.operacao IN (";
            for (int i = 0; i < operacoes.size(); i++) {
                if (i > 0) {
                    sql += ", ";
                }
                sql += "?";
                valores.add(operacoes.get(i));
            }
            sql += ")";
        }

        sql += " ORDER BY l.data_hora DESC";
        
        List<LogOperacao> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)){
            for(int i = 0; i < valores.size(); i++){
                ps.setObject(i + 1 , valores.get(i));
            }
            
            try (ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }
    
    private LogOperacao montar(ResultSet rs) throws SQLException{
        LogOperacao log = new LogOperacao();
        log.setId(rs.getInt("id_log"));
        
        int idUsuario = rs.getInt("Id_usuario");
        if(rs.wasNull()){
            log.setIdUsuario(null);
        } else {
            log.setIdUsuario(idUsuario);
        }
        
        log.setNomeUsuario(rs.getString("nome"));
        log.setDataHora(rs.getObject("data_hora", LocalDateTime.class));
        log.setOperacao(rs.getString("operacao"));
        log.setDescricao(rs.getString("descricao"));
        return log;
    }
}