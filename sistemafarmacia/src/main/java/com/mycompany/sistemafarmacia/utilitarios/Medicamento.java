/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.utilitarios;

import java.util.Date; // Para data_validade

/**
 * Representa um objeto Medicamento.
 * Corresponde à tabela 'tbmedicamentos' no banco de dados.
 */
public class Medicamento {
    private int medicamentoId;
    private String nomeComercial;
    private String principioAtivo;
    private String tipo; // Mapeado de 'apresentacao' no UI
    private String fabricante;
    private double precoVenda;
    private int estoque;
    private boolean receitaObrigatoria;
    private Date dataValidade; // Usaremos java.util.Date para flexibilidade

    // Construtor vazio (necessário para alguns frameworks e manipulação)
    public Medicamento() {
    }

    // Construtor completo
    public Medicamento(int medicamentoId, String nomeComercial, String principioAtivo, String tipo, String fabricante, double precoVenda, int estoque, boolean receitaObrigatoria, Date dataValidade) {
        this.medicamentoId = medicamentoId;
        this.nomeComercial = nomeComercial;
        this.principioAtivo = principioAtivo;
        this.tipo = tipo;
        this.fabricante = fabricante;
        this.precoVenda = precoVenda;
        this.estoque = estoque;
        this.receitaObrigatoria = receitaObrigatoria;
        this.dataValidade = dataValidade;
    }

    // Getters e Setters para todos os atributos
    public int getMedicamentoId() {
        return medicamentoId;
    }

    public void setMedicamentoId(int medicamentoId) {
        this.medicamentoId = medicamentoId;
    }

    public String getNomeComercial() {
        return nomeComercial;
    }

    public void setNomeComercial(String nomeComercial) {
        this.nomeComercial = nomeComercial;
    }

    public String getPrincipioAtivo() {
        return principioAtivo;
    }

    public void setPrincipioAtivo(String principioAtivo) {
        this.principioAtivo = principioAtivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public boolean isReceitaObrigatoria() {
        return receitaObrigatoria;
    }

    public void setReceitaObrigatoria(boolean receitaObrigatoria) {
        this.receitaObrigatoria = receitaObrigatoria;
    }

    public Date getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(Date dataValidade) {
        this.dataValidade = dataValidade;
    }

    @Override
    public String toString() {
        // Útil para exibir o medicamento em JComboBoxes ou para depuração
        return nomeComercial + " (" + principioAtivo + ") - R$ " + String.format("%.2f", precoVenda);
    }
}
