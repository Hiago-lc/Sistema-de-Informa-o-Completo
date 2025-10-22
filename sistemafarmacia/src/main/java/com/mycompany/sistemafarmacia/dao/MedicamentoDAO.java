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
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para a entidade Medicamento.
 * Fornece métodos para interagir com a tabela 'tbmedicamentos'.
 */
public class MedicamentoDAO {
    private Connection conexao;

    public MedicamentoDAO() {
        // A conexão será estabelecida e passada para os métodos ou gerenciada globalmente
    }

    /**
     * Busca todos os medicamentos no banco de dados.
     * @return Uma lista de objetos Medicamento.
     */
    public List<Medicamento> buscarTodosMedicamentos() {
        List<Medicamento> medicamentos = new ArrayList<>();
        conexao = Conexao.conector(); // Obtenha a conexão
        String sql = "SELECT medicamento_id, nome_comercial, principio_ativo, tipo, fabricante, preço, estoque, receita_obrigatoria, data_validade FROM tbmedicamentos";
        
        try (PreparedStatement pst = conexao.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) { // Usando try-with-resources para fechar automaticamente

            while (rs.next()) {
                Medicamento med = new Medicamento();
                med.setMedicamentoId(rs.getInt("medicamento_id"));
                med.setNomeComercial(rs.getString("nome_comercial"));
                med.setPrincipioAtivo(rs.getString("principio_ativo"));
                med.setTipo(rs.getString("tipo"));
                med.setFabricante(rs.getString("fabricante"));
                med.setPrecoVenda(rs.getDouble("preco_venda"));
                med.setEstoque(rs.getInt("estoque"));
                med.setReceitaObrigatoria(rs.getBoolean("receita_obrigatoria"));
                med.setDataValidade(rs.getDate("data_validade")); // Retorna java.sql.Date, que é um subtipo de java.util.Date
                medicamentos.add(med);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar todos os medicamentos: " + e.getMessage());
        } 
        return medicamentos;
    }
    
    /**
     * Busca medicamentos no banco de dados com base em uma pesquisa por nome comercial ou princípio ativo.
     * @param termoPesquisa O termo a ser pesquisado.
     * @return Uma lista de objetos Medicamento que correspondem ao termo.
     */
    public List<Medicamento> pesquisarMedicamentos(String termoPesquisa) {
        List<Medicamento> medicamentos = new ArrayList<>();
        conexao = Conexao.conector();
        // Usamos LIKE para busca parcial e CONCAT para buscar em mais de uma coluna
        String sql = "SELECT medicamento_id, nome_comercial, principio_ativo, tipo, fabricante, preço, estoque, receita_obrigatoria, data_validade " +
                     "FROM tbmedicamentos WHERE nome_comercial LIKE ? OR principio_ativo LIKE ? OR fabricante LIKE ?";
        
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, "%" + termoPesquisa + "%");
            pst.setString(2, "%" + termoPesquisa + "%");
            pst.setString(3, "%" + termoPesquisa + "%");

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Medicamento med = new Medicamento();
                    med.setMedicamentoId(rs.getInt("medicamento_id"));
                    med.setNomeComercial(rs.getString("nome_comercial"));
                    med.setPrincipioAtivo(rs.getString("principio_ativo"));
                    med.setTipo(rs.getString("tipo"));
                    med.setFabricante(rs.getString("fabricante"));
                    med.setPrecoVenda(rs.getDouble("preço"));
                    med.setEstoque(rs.getInt("estoque"));
                    med.setReceitaObrigatoria(rs.getBoolean("receita_obrigatoria"));
                    med.setDataValidade(rs.getDate("data_validade"));
                    medicamentos.add(med);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao pesquisar medicamentos: " + e.getMessage());
        } 
        return medicamentos;
    }

     /**
     * Atualiza o estoque de um medicamento após uma venda.
     * @param medicamentoId O ID do medicamento a ser atualizado.
     * @param quantidadeVendida A quantidade vendida a ser subtraída do estoque.
     * @return true se o estoque foi atualizado com sucesso, false caso contrário.
     */
    public boolean atualizarEstoque(int medicamentoId, int quantidadeVendida) {
        conexao = Conexao.conector();
        String sql = "UPDATE tbmedicamentos SET estoque = estoque - ? WHERE medicamento_id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, quantidadeVendida);
            pst.setInt(2, medicamentoId);
            int linhasAfetadas = pst.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar estoque do medicamento: " + e.getMessage());
            return false;
        } 
    }
} 
