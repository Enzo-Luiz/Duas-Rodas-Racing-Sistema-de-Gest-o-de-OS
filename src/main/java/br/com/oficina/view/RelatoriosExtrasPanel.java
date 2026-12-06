package br.com.oficina.view;

import br.com.oficina.model.Cliente;
import br.com.oficina.model.ItemOS;
import br.com.oficina.model.Moto;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.util.IconHelper;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

/**
 * Abas extras de relatorios gerenciais calculados com dados reais do banco:
 * - Pecas vs Mao de Obra + Rankings
 * - Clientes que mais gastam + Inativos para revisao + Motos/Marcas mais atendidas
 * - Tempo medio de atendimento + OS abertas ha mais tempo + Cancelamentos
 * - Comparativo mensal (crescimento) + Dia da semana e horario de maior movimento
 */
public class RelatoriosExtrasPanel {

    private static final Color TEXTO_SUAVE = new Color(160, 166, 176);
    private static final Color BORDA_RETA = new Color(56, 60, 68);
    private static final Color COR_PECAS = new Color(59, 130, 246);
    private static final Color COR_MAO_OBRA = new Color(245, 158, 11);
    private static final Color COR_VERDE = new Color(34, 197, 94);
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Aba 2: Pecas e Servicos
    private final JPanel abaPecasServicos;
    private PainelPecasVsMaoObra painelComparativo;
    private DefaultTableModel modPecasUsadas;
    private DefaultTableModel modServicosRealizados;

    // Aba 3: Clientes e Motos
    private final JPanel abaClientesMotos;
    private DefaultTableModel modClientesTop;
    private DefaultTableModel modClientesRevisao;
    private DefaultTableModel modMarcasMotos;
    private DefaultTableModel modModelosMotos;

    // Aba 4: Operacional e Cancelamentos
    private final JPanel abaOperacional;
    private JLabel lblTempoMedio;
    private JLabel lblQtdCancelamentos;
    private JLabel lblValorCancelado;
    private DefaultTableModel modOSAbertasTempo;
    private DefaultTableModel modCancelamentos;

    // Aba 5: Faturamento e Movimento
    private final JPanel abaMovimento;
    private PainelGraficoBarras graficoMeses;
    private DefaultTableModel modCrescimentoMensal;
    private JLabel lblPicoMovimento;
    private PainelGraficoBarras graficoDiaSemana;
    private PainelGraficoBarras graficoHorarios;

    public RelatoriosExtrasPanel() {
        abaPecasServicos = criarAbaPecasServicos();
        abaClientesMotos = criarAbaClientesMotos();
        abaOperacional = criarAbaOperacional();
        abaMovimento = criarAbaMovimento();

        Tema.estilizar(abaPecasServicos);
        Tema.estilizar(abaClientesMotos);
        Tema.estilizar(abaOperacional);
        Tema.estilizar(abaMovimento);
    }

    public void adicionarAbas(JTabbedPane abas) {
        abas.addTab("Peças e Serviços", abaPecasServicos);
        abas.addTab("Clientes e Motos", abaClientesMotos);
        abas.addTab("Operacional e Cancelamentos", abaOperacional);
        abas.addTab("Faturamento e Movimento", abaMovimento);
    }

    // =========================================================================
    // CRIACAO DAS ABAS
    // =========================================================================

    private JPanel criarAbaPecasServicos() {
        JPanel raiz = criarContainerAba();
        raiz.setLayout(new BorderLayout(0, 12));

        painelComparativo = new PainelPecasVsMaoObra();
        painelComparativo.setPreferredSize(new Dimension(0, 112));
        raiz.add(painelComparativo, BorderLayout.NORTH);

        JPanel tabelas = new JPanel(new GridLayout(1, 2, 12, 0));

        modPecasUsadas = criarModeloTabela("Peça", "Qtd Usada", "OS", "Faturado");
        JPanel pEsq = new JPanel(new BorderLayout());
        pEsq.setBorder(BorderFactory.createTitledBorder("Peças Mais Usadas"));
        pEsq.add(new JScrollPane(new JTable(modPecasUsadas)), BorderLayout.CENTER);

        modServicosRealizados = criarModeloTabela("Serviço Realizado", "Qtd", "Faturado");
        JPanel pDir = new JPanel(new BorderLayout());
        pDir.setBorder(BorderFactory.createTitledBorder("Serviços Mais Realizados"));
        pDir.add(new JScrollPane(new JTable(modServicosRealizados)), BorderLayout.CENTER);

        tabelas.add(pEsq);
        tabelas.add(pDir);
        raiz.add(tabelas, BorderLayout.CENTER);
        return raiz;
    }

    private JPanel criarAbaClientesMotos() {
        JPanel raiz = criarContainerAba();
        raiz.setLayout(new GridLayout(2, 2, 12, 12));

        modClientesTop = criarModeloTabela("Cliente", "Telefone", "OS", "Total Gasto");
        JPanel p1 = new JPanel(new BorderLayout());
        p1.setBorder(BorderFactory.createTitledBorder("Clientes que Mais Gastam"));
        p1.add(new JScrollPane(new JTable(modClientesTop)), BorderLayout.CENTER);

        modClientesRevisao = criarModeloTabela("Cliente", "Telefone", "Última Visita", "Sem Retorno");
        JPanel p2 = new JPanel(new BorderLayout());
        p2.setBorder(BorderFactory.createTitledBorder("Clientes para Chamar para Revisão"));
        p2.add(new JScrollPane(new JTable(modClientesRevisao)), BorderLayout.CENTER);

        modMarcasMotos = criarModeloTabela("Marca", "Atendimentos", "Faturado");
        JPanel p3 = new JPanel(new BorderLayout());
        p3.setBorder(BorderFactory.createTitledBorder("Marcas Mais Atendidas"));
        p3.add(new JScrollPane(new JTable(modMarcasMotos)), BorderLayout.CENTER);

        modModelosMotos = criarModeloTabela("Modelo", "Marca", "Atendimentos", "Faturado");
        JPanel p4 = new JPanel(new BorderLayout());
        p4.setBorder(BorderFactory.createTitledBorder("Motos / Modelos Mais Atendidos"));
        p4.add(new JScrollPane(new JTable(modModelosMotos)), BorderLayout.CENTER);

        raiz.add(p1);
        raiz.add(p2);
        raiz.add(p3);
        raiz.add(p4);
        return raiz;
    }

    private JPanel criarAbaOperacional() {
        JPanel raiz = criarContainerAba();
        raiz.setLayout(new BorderLayout(0, 12));

        JPanel topo = new JPanel(new GridLayout(1, 3, 12, 0));
        lblTempoMedio = new JLabel("-");
        lblQtdCancelamentos = new JLabel("0");
        lblValorCancelado = new JLabel("R$ 0,00");

        topo.add(criarMiniCard("TEMPO MÉDIO DE ATENDIMENTO", lblTempoMedio, "Da entrada até a finalização", COR_VERDE));
        topo.add(criarMiniCard("OS CANCELADAS (QUANTIDADE)", lblQtdCancelamentos, "Ordens canceladas no histórico", new Color(234, 179, 8)));
        topo.add(criarMiniCard("VALOR PERDIDO EM CANCELAMENTOS", lblValorCancelado, "Soma das OS canceladas", IconHelper.COR_VERMELHO));

        raiz.add(topo, BorderLayout.NORTH);

        JPanel tabelas = new JPanel(new GridLayout(1, 2, 12, 0));

        modOSAbertasTempo = criarModeloTabela("OS #", "Placa / Modelo", "Cliente", "Entrada", "Em Aberto");
        JPanel pEsq = new JPanel(new BorderLayout());
        pEsq.setBorder(BorderFactory.createTitledBorder("OS Abertas há Mais Tempo"));
        pEsq.add(new JScrollPane(new JTable(modOSAbertasTempo)), BorderLayout.CENTER);

        modCancelamentos = criarModeloTabela("OS #", "Placa / Modelo", "Cliente", "Data", "Valor Perdido");
        JPanel pDir = new JPanel(new BorderLayout());
        pDir.setBorder(BorderFactory.createTitledBorder("Cancelamentos Registrados"));
        pDir.add(new JScrollPane(new JTable(modCancelamentos)), BorderLayout.CENTER);

        tabelas.add(pEsq);
        tabelas.add(pDir);
        raiz.add(tabelas, BorderLayout.CENTER);
        return raiz;
    }

    private JPanel criarAbaMovimento() {
        JPanel raiz = criarContainerAba();
        raiz.setLayout(new GridLayout(1, 2, 12, 0));

        // Esquerda: Comparativo mensal + tabela de crescimento
        JPanel pEsq = new JPanel(new BorderLayout(0, 10));
        pEsq.setBorder(BorderFactory.createTitledBorder("Comparativo entre Meses — Crescimento do Faturamento"));

        graficoMeses = new PainelGraficoBarras("FATURAMENTO MENSAL (ÚLTIMOS 6 MESES)", IconHelper.COR_VERMELHO, true);
        graficoMeses.setPreferredSize(new Dimension(0, 185));
        pEsq.add(graficoMeses, BorderLayout.NORTH);

        modCrescimentoMensal = criarModeloTabela("Mês / Ano", "OS Fin.", "Faturado", "Crescimento");
        pEsq.add(new JScrollPane(new JTable(modCrescimentoMensal)), BorderLayout.CENTER);

        // Direita: Dia da semana e horario de maior movimento
        JPanel pDir = new JPanel(new BorderLayout(0, 8));
        pDir.setBorder(BorderFactory.createTitledBorder("Dia da Semana e Horário de Maior Movimento"));

        lblPicoMovimento = new JLabel("Pico de movimento: -");
        lblPicoMovimento.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPicoMovimento.setForeground(new Color(230, 234, 240));
        pDir.add(lblPicoMovimento, BorderLayout.NORTH);

        JPanel graficosMov = new JPanel(new GridLayout(2, 1, 0, 10));
        graficoDiaSemana = new PainelGraficoBarras("ENTRADAS POR DIA DA SEMANA", COR_PECAS, false);
        graficoHorarios = new PainelGraficoBarras("ENTRADAS POR FAIXA DE HORÁRIO", COR_MAO_OBRA, false);
        graficosMov.add(graficoDiaSemana);
        graficosMov.add(graficoHorarios);

        pDir.add(graficosMov, BorderLayout.CENTER);

        raiz.add(pEsq);
        raiz.add(pDir);
        return raiz;
    }

    // =========================================================================
    // ATUALIZACAO DOS DADOS COM BASE NO BANCO
    // =========================================================================

    public void atualizar(List<OrdemServico> listaOS, List<Cliente> listaClientes, List<Moto> listaMotos) {
        if (listaOS == null) listaOS = Collections.emptyList();
        if (listaClientes == null) listaClientes = Collections.emptyList();

        atualizarPecasEServicos(listaOS);
        atualizarClientesEMotos(listaOS, listaClientes);
        atualizarOperacionalECancelamentos(listaOS);
        atualizarMovimentoECrescimento(listaOS);
    }

    private void atualizarPecasEServicos(List<OrdemServico> listaOS) {
        double totalPecas = 0.0;
        double totalMaoObra = 0.0;

        Map<String, AcumuladorItem> mapPecas = new HashMap<>();
        Map<String, AcumuladorItem> mapServicos = new HashMap<>();

        for (OrdemServico os : listaOS) {
            if (!"FINALIZADA".equalsIgnoreCase(os.getStatus())) {
                continue;
            }
            double somaMaoLancadaOS = 0.0;
            Set<String> pecasNaOS = new HashSet<>();

            if (os.getItens() != null) {
                for (ItemOS item : os.getItens()) {
                    String desc = item.getDescricao() != null ? item.getDescricao().trim() : "Sem descrição";
                    if ("MAO_DE_OBRA".equalsIgnoreCase(item.getTipo())) {
                        somaMaoLancadaOS += item.getSubtotal();
                        AcumuladorItem ac = mapServicos.computeIfAbsent(desc, k -> new AcumuladorItem(desc));
                        ac.qtd += item.getQuantidade();
                        ac.total += item.getSubtotal();
                        ac.qtdOS++;
                    } else {
                        totalPecas += item.getSubtotal();
                        AcumuladorItem ac = mapPecas.computeIfAbsent(desc, k -> new AcumuladorItem(desc));
                        ac.qtd += item.getQuantidade();
                        ac.total += item.getSubtotal();
                        if (pecasNaOS.add(desc.toLowerCase())) {
                            ac.qtdOS++;
                        }
                    }
                }
            }

            if (somaMaoLancadaOS > 0) {
                totalMaoObra += somaMaoLancadaOS;
            } else if (os.getValorMaoObra() > 0) {
                totalMaoObra += os.getValorMaoObra();
                AcumuladorItem ac = mapServicos.computeIfAbsent("Mão de Obra Direta", k -> new AcumuladorItem("Mão de Obra Direta"));
                ac.qtd += 1;
                ac.total += os.getValorMaoObra();
                ac.qtdOS++;
            }
        }

        painelComparativo.atualizar(totalPecas, totalMaoObra);

        modPecasUsadas.setRowCount(0);
        List<AcumuladorItem> pecasOrd = new ArrayList<>(mapPecas.values());
        pecasOrd.sort((a, b) -> Integer.compare(b.qtd, a.qtd));
        for (AcumuladorItem ac : pecasOrd) {
            modPecasUsadas.addRow(new Object[]{ac.nome, ac.qtd, ac.qtdOS, MOEDA.format(ac.total)});
        }

        modServicosRealizados.setRowCount(0);
        List<AcumuladorItem> servOrd = new ArrayList<>(mapServicos.values());
        servOrd.sort((a, b) -> Integer.compare(b.qtd, a.qtd));
        for (AcumuladorItem ac : servOrd) {
            modServicosRealizados.addRow(new Object[]{ac.nome, ac.qtd, MOEDA.format(ac.total)});
        }
    }

    private void atualizarClientesEMotos(List<OrdemServico> listaOS, List<Cliente> listaClientes) {
        Map<Integer, AcumuladorCliente> gastoPorCliente = new HashMap<>();
        Map<Integer, LocalDateTime> ultimaVisitaCliente = new HashMap<>();
        Map<String, AcumuladorMoto> mapMarcas = new HashMap<>();
        Map<String, AcumuladorMoto> mapModelos = new HashMap<>();

        for (Cliente c : listaClientes) {
            gastoPorCliente.put(c.getId(), new AcumuladorCliente(c.getNome(), c.getTelefone()));
        }

        for (OrdemServico os : listaOS) {
            if ("CANCELADA".equalsIgnoreCase(os.getStatus()) || os.getMoto() == null) {
                continue;
            }
            Moto moto = os.getMoto();
            Cliente cli = moto.getCliente();
            boolean finalizada = "FINALIZADA".equalsIgnoreCase(os.getStatus());

            if (cli != null) {
                AcumuladorCliente acC = gastoPorCliente.computeIfAbsent(
                        cli.getId(), k -> new AcumuladorCliente(cli.getNome(), cli.getTelefone()));
                if (finalizada) {
                    acC.qtdOS++;
                    acC.total += os.getValorTotal();
                }

                LocalDateTime dtRef = os.getDataSaida() != null ? os.getDataSaida() : os.getDataEntrada();
                if (dtRef != null) {
                    LocalDateTime atual = ultimaVisitaCliente.get(cli.getId());
                    if (atual == null || dtRef.isAfter(atual)) {
                        ultimaVisitaCliente.put(cli.getId(), dtRef);
                    }
                }
            }

            String marca = moto.getMarca() != null ? moto.getMarca().trim() : "Outra";
            AcumuladorMoto acMarca = mapMarcas.computeIfAbsent(marca.toUpperCase(), k -> new AcumuladorMoto(marca, ""));
            acMarca.qtd++;
            if (finalizada) acMarca.total += os.getValorTotal();

            String modelo = moto.getModelo() != null ? moto.getModelo().trim() : "Desconhecido";
            String chaveModelo = (marca + "|" + modelo).toUpperCase();
            AcumuladorMoto acMod = mapModelos.computeIfAbsent(chaveModelo, k -> new AcumuladorMoto(marca, modelo));
            acMod.qtd++;
            if (finalizada) acMod.total += os.getValorTotal();
        }

        // 1. Clientes que mais gastam
        modClientesTop.setRowCount(0);
        List<AcumuladorCliente> topClientes = new ArrayList<>(gastoPorCliente.values());
        topClientes.sort((a, b) -> Double.compare(b.total, a.total));
        for (AcumuladorCliente ac : topClientes) {
            if (ac.qtdOS > 0 || ac.total > 0) {
                modClientesTop.addRow(new Object[]{ac.nome, ac.telefone, ac.qtdOS, MOEDA.format(ac.total)});
            }
        }

        // 2. Clientes para revisao (ordenado de quem nao volta ha mais tempo / nunca voltou)
        modClientesRevisao.setRowCount(0);
        LocalDateTime agora = LocalDateTime.now();
        List<ClienteRevisao> listaRev = new ArrayList<>();
        for (Map.Entry<Integer, AcumuladorCliente> entry : gastoPorCliente.entrySet()) {
            LocalDateTime ult = ultimaVisitaCliente.get(entry.getKey());
            long dias = ult != null ? Math.max(0, ChronoUnit.DAYS.between(ult, agora)) : Long.MAX_VALUE;
            listaRev.add(new ClienteRevisao(entry.getValue().nome, entry.getValue().telefone, ult, dias));
        }
        listaRev.sort((a, b) -> Long.compare(b.diasSemVoltar, a.diasSemVoltar));

        for (ClienteRevisao cr : listaRev) {
            String ultStr = cr.ultimaVisita != null ? cr.ultimaVisita.format(DATA_CURTA) : "Sem OS";
            String statusRev;
            if (cr.ultimaVisita == null) {
                statusRev = "Nunca fez OS (chamar)";
            } else if (cr.diasSemVoltar >= 60) {
                long meses = Math.max(2, cr.diasSemVoltar / 30);
                statusRev = meses + " meses (chamar p/ revisão)";
            } else if (cr.diasSemVoltar >= 30) {
                statusRev = "1 mês atrás";
            } else {
                statusRev = "Recente (" + cr.diasSemVoltar + "d)";
            }
            modClientesRevisao.addRow(new Object[]{cr.nome, cr.telefone, ultStr, statusRev});
        }

        // 3. Marcas mais atendidas
        modMarcasMotos.setRowCount(0);
        List<AcumuladorMoto> marcasOrd = new ArrayList<>(mapMarcas.values());
        marcasOrd.sort((a, b) -> Integer.compare(b.qtd, a.qtd));
        for (AcumuladorMoto m : marcasOrd) {
            modMarcasMotos.addRow(new Object[]{m.marca, m.qtd, MOEDA.format(m.total)});
        }

        // 4. Modelos mais atendidos
        modModelosMotos.setRowCount(0);
        List<AcumuladorMoto> modelosOrd = new ArrayList<>(mapModelos.values());
        modelosOrd.sort((a, b) -> Integer.compare(b.qtd, a.qtd));
        for (AcumuladorMoto m : modelosOrd) {
            modModelosMotos.addRow(new Object[]{m.modelo, m.marca, m.qtd, MOEDA.format(m.total)});
        }
    }

    private void atualizarOperacionalECancelamentos(List<OrdemServico> listaOS) {
        long somaMinutosAtendimento = 0;
        int qtdComTempo = 0;
        int qtdCanceladas = 0;
        double valorPerdido = 0.0;

        List<OrdemServico> abertas = new ArrayList<>();
        List<OrdemServico> canceladas = new ArrayList<>();

        for (OrdemServico os : listaOS) {
            if ("FINALIZADA".equalsIgnoreCase(os.getStatus())) {
                if (os.getDataEntrada() != null && os.getDataSaida() != null
                        && !os.getDataSaida().isBefore(os.getDataEntrada())) {
                    somaMinutosAtendimento += Duration.between(os.getDataEntrada(), os.getDataSaida()).toMinutes();
                    qtdComTempo++;
                }
            } else if ("ABERTA".equalsIgnoreCase(os.getStatus())) {
                abertas.add(os);
            } else if ("CANCELADA".equalsIgnoreCase(os.getStatus())) {
                canceladas.add(os);
                qtdCanceladas++;
                valorPerdido += os.getValorTotal();
            }
        }

        if (qtdComTempo > 0) {
            long mediaMin = somaMinutosAtendimento / qtdComTempo;
            lblTempoMedio.setText(formatarDuracao(mediaMin));
        } else {
            lblTempoMedio.setText("Sem dados");
        }

        lblQtdCancelamentos.setText(String.valueOf(qtdCanceladas));
        lblValorCancelado.setText(MOEDA.format(valorPerdido));

        // OS abertas ha mais tempo (da mais antiga para a mais nova)
        abertas.sort(Comparator.comparing(OrdemServico::getDataEntrada, Comparator.nullsLast(Comparator.naturalOrder())));
        modOSAbertasTempo.setRowCount(0);
        LocalDateTime agora = LocalDateTime.now();
        for (OrdemServico os : abertas) {
            long mins = os.getDataEntrada() != null ? Math.max(0, Duration.between(os.getDataEntrada(), agora).toMinutes()) : 0;
            String motoStr = os.getMoto() != null ? os.getMoto().getPlaca() + " (" + os.getMoto().getModelo() + ")" : "-";
            String cliStr = (os.getMoto() != null && os.getMoto().getCliente() != null) ? os.getMoto().getCliente().getNome() : "-";
            modOSAbertasTempo.addRow(new Object[]{
                os.getId(), motoStr, cliStr, os.getDataEntradaFormatada(), formatarDuracao(mins)
            });
        }

        // Cancelamentos
        modCancelamentos.setRowCount(0);
        for (OrdemServico os : canceladas) {
            String motoStr = os.getMoto() != null ? os.getMoto().getPlaca() + " (" + os.getMoto().getModelo() + ")" : "-";
            String cliStr = (os.getMoto() != null && os.getMoto().getCliente() != null) ? os.getMoto().getCliente().getNome() : "-";
            String dataStr = os.getDataSaida() != null ? os.getDataSaida().format(DATA_CURTA) : os.getDataEntradaFormatada();
            modCancelamentos.addRow(new Object[]{
                os.getId(), motoStr, cliStr, dataStr, MOEDA.format(os.getValorTotal())
            });
        }
    }

    private void atualizarMovimentoECrescimento(List<OrdemServico> listaOS) {
        // 1. Comparativo dos ultimos 6 meses
        YearMonth mesAtual = YearMonth.now();
        YearMonth[] meses = new YearMonth[6];
        for (int i = 0; i < 6; i++) {
            meses[i] = mesAtual.minusMonths(5 - i);
        }

        String[] rotulosMeses = new String[6];
        double[] valoresMeses = new double[6];
        int[] qtdOSMeses = new int[6];
        DateTimeFormatter fmtMes = DateTimeFormatter.ofPattern("MM/yyyy");

        for (int i = 0; i < 6; i++) {
            rotulosMeses[i] = meses[i].format(fmtMes);
        }

        // 2. Dia da semana (Seg..Dom) e Faixa de horario (08h-10h .. 18h+)
        String[] rotDias = {"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
        String[] nomesDiasCompletos = {"Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"};
        double[] qtdDias = new double[7];

        String[] rotHoras = {"08h-10h", "10h-12h", "12h-14h", "14h-16h", "16h-18h", "18h+"};
        double[] qtdHoras = new double[6];

        for (OrdemServico os : listaOS) {
            if ("FINALIZADA".equalsIgnoreCase(os.getStatus())) {
                LocalDateTime dt = os.getDataSaida() != null ? os.getDataSaida() : os.getDataEntrada();
                if (dt != null) {
                    YearMonth ym = YearMonth.from(dt);
                    for (int i = 0; i < 6; i++) {
                        if (meses[i].equals(ym)) {
                            valoresMeses[i] += os.getValorTotal();
                            qtdOSMeses[i]++;
                            break;
                        }
                    }
                }
            }

            if (!"CANCELADA".equalsIgnoreCase(os.getStatus()) && os.getDataEntrada() != null) {
                LocalDateTime ent = os.getDataEntrada();
                int diaIdx = ent.getDayOfWeek().getValue() - 1;
                if (diaIdx >= 0 && diaIdx < 7) {
                    qtdDias[diaIdx]++;
                }

                int h = ent.getHour();
                int horaIdx;
                if (h <= 9) horaIdx = 0;
                else if (h <= 11) horaIdx = 1;
                else if (h <= 13) horaIdx = 2;
                else if (h <= 15) horaIdx = 3;
                else if (h <= 17) horaIdx = 4;
                else horaIdx = 5;
                qtdHoras[horaIdx]++;
            }
        }

        graficoMeses.atualizar(rotulosMeses, valoresMeses);

        modCrescimentoMensal.setRowCount(0);
        for (int i = 5; i >= 0; i--) {
            String crescStr;
            if (i == 0 || valoresMeses[i - 1] <= 0) {
                crescStr = valoresMeses[i] > 0 ? "Base / Novo" : "-";
            } else {
                double pct = ((valoresMeses[i] - valoresMeses[i - 1]) / valoresMeses[i - 1]) * 100.0;
                crescStr = String.format("%+.1f%%", pct);
            }
            modCrescimentoMensal.addRow(new Object[]{
                rotulosMeses[i], qtdOSMeses[i], MOEDA.format(valoresMeses[i]), crescStr
            });
        }

        graficoDiaSemana.atualizar(rotDias, qtdDias);
        graficoHorarios.atualizar(rotHoras, qtdHoras);

        int idxMelhorDia = indiceMaior(qtdDias);
        int idxMelhorHora = indiceMaior(qtdHoras);
        String diaPico = idxMelhorDia >= 0 && qtdDias[idxMelhorDia] > 0 ? nomesDiasCompletos[idxMelhorDia] : "Sem dados";
        String horaPico = idxMelhorHora >= 0 && qtdHoras[idxMelhorHora] > 0 ? rotHoras[idxMelhorHora] : "Sem dados";
        lblPicoMovimento.setText("Dia de maior movimento: " + diaPico + "   •   Horário de pico: " + horaPico);
    }

    // =========================================================================
    // AUXILIARES VISUAIS
    // =========================================================================

    private JPanel criarContainerAba() {
        JPanel p = new JPanel() {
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
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));
        return p;
    }

    private DefaultTableModel criarModeloTabela(Object... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel criarMiniCard(String titulo, JLabel lblValor, String subtitulo, Color corDestaque) {
        JPanel card = new JPanel(new BorderLayout(0, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(16, 18, 22, 232));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDA_RETA);
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(corDestaque);
                g2.fillRect(0, 0, 4, getHeight());
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 14, 10, 12));

        JLabel lblT = new JLabel(titulo);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblT.setForeground(TEXTO_SUAVE);
        card.add(lblT, BorderLayout.NORTH);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblValor.setForeground(Color.WHITE);
        card.add(lblValor, BorderLayout.CENTER);

        JLabel lblS = new JLabel(subtitulo);
        lblS.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblS.setForeground(new Color(135, 142, 152));
        card.add(lblS, BorderLayout.SOUTH);
        return card;
    }

    private static String formatarDuracao(long minutosTotais) {
        long dias = minutosTotais / (60 * 24);
        long horas = (minutosTotais % (60 * 24)) / 60;
        long mins = minutosTotais % 60;
        if (dias > 0) return dias + "d " + horas + "h";
        if (horas > 0) return horas + "h " + mins + "min";
        return mins + " min";
    }

    private static int indiceMaior(double[] arr) {
        int best = -1;
        double max = -1;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
                best = i;
            }
        }
        return best;
    }

    // Painel grafico de comparacao horizontal: Pecas vs Mao de Obra
    private static class PainelPecasVsMaoObra extends JPanel {
        private double valorPecas = 0.0;
        private double valorMaoObra = 0.0;

        PainelPecasVsMaoObra() {
            setOpaque(false);
        }

        void atualizar(double valorPecas, double valorMaoObra) {
            this.valorPecas = valorPecas;
            this.valorMaoObra = valorMaoObra;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(15, 17, 21, 232));
            g2.fillRect(0, 0, w, h);
            g2.setColor(BORDA_RETA);
            g2.drawRect(0, 0, w - 1, h - 1);
            g2.setColor(IconHelper.COR_VERMELHO);
            g2.fillRect(0, 0, 4, h);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            g2.drawString("PEÇAS CONTRA MÃO DE OBRA — ORIGEM DO FATURAMENTO", 16, 22);

            double total = valorPecas + valorMaoObra;
            double pctPecas = total > 0 ? (valorPecas / total) * 100.0 : 50.0;
            double pctMao = total > 0 ? (valorMaoObra / total) * 100.0 : 50.0;

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(COR_PECAS);
            g2.drawString("PEÇAS: " + MOEDA.format(valorPecas) + String.format(" (%.1f%%)", total > 0 ? pctPecas : 0.0), 16, 48);

            String txtMao = "MÃO DE OBRA: " + MOEDA.format(valorMaoObra) + String.format(" (%.1f%%)", total > 0 ? pctMao : 0.0);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(COR_MAO_OBRA);
            g2.drawString(txtMao, w - fm.stringWidth(txtMao) - 16, 48);

            int barX = 16;
            int barY = 62;
            int barW = Math.max(40, w - 32);
            int barH = 26;

            g2.setColor(new Color(32, 35, 42));
            g2.fillRect(barX, barY, barW, barH);

            if (total > 0) {
                int wPecas = (int) Math.round((valorPecas / total) * barW);
                int wMao = barW - wPecas;
                if (wPecas > 0) {
                    g2.setColor(COR_PECAS);
                    g2.fillRect(barX, barY, wPecas, barH);
                }
                if (wMao > 0) {
                    g2.setColor(COR_MAO_OBRA);
                    g2.fillRect(barX + wPecas, barY, wMao, barH);
                }
            }
            g2.setColor(BORDA_RETA);
            g2.drawRect(barX, barY, barW, barH);
            g2.dispose();
        }
    }

    // Grafico de barras retas reutilizavel para meses, dias da semana e horarios
    private static class PainelGraficoBarras extends JPanel {
        private final String titulo;
        private final Color corPadrao;
        private final boolean formatoMoeda;
        private String[] rotulos = new String[0];
        private double[] valores = new double[0];

        PainelGraficoBarras(String titulo, Color corPadrao, boolean formatoMoeda) {
            this.titulo = titulo;
            this.corPadrao = corPadrao;
            this.formatoMoeda = formatoMoeda;
            setOpaque(false);
        }

        void atualizar(String[] rotulos, double[] valores) {
            this.rotulos = rotulos;
            this.valores = valores;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(14, 16, 20, 232));
            g2.fillRect(0, 0, w, h);
            g2.setColor(BORDA_RETA);
            g2.drawRect(0, 0, w - 1, h - 1);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(TEXTO_SUAVE);
            g2.drawString(titulo, 12, 20);

            if (valores.length == 0) {
                g2.dispose();
                return;
            }

            int padL = 14;
            int padR = 14;
            int padT = 38;
            int padB = 24;
            int areaW = Math.max(40, w - padL - padR);
            int areaH = Math.max(30, h - padT - padB);

            double max = 1.0;
            int idxPico = -1;
            for (int i = 0; i < valores.length; i++) {
                if (valores[i] > max) {
                    max = valores[i];
                    idxPico = i;
                }
            }

            g2.setColor(new Color(34, 37, 44));
            for (int i = 0; i <= 2; i++) {
                int y = padT + (areaH * i / 2);
                g2.drawLine(padL, y, padL + areaW, y);
            }

            int n = valores.length;
            int slot = areaW / n;
            int barW = Math.max(12, Math.min(36, (int) (slot * 0.55)));
            Font fRot = new Font("Segoe UI", Font.PLAIN, 10);
            Font fVal = new Font("Segoe UI", Font.BOLD, 10);

            for (int i = 0; i < n; i++) {
                double v = valores[i];
                int barH = (int) Math.round((v / max) * (areaH - 10));
                if (v > 0 && barH < 3) barH = 3;

                int x = padL + i * slot + (slot - barW) / 2;
                int yBase = padT + areaH;
                int y = yBase - barH;

                if (barH > 0) {
                    g2.setColor(!formatoMoeda && i == idxPico ? IconHelper.COR_VERMELHO : corPadrao);
                    g2.fillRect(x, y, barW, barH);
                }

                if (v > 0) {
                    String txt = formatoMoeda
                            ? (v >= 1000 ? String.format("R$%.1fk", v / 1000.0) : String.format("R$%.0f", v))
                            : String.format("%.0f", v);
                    g2.setFont(fVal);
                    g2.setColor(Color.WHITE);
                    FontMetrics fmV = g2.getFontMetrics();
                    g2.drawString(txt, x + (barW - fmV.stringWidth(txt)) / 2, Math.max(padT - 2, y - 4));
                }

                g2.setFont(fRot);
                g2.setColor(TEXTO_SUAVE);
                FontMetrics fmR = g2.getFontMetrics();
                String rot = rotulos[i];
                g2.drawString(rot, x + (barW - fmR.stringWidth(rot)) / 2, yBase + 15);
            }

            g2.dispose();
        }
    }

    // Estruturas auxiliares de agregacao
    private static class AcumuladorItem {
        final String nome;
        int qtd = 0;
        int qtdOS = 0;
        double total = 0.0;

        AcumuladorItem(String nome) {
            this.nome = nome;
        }
    }

    private static class AcumuladorCliente {
        final String nome;
        final String telefone;
        int qtdOS = 0;
        double total = 0.0;

        AcumuladorCliente(String nome, String telefone) {
            this.nome = nome;
            this.telefone = telefone;
        }
    }

    private static class ClienteRevisao {
        final String nome;
        final String telefone;
        final LocalDateTime ultimaVisita;
        final long diasSemVoltar;

        ClienteRevisao(String nome, String telefone, LocalDateTime ultimaVisita, long diasSemVoltar) {
            this.nome = nome;
            this.telefone = telefone;
            this.ultimaVisita = ultimaVisita;
            this.diasSemVoltar = diasSemVoltar;
        }
    }

    private static class AcumuladorMoto {
        final String marca;
        final String modelo;
        int qtd = 0;
        double total = 0.0;

        AcumuladorMoto(String marca, String modelo) {
            this.marca = marca;
            this.modelo = modelo;
        }
    }
}
