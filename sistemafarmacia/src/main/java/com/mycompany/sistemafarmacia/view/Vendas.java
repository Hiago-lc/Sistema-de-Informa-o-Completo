/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.sistemafarmacia.view;

import com.mycompany.sistemafarmacia.conexao.Conexao;
import com.mycompany.sistemafarmacia.dao.FormaPagamentoDAO;
import com.mycompany.sistemafarmacia.dao.MedicamentoDAO;
import com.mycompany.sistemafarmacia.dao.VendaDAO;
import com.mycompany.sistemafarmacia.utilitarios.FormaPagamento;
import com.mycompany.sistemafarmacia.utilitarios.Medicamento;
import com.mycompany.sistemafarmacia.utilitarios.Utilitarios;
import java.sql.Connection;  
import java.sql.PreparedStatement;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.time.LocalDateTime; // Para pegar a data e hora atual
import java.time.format.DateTimeFormatter; // Para formatar a data e hora
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.view.JasperViewer;

import java.sql.DriverManager;

import net.sf.jasperreports.engine.JasperFillManager;

import net.sf.jasperreports.engine.JasperPrint;

import net.sf.jasperreports.engine.JasperReport;

import net.sf.jasperreports.engine.JasperCompileManager;

import net.sf.jasperreports.view.JasperViewer;


/**
 *
 * @author User
 */
public class Vendas extends javax.swing.JFrame {

    Connection conexao = null;
    PreparedStatement pst = null;
    
    private MedicamentoDAO medicamentoDAO;
    private FormaPagamentoDAO formaPagamentoDAO;
    private VendaDAO vendaDAO;

    // Modelos de tabela para JTable
    private DefaultTableModel modeloTblMedicamentosDisponiveis;
    private DefaultTableModel modeloTblCarrinho;
    
    // Lista para armazenar os itens no carrinho antes de finalizar a venda
    private List<Medicamento> carrinhoItens; 
    
    // Variáveis para a venda atual
    private int proximoVendaId; // Para agrupar os itens de uma única transação de venda
    private int usuarioIdLogado; // ID do usuário logado (precisa ser passado da tela de login)
    private String nomeUsuarioLogado;


    public Vendas(int usuarioId, String nomeUsuario) {

        initComponents();
        conexao = Conexao.conector();
        Utilitarios u = new Utilitarios();
        u.InserirIcone(this);

        this.setLocationRelativeTo(null);
        medicamentoDAO = new MedicamentoDAO();
        formaPagamentoDAO = new FormaPagamentoDAO();
        vendaDAO = new VendaDAO();
        carrinhoItens = new ArrayList<>();
        
        this.usuarioIdLogado = usuarioId;
        this.nomeUsuarioLogado = nomeUsuario; 
        lblUsuarioLogado.setText("Usuário: " + nomeUsuario);
        
        configurarTabelas();
        
        // Carrega as formas de pagamento no ComboBox
        carregarFormasPagamento();
        
        // Adiciona listener para pesquisa em tempo real
        txtPesquisaMedicamento.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                pesquisarMedicamentos();
            }
        });
        
        // Gera um novo ID de venda para esta transação.
        // Em um sistema real, este ID seria gerenciado por uma sequência ou uma tabela de transações.
        // Aqui, para simplificar, vamos usar um número aleatório (ou um ID baseado em timestamp para depuração).
        // Para garantir unicidade (embora não garantido 100% com random), você pode usar um UUID ou uma lógica de DB.
        // Para este trabalho, vamos simular:
        proximoVendaId = (int) (System.currentTimeMillis() % 1000000); // Um ID simples baseado no tempo atual
        txtTotalVenda.setEditable(false); // Total da venda não deve ser editável
        
        pesquisarMedicamentos(); // Carrega todos os medicamentos inicialmente na tabela de pesquisa
        
        
    }
    
    private void configurarTabelas() {
        // Tabela de Medicamentos Disponíveis
        modeloTblMedicamentosDisponiveis = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Preço", "Estoque"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Torna as células não editáveis
            }
        };
        tblMedicamentosDisponiveis.setModel(modeloTblMedicamentosDisponiveis);
        
        // Tabela do Carrinho
        modeloTblCarrinho = new DefaultTableModel(
            new Object[]{"ID Med.", "Medicamento", "Preço Unit.", "Quantidade", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Permite editar a coluna "Quantidade" (índice 3) para que o usuário possa ajustar
                return column == 3; 
            }
        };
        tblCarrinho.setModel(modeloTblCarrinho);
        
        // Listener para recalcular subtotal e total ao editar a quantidade no carrinho
        tblCarrinho.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 3) { // Se a coluna alterada for "Quantidade"
                int row = e.getFirstRow();
                try {
                    int novaQuantidade = Integer.parseInt(modeloTblCarrinho.getValueAt(row, 3).toString());
                    double precoUnitario = Double.parseDouble(modeloTblCarrinho.getValueAt(row, 2).toString());
                    
                    if (novaQuantidade <= 0) {
                        JOptionPane.showMessageDialog(this, "Quantidade deve ser maior que zero. Remova o item se não for necessário.", "Erro de Quantidade", JOptionPane.WARNING_MESSAGE);
                        // Reverte para a quantidade anterior ou remove o item, se necessário
                        // Uma abordagem mais robusta seria buscar o valor original ou validar antes de permitir a edição.
                        return;
                    }
                    
                    // Atualiza o subtotal
                    double novoSubtotal = novaQuantidade * precoUnitario;
                    modeloTblCarrinho.setValueAt(String.format("%.2f", novoSubtotal), row, 4); // Formata para 2 casas decimais
                    
                    // Recalcula o total da venda
                    calcularTotalVenda();

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Por favor, insira um número válido para a quantidade.", "Erro de Entrada", JOptionPane.ERROR_MESSAGE);
                    // Reverte o valor ou trata o erro
                }
            }
        });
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
    
    /**
     * Carrega as formas de pagamento do banco de dados para o JComboBox.
     */
    private void carregarFormasPagamento() {
        List<FormaPagamento> formasPagamento = formaPagamentoDAO.buscarTodasFormasPagamento();
        // Cria um DefaultComboBoxModel tipado para FormaPagamento
        DefaultComboBoxModel<FormaPagamento> model = new DefaultComboBoxModel<>();
        for (FormaPagamento fp : formasPagamento) {
            model.addElement(fp);
        }
        // Define o modelo para o JComboBox. A declaração do cmbFormaPagamento
        // no initComponents() precisa estar tipada como JComboBox<FormaPagamento>.
        cmbFormaPagamento.setModel(model);
    }

    /**
     * Pesquisa medicamentos com base no texto digitado e popula tblMedicamentosDisponiveis.
     */
    private void pesquisarMedicamentos() {
        String termo = txtPesquisaMedicamento.getText();
        List<Medicamento> medicamentos = medicamentoDAO.pesquisarMedicamentos(termo);
        
        modeloTblMedicamentosDisponiveis.setRowCount(0); // Limpa a tabela antes de adicionar novos resultados
        for (Medicamento med : medicamentos) {
            // Apenas mostra medicamentos com estoque > 0
            if (med.getEstoque() > 0) { 
                modeloTblMedicamentosDisponiveis.addRow(new Object[]{
                    med.getMedicamentoId(),
                    med.getNomeComercial(),
                    String.format("%.2f", med.getPrecoVenda()), // Formata preço para exibição
                    med.getEstoque()
                });
            }
        }
    }
    
    /**
     * Adiciona o medicamento selecionado da tblMedicamentosDisponiveis ao carrinho (tblCarrinho).
     */
    private void adicionarMedicamentoAoCarrinho() {
        int selectedRow = tblMedicamentosDisponiveis.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecione um medicamento na lista de disponíveis.", "Nenhum Medicamento Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int medicamentoId = (int) modeloTblMedicamentosDisponiveis.getValueAt(selectedRow, 0);
        String nomeMedicamento = (String) modeloTblMedicamentosDisponiveis.getValueAt(selectedRow, 1);
        double precoUnitario = Double.parseDouble(modeloTblMedicamentosDisponiveis.getValueAt(selectedRow, 2).toString().replace(",", ".")); // Lida com vírgula como separador decimal
        int estoqueDisponivel = (int) modeloTblMedicamentosDisponiveis.getValueAt(selectedRow, 3);

        // Verifica se o medicamento já está no carrinho
        for (int i = 0; i < modeloTblCarrinho.getRowCount(); i++) {
            if ((int) modeloTblCarrinho.getValueAt(i, 0) == medicamentoId) {
                // Se já estiver, incrementa a quantidade (opcional, ou apenas avisa)
                int quantidadeAtual = (int) modeloTblCarrinho.getValueAt(i, 3);
                if (quantidadeAtual + 1 > estoqueDisponivel) {
                     JOptionPane.showMessageDialog(this, "Não há estoque suficiente para adicionar mais deste medicamento.", "Estoque Insuficiente", JOptionPane.WARNING_MESSAGE);
                     return;
                }
                modeloTblCarrinho.setValueAt(quantidadeAtual + 1, i, 3); // Incrementa a quantidade
                // O TableModelListener já vai recalcular o subtotal e o total
                JOptionPane.showMessageDialog(this, "Quantidade de '" + nomeMedicamento + "' atualizada no carrinho.", "Item Atualizado", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        
        // Se não estiver no carrinho, adiciona como um novo item
        if (estoqueDisponivel <= 0) {
            JOptionPane.showMessageDialog(this, "Não há estoque disponível para '" + nomeMedicamento + "'.", "Estoque Insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Adiciona ao carrinho com quantidade 1 e calcula o subtotal inicial
        modeloTblCarrinho.addRow(new Object[]{
            medicamentoId,
            nomeMedicamento,
            String.format("%.2f", precoUnitario),
            1, // Quantidade inicial
            String.format("%.2f", precoUnitario * 1) // Subtotal inicial
        });
        
        calcularTotalVenda(); // Recalcula o total após adicionar item
    }
    
    /**
     * Remove o item selecionado do carrinho.
     */
    private void cadmed(){
            Cadastromedicamentos cadastromedicamentos = new Cadastromedicamentos(usuarioIdLogado, nomeUsuarioLogado); // Instancia o novo formulário
            cadastromedicamentos.setVisible(true); // Torna o novo formulário visível
            this.dispose(); // Fecha o formulário de Login atual
    }
    
    private void removerItemCarrinho() {
        int selectedRow = tblCarrinho.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecione um item no carrinho para remover.", "Nenhum Item Selecionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        modeloTblCarrinho.removeRow(selectedRow);
        calcularTotalVenda(); // Recalcula o total após remover item
    }
    
    private void perfil() {                                             
    // Cria uma nova instância da TelaPerfil, passando o ID do usuário logado
    Perfilusuario telaPerfil = new Perfilusuario(usuarioIdLogado, nomeUsuarioLogado);
    telaPerfil.setVisible(true);
    this.dispose(); // Fecha o formulário de Login atual
    }

    /**
     * Calcula e exibe o valor total da venda no campo txtTotalVenda.
     */
    private void calcularTotalVenda() {
        double total = 0;
        for (int i = 0; i < modeloTblCarrinho.getRowCount(); i++) {
            try {
                total += Double.parseDouble(modeloTblCarrinho.getValueAt(i, 4).toString().replace(",", "."));
            } catch (NumberFormatException e) {
                System.err.println("Erro ao calcular total: Subtotal inválido na linha " + i);
            }
        }
        txtTotalVenda.setText(String.format("R$ %.2f", total));
    }
    
    /**
     * Limpa o carrinho e reinicia a tela para uma nova venda.
     */
    private void limparVenda() {
        modeloTblCarrinho.setRowCount(0); // Limpa todos os itens do carrinho
        txtTotalVenda.setText("R$ 0,00");
        txtPesquisaMedicamento.setText(""); // Limpa o campo de pesquisa
        pesquisarMedicamentos(); // Recarrega a lista de medicamentos disponíveis
        cmbFormaPagamento.setSelectedIndex(0); // Seleciona a primeira opção da forma de pagamento
        
        // Gera um novo ID de venda para a próxima transação
        proximoVendaId = (int) (System.currentTimeMillis() % 1000000);
        
        JOptionPane.showMessageDialog(this, "Venda limpa. Pronto para uma nova transação!", "Venda Resetada", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Finaliza a venda, inserindo os itens na tabela tbvendas e atualizando o estoque.
     */
    private void finalizarVenda() {
        if (modeloTblCarrinho.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "O carrinho está vazio. Adicione itens para finalizar a venda.", "Carrinho Vazio", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (cmbFormaPagamento.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma forma de pagamento.", "Forma de Pagamento Necessária", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Pega a forma de pagamento selecionada
        FormaPagamento formaPagamentoSelecionada = (FormaPagamento) cmbFormaPagamento.getSelectedItem();
        int formaPagamentoId = formaPagamentoSelecionada.getFormaPagamentoId();

        // Confirmação antes de finalizar
        int confirm = JOptionPane.showConfirmDialog(this, "Deseja finalizar esta venda?", "Confirmar Venda", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.NO_OPTION) {
            return; // Cancela se o usuário não confirmar
        }
        
        boolean sucessoVenda = true; // Flag para verificar se todos os itens foram inseridos
        String errosEstoque = ""; // Para acumular erros de estoque

        // Itera sobre os itens no carrinho para inserir no DB e atualizar estoque
        for (int i = 0; i < modeloTblCarrinho.getRowCount(); i++) {
            try {
                int medicamentoId = (int) modeloTblCarrinho.getValueAt(i, 0);
                String nomeMedicamento = (String) modeloTblCarrinho.getValueAt(i, 1);
                double precoUnitarioVendido = Double.parseDouble(modeloTblCarrinho.getValueAt(i, 2).toString().replace(",", "."));
                int quantidade = Integer.parseInt(modeloTblCarrinho.getValueAt(i, 3).toString());
                double subtotal = Double.parseDouble(modeloTblCarrinho.getValueAt(i, 4).toString().replace(",", "."));

                // Verifica o estoque atual antes de inserir o item e atualizar
                // Uma verificação mais robusta envolveria buscar o estoque atual do DB aqui
                // Para simplificar, vamos assumir que a quantidade no carrinho é válida (se não foi barrada na adição)
                
                // Insere o item na tabela tbvendas (cada linha do carrinho = uma linha na tbvendas)
                boolean inserido = vendaDAO.inserirItemVenda(proximoVendaId, usuarioIdLogado, formaPagamentoId, 
                                                            new Medicamento(medicamentoId, null, null, null, null, 0, 0, false, null), // Apenas o ID é necessário aqui
                                                            quantidade, precoUnitarioVendido, subtotal);
                
                if (inserido) {
                    // Atualiza o estoque no DB
                    boolean estoqueAtualizado = medicamentoDAO.atualizarEstoque(medicamentoId, quantidade);
                    if (!estoqueAtualizado) {
                        System.err.println("Alerta: Não foi possível atualizar o estoque para o medicamento ID: " + medicamentoId);
                        errosEstoque += "Erro ao atualizar estoque para " + nomeMedicamento + ".\n";
                    }
                } else {
                    sucessoVenda = false;
                    JOptionPane.showMessageDialog(this, "Falha ao registrar item: " + nomeMedicamento + ". A venda não foi concluída.", "Erro de Venda", JOptionPane.ERROR_MESSAGE);
                    break; // Sai do loop se um item falhar
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Erro de formato nos dados do carrinho. Venda não finalizada.", "Erro Interno", JOptionPane.ERROR_MESSAGE);
                sucessoVenda = false;
                break;
            }
        }

        if (sucessoVenda) {
            JOptionPane.showMessageDialog(this, "Venda finalizada com sucesso!" + (errosEstoque.isEmpty() ? "" : "\n" + errosEstoque), "Venda Concluída", JOptionPane.INFORMATION_MESSAGE);
            limparVenda(); // Prepara para uma nova venda
        } else {
            // Em caso de falha, você pode querer reverter a transação (rollback)
            // Para um sistema simples, vamos apenas notificar o erro.
            JOptionPane.showMessageDialog(this, "A venda não pôde ser finalizada completamente devido a erros. Verifique o log.", "Erro na Finalização", JOptionPane.ERROR_MESSAGE);
        }
    }


    
    public void sair(){
            Loginusuario login = new Loginusuario(); // Instancia o novo formulário
            login.setVisible(true); // Torna o novo formulário visível
            this.dispose(); // Fecha o formulário de Login atual
    }



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        t1 = new javax.swing.JLabel();
        jToggleButton4 = new javax.swing.JToggleButton();
        lblPesquisaMedicamento = new javax.swing.JLabel();
        txtPesquisaMedicamento = new javax.swing.JTextField();
        lblCarrinho = new javax.swing.JLabel();
        btnRemoverItem = new javax.swing.JToggleButton();
        lblFormaPagamento = new javax.swing.JLabel();
        cmbFormaPagamento = new javax.swing.JComboBox<>();
        txtTotalVenda = new javax.swing.JTextField();
        lblTotalVenda = new javax.swing.JLabel();
        btnLimparVenda = new javax.swing.JToggleButton();
        btnFinalizarVenda = new javax.swing.JToggleButton();
        btnAdicionarMedicamento = new javax.swing.JToggleButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCarrinho = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMedicamentosDisponiveis = new javax.swing.JTable();
        lblUsuarioLogado = new javax.swing.JLabel();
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

        lblPesquisaMedicamento.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        lblPesquisaMedicamento.setText("Pesquisar Medicamento:");

        txtPesquisaMedicamento.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N

        lblCarrinho.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        lblCarrinho.setText("Carrinho:");

        btnRemoverItem.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        btnRemoverItem.setText("Remover Item");
        btnRemoverItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoverItemActionPerformed(evt);
            }
        });

        lblFormaPagamento.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        lblFormaPagamento.setText("Forma de Pagamento:");

        cmbFormaPagamento.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N

        txtTotalVenda.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N

        lblTotalVenda.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        lblTotalVenda.setText("Total:");

        btnLimparVenda.setBackground(new java.awt.Color(255, 51, 51));
        btnLimparVenda.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        btnLimparVenda.setForeground(new java.awt.Color(255, 255, 255));
        btnLimparVenda.setText("Limpar Venda");
        btnLimparVenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparVendaActionPerformed(evt);
            }
        });

        btnFinalizarVenda.setBackground(new java.awt.Color(0, 204, 51));
        btnFinalizarVenda.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        btnFinalizarVenda.setForeground(new java.awt.Color(255, 255, 255));
        btnFinalizarVenda.setText("Finalizar Venda");
        btnFinalizarVenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarVendaActionPerformed(evt);
            }
        });

        btnAdicionarMedicamento.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        btnAdicionarMedicamento.setText("Adicionar Medicamento");
        btnAdicionarMedicamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdicionarMedicamentoActionPerformed(evt);
            }
        });

        tblCarrinho.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        tblCarrinho.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID Med.", "Medicamento", "Preço Unit.", "Quantidade", "Subtotal"
            }
        ));
        jScrollPane1.setViewportView(tblCarrinho);

        tblMedicamentosDisponiveis.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        tblMedicamentosDisponiveis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Nome", "Preço", "Estoque"
            }
        ));
        jScrollPane2.setViewportView(tblMedicamentosDisponiveis);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTotalVenda, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTotalVenda, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(9, 9, 9))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGap(353, 353, 353)
                        .addComponent(t1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblUsuarioLogado)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jToggleButton4))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnAdicionarMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(lblPesquisaMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(86, 86, 86)
                                        .addComponent(lblFormaPagamento, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtPesquisaMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(86, 86, 86)
                                        .addComponent(cmbFormaPagamento, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 431, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblCarrinho, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnRemoverItem, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnLimparVenda)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnFinalizarVenda)
                .addGap(332, 332, 332))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jToggleButton4)
                    .addComponent(lblUsuarioLogado))
                .addGap(2, 2, 2)
                .addComponent(t1)
                .addGap(49, 49, 49)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPesquisaMedicamento, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblCarrinho)
                        .addComponent(lblFormaPagamento)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtPesquisaMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbFormaPagamento, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
                        .addComponent(btnAdicionarMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRemoverItem)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(lblTotalVenda)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotalVenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimparVenda)
                    .addComponent(btnFinalizarVenda))
                .addGap(30, 30, 30))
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
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 908, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 479, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 6, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton4ActionPerformed
        sair();
    }//GEN-LAST:event_jToggleButton4ActionPerformed

    private void btnLimparVendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparVendaActionPerformed
        limparVenda();
    }//GEN-LAST:event_btnLimparVendaActionPerformed

    private void btnAdicionarMedicamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdicionarMedicamentoActionPerformed
       adicionarMedicamentoAoCarrinho();
    }//GEN-LAST:event_btnAdicionarMedicamentoActionPerformed

    private void btnRemoverItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoverItemActionPerformed
        removerItemCarrinho();
    }//GEN-LAST:event_btnRemoverItemActionPerformed

    private void btnFinalizarVendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarVendaActionPerformed
        finalizarVenda();
    }//GEN-LAST:event_btnFinalizarVendaActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        perfil();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        cadmed();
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
            java.util.logging.Logger.getLogger(Vendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Vendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Vendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Vendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>


    }

    
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton btnAdicionarMedicamento;
    private javax.swing.JToggleButton btnFinalizarVenda;
    private javax.swing.JToggleButton btnLimparVenda;
    private javax.swing.JToggleButton btnRemoverItem;
    private javax.swing.JComboBox<FormaPagamento> cmbFormaPagamento;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JToggleButton jToggleButton4;
    private javax.swing.JLabel lblCarrinho;
    private javax.swing.JLabel lblFormaPagamento;
    private javax.swing.JLabel lblPesquisaMedicamento;
    private javax.swing.JLabel lblTotalVenda;
    private javax.swing.JLabel lblUsuarioLogado;
    private javax.swing.JLabel t1;
    private javax.swing.JTable tblCarrinho;
    private javax.swing.JTable tblMedicamentosDisponiveis;
    private javax.swing.JTextField txtPesquisaMedicamento;
    private javax.swing.JTextField txtTotalVenda;
    // End of variables declaration//GEN-END:variables
}
