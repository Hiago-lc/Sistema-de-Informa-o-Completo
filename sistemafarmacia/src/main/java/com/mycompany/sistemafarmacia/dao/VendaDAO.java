/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.dao;

import com.mycompany.sistemafarmacia.conexao.Conexao;
import com.mycompany.sistemafarmacia.utilitarios.Medicamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp; // Para data_hora_venda
import java.util.Date; // Para data atual
import java.util.List; // Para a lista de itens da venda

/**
 * Data Access Object (DAO) para gerenciar as operações de Venda.
 * Interage diretamente com a tabela 'tbvendas', que consolida as informações
 * de venda e de itens de venda em uma única tabela, conforme sua estrutura atual.
 */
public class VendaDAO {
    private Connection conexao;

    public VendaDAO() {
        // A conexão será estabelecida e fechada em cada método para garantir que
        // não haja conexões abertas desnecessariamente.
    }

    /**
     * Insere um item de venda (que na sua estrutura, representa uma linha da venda completa)
     * na tabela 'tbvendas'.
     *
     * @param vendaId O ID da transação de venda (gerado na aplicação para agrupar itens).
     * @param usuarioId O ID do usuário que realizou a venda.
     * @param formaPagamentoId O ID da forma de pagamento utilizada.
     * @param medicamento O objeto Medicamento que está sendo vendido.
     * @param quantidade A quantidade vendida do medicamento.
     * @param precoUnitarioVendido O preço unitário do medicamento no momento da venda.
     * @param subtotal O subtotal deste item de venda (quantidade * precoUnitarioVendido).
     * @return true se a inserção for bem-sucedida, false caso contrário.
     */
    public boolean inserirItemVenda(int vendaId, int usuarioId, int formaPagamentoId, Medicamento medicamento, int quantidade, double precoUnitarioVendido, double subtotal) {
        conexao = Conexao.conector(); // Abre a conexão
        // Os nomes das colunas devem corresponder EXATAMENTE aos nomes na sua tabela tbvendas.
        String sql = "INSERT INTO tbvendas (venda_id, forma_pagamento_id, data_hora_venda, usuario_id, medicamento_id, quantidade, preco_unitario_vendido, subtotal) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, vendaId); // O ID da transação da venda (gerado pela sua aplicação)
            pst.setInt(2, formaPagamentoId); // Forma de pagamento
            pst.setTimestamp(3, new Timestamp(new Date().getTime())); // Data e hora atual da venda
            pst.setInt(4, usuarioId); // Usuário que vendeu
            pst.setInt(5, medicamento.getMedicamentoId()); // ID do medicamento
            pst.setInt(6, quantidade); // Quantidade
            pst.setDouble(7, precoUnitarioVendido); // Preço unitário no momento da venda
            pst.setDouble(8, subtotal); // Subtotal do item

            int linhasAfetadas = pst.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir item de venda: " + e.getMessage());
            return false;
        } 
    }

    // Você pode adicionar outros métodos aqui, como buscar vendas por ID, etc.
}

