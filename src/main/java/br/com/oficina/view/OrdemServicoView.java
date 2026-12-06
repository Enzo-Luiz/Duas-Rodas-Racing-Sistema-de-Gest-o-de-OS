package br.com.oficina.view;

import br.com.oficina.controller.MotoController;
import br.com.oficina.controller.OrdemServicoController;
import br.com.oficina.model.ItemOS;
import br.com.oficina.model.Moto;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.util.RegraNegocioException;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class OrdemServicoView extends JPanel {

    // Componentes de controle superior (abertura de OS)
    private JComboBox<Moto> cbMoto;
    private JTextArea txtDescricaoProblema;
    private JButton btnAbrirOS;

    // Componentes da OS selecionada
    private JLabel lblOSId;
    private JLabel lblOSStatus;
    private JLabel lblOSEntrada;
    private JLabel lblOSSaida;
    private JLabel lblOSPagamento;
    private JLabel lblValorTotal;

    // Lancamento direto de Itens e Servicos (sem controle de estoque)
    private JComboBox<String> cbTipoItem;
    private JTextField txtDescricaoItem;
    private JTextField txtQtdItem;
    private JTextField txtPrecoUnitario;
    private JButton btnAdicionarItem;
    private JButton btnRemoverItem;
    private JTable tabelaItens;
    private DefaultTableModel modeloItens;

    // Botoes de acao e pagamento da OS
    private JComboBox<String> cbFormaPagamento;
    private JButton btnSalvarAlteracoes;
    private JButton btnCancelarOS;
    private JButton btnFinalizarOS;

    // Tabela geral de Ordens de Servico
    private JTable tabelaOS;
    private DefaultTableModel modeloOS;
    private JButton btnCancelarOSLista;

    private final OrdemServicoController osController = new OrdemServicoController();
    private final MotoController motoController = new MotoController();
    private final Runnable aoAlterarDados;

    private OrdemServico osAtual;

    public OrdemServicoView() {
        this(null);
    }

    public OrdemServicoView(Runnable aoAlterarDados) {
        this.aoAlterarDados = aoAlterarDados;
        initComponents();
        Tema.estilizar(this);
        carregarCombos(false);
        carregarTabelaOS(false);
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JTabbedPane abas = new JTabbedPane();

        // ABA 1: Detalhes e Lancamento da OS
        JPanel painelAba1 = new JPanel(new BorderLayout(10, 10));
        painelAba1.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Topo: Abertura de Nova OS
        JPanel painelNovaOS = new JPanel(new GridBagLayout());
        painelNovaOS.setBorder(BorderFactory.createTitledBorder("1. Abrir Nova Ordem de Serviço"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbMoto = new JComboBox<>();
        txtDescricaoProblema = new JTextArea(2, 25);
        txtDescricaoProblema.setLineWrap(true);
        btnAbrirOS = new JButton("Abrir Ordem de Serviço");
        btnAbrirOS.putClientProperty("tema.primario", true);

        gbc.gridx = 0; gbc.gridy = 0;
        painelNovaOS.add(new JLabel("Moto (Placa / Modelo):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        painelNovaOS.add(cbMoto, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painelNovaOS.add(new JLabel("Problema relatado:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        painelNovaOS.add(new JScrollPane(txtDescricaoProblema), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        painelNovaOS.add(btnAbrirOS, gbc);

        painelAba1.add(painelNovaOS, BorderLayout.NORTH);

        // Centro: Detalhes da OS em andamento
        JPanel painelDetalhes = new JPanel(new BorderLayout(10, 10));
        painelDetalhes.setBorder(BorderFactory.createTitledBorder("2. Peças, Serviços, Edição e Fechamento da OS Selecionada"));

        // Status da OS
        JPanel painelStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        lblOSId = new JLabel("OS: [Nenhuma selecionada]");
        lblOSId.setFont(new Font("Arial", Font.BOLD, 13));
        lblOSStatus = new JLabel("Status: -");
        lblOSStatus.setFont(new Font("Arial", Font.BOLD, 13));
        lblOSEntrada = new JLabel("Entrada: -");
        lblOSSaida = new JLabel("Saída: -");
        lblOSPagamento = new JLabel("Pagamento: -");

        painelStatus.add(lblOSId);
        painelStatus.add(lblOSStatus);
        painelStatus.add(lblOSEntrada);
        painelStatus.add(lblOSSaida);
        painelStatus.add(lblOSPagamento);
        painelDetalhes.add(painelStatus, BorderLayout.NORTH);

        // Centro: Lancamento de Itens (Peca ou Mao de Obra)
        JPanel painelCentroItens = new JPanel(new BorderLayout(5, 5));

        JPanel painelLancamento = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        cbTipoItem = new JComboBox<>(new String[]{"Peça", "Mão de Obra"});
        txtDescricaoItem = new JTextField(16);
        txtQtdItem = new JTextField("1", 3);
        txtPrecoUnitario = new JTextField("0.00", 6);
        btnAdicionarItem = new JButton("Adicionar na OS");
        btnRemoverItem = new JButton("Remover Selecionado");

        painelLancamento.add(new JLabel("Tipo:"));
        painelLancamento.add(cbTipoItem);
        painelLancamento.add(new JLabel("Descrição:"));
        painelLancamento.add(txtDescricaoItem);
        painelLancamento.add(new JLabel("Qtd:"));
        painelLancamento.add(txtQtdItem);
        painelLancamento.add(new JLabel("Valor Unit. (R$):"));
        painelLancamento.add(txtPrecoUnitario);
        painelLancamento.add(btnAdicionarItem);
        painelLancamento.add(btnRemoverItem);
        painelCentroItens.add(painelLancamento, BorderLayout.NORTH);

        modeloItens = new DefaultTableModel(new Object[]{"Tipo", "Descrição do Item / Serviço", "Qtd", "Valor Unit. (R$)", "Subtotal (R$)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabelaItens = new JTable(modeloItens);
        painelCentroItens.add(new JScrollPane(tabelaItens), BorderLayout.CENTER);

        painelDetalhes.add(painelCentroItens, BorderLayout.CENTER);

        // Rodape: Edicao, Exclusao, Total, Forma de Pagamento e Fechamento
        JPanel painelFechamento = new JPanel(new BorderLayout(10, 6));

        JPanel painelEdicaoEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnSalvarAlteracoes = new JButton("Salvar Alterações");
        btnCancelarOS = new JButton("Cancelar OS");
        btnCancelarOS.setEnabled(false);
        painelEdicaoEsquerda.add(btnSalvarAlteracoes);
        painelEdicaoEsquerda.add(btnCancelarOS);

        JPanel painelPagamentoDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        lblValorTotal = new JLabel("TOTAL DA OS: R$ 0,00");
        lblValorTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblValorTotal.setForeground(new Color(70, 205, 100));

        cbFormaPagamento = new JComboBox<>(new String[]{"PIX", "Dinheiro", "Cartão de Crédito", "Cartão de Débito"});
        btnFinalizarOS = new JButton("Finalizar Ordem de Serviço");
        btnFinalizarOS.putClientProperty("tema.primario", true);
        btnFinalizarOS.setFont(new Font("Arial", Font.BOLD, 12));

        painelPagamentoDireita.add(lblValorTotal);
        painelPagamentoDireita.add(new JLabel("Forma de Pagamento:"));
        painelPagamentoDireita.add(cbFormaPagamento);
        painelPagamentoDireita.add(btnFinalizarOS);

        painelFechamento.add(painelEdicaoEsquerda, BorderLayout.WEST);
        painelFechamento.add(painelPagamentoDireita, BorderLayout.EAST);

        painelDetalhes.add(painelFechamento, BorderLayout.SOUTH);

        painelAba1.add(painelDetalhes, BorderLayout.CENTER);
        abas.addTab("Ordem de Serviço Atual", painelAba1);

        // ABA 2: Todas as Ordens de Servico
        JPanel painelAba2 = new JPanel(new BorderLayout(5, 8));
        painelAba2.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloOS = new DefaultTableModel(new Object[]{"ID", "Placa", "Modelo", "Cliente", "Entrada", "Status", "Pagamento", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tabelaOS = new JTable(modeloOS);
        painelAba2.add(new JScrollPane(tabelaOS), BorderLayout.CENTER);

        JPanel painelAcoesLista = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        JButton btnSelecionarOS = new JButton("Carregar OS Selecionada para Visualizar / Editar");
        btnSelecionarOS.putClientProperty("tema.primario", true);
        btnCancelarOSLista = new JButton("Cancelar OS Selecionada");
        painelAcoesLista.add(btnCancelarOSLista);
        painelAcoesLista.add(btnSelecionarOS);
        painelAba2.add(painelAcoesLista, BorderLayout.SOUTH);

        abas.addTab("Listagem Geral de OS", painelAba2);

        add(abas, BorderLayout.CENTER);

        // Eventos
        btnAbrirOS.addActionListener(e -> abrirNovaOS());
        btnAdicionarItem.addActionListener(e -> adicionarItem());
        btnRemoverItem.addActionListener(e -> removerItem());
        btnSalvarAlteracoes.addActionListener(e -> salvarAlteracoes());
        btnCancelarOS.addActionListener(e -> cancelarOS(osAtual != null ? osAtual.getId() : 0));
        btnFinalizarOS.addActionListener(e -> finalizarOS());

        btnSelecionarOS.addActionListener(e -> {
            if (carregarOSSelecionadaNaTabela()) {
                abas.setSelectedIndex(0);
            }
        });

        btnCancelarOSLista.addActionListener(e -> cancelarOSDaTabela());

        tabelaOS.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (carregarOSSelecionadaNaTabela()) {
                        abas.setSelectedIndex(0);
                    }
                }
            }
        });
    }

    public void recarregarDados() {
        carregarCombos(true);
        carregarTabelaOS(true);
    }

    private void carregarCombos(boolean exibirErro) {
        cbMoto.removeAllItems();
        try {
            List<Moto> motos = motoController.listarTodas();
            for (Moto m : motos) {
                cbMoto.addItem(m);
            }
        } catch (Exception e) {
            if (exibirErro) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar motos: " + e.getMessage());
            }
        }
    }

    private void carregarTabelaOS() {
        carregarTabelaOS(true);
    }

    private void carregarTabelaOS(boolean exibirErro) {
        modeloOS.setRowCount(0);
        try {
            List<OrdemServico> lista = osController.listarTodas();
            for (OrdemServico os : lista) {
                modeloOS.addRow(new Object[]{
                    os.getId(),
                    os.getMoto().getPlaca(),
                    os.getMoto().getModelo(),
                    os.getMoto().getCliente().getNome(),
                    os.getDataEntradaFormatada(),
                    os.getStatus(),
                    os.getFormaPagamentoFormatada(),
                    String.format("R$ %.2f", os.getValorTotal())
                });
            }
        } catch (Exception e) {
            if (exibirErro) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar lista de OS: " + e.getMessage());
            }
        }
    }

    // Regra 1: Abrir OS com validacao de moto ja aberta
    private void abrirNovaOS() {
        try {
            Moto moto = (Moto) cbMoto.getSelectedItem();
            if (moto == null) {
                throw new RegraNegocioException("Cadastre e selecione uma moto.");
            }

            OrdemServico os = new OrdemServico();
            os.setMoto(moto);
            os.setDescricaoProblema(txtDescricaoProblema.getText());

            int novoId = osController.abrirOS(os);
            JOptionPane.showMessageDialog(this, "Ordem de Servico #" + novoId + " aberta com sucesso!");

            txtDescricaoProblema.setText("");
            carregarTabelaOS();

            osAtual = osController.buscarPorId(novoId);
            exibirOS(osAtual);
            if (aoAlterarDados != null) aoAlterarDados.run();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Bloqueio de Regra de Negocio", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean carregarOSSelecionadaNaTabela() {
        int linha = tabelaOS.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Servico na lista.");
            return false;
        }

        try {
            int id = Integer.parseInt(tabelaOS.getValueAt(linha, 0).toString());
            osAtual = osController.buscarPorId(id);
            exibirOS(osAtual);
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar detalhes da OS: " + ex.getMessage());
            return false;
        }
    }

    private void exibirOS(OrdemServico os) {
        if (os == null) {
            lblOSId.setText("OS: [Nenhuma selecionada]");
            lblOSStatus.setText("Status: -");
            lblOSStatus.setForeground(Color.WHITE);
            lblOSEntrada.setText("Entrada: -");
            lblOSSaida.setText("Saída: -");
            lblOSPagamento.setText("Pagamento: -");
            lblValorTotal.setText("TOTAL DA OS: R$ 0,00");
            modeloItens.setRowCount(0);
            btnCancelarOS.setEnabled(false);
            return;
        }

        lblOSId.setText("OS #" + os.getId() + " - " + os.getMoto().getPlaca() + " (" + os.getMoto().getModelo() + ")");
        lblOSStatus.setText("Status: " + os.getStatus());
        lblOSEntrada.setText("Entrada: " + os.getDataEntradaFormatada());
        lblOSSaida.setText("Saída: " + os.getDataSaidaFormatada());
        lblOSPagamento.setText("Pagamento: " + os.getFormaPagamentoFormatada());

        boolean finalizada = "FINALIZADA".equalsIgnoreCase(os.getStatus());
        boolean cancelada = "CANCELADA".equalsIgnoreCase(os.getStatus());
        boolean bloqueada = finalizada || cancelada;

        if (cancelada) {
            lblOSStatus.setForeground(new Color(234, 179, 8));
        } else if (finalizada) {
            lblOSStatus.setForeground(new Color(240, 85, 75));
            selecionarFormaPagamentoCombo(os.getFormaPagamento());
        } else {
            lblOSStatus.setForeground(new Color(70, 205, 100));
        }

        btnAdicionarItem.setEnabled(!bloqueada);
        btnRemoverItem.setEnabled(!bloqueada);
        btnSalvarAlteracoes.setEnabled(!bloqueada);
        btnFinalizarOS.setEnabled(!bloqueada);
        cbFormaPagamento.setEnabled(!bloqueada);
        txtDescricaoItem.setEnabled(!bloqueada);
        txtQtdItem.setEnabled(!bloqueada);
        txtPrecoUnitario.setEnabled(!bloqueada);
        cbTipoItem.setEnabled(!bloqueada);
        btnCancelarOS.setEnabled(!cancelada);

        atualizarTabelaItens();
    }

    private void selecionarFormaPagamentoCombo(String codigo) {
        if (codigo == null) return;
        switch (codigo.toUpperCase()) {
            case "PIX": cbFormaPagamento.setSelectedIndex(0); break;
            case "DINHEIRO": cbFormaPagamento.setSelectedIndex(1); break;
            case "CARTAO_CREDITO": cbFormaPagamento.setSelectedIndex(2); break;
            case "CARTAO_DEBITO": cbFormaPagamento.setSelectedIndex(3); break;
            default: break;
        }
    }

    private String obterCodigoPagamentoSelecionado() {
        switch (cbFormaPagamento.getSelectedIndex()) {
            case 0: return "PIX";
            case 1: return "DINHEIRO";
            case 2: return "CARTAO_CREDITO";
            case 3: return "CARTAO_DEBITO";
            default: return "PIX";
        }
    }

    private void atualizarTabelaItens() {
        modeloItens.setRowCount(0);
        if (osAtual != null) {
            for (ItemOS item : osAtual.getItens()) {
                String rotuloTipo = "MAO_DE_OBRA".equalsIgnoreCase(item.getTipo()) ? "Mão de Obra" : "Peça";
                modeloItens.addRow(new Object[]{
                    rotuloTipo,
                    item.getDescricao(),
                    item.getQuantidade(),
                    String.format("%.2f", item.getPrecoUnitario()),
                    String.format("%.2f", item.getSubtotal())
                });
            }
            lblValorTotal.setText(String.format("TOTAL DA OS: R$ %.2f", osAtual.calcularTotal()));
        }
    }

    private void adicionarItem() {
        if (osAtual == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma OS selecionada para adicionar itens.");
            return;
        }

        try {
            String tipoSelecionado = cbTipoItem.getSelectedIndex() == 1 ? "MAO_DE_OBRA" : "PECA";
            String descricao = txtDescricaoItem.getText();
            int qtd = Integer.parseInt(txtQtdItem.getText().trim());
            double precoUnit = Double.parseDouble(txtPrecoUnitario.getText().trim().replace(",", "."));

            osController.adicionarItem(osAtual, tipoSelecionado, descricao, qtd, precoUnit);

            txtDescricaoItem.setText("");
            txtQtdItem.setText("1");
            txtPrecoUnitario.setText("0.00");
            txtDescricaoItem.requestFocus();

            atualizarTabelaItens();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade e valor unitario devem ser numeros validos.", "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removerItem() {
        if (osAtual == null) return;
        int linha = tabelaItens.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela para remover.");
            return;
        }

        try {
            osController.removerItem(osAtual, linha);
            atualizarTabelaItens();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Regra 2 e Regra 3
    private void salvarAlteracoes() {
        if (osAtual == null) return;

        try {
            osController.atualizarOS(osAtual);
            JOptionPane.showMessageDialog(this, "Ordem de Servico atualizada com sucesso!");
            carregarTabelaOS();
            exibirOS(osAtual);
            if (aoAlterarDados != null) aoAlterarDados.run();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Bloqueio de Regra de Negocio", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarOSDaTabela() {
        int linha = tabelaOS.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Servico na tabela para cancelar.");
            return;
        }
        int id = Integer.parseInt(tabelaOS.getValueAt(linha, 0).toString());
        cancelarOS(id);
    }

    private void cancelarOS(int idOS) {
        if (idOS <= 0) {
            JOptionPane.showMessageDialog(this, "Nenhuma OS selecionada para cancelar.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente CANCELAR a Ordem de Servico #" + idOS + "?\n"
            + "Ela continuara aparecendo na listagem e no historico da placa como CANCELADA,\n"
            + "mas nao contara como finalizada nem nos graficos de faturamento.",
            "Cancelar Ordem de Servico",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                osController.cancelarOS(idOS);
                JOptionPane.showMessageDialog(this, "Ordem de Servico #" + idOS + " CANCELADA com sucesso!");
                carregarTabelaOS();
                if (osAtual != null && osAtual.getId() == idOS) {
                    osAtual = osController.buscarPorId(idOS);
                    exibirOS(osAtual);
                }
                if (aoAlterarDados != null) aoAlterarDados.run();
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Atencao", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao cancelar OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Regra 3: Finalizar OS com escolha da forma de pagamento
    private void finalizarOS() {
        if (osAtual == null) return;

        String formaTexto = (String) cbFormaPagamento.getSelectedItem();
        String codigoPagamento = obterCodigoPagamentoSelecionado();

        int confirmacao = JOptionPane.showConfirmDialog(
            this,
            "Forma de Pagamento: " + formaTexto + "\n"
            + "Total a cobrar: " + String.format("R$ %.2f", osAtual.calcularTotal()) + "\n\n"
            + "Ao finalizar a OS, ela NAO podera mais ser alterada.\nConfirma o fechamento?",
            "Finalizar Ordem de Servico",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                osController.atualizarOS(osAtual);
                osController.finalizarOS(osAtual.getId(), codigoPagamento);

                JOptionPane.showMessageDialog(this,
                    "Ordem de Servico #" + osAtual.getId() + " FINALIZADA com sucesso!\n"
                    + "Pagamento: " + formaTexto + "\n"
                    + "Valor Total: " + String.format("R$ %.2f", osAtual.getValorTotal()));

                carregarTabelaOS();
                osAtual = osController.buscarPorId(osAtual.getId());
                exibirOS(osAtual);
                if (aoAlterarDados != null) aoAlterarDados.run();
            } catch (RegraNegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Bloqueio", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao finalizar OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
