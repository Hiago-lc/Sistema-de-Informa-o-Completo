/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.utilitarios;

/**
 * Representa uma Forma de Pagamento.
 * Corresponde à tabela 'tbformas_pagamento' no banco de dados.
 */
public class FormaPagamento {
    private int formaPagamentoId;
    private String descricao;

    // Construtor vazio
    public FormaPagamento() {
    }

    // Construtor completo
    public FormaPagamento(int formaPagamentoId, String descricao) {
        this.formaPagamentoId = formaPagamentoId;
        this.descricao = descricao;
    }

    // Getters e Setters
    public int getFormaPagamentoId() {
        return formaPagamentoId;
    }

    public void setFormaPagamentoId(int formaPagamentoId) {
        this.formaPagamentoId = formaPagamentoId;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        // Útil para exibir a forma de pagamento em JComboBox
        return descricao;
    }
}
