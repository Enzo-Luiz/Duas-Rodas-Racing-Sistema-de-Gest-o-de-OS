package br.com.oficina.view;

import br.com.oficina.controller.ClienteController;
import br.com.oficina.controller.MotoController;
import br.com.oficina.model.Cliente;
import br.com.oficina.model.Moto;
import br.com.oficina.util.RegraNegocioException;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MotoView extends JPanel {

    private JTextField txtId;
    private JComboBox<Cliente> cbCliente;
    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtAno;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    private JButton btnSalvar;
    private JButton btnNovo;
    private JButton btnExcluir;

    private final MotoController motoController = new MotoController();
    private final ClienteController clienteController = new ClienteController();
    private final Runnable aoAlterarDados;
    private int idSelecionado = 0;

    public MotoView() {
        this(null);
    }

    public MotoView(Runnable aoAlterarDados) {
        this.aoAlterarDados = aoAlterarDados;
        initComponents();
        Tema.estilizar(this);
        carregarComboClientes(false);
        carregarTabela(false);
        atualizarProximoCodigo();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createTitledBorder("Cadastro e Vínculo de Motos"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtId.setEditable(false);
        cbCliente = new JComboBox<>();
        txtPlaca = new JTextField(10);
        txtMarca = new JTextField(15);
        txtModelo = new JTextField(15);
        txtAno = new JTextField(6);

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        painelForm.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(new JLabel("Cliente Proprietário:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        painelForm.add(cbCliente, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(new JLabel("Placa (única):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        painelForm.add(txtPlaca, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        painelForm.add(new JLabel("Marca:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        painelForm.add(txtMarca, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        painelForm.add(new JLabel("Modelo:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        painelForm.add(txtModelo, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        painelForm.add(new JLabel("Ano:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        painelForm.add(txtAno, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnNovo = new JButton("Novo / Limpar");
        btnSalvar = new JButton("Salvar");
        btnSalvar.putClientProperty("tema.primario", true);
        btnExcluir = new JButton("Excluir");

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnExcluir);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Placa", "Modelo", "Marca", "Ano", "Cliente"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnNovo.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarMoto());
        btnExcluir.addActionListener(e -> excluirMoto());

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tabela.getSelectedRow();
                if (linha >= 0) {
                    idSelecionado = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
                    txtId.setText(String.valueOf(idSelecionado));
                    txtPlaca.setText(tabela.getValueAt(linha, 1).toString());
                    txtModelo.setText(tabela.getValueAt(linha, 2).toString());
                    txtMarca.setText(tabela.getValueAt(linha, 3).toString());
                    txtAno.setText(tabela.getValueAt(linha, 4).toString());

                    String nomeCliente = tabela.getValueAt(linha, 5).toString();
                    for (int i = 0; i < cbCliente.getItemCount(); i++) {
                        Cliente c = cbCliente.getItemAt(i);
                        if (c.getNome().equalsIgnoreCase(nomeCliente)) {
                            cbCliente.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });
    }

    public void recarregarDados() {
        carregarComboClientes(true);
        carregarTabela(true);
        if (idSelecionado == 0) {
            atualizarProximoCodigo();
        }
    }

    private void atualizarProximoCodigo() {
        try {
            txtId.setText(String.valueOf(motoController.obterProximoCodigo()));
        } catch (Exception e) {
            txtId.setText("");
        }
    }

    private void carregarComboClientes(boolean exibirErro) {
        cbCliente.removeAllItems();
        try {
            List<Cliente> clientes = clienteController.listarTodos();
            for (Cliente c : clientes) {
                cbCliente.addItem(c);
            }
        } catch (Exception e) {
            if (exibirErro) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar lista de clientes: " + e.getMessage());
            }
        }
    }

    private void carregarTabela() {
        carregarTabela(true);
    }

    private void carregarTabela(boolean exibirErro) {
        modeloTabela.setRowCount(0);
        try {
            List<Moto> motos = motoController.listarTodas();
            for (Moto m : motos) {
                modeloTabela.addRow(new Object[]{
                    m.getId(),
                    m.getPlaca(),
                    m.getModelo(),
                    m.getMarca(),
                    m.getAno(),
                    m.getCliente().getNome()
                });
            }
        } catch (Exception e) {
            if (exibirErro) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar motos: " + e.getMessage());
            }
        }
    }

    private void salvarMoto() {
        try {
            Cliente cliente = (Cliente) cbCliente.getSelectedItem();
            if (cliente == null) {
                throw new RegraNegocioException("Cadastre e selecione um cliente primeiro.");
            }

            int ano = txtAno.getText().isEmpty() ? 0 : Integer.parseInt(txtAno.getText().trim());

            Moto m = new Moto(idSelecionado, cliente, txtPlaca.getText(), txtMarca.getText(), txtModelo.getText(), ano);
            motoController.salvar(m);

            JOptionPane.showMessageDialog(this, "Moto salva com sucesso!");
            carregarTabela();
            limparFormulario();
            if (aoAlterarDados != null) aoAlterarDados.run();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ano deve ser um numero valido.", "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar moto: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirMoto() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma moto na tabela para excluir.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja excluir esta moto?", "Confirmacao", JOptionPane.YES_NO_OPTION);
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                motoController.excluir(idSelecionado);
                JOptionPane.showMessageDialog(this, "Moto excluida com sucesso!");
                carregarTabela();
                limparFormulario();
                if (aoAlterarDados != null) aoAlterarDados.run();
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir moto: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = 0;
        atualizarProximoCodigo();
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtAno.setText("");
        tabela.clearSelection();
        if (cbCliente.getItemCount() > 0) cbCliente.setSelectedIndex(0);
        txtPlaca.requestFocus();
    }
}
