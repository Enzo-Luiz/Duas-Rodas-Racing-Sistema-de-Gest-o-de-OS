package br.com.oficina.view;

import br.com.oficina.controller.ClienteController;
import br.com.oficina.model.Cliente;
import br.com.oficina.util.RegraNegocioException;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ClienteView extends JPanel {

    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    private JButton btnSalvar;
    private JButton btnNovo;
    private JButton btnExcluir;

    private final ClienteController clienteController = new ClienteController();
    private final Runnable aoAlterarDados;
    private int idSelecionado = 0;

    public ClienteView() {
        this(null);
    }

    public ClienteView(Runnable aoAlterarDados) {
        this.aoAlterarDados = aoAlterarDados;
        initComponents();
        Tema.estilizar(this);
        carregarTabela(false);
        atualizarProximoCodigo();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Painel de Formulario
        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createTitledBorder("Cadastro e Gestão de Clientes"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtId.setEditable(false);
        txtNome = new JTextField(24);
        txtCpf = new JTextField(14);
        txtTelefone = new JTextField(14);

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        painelForm.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        painelForm.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(new JLabel("CPF (único):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        painelForm.add(txtCpf, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        painelForm.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        painelForm.add(txtTelefone, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnNovo = new JButton("Novo / Limpar");
        btnSalvar = new JButton("Salvar");
        btnSalvar.putClientProperty("tema.primario", true);
        btnExcluir = new JButton("Excluir");

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnExcluir);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        // Tabela de Clientes
        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Telefone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Eventos
        btnNovo.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarCliente());
        btnExcluir.addActionListener(e -> excluirCliente());

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tabela.getSelectedRow();
                if (linha >= 0) {
                    idSelecionado = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
                    txtId.setText(String.valueOf(idSelecionado));
                    txtNome.setText(tabela.getValueAt(linha, 1).toString());
                    txtCpf.setText(tabela.getValueAt(linha, 2).toString());
                    txtTelefone.setText(tabela.getValueAt(linha, 3).toString());
                }
            }
        });
    }

    public void recarregarDados() {
        carregarTabela(true);
        if (idSelecionado == 0) {
            atualizarProximoCodigo();
        }
    }

    private void atualizarProximoCodigo() {
        try {
            txtId.setText(String.valueOf(clienteController.obterProximoCodigo()));
        } catch (Exception e) {
            txtId.setText("");
        }
    }

    private void carregarTabela() {
        carregarTabela(true);
    }

    private void carregarTabela(boolean exibirErro) {
        modeloTabela.setRowCount(0);
        try {
            List<Cliente> clientes = clienteController.listarTodos();
            for (Cliente c : clientes) {
                modeloTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getCpf(), c.getTelefone()});
            }
        } catch (Exception e) {
            if (exibirErro) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void salvarCliente() {
        try {
            Cliente c = new Cliente(idSelecionado, txtNome.getText(), txtCpf.getText(), txtTelefone.getText());

            clienteController.salvar(c);
            JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!");
            carregarTabela();
            limparFormulario();
            if (aoAlterarDados != null) aoAlterarDados.run();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirCliente() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja excluir este cliente?", "Confirmacao", JOptionPane.YES_NO_OPTION);
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                clienteController.excluir(idSelecionado);
                JOptionPane.showMessageDialog(this, "Cliente excluido com sucesso!");
                carregarTabela();
                limparFormulario();
                if (aoAlterarDados != null) aoAlterarDados.run();
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = 0;
        atualizarProximoCodigo();
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        tabela.clearSelection();
        txtNome.requestFocus();
    }
}
