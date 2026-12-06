package br.com.oficina.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/**
 * Painel com fundo vetorial estilisado de oficina mecanica (Java 2D).
 */
public class FundoMoto extends JPanel {

    private static final Color METAL_CLARO = new Color(112, 118, 130);
    private static final Color METAL_MEDIO = new Color(62, 66, 75);
    private static final Color METAL_ESCURO = new Color(30, 32, 38);
    private static final Color BORDA_LUZ = new Color(150, 157, 170);

    private BufferedImage cache;
    private int cacheW = -1;
    private int cacheH = -1;

    public FundoMoto() {
        setOpaque(true);
        setBackground(new Color(12, 13, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        double sx = g2.getTransform().getScaleX();
        double sy = g2.getTransform().getScaleY();
        if (sx <= 0) sx = 1;
        if (sy <= 0) sy = 1;

        int w = getWidth();
        int h = getHeight();
        int pw = (int) Math.ceil(w * sx);
        int ph = (int) Math.ceil(h * sy);

        if (cache == null || cacheW != pw || cacheH != ph) {
            cache = new BufferedImage(Math.max(1, pw), Math.max(1, ph), BufferedImage.TYPE_INT_RGB);
            Graphics2D gi = cache.createGraphics();
            gi.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gi.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            gi.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            gi.scale(sx, sy);
            desenhar(gi, w, h);
            gi.dispose();
            cacheW = pw;
            cacheH = ph;
        }

        // desenha o cache 1:1 nos pixels reais da tela (sem esticar)
        g2.scale(1.0 / sx, 1.0 / sy);
        g2.drawImage(cache, 0, 0, null);
        g2.dispose();
    }

    // ------------------------------------------------------------------
    // COMPOSICAO
    // ------------------------------------------------------------------

    private void desenhar(Graphics2D g, int w, int h) {
        // base: grafite quase preto
        g.setPaint(new GradientPaint(0, 0, new Color(8, 9, 11), 0, h, new Color(21, 23, 27)));
        g.fillRect(0, 0, w, h);

        double u = Math.min(w, h);
        double passo = u / 20.0; // passo da corrente

        // disco de freio (canto superior direito)
        discoFreio(g, w - 0.04 * u, 0.06 * u + 0.10 * h, 0.40 * u);

        // cilindro de motor com aletas (canto inferior direito)
        cilindro(g, w - 0.17 * u, h + 0.04 * u, 0.30 * u, 0.62 * u, Math.toRadians(-9));

        // coroa grande (canto inferior esquerdo) + pinhao pequeno, ligados pela corrente
        double c1x = 0.05 * w + 0.05 * u;
        double c1y = h - 0.04 * u;
        int n1 = 34;
        double r1 = raioPasso(n1, passo);

        int n2 = 13;
        double r2 = raioPasso(n2, passo);
        double c2x = 0.08 * w + 0.46 * u;
        double c2y = 0.22 * h;

        Path2D trajeto = trajetoCorrente(c1x, c1y, r1, c2x, c2y, r2);
        corrente(g, trajeto, passo);
        coroa(g, c1x, c1y, n1, passo, 6);
        coroa(g, c2x, c2y, n2, passo, 3);

        // escurece e cria "vinheta" para o conteudo ficar em destaque
        g.setColor(new Color(0, 0, 0, 42));
        g.fillRect(0, 0, w, h);
        double raio = Math.max(w, h) * 0.78;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.5, h * 0.46), (float) raio,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 40), new Color(0, 0, 0, 175)}));
        g.fillRect(0, 0, w, h);

        // filete vermelho racing no rodape
        g.setColor(new Color(218, 37, 28, 200));
        g.fillRect(0, h - 3, w, 3);
    }

    private static double raioPasso(int dentes, double passo) {
        return passo / (2 * Math.sin(Math.PI / dentes));
    }

    private static Paint metal(double x0, double y0, double x1, double y1) {
        return new LinearGradientPaint(new Point2D.Double(x0, y0), new Point2D.Double(x1, y1),
                new float[]{0f, 0.45f, 1f}, new Color[]{METAL_CLARO, METAL_MEDIO, METAL_ESCURO});
    }

    private static void preencher(Graphics2D g, Shape s, double x0, double y0, double x1, double y1) {
        g.setPaint(metal(x0, y0, x1, y1));
        g.fill(s);
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(new Color(BORDA_LUZ.getRed(), BORDA_LUZ.getGreen(), BORDA_LUZ.getBlue(), 110));
        g.draw(s);
    }

    // ------------------------------------------------------------------
    // DISCO DE FREIO
    // ------------------------------------------------------------------

    private static void discoFreio(Graphics2D g, double cx, double cy, double R) {
        // pista de frenagem (anel) com furos
        Area anel = new Area(circulo(cx, cy, R));
        anel.subtract(new Area(circulo(cx, cy, R * 0.66)));
        int furos = 24;
        double[] aneis = {0.78, 0.90};
        for (int k = 0; k < aneis.length; k++) {
            for (int i = 0; i < furos; i++) {
                double a = 2 * Math.PI * (i + 0.5 * k) / furos;
                double hx = cx + R * aneis[k] * Math.cos(a);
                double hy = cy + R * aneis[k] * Math.sin(a);
                anel.subtract(new Area(circulo(hx, hy, R * 0.026)));
            }
        }
        preencher(g, anel, cx - R, cy - R, cx + R, cy + R);

        // cubo central
        Area cubo = new Area(circulo(cx, cy, R * 0.52));
        cubo.subtract(new Area(circulo(cx, cy, R * 0.13)));
        for (int i = 0; i < 6; i++) {
            double a = 2 * Math.PI * i / 6;
            cubo.subtract(new Area(circulo(cx + R * 0.34 * Math.cos(a), cy + R * 0.34 * Math.sin(a), R * 0.045)));
        }
        // recortes entre os parafusos (aspecto de cubo vazado)
        for (int i = 0; i < 6; i++) {
            double a = 2 * Math.PI * (i + 0.5) / 6;
            cubo.subtract(new Area(circulo(cx + R * 0.40 * Math.cos(a), cy + R * 0.40 * Math.sin(a), R * 0.055)));
        }
        preencher(g, cubo, cx - R * 0.5, cy - R * 0.5, cx + R * 0.5, cy + R * 0.5);

        // pontes que ligam o cubo a pista
        for (int i = 0; i < 6; i++) {
            double a = 2 * Math.PI * i / 6 + Math.PI / 6;
            AffineTransform at = AffineTransform.getRotateInstance(a, cx, cy);
            Shape ponte = at.createTransformedShape(
                    new Rectangle2D.Double(cx + R * 0.50, cy - R * 0.035, R * 0.18, R * 0.07));
            preencher(g, ponte, cx - R, cy - R, cx + R, cy + R);
        }
    }

    // ------------------------------------------------------------------
    // COROA / PINHAO
    // ------------------------------------------------------------------

    private static void coroa(Graphics2D g, double cx, double cy, int dentes, double passo, int furosAlivio) {
        double r = raioPasso(dentes, passo);
        double raizR = r - 0.36 * passo;
        double pontaR = r + 0.30 * passo;
        double d = 2 * Math.PI / dentes;

        Path2D p = new Path2D.Double();
        for (int i = 0; i < dentes; i++) {
            double a = i * d;
            ponto(p, i == 0, cx, cy, a - 0.40 * d, raizR);
            ponto(p, false, cx, cy, a - 0.17 * d, pontaR);
            ponto(p, false, cx, cy, a + 0.17 * d, pontaR);
            ponto(p, false, cx, cy, a + 0.40 * d, raizR);
        }
        p.closePath();

        Area a = new Area(p);
        a.subtract(new Area(circulo(cx, cy, r * 0.17))); // furo do eixo
        double raioFuro = Math.min(r * 0.17, (raizR - r * 0.30) * 0.5);
        double posFuro = (raizR + r * 0.30) / 2.0 - 0.0;
        for (int i = 0; i < furosAlivio; i++) {
            double ang = 2 * Math.PI * i / furosAlivio + Math.PI / furosAlivio;
            a.subtract(new Area(circulo(cx + posFuro * Math.cos(ang), cy + posFuro * Math.sin(ang), raioFuro * 0.95)));
        }
        preencher(g, a, cx - pontaR, cy - pontaR, cx + pontaR, cy + pontaR);

        // parafusos do cubo
        g.setColor(new Color(20, 21, 25));
        for (int i = 0; i < 5; i++) {
            double ang = 2 * Math.PI * i / 5;
            g.fill(circulo(cx + r * 0.26 * Math.cos(ang), cy + r * 0.26 * Math.sin(ang), Math.max(1.5, r * 0.025)));
        }
    }

    private static void ponto(Path2D p, boolean primeiro, double cx, double cy, double ang, double raio) {
        double x = cx + raio * Math.cos(ang);
        double y = cy + raio * Math.sin(ang);
        if (primeiro) p.moveTo(x, y);
        else p.lineTo(x, y);
    }

    // ------------------------------------------------------------------
    // CORRENTE
    // ------------------------------------------------------------------

    // Traçado fechado da corrente
    private static Path2D trajetoCorrente(double c1x, double c1y, double r1, double c2x, double c2y, double r2) {
        double dx = c2x - c1x;
        double dy = c2y - c1y;
        double d = Math.hypot(dx, dy);
        double fi = Math.atan2(dy, dx);
        double beta = Math.acos((r1 - r2) / d);

        Path2D p = new Path2D.Double();
        // tangente 1: de circulo 1 para circulo 2 (lado fi + beta)
        double t = fi + beta;
        p.moveTo(c1x + r1 * Math.cos(t), c1y + r1 * Math.sin(t));
        p.lineTo(c2x + r2 * Math.cos(t), c2y + r2 * Math.sin(t));
        // arco no circulo 2 (lado de fora), de fi+beta ate fi-beta
        int passos = 60;
        for (int i = 1; i <= passos; i++) {
            double a = (fi + beta) - (2 * beta) * i / passos;
            p.lineTo(c2x + r2 * Math.cos(a), c2y + r2 * Math.sin(a));
        }
        // tangente 2: de volta ao circulo 1
        double t2 = fi - beta;
        p.lineTo(c1x + r1 * Math.cos(t2), c1y + r1 * Math.sin(t2));
        // arco grande no circulo 1 passando pelo lado oposto
        double total = 2 * Math.PI - 2 * beta;
        int passos1 = 140;
        for (int i = 1; i <= passos1; i++) {
            double a = t2 - total * i / passos1;
            p.lineTo(c1x + r1 * Math.cos(a), c1y + r1 * Math.sin(a));
        }
        p.closePath();
        return p;
    }

    private static void corrente(Graphics2D g, Path2D trajeto, double passoDesejado) {
        // amostra o percurso em pontos finos
        java.util.List<double[]> pts = new java.util.ArrayList<>();
        PathIterator it = trajeto.getPathIterator(null, 0.25);
        double[] c = new double[6];
        double[] ultimo = null;
        while (!it.isDone()) {
            int tipo = it.currentSegment(c);
            if (tipo == PathIterator.SEG_MOVETO || tipo == PathIterator.SEG_LINETO) {
                ultimo = new double[]{c[0], c[1]};
                pts.add(ultimo);
            }
            it.next();
        }
        if (pts.size() < 3) return;
        pts.add(pts.get(0)); // fecha o laco

        double[] acum = new double[pts.size()];
        for (int i = 1; i < pts.size(); i++) {
            acum[i] = acum[i - 1] + Math.hypot(pts.get(i)[0] - pts.get(i - 1)[0], pts.get(i)[1] - pts.get(i - 1)[1]);
        }
        double comprimento = acum[acum.length - 1];
        int elos = Math.max(8, (int) Math.round(comprimento / passoDesejado));
        if (elos % 2 == 1) elos++; // alterna elo interno/externo certinho
        double passo = comprimento / elos;

        double[][] pinos = new double[elos + 1][];
        int seg = 1;
        for (int k = 0; k <= elos; k++) {
            double alvo = Math.min(k * passo, comprimento);
            while (seg < acum.length - 1 && acum[seg] < alvo) seg++;
            double t = (alvo - acum[seg - 1]) / Math.max(1e-9, acum[seg] - acum[seg - 1]);
            double x = pts.get(seg - 1)[0] + t * (pts.get(seg)[0] - pts.get(seg - 1)[0]);
            double y = pts.get(seg - 1)[1] + t * (pts.get(seg)[1] - pts.get(seg - 1)[1]);
            pinos[k] = new double[]{x, y};
        }
        pinos[elos] = pinos[0];

        double largInterna = passo * 0.40;
        double largExterna = passo * 0.50;

        // elos internos primeiro (ficam por baixo), depois os externos
        for (int fase = 0; fase < 2; fase++) {
            for (int k = 0; k < elos; k++) {
                boolean externo = (k % 2 == 0);
                if ((fase == 0) == externo) continue;
                double[] a = pinos[k];
                double[] b = pinos[k + 1];
                double ang = Math.atan2(b[1] - a[1], b[0] - a[0]);
                double larg = externo ? largExterna : largInterna;
                double comp = Math.hypot(b[0] - a[0], b[1] - a[1]) + larg;
                AffineTransform at = new AffineTransform();
                at.translate((a[0] + b[0]) / 2, (a[1] + b[1]) / 2);
                at.rotate(ang);
                Shape placa = at.createTransformedShape(
                        new RoundRectangle2D.Double(-comp / 2, -larg / 2, comp, larg, larg, larg));
                // gradiente na orientacao do elo
                Paint pt = new LinearGradientPaint(
                        new Point2D.Double(a[0] - Math.sin(ang) * larg / 2, a[1] + Math.cos(ang) * -larg / 2),
                        new Point2D.Double(a[0] + Math.sin(ang) * larg / 2, a[1] + Math.cos(ang) * larg / 2),
                        new float[]{0f, 1f},
                        externo ? new Color[]{new Color(112, 118, 130), new Color(42, 45, 52)}
                                : new Color[]{new Color(74, 78, 88), new Color(26, 28, 33)});
                g.setPaint(pt);
                g.fill(placa);
                g.setStroke(new BasicStroke(1f));
                g.setColor(new Color(14, 15, 18, 220));
                g.draw(placa);
            }
        }
        // pinos / roletes
        double rp = passo * 0.14;
        for (int k = 0; k < elos; k++) {
            double[] a = pinos[k];
            g.setColor(new Color(16, 17, 20));
            g.fill(circulo(a[0], a[1], rp * 1.35));
            g.setColor(new Color(150, 156, 168));
            g.fill(circulo(a[0], a[1], rp * 0.85));
        }
    }

    // ------------------------------------------------------------------
    // CILINDRO COM ALETAS
    // ------------------------------------------------------------------

    private static void cilindro(Graphics2D g, double cx, double baseY, double larg, double altura, double angulo) {
        AffineTransform original = g.getTransform();
        g.rotate(angulo, cx, baseY);

        double topo = baseY - altura;
        // nucleo do cilindro
        Rectangle2D nucleo = new Rectangle2D.Double(cx - larg * 0.34, topo, larg * 0.68, altura);
        preencher(g, nucleo, cx - larg * 0.34, 0, cx + larg * 0.34, 0);

        // aletas de arrefecimento
        int aletas = 11;
        double ciclo = (altura * 0.80) / aletas;
        double alturaAleta = ciclo * 0.62;
        for (int i = 0; i < aletas; i++) {
            double y = baseY - altura * 0.10 - (i + 1) * ciclo;
            double afunila = 1.0 - 0.02 * i;
            double lw = larg * afunila;
            Shape aleta = new Rectangle2D.Double(cx - lw / 2, y, lw, alturaAleta);
            g.setPaint(new LinearGradientPaint(new Point2D.Double(cx - lw / 2, 0), new Point2D.Double(cx + lw / 2, 0),
                    new float[]{0f, 0.35f, 1f}, new Color[]{new Color(48, 51, 58), METAL_CLARO, new Color(26, 28, 33)}));
            g.fill(aleta);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(BORDA_LUZ.getRed(), BORDA_LUZ.getGreen(), BORDA_LUZ.getBlue(), 90));
            g.draw(aleta);
        }

        // flange da base
        Rectangle2D flange = new Rectangle2D.Double(cx - larg * 0.62, baseY - altura * 0.10, larg * 1.24, altura * 0.10);
        preencher(g, flange, cx - larg * 0.62, 0, cx + larg * 0.62, 0);
        g.setColor(new Color(18, 19, 22));
        for (int i = 0; i < 4; i++) {
            g.fill(circulo(cx - larg * 0.48 + i * larg * 0.32, baseY - altura * 0.05, larg * 0.032));
        }

        // cabecote (tampa) no topo
        double hc = altura * 0.13;
        Rectangle2D cabecote = new Rectangle2D.Double(cx - larg * 0.58, topo - hc, larg * 1.16, hc);
        preencher(g, cabecote, cx - larg * 0.58, 0, cx + larg * 0.58, 0);
        g.setColor(new Color(18, 19, 22));
        for (int i = 0; i < 4; i++) {
            g.fill(circulo(cx - larg * 0.43 + i * larg * 0.286, topo - hc / 2, larg * 0.03));
        }
        // faixa vermelha na tampa (detalhe racing)
        g.setColor(new Color(218, 37, 28, 190));
        g.fill(new Rectangle2D.Double(cx - larg * 0.58, topo - hc * 0.18, larg * 1.16, hc * 0.10));

        // vela de ignicao
        double vx = cx + larg * 0.12;
        double vy = topo - hc;
        g.setPaint(new LinearGradientPaint(new Point2D.Double(vx - larg * 0.05, 0), new Point2D.Double(vx + larg * 0.05, 0),
                new float[]{0f, 1f}, new Color[]{METAL_CLARO, METAL_ESCURO}));
        g.fill(new Rectangle2D.Double(vx - larg * 0.04, vy - altura * 0.09, larg * 0.08, altura * 0.09));
        g.fill(new Rectangle2D.Double(vx - larg * 0.07, vy - altura * 0.045, larg * 0.14, altura * 0.04));
        g.setColor(new Color(220, 224, 230, 150));
        g.fill(new Rectangle2D.Double(vx - larg * 0.02, vy - altura * 0.14, larg * 0.04, altura * 0.05));

        g.setTransform(original);
    }

    private static Ellipse2D circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
    }
}
