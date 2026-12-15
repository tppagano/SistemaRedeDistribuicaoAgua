package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import graph.GrafoRedeAgua;
import model.Aresta;
import model.ResultadoTrecho;
import model.Vertice;

/**
 * Interface Swing com o mapa da rede, cores de risco e informacoes da analise.
 */
public class PainelMapaRede extends JPanel {

    private static final Color COR_NORMAL = new Color(38, 145, 88);
    private static final Color COR_ATENCAO = new Color(230, 151, 34);
    private static final Color COR_CRITICO = new Color(203, 54, 54);
    private static final Color COR_SEM_DADOS = new Color(145, 153, 163);
    private static final Color COR_TEXTO = new Color(35, 45, 58);
    private static final Color COR_PAINEL = Color.WHITE;

    private final GrafoRedeAgua grafo;
    private final List<ResultadoTrecho> ranking;
    private final Set<String> regiaoAfetada;
    private final List<String> rotaInspecao;
    private final String timestamp;
    private final String verticeAnomalia;
    private final Map<String, Double> scoresDiretos;
    private final Map<String, ResultadoTrecho> resultadosPorAresta;
    private JTable tabelaRanking;
    private JTextArea detalhesTrecho;

    public PainelMapaRede(
            GrafoRedeAgua grafo,
            List<ResultadoTrecho> ranking,
            Set<String> regiaoAfetada,
            List<String> rotaInspecao,
            String timestamp,
            String verticeAnomalia,
            Map<String, Double> scoresDiretos) {
        if (grafo == null || ranking == null || regiaoAfetada == null
                || rotaInspecao == null || timestamp == null || scoresDiretos == null) {
            throw new IllegalArgumentException("Os dados da interface nao podem ser nulos.");
        }

        this.grafo = grafo;
        this.ranking = new ArrayList<ResultadoTrecho>(ranking);
        this.regiaoAfetada = new LinkedHashSet<String>(regiaoAfetada);
        this.rotaInspecao = new ArrayList<String>(rotaInspecao);
        this.timestamp = timestamp;
        this.verticeAnomalia = verticeAnomalia;
        this.scoresDiretos = new HashMap<String, Double>(scoresDiretos);
        this.resultadosPorAresta = new HashMap<String, ResultadoTrecho>();
        for (ResultadoTrecho resultado : ranking) {
            if (resultado != null && resultado.getAresta() != null) {
                resultadosPorAresta.put(resultado.getAresta().getId(), resultado);
            }
        }

        construirInterface();
    }

    private void construirInterface() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(new Color(242, 245, 249));

        add(criarCabecalho(), BorderLayout.NORTH);

        MapaCanvas mapa = new MapaCanvas();
        mapa.setPreferredSize(new Dimension(820, 650));
        JScrollPane mapaComRolagem = new JScrollPane(mapa);
        mapaComRolagem.setBorder(BorderFactory.createLineBorder(new Color(215, 221, 229)));
        mapaComRolagem.getViewport().setBackground(Color.WHITE);

        JPanel painelInformacoes = criarPainelInformacoes();
        painelInformacoes.setPreferredSize(new Dimension(405, 650));

        JSplitPane divisao = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, mapaComRolagem, painelInformacoes);
        divisao.setResizeWeight(0.70);
        divisao.setDividerLocation(0.70);
        divisao.setBorder(null);
        add(divisao, BorderLayout.CENTER);
    }

    private JPanel criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout(8, 4));
        cabecalho.setOpaque(false);

        JLabel titulo = new JLabel("Monitoramento da rede de água");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        titulo.setForeground(COR_TEXTO);

        String status;
        if (verticeAnomalia == null) {
            status = "Horario " + timestamp + " — nenhum sensor acima do limiar de anomalia";
        } else {
            Vertice vertice = grafo.getVertice(verticeAnomalia);
            String nome = vertice == null ? verticeAnomalia : vertice.getNome();
            status = "Horario " + timestamp + " — anomalia principal em " + nome;
        }

        JLabel subtitulo = new JLabel(status);
        subtitulo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        subtitulo.setForeground(new Color(85, 96, 110));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(subtitulo);

        JLabel contagem = new JLabel(grafo.getQuantidadeVertices() + " pontos  |  "
                + grafo.getQuantidadeArestas() + " trechos");
        contagem.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        contagem.setForeground(new Color(85, 96, 110));
        contagem.setHorizontalAlignment(SwingConstants.RIGHT);

        cabecalho.add(textos, BorderLayout.CENTER);
        cabecalho.add(contagem, BorderLayout.EAST);
        cabecalho.setBorder(new EmptyBorder(2, 2, 8, 2));
        return cabecalho;
    }

    private JPanel criarPainelInformacoes() {
        JPanel informacoes = new JPanel(new BorderLayout(0, 12));
        informacoes.setBackground(new Color(242, 245, 249));
        informacoes.setBorder(new EmptyBorder(0, 12, 0, 0));

        JPanel resumo = new JPanel();
        resumo.setBackground(COR_PAINEL);
        resumo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 221, 229)),
                new EmptyBorder(12, 14, 12, 14)));
        resumo.setLayout(new BoxLayout(resumo, BoxLayout.Y_AXIS));
        adicionarResumo(resumo, "REGIÃO AFETADA", criarTextoRegiao());
        resumo.add(Box.createVerticalStrut(12));
        adicionarResumo(resumo, "ROTA DE INSPEÇÃO", criarTextoRota());
        resumo.add(Box.createVerticalStrut(12));
        adicionarResumo(resumo, "LEGENDA", criarLegenda());
        informacoes.add(resumo, BorderLayout.NORTH);

        JPanel ranking = criarPainelRanking();
        informacoes.add(ranking, BorderLayout.CENTER);
        return informacoes;
    }

    private void adicionarResumo(JPanel destino, String titulo, String conteudo) {
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        rotulo.setForeground(new Color(85, 96, 110));

        JLabel texto = new JLabel("<html><body style='width:390px'>"
                + conteudo.replace("\n", "<br>") + "</body></html>");
        texto.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        texto.setForeground(COR_TEXTO);
        texto.setAlignmentX(LEFT_ALIGNMENT);

        destino.add(rotulo);
        destino.add(Box.createVerticalStrut(4));
        destino.add(texto);
    }

    private JPanel criarPainelRanking() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setBackground(COR_PAINEL);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 221, 229)),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel titulo = new JLabel("PRIORIDADE DE INSPEÇÃO");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        titulo.setForeground(new Color(54, 67, 83));
        painel.add(titulo, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[] { "#", "Trecho", "Risco", "Alerta" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        for (int indice = 0; indice < ranking.size(); indice++) {
            ResultadoTrecho resultado = ranking.get(indice);
            modelo.addRow(new Object[] {
                    indice + 1,
                    resultado.getAresta().getId(),
                    String.format(Locale.forLanguageTag("pt-BR"), "%.2f",
                            resultado.getIndiceRisco()),
                    resultado.getNivelAlerta()
            });
        }

        tabelaRanking = new JTable(modelo);
        tabelaRanking.setRowHeight(29);
        tabelaRanking.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        tabelaRanking.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaRanking.setFillsViewportHeight(true);
        tabelaRanking.setShowVerticalLines(false);
        tabelaRanking.setGridColor(new Color(232, 236, 241));
        tabelaRanking.getTableHeader().setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 11));
        tabelaRanking.getTableHeader().setBackground(new Color(247, 249, 252));
        tabelaRanking.getTableHeader().setForeground(new Color(85, 96, 110));
        tabelaRanking.getColumnModel().getColumn(0).setPreferredWidth(28);
        tabelaRanking.getColumnModel().getColumn(1).setPreferredWidth(55);
        tabelaRanking.getColumnModel().getColumn(2).setPreferredWidth(65);
        tabelaRanking.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabelaRanking.getColumnModel().getColumn(3).setCellRenderer(
                new RenderizadorAlerta());
        tabelaRanking.setToolTipText("Selecione um trecho para ver os detalhes.");
        tabelaRanking.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent evento) {
                int linha = tabelaRanking.rowAtPoint(evento.getPoint());
                if (linha >= 0 && linha < ranking.size()) {
                    tabelaRanking.setToolTipText(
                            ranking.get(linha).getJustificativa());
                }
            }
        });
        tabelaRanking.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarDetalhesTrecho(tabelaRanking.getSelectedRow());
            }
        });

        JScrollPane rolagemTabela = new JScrollPane(tabelaRanking);
        rolagemTabela.setBorder(BorderFactory.createLineBorder(
                new Color(232, 236, 241)));

        detalhesTrecho = new JTextArea(3, 20);
        detalhesTrecho.setEditable(false);
        detalhesTrecho.setLineWrap(true);
        detalhesTrecho.setWrapStyleWord(true);
        detalhesTrecho.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        detalhesTrecho.setForeground(COR_TEXTO);
        detalhesTrecho.setBackground(new Color(247, 249, 252));
        detalhesTrecho.setBorder(new EmptyBorder(8, 9, 8, 9));
        detalhesTrecho.setText("Selecione um trecho para ver a justificativa.");

        JPanel conteudo = new JPanel(new BorderLayout(0, 8));
        conteudo.setBackground(COR_PAINEL);
        conteudo.add(rolagemTabela, BorderLayout.CENTER);
        JScrollPane rolagemDetalhes = new JScrollPane(detalhesTrecho);
        rolagemDetalhes.setPreferredSize(new Dimension(100, 100));
        rolagemDetalhes.setBorder(BorderFactory.createLineBorder(
                new Color(232, 236, 241)));
        conteudo.add(rolagemDetalhes, BorderLayout.SOUTH);
        painel.add(conteudo, BorderLayout.CENTER);

        if (!ranking.isEmpty()) {
            tabelaRanking.setRowSelectionInterval(0, 0);
        }
        return painel;
    }

    private void atualizarDetalhesTrecho(int linha) {
        if (detalhesTrecho == null || linha < 0 || linha >= ranking.size()) {
            return;
        }
        ResultadoTrecho resultado = ranking.get(linha);
        Aresta aresta = resultado.getAresta();
        detalhesTrecho.setText(nomeDoVertice(aresta.getOrigem())
                + " → " + nomeDoVertice(aresta.getDestino()) + "\n"
                + resultado.getJustificativa());
    }

    private String criarLegenda() {
        return "<font color='#269158'>● Normal</font> &nbsp; "
                + "<font color='#e69722'>● Atenção</font> &nbsp; "
                + "<font color='#cb3636'>● Crítico</font><br>"
                + "<font color='#cb3636'>○</font> Região afetada &nbsp; → Fluxo";
    }

    private String criarTextoRegiao() {
        if (verticeAnomalia == null || regiaoAfetada.isEmpty()) {
            return "Nenhuma anomalia foi identificada neste horario.\n"
                    + "Nao ha regiao a jusante para destacar.";
        }

        List<String> nomes = new ArrayList<String>();
        for (String id : regiaoAfetada) {
            nomes.add(nomeDoVertice(id));
        }
        return String.join(" → ", nomes);
    }

    private String criarTextoRota() {
        if (verticeAnomalia == null) {
            return "Rota nao calculada: nao ha anomalia acima do limiar.";
        }
        if (rotaInspecao.isEmpty()) {
            return "Nao foi encontrado caminho direcionado do reservatorio P "
                    + "ate o ponto com maior anomalia.";
        }

        StringBuilder texto = new StringBuilder();
        double distancia = 0.0;
        for (int indice = 0; indice < rotaInspecao.size(); indice++) {
            if (indice > 0) {
                texto.append(" → ");
                String origem = rotaInspecao.get(indice - 1);
                String destino = rotaInspecao.get(indice);
                for (Aresta aresta : grafo.getAdjacentes(origem)) {
                    if (destino.equals(aresta.getDestino())) {
                        distancia += aresta.getComprimento();
                        break;
                    }
                }
            }
            texto.append(nomeDoVertice(rotaInspecao.get(indice)));
        }
        texto.append(String.format(Locale.forLanguageTag("pt-BR"),
                "  ·  %.0f m", distancia));
        return texto.toString();
    }

    private String nomeDoVertice(String id) {
        Vertice vertice = grafo.getVertice(id);
        return vertice == null || vertice.getNome() == null
                ? id : vertice.getNome() + " [" + id + "]";
    }

    private Color corDoNivel(String nivel) {
        if ("CRITICO".equals(nivel)) {
            return COR_CRITICO;
        }
        if ("ATENCAO".equals(nivel)) {
            return COR_ATENCAO;
        }
        if ("NORMAL".equals(nivel)) {
            return COR_NORMAL;
        }
        return COR_SEM_DADOS;
    }

    /** Area de desenho que converte as coordenadas do CSV para o espaco da tela. */
    private final class MapaCanvas extends JPanel {
        private static final int MARGEM_ESQUERDA = 48;
        private static final int MARGEM_DIREITA = 155;
        private static final int MARGEM_VERTICAL = 48;
        private static final int RAIO_VERTICE = 12;

        private MapaCanvas() {
            setBackground(Color.WHITE);
            setOpaque(true);
            setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                Map<String, Point2D.Double> pontos = calcularPontos();
                desenharTubulacoes(g, pontos);
                desenharVertices(g, pontos);
                desenharRodape(g);
            } finally {
                g.dispose();
            }
        }

        private Map<String, Point2D.Double> calcularPontos() {
            Map<String, Point2D.Double> pontos = new HashMap<String, Point2D.Double>();
            if (grafo.getTodosVertices().isEmpty()) {
                return pontos;
            }

            int menorX = Integer.MAX_VALUE;
            int maiorX = Integer.MIN_VALUE;
            int menorY = Integer.MAX_VALUE;
            int maiorY = Integer.MIN_VALUE;
            for (Vertice vertice : grafo.getTodosVertices().values()) {
                menorX = Math.min(menorX, vertice.getPosX());
                maiorX = Math.max(maiorX, vertice.getPosX());
                menorY = Math.min(menorY, vertice.getPosY());
                maiorY = Math.max(maiorY, vertice.getPosY());
            }

            double larguraDados = Math.max(1, maiorX - menorX);
            double alturaDados = Math.max(1, maiorY - menorY);
            double larguraUtil = Math.max(1, getWidth()
                    - MARGEM_ESQUERDA - MARGEM_DIREITA);
            double alturaUtil = Math.max(1, getHeight()
                    - 2.0 * MARGEM_VERTICAL);
            double escala = Math.min(larguraUtil / larguraDados,
                    alturaUtil / alturaDados);

            double larguraMapa = larguraDados * escala;
            double alturaMapa = alturaDados * escala;
            double inicioX = MARGEM_ESQUERDA
                    + (larguraUtil - larguraMapa) / 2.0;
            double inicioY = (getHeight() - alturaMapa) / 2.0;

            for (Vertice vertice : grafo.getTodosVertices().values()) {
                double x = inicioX + (vertice.getPosX() - menorX) * escala;
                double y = inicioY + (vertice.getPosY() - menorY) * escala;
                pontos.put(vertice.getId(), new Point2D.Double(x, y));
            }
            return pontos;
        }

        private void desenharTubulacoes(
                Graphics2D g, Map<String, Point2D.Double> pontos) {
            g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            for (Aresta aresta : grafo.getTodasArestas()) {
                Point2D.Double origem = pontos.get(aresta.getOrigem());
                Point2D.Double destino = pontos.get(aresta.getDestino());
                if (origem == null || destino == null) {
                    continue;
                }

                ResultadoTrecho resultado = resultadosPorAresta.get(aresta.getId());
                String nivel = resultado == null ? null : resultado.getNivelAlerta();
                g.setColor(corDoNivel(nivel));
                g.drawLine((int) origem.x, (int) origem.y,
                        (int) destino.x, (int) destino.y);

                double posicaoSeta = 0.68;
                double xSeta = origem.x + (destino.x - origem.x) * posicaoSeta;
                double ySeta = origem.y + (destino.y - origem.y) * posicaoSeta;
                desenharSeta(g, xSeta, ySeta,
                        destino.x - origem.x, destino.y - origem.y);

                String idAresta = aresta.getId();
                int meioX = (int) ((origem.x + destino.x) / 2.0);
                int meioY = (int) ((origem.y + destino.y) / 2.0);
                Font fonteAnterior = g.getFont();
                g.setFont(fonteAnterior.deriveFont(Font.BOLD, 11f));
                FontMetrics metricas = g.getFontMetrics();
                int larguraTexto = metricas.stringWidth(idAresta);
                g.setColor(new Color(255, 255, 255, 225));
                g.fillRoundRect(meioX - larguraTexto / 2 - 4,
                        meioY - metricas.getAscent(), larguraTexto + 8,
                        metricas.getHeight() + 2, 7, 7);
                g.setColor(new Color(48, 57, 68));
                g.drawString(idAresta, meioX - larguraTexto / 2, meioY);
                g.setFont(fonteAnterior);
            }
        }

        private void desenharSeta(Graphics2D g, double x, double y,
                                  double dx, double dy) {
            double angulo = Math.atan2(dy, dx);
            int tamanho = 9;
            int x1 = (int) (x - tamanho * Math.cos(angulo - Math.PI / 6));
            int y1 = (int) (y - tamanho * Math.sin(angulo - Math.PI / 6));
            int x2 = (int) (x - tamanho * Math.cos(angulo + Math.PI / 6));
            int y2 = (int) (y - tamanho * Math.sin(angulo + Math.PI / 6));
            int[] xs = { (int) x, x1, x2 };
            int[] ys = { (int) y, y1, y2 };
            g.fillPolygon(xs, ys, 3);
        }

        private void desenharVertices(
                Graphics2D g, Map<String, Point2D.Double> pontos) {
            for (Vertice vertice : grafo.getTodosVertices().values()) {
                Point2D.Double ponto = pontos.get(vertice.getId());
                if (ponto == null) {
                    continue;
                }

                int x = (int) ponto.x;
                int y = (int) ponto.y;
                boolean afetado = regiaoAfetada.contains(vertice.getId());

                if (afetado) {
                    g.setColor(new Color(203, 54, 54));
                    g.setStroke(new BasicStroke(2.8f));
                    g.drawOval(x - RAIO_VERTICE - 6, y - RAIO_VERTICE - 6,
                            (RAIO_VERTICE + 6) * 2, (RAIO_VERTICE + 6) * 2);
                }

                g.setColor(corDoTipo(vertice.getTipo()));
                g.fillOval(x - RAIO_VERTICE, y - RAIO_VERTICE,
                        RAIO_VERTICE * 2, RAIO_VERTICE * 2);
                g.setColor(new Color(48, 57, 68));
                g.setStroke(new BasicStroke(1.4f));
                g.drawOval(x - RAIO_VERTICE, y - RAIO_VERTICE,
                        RAIO_VERTICE * 2, RAIO_VERTICE * 2);

                String nome = vertice.getNome() == null
                        ? vertice.getId() : vertice.getNome();
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                FontMetrics metricas = g.getFontMetrics();
                nome = nomeCurto(nome);
                int larguraTexto = metricas.stringWidth(nome);
                int textoX = x + RAIO_VERTICE + 7;
                int textoY = y - 7;

                g.setColor(new Color(255, 255, 255, 225));
                g.fillRoundRect(textoX - 3, textoY - metricas.getAscent(),
                        larguraTexto + 6, metricas.getHeight() + 2, 6, 6);
                g.setColor(COR_TEXTO);
                g.drawString(nome, textoX, textoY);
            }
        }

        private Color corDoTipo(String tipo) {
            if ("RESERVATORIO".equalsIgnoreCase(tipo)) {
                return new Color(112, 177, 230);
            }
            if ("JUNCAO".equalsIgnoreCase(tipo)) {
                return new Color(194, 166, 225);
            }
            return new Color(202, 215, 229);
        }

        private String nomeCurto(String nome) {
            if ("Pavilhão 1".equals(nome)) {
                return "Pav. 1";
            }
            if ("Pavilhão 2".equals(nome)) {
                return "Pav. 2";
            }
            if ("Pavilhão 3".equals(nome)) {
                return "Pav. 3";
            }
            if ("Pavilhão de Engenharia".equals(nome)) {
                return "Engenharia";
            }
            if ("Restaurante Universitário (RU)".equals(nome)) {
                return "RU";
            }
            if ("Hospital Veterinário".equals(nome)) {
                return "Hospital Vet.";
            }
            return nome;
        }

        private void desenharRodape(Graphics2D g) {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.setColor(new Color(105, 115, 128));
            g.drawString("Coordenadas de vertices obtidas de data/vertices.csv",
                    14, getHeight() - 14);

            if (verticeAnomalia != null) {
                Double score = scoresDiretos.get(verticeAnomalia);
                if (score != null) {
                    g.drawString(String.format(Locale.forLanguageTag("pt-BR"),
                            "Maior score direto: %.2f/10", score),
                            Math.max(14, getWidth() - 190), getHeight() - 14);
                }
            }
        }
    }

    private final class RenderizadorAlerta extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable tabela, Object valor, boolean selecionado,
                boolean foco, int linha, int coluna) {
            JLabel rotulo = (JLabel) super.getTableCellRendererComponent(
                    tabela, valor, selecionado, foco, linha, coluna);
            rotulo.setHorizontalAlignment(SwingConstants.CENTER);
            rotulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
            if (!selecionado) {
                rotulo.setForeground(corDoNivel(String.valueOf(valor)));
                rotulo.setBackground(Color.WHITE);
            }
            return rotulo;
        }
    }
}
