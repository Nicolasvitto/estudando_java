import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;

public class App1 {
    private static JTextField campoSalario;
    private static JTextField campoDescricao;
    private static JTextField campoValor;
    private static JLabel labelSaldoAtual;
    private static JTextArea areaHistorico;
    private static JComboBox<String> categoriaDespesa;
    private static double saldo = 0.0;
    private static final java.util.List<Despesa> historicoDespesas = new ArrayList<>();
    private static final DecimalFormat df = new DecimalFormat("R$ #,##0.00");
    private static final Color COR_POSITIVO = new Color(34, 139, 34);
    private static final Color COR_NEGATIVO = new Color(220, 20, 60);
    private static final Color COR_BOTAO = new Color(70, 130, 180);
    private static final String ARQUIVO_DADOS = "financas.dat";

    // Nova classe para representar uma despesa
    private static class Despesa implements Serializable {
        private static final long serialVersionUID = 1L;
        String descricao;
        double valor;
        String categoria;
        LocalDateTime data;

        Despesa(String descricao, double valor, String categoria) {
            this.descricao = descricao;
            this.valor = valor;
            this.categoria = categoria;
            this.data = LocalDateTime.now();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(App1::criarEMostrarGUI);
    }

    private static void criarEMostrarGUI() {
        JFrame frame = new JFrame("Controle Financeiro");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 700); // Tamanho mais adequado para mobile
        frame.setMinimumSize(new Dimension(350, 600));

        // Usar GridBagLayout para melhor responsividade
        frame.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Painel Superior com Saldo
        gbc.gridy = 0;
        JPanel painelSaldo = criarPainelSaldo();
        frame.add(painelSaldo, gbc);

        // Painel de Entrada
        gbc.gridy = 1;
        JPanel painelEntrada = criarPainelEntrada();
        frame.add(painelEntrada, gbc);

        // Painel de Histórico
        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollHistorico = criarPainelHistorico();
        frame.add(scrollHistorico, gbc);

        // Adicionar barra de menu
        JMenuBar menuBar = criarMenuBar();
        frame.setJMenuBar(menuBar);

        frame.setLocationRelativeTo(null);
        carregarDados();
        atualizarUI();
        frame.setVisible(true);
    }

    private static JMenuBar criarMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Opções");

        JMenuItem exportar = new JMenuItem("Exportar Relatório");
        exportar.addActionListener(e -> exportarRelatorio());

        JMenuItem limpar = new JMenuItem("Limpar Histórico");
        limpar.addActionListener(e -> limparHistorico());

        menu.add(exportar);
        menu.add(limpar);
        menuBar.add(menu);

        return menuBar;
    }

    private static JPanel criarPainelSaldo() {
        JPanel painelSaldo = new JPanel();
        painelSaldo.setLayout(new BoxLayout(painelSaldo, BoxLayout.Y_AXIS));
        painelSaldo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel labelTitulo = new JLabel("SALDO ATUAL");
        labelTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelTitulo.setFont(new Font("Arial", Font.BOLD, 16));

        labelSaldoAtual = new JLabel(df.format(saldo));
        labelSaldoAtual.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelSaldoAtual.setFont(new Font("Arial", Font.BOLD, 32));

        painelSaldo.add(labelTitulo);
        painelSaldo.add(Box.createRigidArea(new Dimension(0, 10)));
        painelSaldo.add(labelSaldoAtual);

        return painelSaldo;
    }

    private static JPanel criarPainelEntrada() {
        JPanel painelEntrada = new JPanel();
        painelEntrada.setLayout(new BoxLayout(painelEntrada, BoxLayout.Y_AXIS));
        painelEntrada.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Nova Transação"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Campo de Salário
        JPanel painelSalario = new JPanel(new GridLayout(2, 1, 5, 5));
        campoSalario = criarCampoMonetario("Definir Salário");
        JButton btnSalario = new JButton("Atualizar Salário");
        btnSalario.addActionListener(e -> definirSalario());
        painelSalario.add(campoSalario);
        painelSalario.add(btnSalario);

        // Campos de Despesa
        JPanel painelDespesa = new JPanel(new GridLayout(4, 1, 5, 5));
        campoDescricao = new JTextField();
        campoDescricao.setBorder(BorderFactory.createTitledBorder("Descrição"));

        campoValor = criarCampoMonetario("Valor");

        String[] categorias = { "Alimentação", "Transporte", "Moradia", "Lazer", "Outros" };
        categoriaDespesa = new JComboBox<>(categorias);
        categoriaDespesa.setBorder(BorderFactory.createTitledBorder("Categoria"));

        JButton btnAdicionar = new JButton("Adicionar Despesa");
        btnAdicionar.setBackground(COR_BOTAO);
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.addActionListener(e -> adicionarDespesa());

        painelDespesa.add(campoDescricao);
        painelDespesa.add(campoValor);
        painelDespesa.add(categoriaDespesa);
        painelDespesa.add(btnAdicionar);

        painelEntrada.add(painelSalario);
        painelEntrada.add(Box.createRigidArea(new Dimension(0, 10)));
        painelEntrada.add(painelDespesa);

        return painelEntrada;
    }

    private static JTextField criarCampoMonetario(String titulo) {
        JTextField campo = new JTextField();
        campo.setBorder(BorderFactory.createTitledBorder(titulo));
        configurarCampoMonetario(campo);
        return campo;
    }

    private static void configurarCampoMonetario(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                // Aceita apenas números e backspace
                if (text.matches("[0-9]") || text.isEmpty()) {
                    String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String novoTexto = atual.substring(0, offset) + text + atual.substring(offset + length);

                    // Remove todos os não-números
                    String apenasNumeros = novoTexto.replaceAll("[^0-9]", "");

                    if (apenasNumeros.length() > 0) {
                        // Converte para centavos
                        double valor = Double.parseDouble(apenasNumeros) / 100.0;
                        // Formata o valor
                        DecimalFormat df = new DecimalFormat("R$ #,##0.00");
                        super.replace(fb, 0, fb.getDocument().getLength(), df.format(valor), attrs);
                    } else {
                        super.replace(fb, 0, fb.getDocument().getLength(), "", attrs);
                    }
                }
            }

            @Override
            public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }

            @Override
            public void remove(DocumentFilter.FilterBypass fb, int offset, int length)
                    throws BadLocationException {
                replace(fb, offset, length, "", null);
            }
        });
    }

    private static JScrollPane criarPainelHistorico() {
        areaHistorico = new JTextArea();
        areaHistorico.setEditable(false);
        areaHistorico.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaHistorico.setLineWrap(true);
        areaHistorico.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(areaHistorico);
        scroll.setBorder(BorderFactory.createTitledBorder("Histórico de Transações"));
        return scroll;
    }

    private static void adicionarDespesa() {
        try {
            String descricao = campoDescricao.getText().trim();
            String valorTexto = campoValor.getText().trim();
            String categoria = (String) categoriaDespesa.getSelectedItem();

            // Validações básicas
            if (descricao.isEmpty()) {
                mostrarErro("Por favor, digite uma descrição!");
                return;
            }

            if (valorTexto.isEmpty()) {
                mostrarErro("Por favor, digite um valor!");
                return;
            }

            // Remove R$ e converte vírgula para ponto
            valorTexto = valorTexto.replace("R$", "")
                    .replace(".", "")
                    .replace(",", ".")
                    .trim();

            double valorDespesa = Double.parseDouble(valorTexto);

            if (valorDespesa <= 0) {
                mostrarErro("O valor deve ser maior que zero!");
                return;
            }

            // Atualiza o saldo e adiciona a despesa
            saldo -= valorDespesa;
            historicoDespesas.add(0, new Despesa(descricao, valorDespesa, categoria));

            // Atualiza a interface e salva os dados
            atualizarUI();
            limparCampos();
            salvarDados();

            JOptionPane.showMessageDialog(null,
                    "Despesa adicionada com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            mostrarErro("Erro ao adicionar despesa. Verifique os valores informados.");
            e.printStackTrace();
        }
    }

    private static void atualizarUI() {
        labelSaldoAtual.setText(df.format(saldo));
        labelSaldoAtual.setForeground(saldo >= 0 ? COR_POSITIVO : COR_NEGATIVO);

        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM HH:mm");

        for (Despesa d : historicoDespesas) {
            sb.append(String.format("%s - %s\n", dtf.format(d.data), d.categoria));
            sb.append(String.format("%-30s %s\n", d.descricao, df.format(d.valor)));
            for (int i = 0; i < 40; i++) {
                sb.append("-");
            }
            sb.append("\n");
        }

        areaHistorico.setText(sb.toString());
    }

    private static void limparCampos() {
        campoDescricao.setText("");
        campoValor.setText("");
        categoriaDespesa.setSelectedIndex(0);
    }

    private static void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private static void exportarRelatorio() {
        // Implementar exportação de relatório
        JOptionPane.showMessageDialog(null, "Função de exportação será implementada em breve!");
    }

    private static void limparHistorico() {
        int opcao = JOptionPane.showConfirmDialog(null,
                "Deseja realmente limpar todo o histórico?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (opcao == JOptionPane.YES_OPTION) {
            historicoDespesas.clear();
            atualizarUI();
            salvarDados();
        }
    }

    private static void definirSalario() {
        try {
            String valorTexto = campoSalario.getText().trim();

            if (valorTexto.isEmpty()) {
                mostrarErro("Digite um valor para o salário!");
                return;
            }

            // Remove R$ e converte vírgula para ponto
            valorTexto = valorTexto.replace("R$", "")
                    .replace(".", "")
                    .replace(",", ".")
                    .trim();

            double novoSalario = Double.parseDouble(valorTexto);

            if (novoSalario < 0) {
                mostrarErro("O salário não pode ser negativo!");
                return;
            }

            saldo = novoSalario;
            atualizarUI();
            campoSalario.setText("");
            salvarDados();

            JOptionPane.showMessageDialog(null,
                    "Salário atualizado com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            mostrarErro("Erro ao definir salário. Verifique o valor informado.");
            e.printStackTrace();
        }
    }

    private static void salvarDados() {
        try (FileOutputStream fos = new FileOutputStream(ARQUIVO_DADOS);
                ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeDouble(saldo);
            oos.writeObject(new ArrayList<>(historicoDespesas));

        } catch (IOException e) {
            mostrarErro("Erro ao salvar os dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void carregarDados() {
        try {
            File arquivo = new File(ARQUIVO_DADOS);
            if (arquivo.exists()) {
                FileInputStream fis = new FileInputStream(arquivo);
                ObjectInputStream ois = new ObjectInputStream(fis);
                saldo = ois.readDouble();
                historicoDespesas.clear();
                @SuppressWarnings("unchecked")
                java.util.List<Despesa> loadedList = (java.util.List<Despesa>) ois.readObject();
                historicoDespesas.addAll(loadedList);
                ois.close();
                fis.close();
                atualizarUI();
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar os dados: " + e.getMessage());
        }
    }
}
