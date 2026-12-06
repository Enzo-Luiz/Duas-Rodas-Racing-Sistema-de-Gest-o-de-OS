package br.com.oficina.view;

import br.com.oficina.controller.UsuarioController;
import br.com.oficina.model.Usuario;
import br.com.oficina.util.IconHelper;
import br.com.oficina.util.RegraNegocioException;
import br.com.oficina.util.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * Tela de Login - Duas Rodas Racing (layout dividido: oficina a esquerda,
 * painel cinza a direita).
 */
public class LoginView extends JFrame {

    private static final int LARGURA_CAMPO = 340;
    private static final Color COR_PLANO_CINZA = new Color(44, 47, 54);

    private JTextField txtLogin;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JButton btnFechar;

    private int mouseX, mouseY;
    private final UsuarioController usuarioController = new UsuarioController();

    public LoginView() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Duas Rodas Racing - Acesso ao Sistema");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(840, 520);
        setLocationRelativeTo(null);
        setUndecorated(true); // sem barra do Windows: bordas retas

        // Permite arrastar a janela clicando e puxando pelo fundo
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - mouseX, e.getYOnScreen() - mouseY);
            }
        });

        JPanel painelRaiz = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(COR_PLANO_CINZA);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        painelRaiz.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, new Color(68, 72, 80)));

        // ==========================================
        // LADO ESQUERDO: imagem da oficina + BEM-VINDO + LOGO
        // ==========================================
        JPanel painelEsquerda = new PainelFundoLogin();
        painelEsquerda.setPreferredSize(new Dimension(340, 520));
        painelEsquerda.setLayout(new BoxLayout(painelEsquerda, BoxLayout.Y_AXIS));
        painelEsquerda.setBorder(new EmptyBorder(36, 26, 34, 26));

        painelEsquerda.add(Box.createVerticalGlue());

        JLabel lblBemVindo = new JLabel("BEM-VINDO", SwingConstants.CENTER);
        lblBemVindo.setFont(IconHelper.fonteRacingPara("BEM-VINDO", 36));
        lblBemVindo.setForeground(IconHelper.COR_VERMELHO);
        lblBemVindo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelEsquerda.add(lblBemVindo);

        painelEsquerda.add(Box.createVerticalStrut(10));

        JLabel lblSubtitulo1 = new JLabel("Digite Usuário e Senha", SwingConstants.CENTER);
        lblSubtitulo1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSubtitulo1.setForeground(new Color(236, 238, 242));
        lblSubtitulo1.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelEsquerda.add(lblSubtitulo1);

        JLabel lblSubtitulo2 = new JLabel("para entrar no Sistema", SwingConstants.CENTER);
        lblSubtitulo2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSubtitulo2.setForeground(new Color(236, 238, 242));
        lblSubtitulo2.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelEsquerda.add(lblSubtitulo2);

        painelEsquerda.add(Box.createVerticalStrut(36));

        Icon logo = IconHelper.carregarLogo(240);
        JLabel lblLogo;
        if (logo != null) {
            lblLogo = new JLabel(logo);
        } else {
            lblLogo = new JLabel("DUAS RODAS RACING", SwingConstants.CENTER);
            lblLogo.setFont(new Font("Arial Black", Font.BOLD, 20));
            lblLogo.setForeground(Color.WHITE);
        }
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelEsquerda.add(lblLogo);

        painelEsquerda.add(Box.createVerticalGlue());
        painelRaiz.add(painelEsquerda, BorderLayout.WEST);

        // ==========================================
        // LADO DIREITO: plano cinza com X, campos e botao ENTRAR
        // ==========================================
        JPanel painelDireita = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(COR_PLANO_CINZA);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // filete vermelho racing na base
                g2.setColor(IconHelper.COR_VERMELHO);
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2.dispose();
            }
        };
        painelDireita.setOpaque(false);

        // Topo direito: botao fechar "X"
        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setOpaque(false);
        painelTopo.setBorder(new EmptyBorder(12, 16, 0, 18));

        btnFechar = new JButton("✕");
        btnFechar.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnFechar.setFont(new Font("Segoe UI Symbol", Font.BOLD, 18));
        btnFechar.setForeground(new Color(195, 200, 208));
        btnFechar.setContentAreaFilled(false);
        btnFechar.setOpaque(false);
        btnFechar.setBorderPainted(false);
        btnFechar.setBorder(null);
        btnFechar.setFocusPainted(false);
        btnFechar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFechar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnFechar.setForeground(IconHelper.COR_VERMELHO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnFechar.setForeground(new Color(195, 200, 208));
            }
        });
        btnFechar.addActionListener(e -> System.exit(0));
        painelTopo.add(btnFechar, BorderLayout.EAST);
        painelDireita.add(painelTopo, BorderLayout.NORTH);

        // Centro direito: formulario alinhado como na referencia
        JPanel painelForm = new JPanel();
        painelForm.setOpaque(false);
        painelForm.setLayout(new BoxLayout(painelForm, BoxLayout.Y_AXIS));
        painelForm.setBorder(new EmptyBorder(10, 75, 26, 75));

        painelForm.add(Box.createVerticalGlue());

        JLabel lblUsuario = new JLabel("USUÁRIO");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblUsuario.setForeground(new Color(205, 210, 218));
        lblUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUsuario.setMaximumSize(new Dimension(LARGURA_CAMPO, 18));
        painelForm.add(lblUsuario);
        painelForm.add(Box.createVerticalStrut(6));

        txtLogin = new CampoComDica("Digite o nome do usuário");
        JPanel boxUsuario = criarCaixaCampo(txtLogin, IconHelper.criarIconeUsuario(20, IconHelper.COR_CINZA_MEDIO));
        txtLogin.setText("admin");
        painelForm.add(boxUsuario);

        painelForm.add(Box.createVerticalStrut(20));

        JLabel lblSenha = new JLabel("SENHA");
        lblSenha.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSenha.setForeground(new Color(205, 210, 218));
        lblSenha.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSenha.setMaximumSize(new Dimension(LARGURA_CAMPO, 18));
        painelForm.add(lblSenha);
        painelForm.add(Box.createVerticalStrut(6));

        txtSenha = new SenhaComDica("Digite a senha");
        JPanel boxSenha = criarCaixaCampo(txtSenha, IconHelper.criarIconeSenha(20, IconHelper.COR_CINZA_MEDIO));
        txtSenha.setText("admin123");
        painelForm.add(boxSenha);

        painelForm.add(Box.createVerticalStrut(32));

        btnEntrar = criarBotaoEntrar();
        btnEntrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelForm.add(btnEntrar);

        painelForm.add(Box.createVerticalStrut(10));

        JButton btnCancelar = new JButton("CANCELAR");
        btnCancelar.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnCancelar.setForeground(new Color(180, 185, 195));
        btnCancelar.setContentAreaFilled(false);
        btnCancelar.setOpaque(false);
        btnCancelar.setBorderPainted(false);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCancelar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnCancelar.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnCancelar.setForeground(new Color(180, 185, 195));
            }
        });
        btnCancelar.addActionListener(e -> System.exit(0));
        painelForm.add(btnCancelar);

        painelForm.add(Box.createVerticalGlue());
        painelDireita.add(painelForm, BorderLayout.CENTER);

        painelRaiz.add(painelDireita, BorderLayout.CENTER);
        setContentPane(painelRaiz);

        // Acoes de login
        btnEntrar.addActionListener(this::efetuarLogin);
        txtSenha.addActionListener(this::efetuarLogin);
        txtLogin.addActionListener(this::efetuarLogin);
        getRootPane().setDefaultButton(btnEntrar);
    }

    // ------------------------------------------------------------------
    // COMPONENTES
    // ------------------------------------------------------------------

    // Botao de login (mantem letras vermelhas e fonte Burn Speed)
    private JButton criarBotaoEntrar() {
        JButton b = new JButton("ENTRAR") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

                boolean hover = getModel().isRollover();
                boolean press = getModel().isPressed();

                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(getText());
                int tx = (getWidth() - tw) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - 4;

                g2.setColor(new Color(0, 0, 0, 130));
                g2.drawString(getText(), tx + 2, ty + 2);

                if (press) {
                    g2.setColor(IconHelper.COR_VERMELHO_HOVER);
                } else if (hover) {
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(IconHelper.COR_VERMELHO);
                }
                g2.drawString(getText(), tx, ty);

                if (hover || press) {
                    g2.setColor(IconHelper.COR_VERMELHO);
                    g2.fillRect(tx, getHeight() - 8, tw, 4);
                }
                g2.dispose();
            }
        };
        b.setFont(IconHelper.fonteRacingPara("ENTRAR", 38));
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setBorder(null);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(LARGURA_CAMPO, 56));
        b.setPreferredSize(new Dimension(LARGURA_CAMPO, 56));
        return b;
    }

    // Painel com icone e campo de texto (borda reta)
    private JPanel criarCaixaCampo(JTextField campo, Icon icone) {
        JPanel painel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(campo.hasFocus() ? IconHelper.COR_VERMELHO : new Color(185, 190, 196));
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        painel.setOpaque(false);
        painel.setMaximumSize(new Dimension(LARGURA_CAMPO, 44));
        painel.setPreferredSize(new Dimension(LARGURA_CAMPO, 44));
        painel.setBorder(new EmptyBorder(6, 12, 6, 12));
        painel.setAlignmentX(Component.CENTER_ALIGNMENT);

        painel.add(new JLabel(icone), BorderLayout.WEST);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(IconHelper.COR_PRETO);
        campo.setCaretColor(IconHelper.COR_VERMELHO);
        campo.setBorder(null);
        campo.setOpaque(false);
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                painel.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                painel.repaint();
            }
        });
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    // Campo com texto de dica (placeholder)
    private static class CampoComDica extends JTextField {
        private final String dica;

        CampoComDica(String dica) {
            this.dica = dica;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            desenharDica(this, g, dica, getText().isEmpty());
        }
    }

    private static class SenhaComDica extends JPasswordField {
        private final String dica;

        SenhaComDica(String dica) {
            this.dica = dica;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            desenharDica(this, g, dica, getPassword().length == 0);
        }
    }

    private static void desenharDica(JTextField campo, Graphics g, String dica, boolean vazio) {
        if (!vazio)
            return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(150, 155, 162));
        g2.setFont(campo.getFont());
        Insets in = campo.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(dica, in.left, (campo.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    // Painel esquerdo com foto da oficina escurecida e filete vermelho na divisao
    private static class PainelFundoLogin extends JPanel {
        private final BufferedImage imgFundo = IconHelper.carregarFundoLogin();
        private BufferedImage cache;
        private int cacheW = -1;
        private int cacheH = -1;

        PainelFundoLogin() {
            setOpaque(true);
            setBackground(new Color(14, 15, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(14, 15, 18));
            g2.fillRect(0, 0, w, h);

            if (imgFundo != null) {
                double sx = g2.getTransform().getScaleX();
                double sy = g2.getTransform().getScaleY();
                if (sx <= 0)
                    sx = 1;
                if (sy <= 0)
                    sy = 1;
                int pw = (int) Math.ceil(w * sx);
                int ph = (int) Math.ceil(h * sy);
                if (cache == null || cacheW != pw || cacheH != ph) {
                    double esc = Math.max((double) pw / imgFundo.getWidth(), (double) ph / imgFundo.getHeight());
                    int sw = Math.max(pw, (int) Math.ceil(imgFundo.getWidth() * esc));
                    int sh = Math.max(ph, (int) Math.ceil(imgFundo.getHeight() * esc));
                    BufferedImage grande = IconHelper.escalarHQ(imgFundo, sw, sh);
                    cache = grande.getSubimage((sw - pw) / 2, (sh - ph) / 2, pw, ph);
                    cacheW = pw;
                    cacheH = ph;
                }
                Graphics2D gi = (Graphics2D) g2.create();
                gi.scale(1.0 / sx, 1.0 / sy);
                gi.drawImage(cache, 0, 0, null);
                gi.dispose();
            }

            // camada escura para destacar BEM-VINDO e a logo
            g2.setColor(new Color(10, 11, 14, 195));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new GradientPaint(0, h * 0.45f, new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 145)));
            g2.fillRect(0, 0, w, h);

            // filete vermelho na base + divisoria direita
            g2.setColor(IconHelper.COR_VERMELHO);
            g2.fillRect(0, h - 4, w, 4);
            g2.setColor(new Color(68, 72, 80));
            g2.fillRect(w - 1, 0, 1, h);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // LOGIN
    // ------------------------------------------------------------------

    private void efetuarLogin(ActionEvent e) {
        String login = txtLogin.getText();
        String senha = new String(txtSenha.getPassword());

        try {
            Usuario usuario = usuarioController.autenticar(login, senha);
            new MenuPrincipalView(usuario).setVisible(true);
            this.dispose();

        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso de Acesso", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar com o banco de dados:\n" + ex.getMessage(),
                    "Erro de Conexao", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        Tema.instalar();
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
