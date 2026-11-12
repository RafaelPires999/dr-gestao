/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.drgestao.service;

import br.com.drgestao.dao.UsuarioDAO;
import br.com.drgestao.model.Usuario;
import br.com.drgestao.util.Senha;
import br.com.drgestao.util.Sessao;
import java.sql.SQLException;

/**
 *
 * @author rafa_
 */
public class AutenticacaoService {
    private UsuarioDAO dao = new UsuarioDAO();
    private LogService log = new LogService();
    
    public Usuario entrar(String login, String senha) throws SQLException{
        Usuario usuario = dao.buscaLoginUsuario(login.trim().toLowerCase());
        
        if(usuario == null || !usuario.getAtivo() || !Senha.confere(senha, usuario.getSenhaHash())){
            log.resgistrarTentativaLogin(login);
            throw new RegraNegocioException("Usuário ou senha inválidos");
        }
        
        Sessao.iniciar(usuario);
        dao.registrarAcessoUsuario(usuario.getId());
        log.registrar(TipoOperacao.ACESSO, "Login realizado");
        return usuario;
    }
    
    public void sair(){
        log.registrar(TipoOperacao.ACESSO, "Logout");
        Sessao.encerrar();
    }
}
