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
import java.util.List;
/**
 *
 * @author rafa_
 */
public class UsuarioService {
    private final UsuarioDAO dao = new UsuarioDAO();
    private final LogService log = new LogService();
    
    public void salvar(Usuario u, String senhaPura) throws SQLException{
        if(u.getNome() == null || u.getNome().isBlank()){
            throw new RegraNegocioException("Informe o nome");
        }
        
        if(u.getLogin() == null || u.getLogin().isBlank()){
            throw new RegraNegocioException("Informe o login");
        }
        
        String login = u.getLogin().trim().toLowerCase();
        if(login.contains(" ")){
            throw new RegraNegocioException("O login não pode conter espaços");
        }
        u.setLogin(login);
        
        Usuario outro = dao.buscaLoginUsuario(login);
        if(u.getId() == null){
            if(outro != null){
                throw new RegraNegocioException("Usuário já existente");
            }
            
            if(senhaPura == null || senhaPura.length() < 6){
                throw new RegraNegocioException("Senha deve conter no mínimo 6 caracteres");
            }
            u.setSenhaHash(Senha.gerarHash(senhaPura));
            dao.inserirUsuario(u);
            log.registrar(TipoOperacao.CADASTRO, "Usuário cadastrado - " + u.getLogin());
        } else{
            if (outro != null && !outro.getId().equals(u.getId())) {
                throw new RegraNegocioException("Login já está em uso.");
            }
            
            if(!u.getAtivo() && u.getId().equals(Sessao.getIdUsuario())){
                throw new RegraNegocioException("Você não pode desativar o próprio usuário");
            }
            
            Usuario antes = dao.buscaPorIdUsuario(u.getId());
            boolean estavaAtivo = antes.getAtivo();
            boolean ficaAtivo = u.getAtivo();
            
            dao.atualizarUsuario(u);
            
            if(estavaAtivo != ficaAtivo){
                if(ficaAtivo){
                    log.registrar(TipoOperacao.CADASTRO, "Usuário ativo - " + u.getLogin());
                } else{
                    log.registrar(TipoOperacao.CADASTRO, "Usuário desativado - " + u.getLogin());
                }
            }
        }
    }
    
    public void trocarSenha(int idUsuario, String senhaAtual, String novaSenha, String confirmacao) throws SQLException{
        Usuario u = dao.buscaPorIdUsuario(idUsuario);
        
        if(u == null){
            throw new RegraNegocioException("Usuário não encontrado");
        }
        
        if(senhaAtual == null || !Senha.confere(senhaAtual, u.getSenhaHash())){
            throw new RegraNegocioException("Senha atual incorreta");
        }
        
        if(novaSenha == null || !novaSenha.equals(confirmacao)){
            throw new RegraNegocioException("As senhas não conferem");
        }
        
        if(novaSenha.length() < 6){
            throw new RegraNegocioException("A nova senha deve ter no mínimo 6 caracteres");
        }
        
        dao.atualizarSenhaUsuario(idUsuario, Senha.gerarHash(novaSenha));
        log.registrar(TipoOperacao.CADASTRO, "Senha alterada - " + u.getLogin());
    }
    
    public List<Usuario> listar() throws SQLException{
        return dao.listarUsuario();
    }
}