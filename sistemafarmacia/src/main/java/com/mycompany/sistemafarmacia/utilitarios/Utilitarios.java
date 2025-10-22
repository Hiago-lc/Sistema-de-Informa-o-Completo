/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemafarmacia.utilitarios;

import java.awt.Toolkit;
import javax.swing.JFrame;

public class Utilitarios {
    
    public void InserirIcone(JFrame frm){
    try{
        frm.setIconImage(Toolkit.getDefaultToolkit().getImage("G:\\UNIMONTES\\01-POO\\08-SistemadeFarmacia\\icon.png"));
    }catch(Exception ex){
    System.out.println(ex.toString());
    }
}
    
}


