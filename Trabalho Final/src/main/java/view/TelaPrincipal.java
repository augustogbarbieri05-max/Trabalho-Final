package view;

import exception.ValorInvalidoException;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Categoria;
import model.Despesa;
import model.Movimentacao;
import model.Receita;
import service.FinancasService;

public class TelaPrincipal extends JFrame {
    private final FinancasService service;
    private JLabel lblSaldo, lblReceitas, lblDespesas;
    private JComboBox<String> cbTipo, cbFiltro;
    private JComboBox<Categoria> cbCategoria;
    private JTextField txtDescricao, txtValor, txtData, txtExtra;
    private JCheckBox chkPago;
    private JLabel lblExtra;
    private JTable tabela;
    private DefaultTableModel tableModel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TelaPrincipal() {
        this.service = new FinancasService();
        configurarJanela();
        inicializarComponentes();
        atualizarTabela();
        atualizarResumo();
    }

    private void configurarJanela() {
        setTitle("Sistema de Finanças Pessoais - Programação I (POO)");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        // Painel Superior: Resumo Financeiro
        JPanel painelResumo = new JPanel(new GridLayout(1, 3, 15, 10));
        painelResumo.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        lblReceitas = criarCardResumo("Total Receitas: R$ 0,00", new Color(34, 139, 34));
        lblDespesas = criarCardResumo("Despesas Pagas: R$ 0,00", new Color(178, 34, 34));
        lblSaldo = criarCardResumo("Saldo Atual: R$ 0,00", new Color(25, 25, 112));

        painelResumo.add(lblReceitas);
        painelResumo.add(lblDespesas);
        painelResumo.add(lblSaldo);
        add(painelResumo, BorderLayout.NORTH);

        // Painel Esquerdo: Formulário de Cadastro
        JPanel painelForm = new JPanel(new GridLayout(9, 2, 6, 8));
        painelForm.setBorder(BorderFactory.createTitledBorder("Nova Movimentação"));
        painelForm.setPreferredSize(new Dimension(340, 0));

        cbTipo = new JComboBox<>(new String[]{"Receita", "Despesa"});
        cbCategoria = new JComboBox<>();
        recarregarCategoriasCombo();

        txtDescricao = new JTextField();
        txtValor = new JTextField();
        txtData = new JTextField(LocalDate.now().format(formatter));
        lblExtra = new JLabel("Fonte Pagadora:");
        txtExtra = new JTextField();
        chkPago = new JCheckBox("Despesa já paga", true);
        chkPago.setVisible(false);

        cbTipo.addActionListener(e -> {
            boolean isDespesa = "Despesa".equals(cbTipo.getSelectedItem());
            lblExtra.setText(isDespesa ? "Forma Pagamento:" : "Fonte Pagadora:");
            chkPago.setVisible(isDespesa);
        });

        painelForm.add(new JLabel("Tipo:"));
        painelForm.add(cbTipo);
        painelForm.add(new JLabel("Categoria:"));
        painelForm.add(cbCategoria);
        painelForm.add(new JLabel("Descrição:"));
        painelForm.add(txtDescricao);
        painelForm.add(new JLabel("Valor (R$):"));
        painelForm.add(txtValor);
        painelForm.add(new JLabel("Data (dd/MM/yyyy):"));
        painelForm.add(txtData);
        painelForm.add(lblExtra);
        painelForm.add(txtExtra);
        painelForm.add(new JLabel("Status:"));
        painelForm.add(chkPago);

        JButton btnNovaCat = new JButton("+ Categoria");
        JButton btnSalvar = new JButton("Adicionar");
        painelForm.add(btnNovaCat);
        painelForm.add(btnSalvar);

        add(painelForm, BorderLayout.WEST);

        // Painel Central: Filtro + Tabela
        JPanel painelCentro = new JPanel(new BorderLayout(5, 5));
        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelFiltro.add(new JLabel("Filtrar por tipo:"));
        cbFiltro = new JComboBox<>(new String[]{"Todas", "Receita", "Despesa"});
        cbFiltro.addActionListener(e -> atualizarTabela());
        painelFiltro.add(cbFiltro);

        String[] colunas = {"ID", "Tipo", "Descrição", "Categoria", "Data", "Valor (R$)", "Detalhes"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(tableModel);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        painelCentro.add(painelFiltro, BorderLayout.NORTH);
        painelCentro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(painelCentro, BorderLayout.CENTER);

        // Painel Inferior: Ações CRUD
        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAlternarStatus = new JButton("Alternar Pago/Pendente");
        JButton btnEditar = new JButton("Editar Selecionado");
        JButton btnExcluir = new JButton("Excluir Selecionado");

        painelAcoes.add(btnAlternarStatus);
        painelAcoes.add(btnEditar);
        painelAcoes.add(btnExcluir);
        add(painelAcoes, BorderLayout.SOUTH);

        // Eventos
        btnSalvar.addActionListener(e -> salvarMovimentacao());
        btnExcluir.addActionListener(e -> excluirSelecionado());
        btnEditar.addActionListener(e -> editarSelecionado());
        btnAlternarStatus.addActionListener(e -> alternarStatusDespesa());
        btnNovaCat.addActionListener(e -> adicionarNovaCategoria());
    }

    private JLabel criarCardResumo(String texto, Color cor) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(cor);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return label;
    }

    private void recarregarCategoriasCombo() {
        cbCategoria.removeAllItems();
        for (Categoria c : service.listarCategorias()) {
            cbCategoria.addItem(c);
        }
    }

    private void salvarMovimentacao() {
        try {
            String tipo = (String) cbTipo.getSelectedItem();
            Categoria categoria = (Categoria) cbCategoria.getSelectedItem();
            String descricao = txtDescricao.getText();
            String valorTexto = txtValor.getText().trim().replace(",", ".");
            double valor = Double.parseDouble(valorTexto);
            LocalDate data = LocalDate.parse(txtData.getText().trim(), formatter);
            String extra = txtExtra.getText();

            int id = service.gerarProximoId();
            Movimentacao mov;

            if ("Receita".equals(tipo)) {
                mov = new Receita(id, descricao, valor, data, categoria, extra);
            } else {
                mov = new Despesa(id, descricao, valor, data, categoria, extra, chkPago.isSelected());
            }

            service.adicionarMovimentacao(mov);
            atualizarTabela();
            atualizarResumo();
            limparCampos();
            JOptionPane.showMessageDialog(this, "Movimentação cadastrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um valor numérico válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use o formato dd/MM/yyyy.", "Erro de Data", JOptionPane.ERROR_MESSAGE);
        } catch (ValorInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma movimentação na tabela para editar.");
            return;
        }

        int id = (int) tableModel.getValueAt(linha, 0);
        Movimentacao m = service.buscarPorId(id);
        if (m == null) {
            JOptionPane.showMessageDialog(this, "Registro não encontrado.");
            return;
        }

        String novaDescricao = JOptionPane.showInputDialog(this, "Nova descrição:", m.getDescricao());
        if (novaDescricao == null) {
            return;
        }

        String novoValorTexto = JOptionPane.showInputDialog(this, "Novo valor (R$):", String.valueOf(m.getValor()));
        if (novoValorTexto == null) {
            return;
        }

        String novaDataTexto = JOptionPane.showInputDialog(this, "Nova data (dd/MM/yyyy):", m.getData().format(formatter));
        if (novaDataTexto == null) {
            return;
        }

        try {
            double novoValor = Double.parseDouble(novoValorTexto.trim().replace(",", "."));
            LocalDate novaData = LocalDate.parse(novaDataTexto.trim(), formatter);

            m.setDescricao(novaDescricao);
            m.setValor(novoValor);
            m.setData(novaData);

            if (m instanceof Receita) {
                Receita receita = (Receita) m;
                String novaFonte = JOptionPane.showInputDialog(this, "Fonte pagadora:", receita.getFontePagadora());
                if (novaFonte != null) {
                    receita.setFontePagadora(novaFonte);
                }
            } else if (m instanceof Despesa) {
                Despesa despesa = (Despesa) m;
                String novaForma = JOptionPane.showInputDialog(this, "Forma de pagamento:", despesa.getFormaPagamento());
                if (novaForma != null) {
                    despesa.setFormaPagamento(novaForma);
                }
                int resp = JOptionPane.showConfirmDialog(this, "Esta despesa já está paga?", "Status do Pagamento", JOptionPane.YES_NO_OPTION);
                if (resp != JOptionPane.CLOSED_OPTION) {
                    despesa.setPago(resp == JOptionPane.YES_OPTION);
                }
            }

            atualizarTabela();
            atualizarResumo();
            JOptionPane.showMessageDialog(this, "Movimentação atualizada com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor numérico inválido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/MM/yyyy.", "Erro de Data", JOptionPane.ERROR_MESSAGE);
        } catch (ValorInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void alternarStatusDespesa() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma despesa na tabela.");
            return;
        }

        int id = (int) tableModel.getValueAt(linha, 0);
        Movimentacao m = service.buscarPorId(id);
        if (!(m instanceof Despesa)) {
            JOptionPane.showMessageDialog(this, "Apenas despesas possuem status de pago/pendente.");
            return;
        }

        Despesa despesa = (Despesa) m;
        despesa.setPago(!despesa.isPago());
        atualizarTabela();
        atualizarResumo();
    }

    private void excluirSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um registro para excluir.");
            return;
        }

        int id = (int) tableModel.getValueAt(linha, 0);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir a movimentação #" + id + "?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            service.removerMovimentacao(id);
            atualizarTabela();
            atualizarResumo();
        }
    }

    private void adicionarNovaCategoria() {
        String nome = JOptionPane.showInputDialog(this, "Nome da nova categoria:");
        if (nome == null) {
            return;
        }
        try {
            service.cadastrarCategoria(nome, "AMBOS");
            recarregarCategoriasCombo();
            JOptionPane.showMessageDialog(this, "Categoria adicionada!");
        } catch (ValorInvalidoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarTabela() {
        tableModel.setRowCount(0);
        String filtro = cbFiltro != null ? (String) cbFiltro.getSelectedItem() : "Todas";
        for (Movimentacao m : service.filtrarPorTipo(filtro)) {
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getTipoDescricao(),
                    m.getDescricao(),
                    m.getCategoria().getNome(),
                    m.getData().format(formatter),
                    String.format("R$ %.2f", m.getValor()),
                    m.getDetalheEspecifico()
            });
        }
    }

    private void atualizarResumo() {
        lblReceitas.setText(String.format("Total Receitas: R$ %.2f", service.calcularTotalReceitas()));
        lblDespesas.setText(String.format("Despesas Pagas: R$ %.2f", service.calcularTotalDespesasPagas()));
        lblSaldo.setText(String.format("Saldo Atual: R$ %.2f", service.calcularSaldoAtual()));
    }

    private void limparCampos() {
        txtDescricao.setText("");
        txtValor.setText("");
        txtExtra.setText("");
        txtData.setText(LocalDate.now().format(formatter));
        chkPago.setSelected(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}