package br.com.oficina.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

/**
 * Utilitario para gerenciamento visual: imagens, fontes e icones do sistema.
 */
public class IconHelper {

    // Paleta: Preto, Cinza e Vermelho (+ amarelo da logo)
    public static final Color COR_PRETO = new Color(18, 19, 22);
    public static final Color COR_CINZA_ESCURO = new Color(38, 41, 46);
    public static final Color COR_CINZA_MEDIO = new Color(85, 90, 100);
    public static final Color COR_CINZA_CLARO = new Color(238, 240, 243);
    public static final Color COR_VERMELHO = new Color(218, 37, 28);       // Vermelho Duas Rodas Racing
    public static final Color COR_VERMELHO_HOVER = new Color(175, 25, 18); // Vermelho escurecido para hover
    public static final Color COR_AMARELO = new Color(250, 214, 0);
    public static final Color COR_BRANCO = Color.WHITE;

    private static BufferedImage logoOriginal;
    private static Font fonteRacingBase;

    // ------------------------------------------------------------------
    // IMAGENS
    // ------------------------------------------------------------------

    // Carrega uma imagem dos recursos
    public static BufferedImage carregarImagem(String nomeArquivo) {
        try (InputStream is = IconHelper.class.getResourceAsStream("/images/" + nomeArquivo)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (Exception ignored) {
        }
        try {
            File f = new File("src/main/resources/images/" + nomeArquivo);
            if (f.exists()) {
                return ImageIO.read(f);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // Carrega o logotipo oficial
    public static Icon carregarLogo(int larguraDesejada) {
        if (logoOriginal == null) {
            logoOriginal = carregarImagem("logo.png");
        }
        if (logoOriginal == null) {
            System.err.println("Aviso: logo nao encontrada, usando texto de fallback.");
            return null;
        }
        int altura = (int) Math.round((double) logoOriginal.getHeight() * larguraDesejada / logoOriginal.getWidth());
        return new IconeHQ(logoOriginal, larguraDesejada, altura);
    }

    // Carrega imagem de fundo
    public static BufferedImage carregarFundoLogin() {
        return carregarImagem("fundo_login.jpg");
    }

    // Redimensionamento bicubico de imagem
    public static BufferedImage escalarHQ(BufferedImage origem, int largura, int altura) {
        largura = Math.max(1, largura);
        altura = Math.max(1, altura);
        BufferedImage atual = origem;
        int w = atual.getWidth();
        int h = atual.getHeight();
        while (w / 2 >= largura && h / 2 >= altura) {
            w = w / 2;
            h = h / 2;
            atual = passoEscala(atual, w, h);
        }
        if (w != largura || h != altura) {
            atual = passoEscala(atual, largura, altura);
        }
        return atual;
    }

    private static BufferedImage passoEscala(BufferedImage img, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    // Icone com suporte a redimensionamento em alta escala
    public static class IconeHQ implements Icon {
        private final BufferedImage origem;
        private final int largura;
        private final int altura;
        private BufferedImage cache;
        private int cacheW = -1;
        private int cacheH = -1;

        public IconeHQ(BufferedImage origem, int largura, int altura) {
            this.origem = origem;
            this.largura = largura;
            this.altura = altura;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            double sx = g2.getTransform().getScaleX();
            double sy = g2.getTransform().getScaleY();
            if (sx <= 0) sx = 1;
            if (sy <= 0) sy = 1;
            int pw = (int) Math.round(largura * sx);
            int ph = (int) Math.round(altura * sy);
            if (cache == null || cacheW != pw || cacheH != ph) {
                cache = escalarHQ(origem, pw, ph);
                cacheW = pw;
                cacheH = ph;
            }
            g2.translate(x, y);
            g2.scale(1.0 / sx, 1.0 / sy);
            g2.drawImage(cache, 0, 0, null);
            g2.dispose();
        }

        @Override public int getIconWidth() { return largura; }
        @Override public int getIconHeight() { return altura; }
    }

    // ------------------------------------------------------------------
    // FONTE RACING (Burn Speed)
    // ------------------------------------------------------------------

    // Carrega a fonte esportiva do sistema
    public static Font carregarFonteRacing(float tamanho) {
        return fonteRacingBase().deriveFont(tamanho);
    }

    // Obtem a fonte com fallback para caracteres especiais
    public static Font fonteRacingPara(String texto, float tamanho) {
        Font f = carregarFonteRacing(tamanho);
        if (f.canDisplayUpTo(texto) != -1) {
            f = new Font("Impact", Font.PLAIN, Math.round(tamanho));
        }
        return f;
    }

    private static synchronized Font fonteRacingBase() {
        if (fonteRacingBase != null) {
            return fonteRacingBase;
        }
        Font f = null;

        // 1) Arquivo na pasta de fontes (prefere o que tem "burn" no nome)
        String[] pastas = {"src/main/resources/fonts", "target/classes/fonts", "resources/fonts", "fonts"};
        for (String p : pastas) {
            if (f != null) break;
            File dir = new File(p);
            File[] arquivos = dir.isDirectory() ? dir.listFiles((d, n) -> {
                String s = n.toLowerCase();
                return s.endsWith(".ttf") || s.endsWith(".otf");
            }) : null;
            if (arquivos == null || arquivos.length == 0) continue;
            File escolhido = arquivos[0];
            for (File a : arquivos) {
                if (a.getName().toLowerCase().contains("burn")) {
                    escolhido = a;
                    break;
                }
            }
            try {
                f = Font.createFont(Font.TRUETYPE_FONT, escolhido);
            } catch (Exception ignored) {
            }
        }

        // 2) Dentro do classpath / jar
        if (f == null) {
            String[] nomes = {"BurnSpeed.ttf", "Burn Speed.ttf", "burnspeed.ttf", "BURNSPEED.ttf",
                    "BurnSpeed.otf", "Burn Speed.otf"};
            for (String n : nomes) {
                try (InputStream is = IconHelper.class.getResourceAsStream("/fonts/" + n)) {
                    if (is != null) {
                        f = Font.createFont(Font.TRUETYPE_FONT, is);
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        // 3) Instalada no sistema
        if (f == null) {
            Font sistema = new Font("Burn Speed", Font.PLAIN, 12);
            if (sistema.getFamily().equalsIgnoreCase("Burn Speed")) {
                f = sistema;
            }
        }

        // 4) Fallback de peso parecido
        if (f == null) {
            f = new Font("Impact", Font.PLAIN, 12);
        }
        fonteRacingBase = f;
        return f;
    }

    // Cor de destaque
    static Color acento(Color cor) {
        return (cor.equals(COR_PRETO) || cor.equals(COR_CINZA_CLARO)) ? COR_VERMELHO : cor;
    }

    // Icone de Usuario
    public static Icon criarIconeUsuario(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 24.0;
                // Cabeca
                g2.fill(new Ellipse2D.Double(x + 8 * s, y + 3 * s, 8 * s, 8 * s));
                // Corpo / ombros
                Arc2D ombros = new Arc2D.Double(x + 3 * s, y + 12 * s, 18 * s, 14 * s, 0, 180, Arc2D.CHORD);
                g2.fill(ombros);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Senha / Cadeado
    public static Icon criarIconeSenha(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 24.0;
                // Arco superior do cadeado
                g2.setStroke(new BasicStroke((float) (2.5 * s)));
                g2.draw(new Arc2D.Double(x + 6 * s, y + 3 * s, 12 * s, 12 * s, 0, 180, Arc2D.OPEN));

                // Corpo do cadeado
                RoundRectangle2D corpo = new RoundRectangle2D.Double(x + 4 * s, y + 9 * s, 16 * s, 12 * s, 4 * s, 4 * s);
                g2.fill(corpo);

                // Buraco da fechadura
                g2.setColor(COR_PRETO);
                g2.fill(new Ellipse2D.Double(x + 10.5 * s, y + 13 * s, 3 * s, 3 * s));
                g2.fillRect((int) (x + 11.2 * s), (int) (y + 15 * s), (int) Math.max(1, 1.8 * s), (int) (3 * s));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Clientes
    public static Icon criarIconeClientes(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 48.0;
                // Usuario principal
                g2.fill(new Ellipse2D.Double(x + 16 * s, y + 6 * s, 16 * s, 16 * s));
                g2.fill(new Arc2D.Double(x + 6 * s, y + 24 * s, 36 * s, 26 * s, 0, 180, Arc2D.CHORD));

                // Usuario secundario (sombra de fundo)
                Color corSec = new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 140);
                g2.setColor(corSec);
                g2.fill(new Ellipse2D.Double(x + 30 * s, y + 10 * s, 12 * s, 12 * s));
                g2.fill(new Arc2D.Double(x + 24 * s, y + 24 * s, 22 * s, 20 * s, 0, 180, Arc2D.CHORD));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Motocicleta
    public static Icon criarIconeMoto(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 48.0;
                float strokeW = (float) (3.5 * s);
                g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Roda traseira
                g2.draw(new Ellipse2D.Double(x + 5 * s, y + 24 * s, 14 * s, 14 * s));
                // Roda dianteira
                g2.draw(new Ellipse2D.Double(x + 29 * s, y + 24 * s, 14 * s, 14 * s));

                // Quadro da moto (chassi)
                Path2D chassi = new Path2D.Double();
                chassi.moveTo(x + 12 * s, y + 31 * s); // Eixo traseiro
                chassi.lineTo(x + 20 * s, y + 24 * s); // Centro
                chassi.lineTo(x + 28 * s, y + 18 * s); // Tanque
                chassi.lineTo(x + 36 * s, y + 31 * s); // Eixo dianteiro
                g2.draw(chassi);

                // Garfo dianteiro e guidao
                g2.drawLine((int)(x + 36 * s), (int)(y + 31 * s), (int)(x + 30 * s), (int)(y + 13 * s));
                g2.drawLine((int)(x + 28 * s), (int)(y + 13 * s), (int)(x + 34 * s), (int)(y + 11 * s));

                // Assento e tanque (destaque em vermelho se a cor for preta)
                g2.setColor(acento(cor));
                g2.fill(new RoundRectangle2D.Double(x + 16 * s, y + 18 * s, 14 * s, 5 * s, 3 * s, 3 * s));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Ordem de Servico / Ferramentas
    public static Icon criarIconeFerramentas(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 48.0;
                float strokeW = (float) (4.5 * s);
                g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Chave 1 (diagonal principal)
                g2.drawLine((int)(x + 10 * s), (int)(y + 10 * s), (int)(x + 38 * s), (int)(y + 38 * s));
                // Ponta da chave 1
                g2.draw(new Arc2D.Double(x + 6 * s, y + 6 * s, 12 * s, 12 * s, 45, 270, Arc2D.OPEN));

                // Chave 2 (diagonal secundaria)
                g2.setColor(acento(cor));
                g2.drawLine((int)(x + 38 * s), (int)(y + 10 * s), (int)(x + 10 * s), (int)(y + 38 * s));
                // Ponta da chave 2
                g2.draw(new Arc2D.Double(x + 30 * s, y + 6 * s, 12 * s, 12 * s, 225, 270, Arc2D.OPEN));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Historico
    public static Icon criarIconeHistorico(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);

                double s = size / 48.0;
                float strokeW = (float) (3.5 * s);
                g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Prancheta
                g2.draw(new RoundRectangle2D.Double(x + 10 * s, y + 8 * s, 24 * s, 32 * s, 4 * s, 4 * s));
                // Clip superior
                g2.fill(new RoundRectangle2D.Double(x + 16 * s, y + 5 * s, 12 * s, 5 * s, 2 * s, 2 * s));

                // Linhas de servico
                g2.drawLine((int)(x + 15 * s), (int)(y + 16 * s), (int)(x + 28 * s), (int)(y + 16 * s));
                g2.drawLine((int)(x + 15 * s), (int)(y + 22 * s), (int)(x + 26 * s), (int)(y + 22 * s));

                // Lupa de busca em destaque (em vermelho)
                g2.setColor(acento(cor));
                g2.draw(new Ellipse2D.Double(x + 24 * s, y + 24 * s, 12 * s, 12 * s));
                g2.drawLine((int)(x + 33 * s), (int)(y + 33 * s), (int)(x + 40 * s), (int)(y + 40 * s));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    // Icone de Relatorios (grafico de barras)
    public static Icon criarIconeRelatorio(int size, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                double s = size / 48.0;
                g2.setColor(cor);
                g2.fillRect((int)(x + 7 * s), (int)(y + 26 * s), (int)(8 * s), (int)(14 * s));
                g2.fillRect((int)(x + 20 * s), (int)(y + 18 * s), (int)(8 * s), (int)(22 * s));

                g2.setColor(acento(cor));
                g2.fillRect((int)(x + 33 * s), (int)(y + 10 * s), (int)(8 * s), (int)(30 * s));

                g2.setColor(cor);
                g2.setStroke(new BasicStroke((float) (2.5 * s)));
                g2.drawLine((int)(x + 5 * s), (int)(y + 41 * s), (int)(x + 43 * s), (int)(y + 41 * s));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }
}
