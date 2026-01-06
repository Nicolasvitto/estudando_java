import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AppConversorKksGUI.java
 *
 * Aplicação única (arquivo único) que registra ganhos em KKs, converte para
 * Reais,
 * guarda os registros em arquivo (serialização) e permite definir a taxa de
 * conversão.
 *
 * Para compilar: javac AppConversorKksGUI.java
 * Para executar: java AppConversorKksGUI
 *
 * Observações:
 * - Gera/ lê dois arquivos no diretório de execução:
 * dados_kks_gui.ser -> arquivo binário com a lista de registros
 * taxa_global_gui.txt -> arquivo texto com a taxa atual
 *
 * - O programa foi construído para rodar como um único arquivo .java.
 */
public class AppConversorKksGUI extends JFrame {

    // --- VARIÁVEIS DE ESTADO E PERSISTÊNCIA ---
    private List<RegistroGanhos> registros;
    private double taxaKkParaReal = 1.40; // Valor inicial padrão
    private final String ARQUIVO_DADOS = "dados_kks_gui.ser"; // Arquivo binário para registros
    private final String ARQUIVO_TAXA = "taxa_global_gui.txt"; // Arquivo texto para taxa
    private static final DecimalFormat DF = new DecimalFormat("#,##0.00");

    // --- COMPONENTES DA INTERFACE ---
    private JTextField txtKksGanhos;
    private JTextField txtTaxaAtual;
    private JTextArea areaRelatorio;
    private JComboBox<String> comboMes;
    private JComboBox<String> comboAno;
    private JButton btnAdicionar;
    private JButton btnSalvarTaxa;

    // Painel customizado para desenhar o gráfico
    private BarChartPanel graficoPanel;

    /**
     * Classe interna que representa um registro de ganhos diários.
     * Deve implementar Serializable para ser salva no disco.
     */
    static class RegistroGanhos implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LocalDate data;
        private final double kksGanhos; // Armazenado em milhões (KKs)
        private final double taxaConversao;

        public RegistroGanhos(LocalDate data, double kksGanhos, double taxaConversao) {
            this.data = data;
            this.kksGanhos = kksGanhos;
            this.taxaConversao = taxaConversao;
        }

        /** Retorna a data do registro. */
        public LocalDate getData() {
            return data;
        }

        /** Retorna os Kks ganhos (em milhões). */
        public double getKksGanhos() {
            return kksGanhos;
        }

        /** Retorna a taxa de conversão utilizada no momento do registro. */
        public double getTaxaConversao() {
            return taxaConversao;
        }

        /** Calcula e retorna o valor total em Reais. */
        public double getValorEmReais() {
            return kksGanhos * taxaConversao;
        }

        @Override
        public String toString() {
            // Formatação completa do registro para o relatório
            return String.format("%s - %.2f KKs @ R$%.2f/KK -> R$%.2f",
                    data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    kksGanhos, taxaConversao, getValorEmReais());
        }
    }

    /**
     * Classe interna para desenhar o gráfico de barras.
     * Implementa a lógica visual para exibir os ganhos diários.
     */
    class BarChartPanel extends JPanel {
        private Map<LocalDate, Double> dadosGrafico = new TreeMap<>();
        private final int MARGEM = 30;
        private final int LARGURA_BARRA = 20;
        private final int ESPACAMENTO = 15;

        public void setDados(Map<LocalDate, Double> dados) {
            this.dadosGrafico = dados;
            repaint(); // Solicita redesenho do componente
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int largura = getWidth();
            int altura = getHeight();

            if (dadosGrafico.isEmpty()) {
                g2d.setColor(Color.gray);
                g2d.drawString("Sem dados para o período selecionado.", largura / 2 - 100, altura / 2);
                return;
            }

            // 1. Encontrar o valor máximo para dimensionamento
            double valorMaximo = dadosGrafico.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .max()
                    .orElse(1.0);

            // 2. Desenhar eixos
            g2d.setColor(Color.BLACK);
            // Eixo X
            g2d.drawLine(MARGEM, altura - MARGEM, largura - MARGEM, altura - MARGEM);
            // Eixo Y
            g2d.drawLine(MARGEM, MARGEM / 2, MARGEM, altura - MARGEM);

            // 3. Desenhar barras e rótulos
            int x = MARGEM + 10;
            // A escala considera o espaço entre o topo e o rodapé
            double escala = (altura - 2.5 * MARGEM) / valorMaximo;

            DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd/MM");

            // Define a fonte para os rótulos de valores e datas
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));

            for (Map.Entry<LocalDate, Double> entry : dadosGrafico.entrySet()) {
                LocalDate data = entry.getKey();
                double valor = entry.getValue();

                // Altura da barra (limitada pela altura da área de desenho)
                int alturaBarra = (int) (valor * escala);
                if (alturaBarra < 1)
                    alturaBarra = 1; // Garante que barras muito pequenas sejam visíveis

                int y = altura - MARGEM - alturaBarra;

                // Desenhar barra (cor de destaque)
                g2d.setColor(new Color(60, 179, 113)); // Medium Sea Green
                g2d.fillRect(x, y, LARGURA_BARRA, alturaBarra);

                // Desenhar contorno
                g2d.setColor(Color.DARK_GRAY);
                g2d.drawRect(x, y, LARGURA_BARRA, alturaBarra);

                // Desenhar rótulo do valor (acima da barra)
                g2d.setColor(Color.BLACK);
                String valorStr = DF.format(valor);
                g2d.drawString("R$" + valorStr, x, y - 5);

                // Desenhar rótulo do dia (abaixo da barra)
                String diaStr = data.format(dayFormatter);
                g2d.drawString(diaStr, x - 5, altura - MARGEM + 15);

                x += LARGURA_BARRA + ESPACAMENTO; // Próxima posição
                if (x > largura - MARGEM - LARGURA_BARRA)
                    break; // Evita quebra de layout
            }

            // 4. Rótulo Eixo Y (Valor Máximo)
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.setColor(Color.RED);
            g2d.drawString("Máximo: R$ " + DF.format(valorMaximo), 5, MARGEM / 2);
        }

        @Override
        public Dimension getPreferredSize() {
            // Garante que o painel seja alto o suficiente
            return new Dimension(500, 350); // Aumentei um pouco para melhor visualização
        }
    }

    /**
     * Construtor principal da aplicação.
     */
    public AppConversorKksGUI() {
        super("Rastreador de Ganhos de Game (KKs -> R$)");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Usamos o listener de fechar

        // Configura o Look and Feel nativo do sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Não foi possível carregar o Look and Feel nativo.");
        }

        // Inicializa e carrega dados
        registros = new ArrayList<>();
        carregarDados();

        // Configura o frame
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(550, 650));

        // Cria o painel de abas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        // Cria os painéis e adiciona às abas
        tabbedPane.addTab("1. Registro & Configuração", criarPainelRegistro());
        tabbedPane.addTab("2. Relatório & Gráfico", criarPainelRelatorio());

        // Listener para atualizar o relatório e gráfico ao mudar de aba
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                atualizarRelatorioEGrafico();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        // Adiciona botão Sair/Salvar no rodapé
        JButton btnSair = new JButton("Sair e Salvar Dados");
        btnSair.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSair.setBackground(new Color(220, 20, 60)); // Crimson
        btnSair.setForeground(Color.WHITE);
        btnSair.addActionListener(e -> salvarEDadosESair());

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        footerPanel.add(btnSair);
        add(footerPanel, BorderLayout.SOUTH);

        // Listener para fechar a janela (Garante que os dados sejam salvos)
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                salvarEDadosESair();
            }
        });

        pack(); // Ajusta o tamanho da janela
        setLocationRelativeTo(null); // Centraliza a janela
        setVisible(true);
    }

    /**
     * Cria o painel para adicionar registros e configurar a taxa.
     */
    private JPanel criarPainelRegistro() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- PAINEL DE REGISTRO DE GANHOS ---
        JPanel registroPanel = new JPanel(new GridBagLayout());
        registroPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 128, 0)),
                "Adicionar Novo Registro de Ganhos",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(0, 128, 0)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Campo Ganhos
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 0.0;
        registroPanel.add(new JLabel("Ganhos (em KKs):"), gbc);

        txtKksGanhos = new JTextField(15);
        txtKksGanhos.setToolTipText("Exemplo: 1.5 para 1.5 Milhões de Kks");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        registroPanel.add(txtKksGanhos, gbc);

        // Campo Data
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        registroPanel.add(new JLabel("Data do Registro:"), gbc);

        JTextField txtDataHoje = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtDataHoje.setEditable(false);
        txtDataHoje.setBackground(new Color(240, 240, 240));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        registroPanel.add(txtDataHoje, gbc);

        // Botão Adicionar
        btnAdicionar = new JButton("Registrar Ganhos de Hoje");
        btnAdicionar.setBackground(new Color(0, 128, 0)); // Green
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAdicionar.addActionListener(new AdicionarRegistroListener());
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        registroPanel.add(btnAdicionar, gbc);

        mainPanel.add(registroPanel, BorderLayout.NORTH);

        // --- PAINEL DE CONFIGURAÇÃO DE TAXA ---
        JPanel configPanel = new JPanel(new GridBagLayout());
        configPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 144, 255)),
                "Configuração da Taxa de Conversão",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), new Color(30, 144, 255)));

        GridBagConstraints gbcConfig = new GridBagConstraints();
        gbcConfig.insets = new Insets(8, 8, 8, 8);
        gbcConfig.fill = GridBagConstraints.HORIZONTAL;

        // Campo Taxa Atual
        gbcConfig.gridx = 0;
        gbcConfig.gridy = 0;
        gbcConfig.anchor = GridBagConstraints.WEST;
        gbcConfig.weightx = 0.0;
        configPanel.add(new JLabel("Taxa Atual (R$/1 KK):"), gbcConfig);

        txtTaxaAtual = new JTextField(DF.format(taxaKkParaReal).replace(".", ","), 10);
        txtTaxaAtual.setToolTipText("Valor atual usado para conversão");
        gbcConfig.gridx = 1;
        gbcConfig.gridy = 0;
        gbcConfig.weightx = 1.0;
        configPanel.add(txtTaxaAtual, gbcConfig);

        // Botão Salvar Taxa
        btnSalvarTaxa = new JButton("Salvar Nova Taxa");
        btnSalvarTaxa.addActionListener(new SalvarTaxaListener());
        btnSalvarTaxa.setBackground(new Color(30, 144, 255)); // Dodger Blue
        btnSalvarTaxa.setForeground(Color.WHITE);
        btnSalvarTaxa.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbcConfig.gridx = 0;
        gbcConfig.gridy = 1;
        gbcConfig.gridwidth = 2;
        configPanel.add(btnSalvarTaxa, gbcConfig);

        mainPanel.add(configPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    /**
     * Cria o painel para exibir o relatório de dados e o gráfico.
     */
    private JPanel criarPainelRelatorio() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- PAINEL DE FILTROS ---
        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        // ComboBox Mês
        filtroPanel.add(new JLabel("Filtrar Mês:"));
        String[] meses = { "TODOS", "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro" };
        comboMes = new JComboBox<>(meses);
        // Tenta selecionar o mês atual. Index 0 = TODOS, janeiro = 1, etc.
        try {
            comboMes.setSelectedIndex(LocalDate.now().getMonthValue());
        } catch (IllegalArgumentException e) {
            comboMes.setSelectedIndex(0); // Volta para TODOS
        }
        filtroPanel.add(comboMes);

        // ComboBox Ano
        filtroPanel.add(new JLabel("Filtrar Ano:"));
        String[] anos = gerarListaAnos().toArray(new String[0]);
        comboAno = new JComboBox<>(anos);
        comboAno.setSelectedItem(String.valueOf(LocalDate.now().getYear()));
        filtroPanel.add(comboAno);

        // Listener para filtros
        ActionListener filtroListener = e -> atualizarRelatorioEGrafico();
        comboMes.addActionListener(filtroListener);
        comboAno.addActionListener(filtroListener);

        mainPanel.add(filtroPanel, BorderLayout.NORTH);

        // --- PAINEL DE RELATÓRIO E GRÁFICO ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.0); // Ajuste automático ao carregar
        splitPane.setDividerLocation(250); // Posição inicial do divisor

        // Relatório de Texto
        areaRelatorio = new JTextArea();
        areaRelatorio.setEditable(false);
        areaRelatorio.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(areaRelatorio);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Relatório Detalhado"));

        // Gráfico
        graficoPanel = new BarChartPanel();
        graficoPanel.setBackground(Color.WHITE); // Fundo branco para o gráfico
        graficoPanel.setBorder(BorderFactory.createTitledBorder("Gráfico de Ganhos Diários (R$)"));

        splitPane.setTopComponent(scrollPane);
        splitPane.setBottomComponent(graficoPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        // Inicializa o relatório e gráfico ao criar o painel
        atualizarRelatorioEGrafico();

        return mainPanel;
    }

    /**
     * Gera a lista de anos para o ComboBox, baseando-se nos anos dos registros.
     */
    private List<String> gerarListaAnos() {
        List<String> anos = new ArrayList<>();
        anos.add("TODOS");

        registros.stream()
                .map(r -> String.valueOf(r.getData().getYear()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .forEach(anos::add);

        // Garante que o ano atual esteja sempre disponível
        if (!anos.contains(String.valueOf(LocalDate.now().getYear()))) {
            anos.add(String.valueOf(LocalDate.now().getYear()));
        }

        return anos.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Lógica para carregar os dados persistidos (registros e taxa).
     */
    @SuppressWarnings("unchecked")
    private void carregarDados() {
        // 1. Carregar Registros
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARQUIVO_DADOS))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                registros = (List<RegistroGanhos>) obj;
            }
            System.out.println("Dados de registros carregados com sucesso.");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de dados não encontrado. Iniciando com lista vazia.");
            registros = new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
            registros = new ArrayList<>();
        }

        // 2. Carregar Taxa de Conversão
        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO_TAXA))) {
            String linha = reader.readLine();
            if (linha != null && !linha.trim().isEmpty()) {
                taxaKkParaReal = Double.parseDouble(linha.replace(",", ".").trim());
            }
            System.out.println("Taxa de conversão carregada: R$" + DF.format(taxaKkParaReal) + "/KK");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de taxa não encontrado. Usando valor padrão: R$1,40/KK.");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao carregar ou formatar a taxa: " + e.getMessage() + ". Usando padrão.");
        }
    }

    /**
     * Lógica para salvar os dados persistidos (registros e taxa).
     */
    private void salvarDados() {
        // 1. Salvar Registros
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
            oos.writeObject(registros);
            System.out.println("Dados de registros salvos com sucesso.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar dados dos registros: " + e.getMessage(), "Erro de IO",
                    JOptionPane.ERROR_MESSAGE);
        }

        // 2. Salvar Taxa de Conversão
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_TAXA))) {
            // Salva com ponto como separador decimal para garantir a leitura no próximo
            // carregamento
            writer.write(String.valueOf(taxaKkParaReal));
            System.out.println("Taxa de conversão salva: R$" + DF.format(taxaKkParaReal) + "/KK");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar taxa de conversão: " + e.getMessage(), "Erro de IO",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * ActionListener para o botão "Registrar Ganhos de Hoje".
     */
    class AdicionarRegistroListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Tenta aceitar tanto ponto quanto vírgula como separador decimal
                String kksStr = txtKksGanhos.getText().trim().replace(",", ".");

                // 1. Validação de Kks
                double kksGanhos = Double.parseDouble(kksStr);
                if (kksGanhos <= 0) {
                    JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                            "Os Kks ganhos devem ser um valor positivo.", "Erro de Entrada",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 2. Data
                LocalDate data = LocalDate.now();

                // 3. Cria e adiciona o registro
                RegistroGanhos novoRegistro = new RegistroGanhos(data, kksGanhos, taxaKkParaReal);
                registros.add(novoRegistro);

                // 4. Feedback e limpeza
                JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                        "Registro adicionado com sucesso:\n" + novoRegistro.toString(),
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                txtKksGanhos.setText("");

                // Atualiza a visualização do relatório/gráfico
                atualizarRelatorioEGrafico();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                        "Por favor, insira um número válido (ex: 1.5 ou 1,5) para os Kks ganhos.", "Erro de Formato",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * ActionListener para o botão "Salvar Nova Taxa".
     */
    class SalvarTaxaListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Tenta aceitar tanto ponto quanto vírgula como separador decimal
                String taxaStr = txtTaxaAtual.getText().trim().replace(",", ".");
                double novaTaxa = Double.parseDouble(taxaStr);

                if (novaTaxa <= 0) {
                    JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                            "A taxa de conversão deve ser um valor positivo.", "Erro de Entrada",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                taxaKkParaReal = novaTaxa;
                txtTaxaAtual.setText(DF.format(taxaKkParaReal).replace(".", ",")); // Exibe com vírgula para o usuário
                JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                        "Nova taxa salva: R$" + DF.format(taxaKkParaReal) + " por KK.",
                        "Taxa Atualizada", JOptionPane.INFORMATION_MESSAGE);

                // Atualiza o relatório, pois a conversão de registros futuros será diferente
                atualizarRelatorioEGrafico();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(AppConversorKksGUI.this,
                        "Por favor, insira um número válido (ex: 1.40) para a taxa.", "Erro de Formato",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Filtra os registros e atualiza o JTextArea e o Painel do Gráfico.
     */
    private void atualizarRelatorioEGrafico() {
        // --- LÓGICA DE FILTRAGEM ---
        String mesSelecionadoStr = (String) comboMes.getSelectedItem();
        int mesSelecionadoIndex = comboMes.getSelectedIndex(); // 0 é TODOS
        String anoSelecionadoStr = (String) comboAno.getSelectedItem();

        List<RegistroGanhos> registrosFiltrados = registros.stream()
                .filter(r -> {
                    boolean filtroMes = mesSelecionadoStr.equals("TODOS") ||
                            r.getData().getMonthValue() == mesSelecionadoIndex;
                    boolean filtroAno = anoSelecionadoStr.equals("TODOS") ||
                            String.valueOf(r.getData().getYear()).equals(anoSelecionadoStr);
                    return filtroMes && filtroAno;
                })
                .sorted(Comparator.comparing(RegistroGanhos::getData))
                .collect(Collectors.toList());

        // --- 1. CONSTRUÇÃO DO RELATÓRIO DE TEXTO ---
        StringBuilder sb = new StringBuilder();

        double totalKks = registrosFiltrados.stream().mapToDouble(RegistroGanhos::getKksGanhos).sum();
        double totalReais = registrosFiltrados.stream().mapToDouble(RegistroGanhos::getValorEmReais).sum();

        sb.append("--- RESUMO GERAL DO PERÍODO FILTRADO (");
        sb.append(mesSelecionadoStr).append("/").append(anoSelecionadoStr).append(") ---\n");
        sb.append(String.format("Total de Registros: %d\n", registrosFiltrados.size()));
        sb.append(String.format("Kks Totais Ganhos:  %.2f KKs\n", totalKks));
        sb.append(String.format("Valor Total em R$:  R$%s\n", DF.format(totalReais)));
        sb.append("\n--- DETALHES ---\n");

        if (registrosFiltrados.isEmpty()) {
            sb.append("Nenhum dado corresponde ao filtro.\n");
        } else {
            registrosFiltrados.forEach(r -> sb.append(r.toString()).append("\n"));
        }

        areaRelatorio.setText(sb.toString());
        areaRelatorio.setCaretPosition(0); // Volta ao topo

        // --- 2. PREPARAÇÃO DOS DADOS PARA O GRÁFICO ---
        // Agrupar ganhos por dia e somar o valor em R$
        Map<LocalDate, Double> dadosParaGrafico = registrosFiltrados.stream()
                .collect(Collectors.groupingBy(
                        RegistroGanhos::getData,
                        TreeMap::new, // Garante que as chaves fiquem ordenadas
                        Collectors.summingDouble(RegistroGanhos::getValorEmReais)));

        // Atualiza o painel do gráfico com os novos dados
        graficoPanel.setDados(dadosParaGrafico);

        // Atualiza lista de anos no combo caso tenha mudado (ex.: adicionou um registro
        // em novo ano)
        String atualSelecionado = (String) comboAno.getSelectedItem();
        List<String> anosAtualizados = gerarListaAnos();
        DefaultComboBoxModel<String> modeloAnos = new DefaultComboBoxModel<>(anosAtualizados.toArray(new String[0]));
        comboAno.setModel(modeloAnos);
        comboAno.setSelectedItem(
                atualSelecionado != null && anosAtualizados.contains(atualSelecionado) ? atualSelecionado
                        : String.valueOf(LocalDate.now().getYear()));
    }

    /**
     * Salva os dados e encerra a aplicação. É chamada ao fechar a janela ou no
     * botão Sair.
     */
    private void salvarEDadosESair() {
        salvarDados();
        dispose(); // Fecha a janela e encerra o programa
        System.exit(0); // Garante que a JVM seja encerrada
    }

    /**
     * Método principal (main) para iniciar a aplicação GUI.
     */
    public static void main(String[] args) {
        // Garante que a GUI seja construída na thread de Event Dispatching (EDT)
        SwingUtilities.invokeLater(AppConversorKksGUI::new);
    }
}
