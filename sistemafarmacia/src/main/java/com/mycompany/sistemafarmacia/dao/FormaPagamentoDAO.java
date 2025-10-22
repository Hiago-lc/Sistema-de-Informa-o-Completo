/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.dao;

import com.mycompany.sistemafarmacia.conexao.Conexao;
import com.mycompany.sistemafarmacia.utilitarios.FormaPagamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para a entidade FormaPagamento.
 * Fornece métodos para interagir com a tabela 'tbformas_pagamento'.
 */
public class FormaPagamentoDAO {
    private Connection conexao;

    public FormaPagamentoDAO() {
        // A conexão será estabelecida e passada para os métodos ou gerenciada globalmente
    }

    /**
     * Busca todas as formas de pagamento no banco de dados.
     * @return Uma lista de objetos FormaPagamento.
     */
    public List<FormaPagamento> buscarTodasFormasPagamento() {
        List<FormaPagamento> formasPagamento = new ArrayList<>();
        conexao = Conexao.conector();// Obtenha a conexão
        String sql = "SELECT forma_pagamento_id, forma FROM tbformaspagamento";
        
        try (PreparedStatement pst = conexao.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                FormaPagamento fp = new FormaPagamento();
                fp.setFormaPagamentoId(rs.getInt("forma_pagamento_id"));
                fp.setDescricao(rs.getString("forma"));
                formasPagamento.add(fp);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar formas de pagamento: " + e.getMessage());
        }
        return formasPagamento;
    }
}
