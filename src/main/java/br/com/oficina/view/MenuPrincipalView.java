package br.com.oficina.view;

import br.com.oficina.controller.ClienteController;
import br.com.oficina.controller.MotoController;
import br.com.oficina.controller.OrdemServicoController;
import br.com.oficina.model.Cliente;
import br.com.oficina.model.Moto;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.model.Usuario;
import br.com.oficina.util.FundoMoto;
import br.com.oficina.util.IconHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Menu Principal - Navegacao lateral na mesma janela e Aba de Relatorios com dados reais.
 */
public class MenuPrincipalView extends JFrame {

    private static final Color TEXTO = new Color(236, 238, 241);
    private static final Color TEXTO_SUAVE = new Color(160, 166, 176);
    private static final Color FUNDO_LATERAL = new Color(12, 13, 16, 242);
    private static final Color FUNDO_CARD = new Color(15, 17, 21, 228);
    private static final Color BORDA_RETA = new Color(56, 60, 68);

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final Usuario usuarioLogado;
    private final boolean modoAdmin;

    private final ClienteController clienteController = new ClienteController();
    private final MotoController motoController = new MotoController();
    private final OrdemServicoController osController = new OrdemServicoController();

    // Troca de secoes na mesma pagina (CardLayout)
    private CardLayout cardLayout;
    private JPanel painelSecoes;
    private String secaoAtiva = "RELATORIOS";
    private final List<JPanel> itensMenuLateral = new ArrayList<>();

    // Paineis das secoes internas
    private ClienteView telaClientes;
    private MotoView telaMotos;
    private OrdemServicoView telaOS;
    private HistoricoView telaHistorico;

    // Cards superiores de resumo (KPIs)
    private JLabel lblKpiFaturamento;
    private JLabel lblKpiOSAbertas;
    private JLabel lblKpiOSFinalizadas;
    private JLabel lblKpiCadastros;
    private JLabel lblStatusBanco;

    // Aba de relatorios e controles de periodo
    private JTabbedPane abasConteudo;
    private JLabel lblPeriodoResumo;
    private String periodoSelecionado = "MES";
    private final List<JButton> botoesPeriodo = new ArrayList<>();

    // Os 4 graficos de faturamento por forma de pagamento
    private PainelGraficoPagamento graficoPix;
    private PainelGraficoPagamento graficoDinheiro;
    private PainelGraficoPagamento graficoCredito;
    private PainelGraficoPagamento graficoDebito;

    private List<OrdemServico> listaOSBanco = new ArrayList<>();
    private List<Cliente> listaClientesBanco = new ArrayList<>();
    private List<Moto> listaMotosBanco = new ArrayList<>();
    private double faturamentoRealBanco = 0.0;
    private RelatoriosExtrasPanel relatoriosExtras;

    public MenuPrincipalView(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        this.modoAdmin = usuarioLogado == null || usuarioLogado.isAdmin();
        initComponents();
        carregarDadosPainel();
        if (modoAdmin) {
            atualizarRelatorioPeriodo("MES");
            abrirSecao("RELATORIOS", false);
        } else {
            abrirSecao("CLIENTES", false);
        }
    }

    private void initComponents() {
        setTitle("Duas Rodas Racing - Sistema de Gestão de Oficina");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        JPanel painelGeral = new FundoMoto();
        painelGeral.setLayout(new BorderLayout());

        // ==========================================
        // 1. BARRA SUPERIOR
        // ==========================================
        JPanel painelSuperior = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(10, 11, 13, 240));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(IconHelper.COR_VERMELHO);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        painelSuperior.setOpaque(false);
        painelSuperior.setPreferredSize(new Dimension(getWidth(), 68));
        painelSuperior.setBorder(new EmptyBorder(6, 20, 8, 20));

        JPanel boxEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        boxEsquerda.setOpaque(false);

        Icon logoPequeno = IconHelper.carregarLogo(92);
        if (logoPequeno != null) {
            boxEsquerda.add(new JLabel(logoPequeno));
        }

        JLabel lblTituloSistema = new JLabel("DUAS RODAS RACING  |  PAINEL DA OFICINA");
        lblTituloSistema.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTituloSistema.setForeground(Color.WHITE);
        boxEsquerda.add(lblTituloSistema);

        painelSuperior.add(boxEsquerda, BorderLayout.WEST);

        JPanel boxDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        boxDireita.setOpaque(false);

        String nomeOperador = (usuarioLogado != null ? usuarioLogado.getNome() : "Admin").toUpperCase();
        String cargoOperador = modoAdmin ? "ADMIN" : "FUNCIONÁRIO";
        JLabel lblOperador = new JLabel("OPERADOR: " + nomeOperador + " (" + cargoOperador + ")");
        lblOperador.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblOperador.setForeground(new Color(220, 225, 230));
        lblOperador.setIcon(IconHelper.criarIconeUsuario(16, IconHelper.COR_VERMELHO));
        lblOperador.setIconTextGap(8);
        boxDireita.add(lblOperador);

        JButton btnLogout = new JButton("Sair");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setPreferredSize(new Dimension(80, 32));
        btnLogout.addActionListener(e -> logout());
        boxDireita.add(btnLogout);

        painelSuperior.add(boxDireita, BorderLayout.EAST);
        painelGeral.add(painelSuperior, BorderLayout.NORTH);

        // ==========================================
        // 2. MENU LATERAL ESQUERDO (TROCA DE SECOES NA MESMA PAGINA)
        // ==========================================
        JPanel painelLateral = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(FUNDO_LATERAL);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDA_RETA);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        painelLateral.setOpaque(false);
        painelLateral.setPreferredSize(new Dimension(238, 0));
        painelLateral.setBorder(new EmptyBorder(18, 12, 16, 12));

        JPanel listaBotoesLateral = new JPanel();
        listaBotoesLateral.setOpaque(false);
        listaBotoesLateral.setLayout(new BoxLayout(listaBotoesLateral, BoxLayout.Y_AXIS));

        JLabel lblMenuTitulo = new JLabel("MENU PRINCIPAL");
        lblMenuTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMenuTitulo.setForeground(TEXTO_SUAVE);
        lblMenuTitulo.setBorder(new EmptyBorder(0, 8, 10, 8));
        lblMenuTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        listaBotoesLateral.add(lblMenuTitulo);

        if (modoAdmin) {
            listaBotoesLateral.add(criarBotaoLateral(
                    "RELATORIOS",
                    "Relatórios",
                    "Faturamento e gráficos",
                    IconHelper.criarIconeRelatorio(24, IconHelper.COR_CINZA_CLARO)));
            listaBotoesLateral.add(Box.createVerticalStrut(8));
        }

        listaBotoesLateral.add(criarBotaoLateral(
                "CLIENTES",
                "Clientes",
                "Cadastro e CPF",
                IconHelper.criarIconeClientes(24, IconHelper.COR_CINZA_CLARO)));
        listaBotoesLateral.add(Box.createVerticalStrut(8));

        listaBotoesLateral.add(criarBotaoLateral(
                "MOTOS",
                "Motos",
                "Veículos e placas",
                IconHelper.criarIconeMoto(24, IconHelper.COR_CINZA_CLARO)));
        listaBotoesLateral.add(Box.createVerticalStrut(8));

        listaBotoesLateral.add(criarBotaoLateral(
                "OS",
                "Ordem de Serviço",
                "Abrir, peças e fechar",
                IconHelper.criarIconeFerramentas(24, IconHelper.COR_CINZA_CLARO)));

        if (modoAdmin) {
            listaBotoesLateral.add(Box.createVerticalStrut(8));
            listaBotoesLateral.add(criarBotaoLateral(
                    "HISTORICO",
                    "Histórico por Placa",
                    "Consultar serviços",
                    IconHelper.criarIconeHistorico(24, IconHelper.COR_CINZA_CLARO)));
        }

        painelLateral.add(listaBotoesLateral, BorderLayout.NORTH);

        painelGeral.add(painelLateral, BorderLayout.WEST);

        // ==========================================
        // 3. AREA CENTRAL COM CARDLAYOUT (TUDO NA MESMA PAGINA)
        // ==========================================
        cardLayout = new CardLayout();
        painelSecoes = new JPanel(cardLayout);
        painelSecoes.setOpaque(false);

        Runnable aoMudarDados = () -> {
            carregarDadosPainel();
            if (modoAdmin) {
                atualizarRelatorioPeriodo(periodoSelecionado);
            }
        };

        telaClientes = new ClienteView(aoMudarDados);
        telaMotos = new MotoView(aoMudarDados);
        telaOS = new OrdemServicoView(aoMudarDados);

        if (modoAdmin) {
            JPanel secaoRelatorios = criarSecaoRelatorios();
            telaHistorico = new HistoricoView();
            painelSecoes.add(secaoRelatorios, "RELATORIOS");
            painelSecoes.add(telaClientes, "CLIENTES");
            painelSecoes.add(telaMotos, "MOTOS");
            painelSecoes.add(telaOS, "OS");
            painelSecoes.add(telaHistorico, "HISTORICO");
        } else {
            painelSecoes.add(telaClientes, "CLIENTES");
            painelSecoes.add(telaMotos, "MOTOS");
            painelSecoes.add(telaOS, "OS");
        }

        painelGeral.add(painelSecoes, BorderLayout.CENTER);

        // ==========================================
        // 4. RODAPE / STATUS
        // ==========================================
        JPanel painelRodape = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(10, 11, 13, 238));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(48, 52, 60));
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        painelRodape.setOpaque(false);
        painelRodape.setPreferredSize(new Dimension(getWidth(), 32));
        painelRodape.setBorder(new EmptyBorder(6, 20, 6, 20));

        lblStatusBanco = new JLabel("● Banco de Dados: Conectado ao MySQL 8 (oficina_motos)");
        lblStatusBanco.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatusBanco.setForeground(new Color(70, 200, 90));
        painelRodape.add(lblStatusBanco, BorderLayout.WEST);

        painelGeral.add(painelRodape, BorderLayout.SOUTH);

        setContentPane(painelGeral);
    }

    // Troca de secao na mesma tela ao clicar no menu esquerdo
    private void abrirSecao(String chaveSecao, boolean recarregar) {
        this.secaoAtiva = chaveSecao;
        cardLayout.show(painelSecoes, chaveSecao);
        for (JPanel item : itensMenuLateral) {
            item.repaint();
        }
        if (recarregar) {
            recarregarSecaoAtual();
        }
    }

    private void recarregarSecaoAtual() {
        switch (secaoAtiva) {
            case "CLIENTES":
                telaClientes.recarregarDados();
                break;
            case "MOTOS":
                telaMotos.recarregarDados();
                break;
            case "OS":
                telaOS.recarregarDados();
                break;
            case "HISTORICO":
                if (telaHistorico != null) telaHistorico.recarregarDados();
                break;
            case "RELATORIOS":
            default:
                carregarDadosPainel();
                if (modoAdmin) {
                    atualizarRelatorioPeriodo(periodoSelecionado);
                }
                break;
        }
    }

    private JPanel criarSecaoRelatorios() {
        JPanel painelCentro = new JPanel(new BorderLayout(0, 14));
        painelCentro.setOpaque(false);
        painelCentro.setBorder(new EmptyBorder(16, 20, 14, 20));

        // Cards superiores de resumo (KPIs)
        JPanel painelKPIs = new JPanel(new GridLayout(1, 4, 14, 0));
        painelKPIs.setOpaque(false);

        lblKpiFaturamento = new JLabel("R$ 0,00");
        lblKpiOSAbertas = new JLabel("0");
        lblKpiOSFinalizadas = new JLabel("0");
        lblKpiCadastros = new JLabel("0 / 0");

        painelKPIs.add(criarCardKPI("FATURADO EM OS", lblKpiFaturamento, "Total de OS finalizadas", IconHelper.COR_VERMELHO));
        painelKPIs.add(criarCardKPI("OS ABERTAS", lblKpiOSAbertas, "Motos em atendimento", new Color(245, 158, 11)));
        painelKPIs.add(criarCardKPI("OS FINALIZADAS", lblKpiOSFinalizadas, "Serviços concluídos", new Color(34, 197, 94)));
        painelKPIs.add(criarCardKPI("CLIENTES / MOTOS", lblKpiCadastros, "Cadastros ativos", new Color(148, 163, 184)));

        painelCentro.add(painelKPIs, BorderLayout.NORTH);

        // Aba de Relatorios
        abasConteudo = new JTabbedPane();
        abasConteudo.setOpaque(false);
        abasConteudo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel abaRelatorios = criarPainelRelatorios();
        abasConteudo.addTab("Pagamentos", abaRelatorios);

        relatoriosExtras = new RelatoriosExtrasPanel();
        relatoriosExtras.adicionarAbas(abasConteudo);

        painelCentro.add(abasConteudo, BorderLayout.CENTER);
        return painelCentro;
    }

    // Painel completo da aba de relatorios: filtros (Dia, Semana, Mes, Ano) + 4 graficos
    private JPanel criarPainelRelatorios() {
        JPanel container = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(12, 13, 17, 224));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDA_RETA);
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel cabecalhoRelatorio = new JPanel(new BorderLayout(10, 0));
        cabecalhoRelatorio.setOpaque(false);

        JPanel textosCabecalho = new JPanel(new GridLayout(2, 1, 0, 2));
        textosCabecalho.setOpaque(false);

        JLabel lblTituloRel = new JLabel("QUANTO GEROU PARA A EMPRESA — POR FORMA DE PAGAMENTO");
        lblTituloRel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTituloRel.setForeground(Color.WHITE);
        lblTituloRel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, IconHelper.COR_VERMELHO),
                BorderFactory.createEmptyBorder(0, 10, 0, 0)));
        textosCabecalho.add(lblTituloRel);

        lblPeriodoResumo = new JLabel("Período: Mês Atual  •  Total gerado: R$ 0,00");
        lblPeriodoResumo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPeriodoResumo.setForeground(TEXTO_SUAVE);
        lblPeriodoResumo.setBorder(new EmptyBorder(0, 14, 0, 0));
        textosCabecalho.add(lblPeriodoResumo);

        cabecalhoRelatorio.add(textosCabecalho, BorderLayout.WEST);

        // Secao de filtros: Dia, Semana, Mes, Ano
        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        barraFiltros.setOpaque(false);

        barraFiltros.add(criarBotaoPeriodo("Dia", "DIA"));
        barraFiltros.add(criarBotaoPeriodo("Semana", "SEMANA"));
        barraFiltros.add(criarBotaoPeriodo("Mês", "MES"));
        barraFiltros.add(criarBotaoPeriodo("Ano", "ANO"));

        cabecalhoRelatorio.add(barraFiltros, BorderLayout.EAST);
        container.add(cabecalhoRelatorio, BorderLayout.NORTH);

        // Grade 2x2 com os 4 graficos: PIX, Dinheiro, Cartao de Credito e Cartao de Debito
        JPanel gradeGraficos = new JPanel(new GridLayout(2, 2, 12, 12));
        gradeGraficos.setOpaque(false);

        graficoPix = new PainelGraficoPagamento("PIX", new Color(34, 197, 94));
        graficoDinheiro = new PainelGraficoPagamento("DINHEIRO", new Color(234, 179, 8));
        graficoCredito = new PainelGraficoPagamento("CARTÃO DE CRÉDITO", IconHelper.COR_VERMELHO);
        graficoDebito = new PainelGraficoPagamento("CARTÃO DE DÉBITO", new Color(148, 163, 184));

        gradeGraficos.add(graficoPix);
        gradeGraficos.add(graficoDinheiro);
        gradeGraficos.add(graficoCredito);
        gradeGraficos.add(graficoDebito);

        container.add(gradeGraficos, BorderLayout.CENTER);

        JLabel lblNota = new JLabel(
                "Os 4 gráficos consolidam as Ordens de Serviço FINALIZADAS no banco conforme a forma de pagamento escolhida no fechamento.");
        lblNota.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblNota.setForeground(new Color(140, 146, 156));
        container.add(lblNota, BorderLayout.SOUTH);

        return container;
    }

    private JButton criarBotaoPeriodo(String texto, String codigoPeriodo) {
        JButton btn = new JButton(texto);
        btn.setName(codigoPeriodo);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(78, 30));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> atualizarRelatorioPeriodo(codigoPeriodo));
        botoesPeriodo.add(btn);
        return btn;
    }

    private void atualizarEstiloBotoesPeriodo() {
        for (JButton btn : botoesPeriodo) {
            boolean ativo = periodoSelecionado.equals(btn.getName());
            btn.putClientProperty("tema.primario", ativo);
            btn.setForeground(Color.WHITE);
            btn.repaint();
        }
    }

    // Calcula os valores reais das OS finalizadas agrupados por Dia, Semana, Mes ou Ano
    private void atualizarRelatorioPeriodo(String periodo) {
        this.periodoSelecionado = periodo;
        atualizarEstiloBotoesPeriodo();

        String[] rotulos;
        String nomePeriodo;
        LocalDate hoje = LocalDate.now();
        LocalDate inicioSemana = hoje.with(DayOfWeek.MONDAY);
        LocalDate fimSemana = hoje.with(DayOfWeek.SUNDAY);

        switch (periodo) {
            case "SEMANA":
                nomePeriodo = "Esta Semana (Seg a Dom)";
                rotulos = new String[]{"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
                break;
            case "MES":
                nomePeriodo = "Mês Atual (Semanas)";
                rotulos = new String[]{"Sem 1", "Sem 2", "Sem 3", "Sem 4"};
                break;
            case "ANO":
                nomePeriodo = "Ano Atual (" + hoje.getYear() + ")";
                rotulos = new String[]{"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};
                break;
            case "DIA":
            default:
                nomePeriodo = "Hoje (" + String.format("%02d/%02d/%d", hoje.getDayOfMonth(), hoje.getMonthValue(), hoje.getYear()) + ")";
                rotulos = new String[]{"08h", "10h", "12h", "14h", "16h", "18h"};
                break;
        }

        int n = rotulos.length;
        double[] pix = new double[n];
        double[] dinheiro = new double[n];
        double[] credito = new double[n];
        double[] debito = new double[n];

        for (OrdemServico os : listaOSBanco) {
            if (!"FINALIZADA".equalsIgnoreCase(os.getStatus())) {
                continue;
            }
            LocalDateTime dt = os.getDataSaida() != null ? os.getDataSaida() : os.getDataEntrada();
            if (dt == null) {
                continue;
            }

            int idx = -1;
            switch (periodo) {
                case "DIA":
                    if (dt.toLocalDate().equals(hoje)) {
                        int h = dt.getHour();
                        if (h <= 9) idx = 0;
                        else if (h <= 11) idx = 1;
                        else if (h <= 13) idx = 2;
                        else if (h <= 15) idx = 3;
                        else if (h <= 17) idx = 4;
                        else idx = 5;
                    }
                    break;
                case "SEMANA":
                    LocalDate d = dt.toLocalDate();
                    if (!d.isBefore(inicioSemana) && !d.isAfter(fimSemana)) {
                        idx = d.getDayOfWeek().getValue() - 1;
                    }
                    break;
                case "MES":
                    if (dt.getYear() == hoje.getYear() && dt.getMonth() == hoje.getMonth()) {
                        int dia = dt.getDayOfMonth();
                        if (dia <= 7) idx = 0;
                        else if (dia <= 14) idx = 1;
                        else if (dia <= 21) idx = 2;
                        else idx = 3;
                    }
                    break;
                case "ANO":
                    if (dt.getYear() == hoje.getYear()) {
                        idx = dt.getMonthValue() - 1;
                    }
                    break;
            }

            if (idx < 0 || idx >= n) {
                continue;
            }

            String forma = os.getFormaPagamento();
            if (forma == null) continue;

            double valor = os.getValorTotal();
            switch (forma.toUpperCase()) {
                case "PIX":
                    pix[idx] += valor;
                    break;
                case "DINHEIRO":
                    dinheiro[idx] += valor;
                    break;
                case "CARTAO_CREDITO":
                    credito[idx] += valor;
                    break;
                case "CARTAO_DEBITO":
                    debito[idx] += valor;
                    break;
                default:
                    break;
            }
        }

        double totalPix = somar(pix);
        double totalDinheiro = somar(dinheiro);
        double totalCredito = somar(credito);
        double totalDebito = somar(debito);
        double totalGeral = totalPix + totalDinheiro + totalCredito + totalDebito;

        graficoPix.atualizarDados(rotulos, pix, totalPix, totalGeral);
        graficoDinheiro.atualizarDados(rotulos, dinheiro, totalDinheiro, totalGeral);
        graficoCredito.atualizarDados(rotulos, credito, totalCredito, totalGeral);
        graficoDebito.atualizarDados(rotulos, debito, totalDebito, totalGeral);

        lblPeriodoResumo.setText("Seção: " + nomePeriodo + "  •  Total no período: " + MOEDA.format(totalGeral)
                + "  •  Acumulado geral (OS): " + MOEDA.format(faturamentoRealBanco));
    }

    private double somar(double[] valores) {
        double s = 0;
        for (double v : valores) {
            s += v;
        }
        return s;
    }

    // Carrega os contadores e OS reais do banco MySQL
    private void carregarDadosPainel() {
        try {
            listaClientesBanco = clienteController.listarTodos();
            listaMotosBanco = motoController.listarTodas();
            int qtdClientes = listaClientesBanco.size();
            int qtdMotos = listaMotosBanco.size();
            listaOSBanco = osController.listarTodas();

            int abertas = 0;
            int finalizadas = 0;
            double totalFaturado = 0.0;

            for (OrdemServico os : listaOSBanco) {
                if ("FINALIZADA".equalsIgnoreCase(os.getStatus())) {
                    finalizadas++;
                    totalFaturado += os.getValorTotal();
                } else if ("ABERTA".equalsIgnoreCase(os.getStatus())) {
                    abertas++;
                }
            }

            this.faturamentoRealBanco = totalFaturado;
            if (lblKpiFaturamento != null) {
                lblKpiFaturamento.setText(MOEDA.format(totalFaturado));
                lblKpiOSAbertas.setText(String.valueOf(abertas));
                lblKpiOSFinalizadas.setText(String.valueOf(finalizadas));
                lblKpiCadastros.setText(qtdClientes + " / " + qtdMotos);
            }
            if (relatoriosExtras != null) {
                relatoriosExtras.atualizar(listaOSBanco, listaClientesBanco, listaMotosBanco);
            }

            lblStatusBanco.setText("● Banco de Dados: Conectado ao MySQL 8 (oficina_motos)");
            lblStatusBanco.setForeground(new Color(70, 200, 90));
        } catch (Exception ex) {
            lblStatusBanco.setText("● Banco de Dados: Desconectado (" + ex.getMessage() + ")");
            lblStatusBanco.setForeground(new Color(240, 95, 85));
        }
    }

    // Botao de navegacao na barra lateral esquerda (muda de secao na mesma tela)
    private JPanel criarBotaoLateral(String chaveSecao, String titulo, String subtitulo, Icon icone) {
        JPanel item = new JPanel(new BorderLayout(12, 2)) {
            private boolean hover = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        abrirSecao(chaveSecao, true);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                boolean selecionado = chaveSecao.equals(secaoAtiva);
                Graphics2D g2 = (Graphics2D) g.create();
                if (selecionado) {
                    g2.setColor(new Color(34, 36, 42, 242));
                } else if (hover) {
                    g2.setColor(new Color(26, 28, 34, 235));
                } else {
                    g2.setColor(new Color(18, 20, 24, 215));
                }
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(hover || selecionado ? IconHelper.COR_VERMELHO : new Color(46, 50, 58));
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);

                if (selecionado || hover) {
                    g2.setColor(IconHelper.COR_VERMELHO);
                    g2.fillRect(0, 0, 4, getHeight());
                }
                g2.dispose();
            }
        };

        item.setOpaque(false);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setBorder(new EmptyBorder(10, 14, 10, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcon = new JLabel(icone);
        item.add(lblIcon, BorderLayout.WEST);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 1));
        textos.setOpaque(false);

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTit.setForeground(Color.WHITE);
        textos.add(lblTit);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(TEXTO_SUAVE);
        textos.add(lblSub);

        item.add(textos, BorderLayout.CENTER);
        itensMenuLateral.add(item);
        return item;
    }

    // Card superior de KPI (borda reta, faixa de destaque)
    private JPanel criarCardKPI(String titulo, JLabel lblValor, String rodape, Color corDestaque) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(FUNDO_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDA_RETA);
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(corDestaque);
                g2.fillRect(0, 0, 4, getHeight());
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 16, 10, 14));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTit.setForeground(TEXTO_SUAVE);
        card.add(lblTit, BorderLayout.NORTH);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblValor.setForeground(Color.WHITE);
        card.add(lblValor, BorderLayout.CENTER);

        JLabel lblRod = new JLabel(rodape);
        lblRod.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRod.setForeground(new Color(135, 142, 152));
        card.add(lblRod, BorderLayout.SOUTH);

        return card;
    }

    // Grafico de barras retas em Java2D para cada forma de pagamento
    private static class PainelGraficoPagamento extends JPanel {
        private final String titulo;
        private final Color corBarra;
        private String[] rotulos = new String[0];
        private double[] valores = new double[0];
        private double totalCategoria = 0.0;
        private double totalGeral = 0.0;

        PainelGraficoPagamento(String titulo, Color corBarra) {
            this.titulo = titulo;
            this.corBarra = corBarra;
            setOpaque(false);
        }

        void atualizarDados(String[] rotulos, double[] valores, double totalCategoria, double totalGeral) {
            this.rotulos = rotulos;
            this.valores = valores;
            this.totalCategoria = totalCategoria;
            this.totalGeral = totalGeral;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(14, 16, 20, 232));
            g2.fillRect(0, 0, w, h);
            g2.setColor(BORDA_RETA);
            g2.drawRect(0, 0, w - 1, h - 1);

            g2.setColor(corBarra);
            g2.fillRect(0, 0, w, 3);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(TEXTO_SUAVE);
            g2.drawString(titulo, 14, 24);

            double pct = totalGeral > 0 ? (totalCategoria / totalGeral) * 100.0 : 0.0;
            String textoValor = MOEDA.format(totalCategoria) + String.format(" (%.1f%%)", pct);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(Color.WHITE);
            FontMetrics fmVal = g2.getFontMetrics();
            g2.drawString(textoValor, w - fmVal.stringWidth(textoValor) - 14, 25);

            g2.setColor(new Color(38, 42, 48));
            g2.drawLine(14, 34, w - 14, 34);

            if (valores.length == 0) {
                g2.dispose();
                return;
            }

            int padLeft = 18;
            int padRight = 16;
            int padTop = 52;
            int padBottom = 26;
            int areaW = Math.max(40, w - padLeft - padRight);
            int areaH = Math.max(40, h - padTop - padBottom);

            double maxVal = 1.0;
            for (double v : valores) {
                if (v > maxVal) maxVal = v;
            }

            g2.setColor(new Color(34, 37, 44));
            for (int i = 0; i <= 3; i++) {
                int yLinha = padTop + (areaH * i / 3);
                g2.drawLine(padLeft, yLinha, padLeft + areaW, yLinha);
            }

            int n = valores.length;
            int espacoSlot = areaW / n;
            int larguraBarra = Math.max(10, Math.min(34, (int) (espacoSlot * 0.56)));

            Font fonteRotulo = new Font("Segoe UI", Font.PLAIN, n > 8 ? 10 : 11);
            Font fonteValorBarra = new Font("Segoe UI", Font.BOLD, n > 8 ? 9 : 10);

            for (int i = 0; i < n; i++) {
                double v = valores[i];
                int alturaBarra = (int) Math.round((v / maxVal) * (areaH - 12));
                if (v > 0 && alturaBarra < 3) alturaBarra = 3;

                int xBarra = padLeft + i * espacoSlot + (espacoSlot - larguraBarra) / 2;
                int yBase = padTop + areaH;
                int yBarra = yBase - alturaBarra;

                if (alturaBarra > 0) {
                    g2.setColor(corBarra);
                    g2.fillRect(xBarra, yBarra, larguraBarra, alturaBarra);
                }

                if (v > 0) {
                    String txtBarra = v >= 1000
                            ? String.format("%.1fk", v / 1000.0)
                            : String.format("%.0f", v);
                    g2.setFont(fonteValorBarra);
                    g2.setColor(new Color(220, 224, 230));
                    FontMetrics fmB = g2.getFontMetrics();
                    int tx = xBarra + (larguraBarra - fmB.stringWidth(txtBarra)) / 2;
                    g2.drawString(txtBarra, tx, Math.max(padTop - 2, yBarra - 4));
                }

                g2.setFont(fonteRotulo);
                g2.setColor(TEXTO_SUAVE);
                FontMetrics fmR = g2.getFontMetrics();
                String rot = rotulos[i];
                int rx = xBarra + (larguraBarra - fmR.stringWidth(rot)) / 2;
                g2.drawString(rot, rx, yBase + 16);
            }

            g2.dispose();
        }
    }

    private void logout() {
        new LoginView().setVisible(true);
        this.dispose();
    }
}
