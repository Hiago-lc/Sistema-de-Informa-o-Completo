/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.dao;

import com.mycompany.sistemafarmacia.conexao.Conexao;
import com.mycompany.sistemafarmacia.utilitarios.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) para a entidade Usuario.
 * Fornece métodos para interagir com a tabela 'tbusuarios'.
 */
public class UsuarioDAO {
    private Connection conexao;

    public UsuarioDAO() {
        // A conexão será estabelecida e fechada em cada método para garantir que
        // não haja conexões abertas desnecessariamente.
    }

    /**
     * Busca um usuário pelo seu ID.
     * @param usuarioId O ID do usuário a ser buscado.
     * @return O objeto Usuario correspondente ou null se não for encontrado.
     */
    public Usuario buscarUsuarioPorId(int usuarioId) {
        Usuario usuario = null;
        conexao = Conexao.conector(); // Obtenha a conexão
        String sql = "SELECT usuario_id, nome, email, senha, cargo, data_cadastro FROM tbusuarios WHERE usuario_id = ?";
        
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, usuarioId);
            
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    usuario = new Usuario();
                    usuario.setUsuarioId(rs.getInt("usuario_id"));
                    usuario.setNome(rs.getString("nome"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setSenha(rs.getString("senha")); // Lembre-se: em prod, não expor senha!
                    usuario.setCargo(rs.getString("cargo"));
                    usuario.setDataCadastro(rs.getDate("data_cadastro"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por ID: " + e.getMessage());
            e.printStackTrace();
        } 
        return usuario;
    }
    
    // Método de autenticação já existe na Login.java, mas poderia estar aqui também.
}
