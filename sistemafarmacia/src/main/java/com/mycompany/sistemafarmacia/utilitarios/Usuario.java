/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.utilitarios;

import java.util.Date; // Para data_cadastro

/**
 * Representa um objeto Usuario.
 * Corresponde à tabela 'tbusuarios' no banco de dados.
 */
public class Usuario {
    private int usuarioId;
    private String nome;
    private String email;
    private String senha; // Em sistemas reais, deve ser hash!
    private String cargo;
    private Date dataCadastro;

    public Usuario() {
    }

    public Usuario(int usuarioId, String nome, String email, String senha, String cargo, Date dataCadastro) {
        this.usuarioId = usuarioId;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.cargo = cargo;
        this.dataCadastro = dataCadastro;
    }

    // Getters e Setters
    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Date getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(Date dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
