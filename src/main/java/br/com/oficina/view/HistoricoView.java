package br.com.oficina.view;

import br.com.oficina.controller.OrdemServicoController;
import br.com.oficina.model.ItemOS;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.util.RegraNegocioException;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistoricoView extends JPanel {

    private JTextField txtPlaca;
    private JButton btnConsultar;
    private JLabel lblResumoMoto;
    private JTable tabelaHistorico;
    private DefaultTableModel modeloHistorico;
    private JTextArea txtDetalhesItens;

    private final OrdemServicoController osController = new OrdemServicoController();
    private List<OrdemServico> listaAtual;

    public HistoricoView() {
        initComponents();
        Tema.estilizar(this);
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Painel Superior de Busca
        JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        painelBusca.setBorder(BorderFactory.createTitledBorder("Consulta de Histórico de Serviços por Placa"));

        painelBusca.add(new JLabel("Placa:"));
        txtPlaca = new JTextField(10);
        txtPlaca.setFont(new Font("Arial", Font.BOLD, 14));
        btnConsultar = new JButton("Consultar Histórico");
        btnConsultar.putClientProperty("tema.primario", true);
        btnConsultar.setFont(new Font("Arial", Font.BOLD, 12));

        painelBusca.add(txtPlaca);
        painelBusca.add(btnConsultar);

        lblResumoMoto = new JLabel("Digite a placa e clique em Consultar.");
        lblResumoMoto.setFont(new Font("Arial", Font.ITALIC, 12));
        painelBusca.add(lblResumoMoto);

        add(painelBusca, BorderLayout.NORTH);

        // Painel Central com Tabela de Ordens de Servico
        modeloHistorico = new DefaultTableModel(new Object[]{
            "OS #", "Entrada", "Saída", "Status", "Pagamento", "Problema Relatado", "Valor Total"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabelaHistorico = new JTable(modeloHistorico);
        tabelaHistorico.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel painelCentral = new JPanel(new GridLayout(2, 1, 5, 8));

        JPanel painelTabela = new JPanel(new BorderLayout());
        painelTabela.setBorder(BorderFactory.createTitledBorder("Ordens de Serviço Realizadas"));
        painelTabela.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        painelCentral.add(painelTabela);

        // Painel Inferior: Detalhes dos itens e servicos realizados na OS selecionada
        JPanel painelDetalhes = new JPanel(new BorderLayout());
        painelDetalhes.setBorder(BorderFactory.createTitledBorder("Itens e Serviços da Ordem de Serviço Selecionada"));
        txtDetalhesItens = new JTextArea();
        txtDetalhesItens.setEditable(false);
        txtDetalhesItens.setFont(new Font("Monospaced", Font.PLAIN, 12));
        painelDetalhes.add(new JScrollPane(txtDetalhesItens), BorderLayout.CENTER);
        painelCentral.add(painelDetalhes);

        add(painelCentral, BorderLayout.CENTER);

        // Eventos
        btnConsultar.addActionListener(e -> consultar());
        txtPlaca.addActionListener(e -> consultar());

        tabelaHistorico.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalhesItens();
            }
        });
    }

    public void recarregarDados() {
        String placa = txtPlaca.getText().trim();
        if (!placa.isEmpty()) {
            consultar();
        }
    }

    private void consultar() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        txtDetalhesItens.setText("");
        modeloHistorico.setRowCount(0);

        try {
            listaAtual = osController.buscarHistoricoPorPlaca(placa);
            if (listaAtual.isEmpty()) {
                lblResumoMoto.setText("Nenhum servico encontrado para a placa " + placa + ".");
                JOptionPane.showMessageDialog(this, "Nao ha historico de servicos para a moto de placa: " + placa, "Sem Registros", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            OrdemServico primeira = listaAtual.get(0);
            lblResumoMoto.setText("Moto: " + primeira.getMoto().getModelo() + " (" + primeira.getMoto().getMarca() + " - " + primeira.getMoto().getAno() +
                                  ") | Proprietário: " + primeira.getMoto().getCliente().getNome());

            for (OrdemServico os : listaAtual) {
                modeloHistorico.addRow(new Object[]{
                    os.getId(),
                    os.getDataEntradaFormatada(),
                    os.getDataSaidaFormatada(),
                    os.getStatus(),
                    os.getFormaPagamentoFormatada(),
                    os.getDescricaoProblema(),
                    String.format("R$ %.2f", os.getValorTotal())
                });
            }

            tabelaHistorico.setRowSelectionInterval(0, 0);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao consultar historico: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarDetalhesItens() {
        int linha = tabelaHistorico.getSelectedRow();
        if (linha >= 0 && listaAtual != null && linha < listaAtual.size()) {
            OrdemServico os = listaAtual.get(linha);
            StringBuilder sb = new StringBuilder();
            sb.append("DETALHES DA ORDEM DE SERVICO #").append(os.getId()).append("\n");
            sb.append("Problema: ").append(os.getDescricaoProblema()).append("\n");
            sb.append("Status: ").append(os.getStatus())
              .append("  |  Forma de Pagamento: ").append(os.getFormaPagamentoFormatada()).append("\n");
            sb.append("------------------------------------------------------------------------------------\n");
            sb.append(String.format("%-15s | %-35s | %-6s | %-15s | %-15s\n", "TIPO", "DESCRICAO", "QTD", "VALOR UNIT.", "SUBTOTAL"));
            sb.append("------------------------------------------------------------------------------------\n");

            if (os.getItens() == null || os.getItens().isEmpty()) {
                sb.append("Nenhum item ou servico registrado nesta Ordem de Servico.\n");
            } else {
                for (ItemOS item : os.getItens()) {
                    String tipoStr = "MAO_DE_OBRA".equalsIgnoreCase(item.getTipo()) ? "Mão de Obra" : "Peça";
                    sb.append(String.format("%-15s | %-35s | %-6d | R$ %-12.2f | R$ %-12.2f\n",
                        tipoStr,
                        item.getDescricao(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()));
                }
            }
            sb.append("------------------------------------------------------------------------------------\n");
            sb.append(String.format("VALOR TOTAL CONSOLIDADO: R$ %.2f\n", os.getValorTotal()));

            txtDetalhesItens.setText(sb.toString());
        }
    }
}
