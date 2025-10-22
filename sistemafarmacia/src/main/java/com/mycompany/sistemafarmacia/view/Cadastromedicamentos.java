/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.sistemafarmacia.view;

import com.google.protobuf.TextFormat.ParseException;
import com.mycompany.sistemafarmacia.conexao.Conexao;
import com.mycompany.sistemafarmacia.view.Perfilusuario;
import com.mycompany.sistemafarmacia.utilitarios.Utilitarios;
import com.mycompany.sistemafarmacia.view.Vendas;
import java.sql.Connection;        // Para gerenciar a conexão
import java.sql.Date;
import java.sql.PreparedStatement; // Para executar consultas SQL preparadas
import java.sql.ResultSet;
import java.sql.SQLException;      // Para tratamento de exceções SQL
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author User
 */
public class Cadastromedicamentos extends javax.swing.JFrame {

    Connection conexao = null;
    PreparedStatement pst = null;
    ResultSet rs = null;
        
    private int usuarioIdLogado; 
    private String nomeUsuarioLogado;


    public Cadastromedicamentos(int usuarioId, String nomeUsuario) {
        initComponents();
        this.setLocationRelativeTo(null);
        conexao = Conexao.conector();
        Utilitarios u = new Utilitarios();
        u.InserirIcone(this);
        this.usuarioIdLogado = usuarioId; // ATRIBUIÇÃO DO ID
        this.nomeUsuarioLogado = nomeUsuario; // ATRIBUIÇÃO DO NOME
        
        
    }
    
    private void vendas(){
                Vendas vendas = new Vendas(usuarioIdLogado, nomeUsuarioLogado);
                vendas.setVisible(true);
                this.dispose(); // Fecha a tela de login
    }
    
    private void perfil() {                                             
    // Cria uma nova instância da TelaPerfil, passando o ID do usuário logado
    Perfilusuario telaPerfil = new Perfilusuario(usuarioIdLogado, nomeUsuarioLogado);
    telaPerfil.setVisible(true);
    this.dispose(); // Fecha o formulário de Login atual
    }

    public void sair(){
            Loginusuario login = new Loginusuario(); // Instancia o novo formulário
            login.setVisible(true); // Torna o novo formulário visível
            this.dispose(); // Fecha o formulário de Login atual
    }
    
    private void relatoriovendas(){
            try {
            Connection conexao = Conexao.conector();
                String reportPath = "G:\\UNIMONTES\\01-POO\\08-SistemadeFarmacia\\relatoriodevendas.jrxml";
                JasperReport jr = JasperCompileManager.compileReport(reportPath);
                JasperPrint jp = JasperFillManager.fillReport(jr, null, conexao);
                JasperViewer.viewReport(jp);
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
        private void relatorioestoque(){
            try {
            Connection conexao = Conexao.conector();
                String reportPath = "G:\\UNIMONTES\\01-POO\\08-SistemadeFarmacia\\estoque.jrxml";
                JasperReport jr = JasperCompileManager.compileReport(reportPath);
                JasperPrint jp = JasperFillManager.fillReport(jr, null, conexao);
                JasperViewer.viewReport(jp);
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limparCampos() {
        nomemedf.setText("");
        principiof.setText("");
        tipof.setText("");
        fabricantef.setText("");
        precof.setText("");
        quantidadef.setText("");
        receitasimf.setSelected(true); // Define "Não" como padrão novamente
        validadef.setText(""); 
        nomemedf.requestFocus(); // Coloca o foco no primeiro campo
    }
    
    private void cadastrarMedicamento() {
        // SQL para inserção de dados na tabela tbmedicamentos.
        // O medicamento_id é AUTO_INCREMENT, então não o incluímos na inserção.
        // As colunas devem corresponder EXATAMENTE aos nomes na sua tabela do DB.
        String sql = "INSERT INTO tbmedicamentos (nome_comercial, principio_ativo, tipo, fabricante, preço, estoque, receita_obrigatoria, data_validade) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            // Verifica se a conexão está ativa
            if (conexao == null) {
                JOptionPane.showMessageDialog(this, "Erro: Conexão com o banco de dados não está ativa.", "Erro Interno", JOptionPane.ERROR_MESSAGE);
                return;
            }

            pst = conexao.prepareStatement(sql); // Prepara a consulta SQL

            // Define os valores para cada placeholder (?) na query
            pst.setString(1, nomemedf.getText());
            pst.setString(2, principiof.getText());
            pst.setString(3, tipof.getText()); // 'Tipo' no UI -> 'apresentacao' no DB
            pst.setString(4, fabricantef.getText());
            
            // Converte preço e quantidade para tipos numéricos
            pst.setDouble(5, Double.parseDouble(precof.getText())); // Preço
            pst.setInt(6, Integer.parseInt(quantidadef.getText())); // Estoque (Quantidade)

            // Define o valor para receita_obrigatoria (0 para Não, 1 para Sim)
            pst.setInt(7, receitasimf.isSelected() ? 1 : 0);
            
            String dataValidadeStr = validadef.getText();
            if (!dataValidadeStr.isEmpty()) {
                // Formato esperado: dd/MM/yyyy (Formato brasileiro)
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                dateFormat.setLenient(false); // Não permite datas inválidas (ex: 30/02/2023)
                java.util.Date parsedDate = dateFormat.parse(dataValidadeStr);
                pst.setDate(8, new java.sql.Date(parsedDate.getTime())); // Converte para java.sql.Date
            } else {
                pst.setNull(8, java.sql.Types.DATE); // Se o campo estiver vazio, insere NULL no DB
            }
            
            

            // Validação simples para campos obrigatórios (adicione mais se necessário)
            if (nomemedf.getText().isEmpty() || precof.getText().isEmpty() || quantidadef.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Os campos 'Nome', 'Preço' e 'Quantidade' são obrigatórios.", "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
                return; // Impede a execução se campos obrigatórios estiverem vazios
            }
            
            // Executa a atualização no banco de dados
            int adicionado = pst.executeUpdate(); // Retorna o número de linhas afetadas

            if (adicionado > 0) {
                JOptionPane.showMessageDialog(this, "Medicamento cadastrado com sucesso!", "Cadastro Concluído", JOptionPane.INFORMATION_MESSAGE);
                limparCampos(); // Limpa os campos após o cadastro
            }

        } catch (NumberFormatException e) {
            // Captura erros de conversão de texto para número (preço, quantidade)
            JOptionPane.showMessageDialog(this, "Erro de formato nos campos numéricos (Preço/Quantidade).\nPor favor, insira apenas números válidos.", "Erro de Entrada", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (SQLException e) {
            // Captura erros SQL (ex: nome de coluna errado, problema no DB)
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar medicamento no banco de dados: " + e.getMessage(), "Erro de Banco de Dados", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            // Captura qualquer outro erro inesperado
            JOptionPane.showMessageDialog(this, "Ocorreu um erro inesperado: " + e.getMessage(), "Erro Geral", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            // Garante que o PreparedStatement seja fechado para liberar recursos
            try {
                if (pst != null) pst.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            // A conexão 'conexao' não é fechada aqui para ser reutilizada.
        }
    }

    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        receitassimnaof = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        t1 = new javax.swing.JLabel();
        jToggleButton4 = new javax.swing.JToggleButton();
        jLabel1 = new javax.swing.JLabel();
        nomemedf = new javax.swing.JTextField();
        principiof = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        tipof = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        fabricantef = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        precof = new javax.swing.JTextField();
        quantidadef = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cadastarmed = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        receitanaof = new javax.swing.JRadioButton();
        receitasimf = new javax.swing.JRadioButton();
        validadef = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu5 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(720, 400));

        t1.setFont(new java.awt.Font("Tusker Grotesk 6500 Medium", 0, 12)); // NOI18N
        t1.setForeground(new java.awt.Color(51, 0, 0));
        t1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        t1.setIcon(new javax.swing.ImageIcon("C:\\Users\\User\\Downloads\\Farmácia Facil.png")); // NOI18N
        t1.setToolTipText("");
        t1.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        jToggleButton4.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jToggleButton4.setText("Sair");
        jToggleButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton4ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel1.setText("Nome do Medicamento:");

        nomemedf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nomemedfActionPerformed(evt);
            }
        });

        principiof.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                principiofActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel2.setText("Principio Ativo:");

        jLabel3.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel3.setText("Tipo: Ex.: Capsula");

        tipof.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tipofActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel4.setText("Fabricante:");

        fabricantef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fabricantefActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel5.setText("Preço: Ex.: 00.00");

        precof.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                precofActionPerformed(evt);
            }
        });

        quantidadef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quantidadefActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel6.setText("Quantidade:");

        jLabel7.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel7.setText("Receita Obrigatória:");

        cadastarmed.setBackground(new java.awt.Color(0, 153, 51));
        cadastarmed.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        cadastarmed.setForeground(new java.awt.Color(255, 255, 255));
        cadastarmed.setText("Cadastrar");
        cadastarmed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cadastarmedActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Inter", 1, 18)); // NOI18N
        jLabel8.setText("Cadastro de Medicamentos");

        receitassimnaof.add(receitanaof);
        receitanaof.setText("Não");

        receitassimnaof.add(receitasimf);
        receitasimf.setText("Sim");
        receitasimf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                receitasimfActionPerformed(evt);
            }
        });

        validadef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                validadefActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        jLabel9.setText("Data de Validade: Ex.: AAAA-MM-DD");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(129, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jToggleButton4)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(tipof, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(receitasimf)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(receitanaof))
                                        .addComponent(jLabel7)))
                                .addGap(56, 56, 56)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(quantidadef, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9)
                                    .addComponent(validadef, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(principiof, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(56, 56, 56)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5)
                                    .addComponent(precof, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(nomemedf, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(56, 56, 56)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(fabricantef, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(124, 124, 124))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(230, 230, 230))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(cadastarmed, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(252, 252, 252))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(t1)
                        .addGap(257, 257, 257))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(jToggleButton4)
                .addGap(12, 12, 12)
                .addComponent(t1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(nomemedf, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(fabricantef, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(principiof, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(precof, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(quantidadef, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tipof, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(receitasimf)
                            .addComponent(receitanaof)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(validadef, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(cadastarmed, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        jMenu5.setText("MENU");

        jMenuItem1.setText("Perfil");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem1);

        jMenuItem2.setText("Vendas");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem2);

        jMenuItem3.setText("Cadastro de Medicamentos");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem3);

        jMenu1.setText("Relatórios");

        jMenuItem4.setText("Relatório de Vendas");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem4);

        jMenuItem5.setText("Relatório de Estoque");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem5);

        jMenu5.add(jMenu1);

        jMenuBar1.add(jMenu5);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 484, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton4ActionPerformed
        sair();
    }//GEN-LAST:event_jToggleButton4ActionPerformed

    private void nomemedfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nomemedfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nomemedfActionPerformed

    private void principiofActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_principiofActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_principiofActionPerformed

    private void tipofActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tipofActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tipofActionPerformed

    private void fabricantefActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fabricantefActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fabricantefActionPerformed

    private void precofActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_precofActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_precofActionPerformed

    private void quantidadefActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_quantidadefActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_quantidadefActionPerformed

    private void receitasimfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_receitasimfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_receitasimfActionPerformed

    private void cadastarmedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cadastarmedActionPerformed
        cadastrarMedicamento();
    }//GEN-LAST:event_cadastarmedActionPerformed

    private void validadefActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_validadefActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_validadefActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        perfil();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed

    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        relatoriovendas();
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        relatorioestoque();
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Cadastromedicamentos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Cadastromedicamentos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Cadastromedicamentos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Cadastromedicamentos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
 
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cadastarmed;
    private javax.swing.JTextField fabricantef;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JToggleButton jToggleButton4;
    private javax.swing.JTextField nomemedf;
    private javax.swing.JTextField precof;
    private javax.swing.JTextField principiof;
    private javax.swing.JTextField quantidadef;
    private javax.swing.JRadioButton receitanaof;
    private javax.swing.JRadioButton receitasimf;
    private javax.swing.ButtonGroup receitassimnaof;
    private javax.swing.JLabel t1;
    private javax.swing.JTextField tipof;
    private javax.swing.JTextField validadef;
    // End of variables declaration//GEN-END:variables
}
