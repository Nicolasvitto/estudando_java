import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout; // Importa o gerenciador de layout
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class App {

    // O Label que será atualizado pelo clique dos botões
    private static JLabel labelMensagem;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            criarEMostrarGUI();
        });
    }

    private static void criarEMostrarGUI() {
        // 1. Configuração Básica da Janela
        JFrame frame = new JFrame("Janela com Botões");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Define o Layout da Janela para organizar os componentes
        frame.setLayout(new BorderLayout());

        // 2. Cria o Label
        labelMensagem = new JLabel("Clique em um botão abaixo!", JLabel.CENTER);

        // 3. Cria os Botões
        JButton botao1 = new JButton("Botão 1");
        JButton botao2 = new JButton("Botão 2");

        // 4. Adiciona Ação aos Botões (Event Handling)

        // Botão 1: Usa uma Expressão Lambda (forma moderna)
        botao1.addActionListener(e -> {
            labelMensagem.setText("Olá mundo!");
        });

        // Botão 2: Usa uma Classe Anônima (forma tradicional, útil para entender)
        botao2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                labelMensagem.setText("Você clicou no BOTÃO DOIS!");
            }
        });

        // 5. Organiza os Componentes na Janela

        // Adiciona o Label no topo (Norte) da janela
        frame.add(labelMensagem, BorderLayout.NORTH);

        // Cria um painel para segurar os botões
        // Um FlowLayout simples é o padrão para JPanels, ele os organiza em linha.
        javax.swing.JPanel painelBotoes = new javax.swing.JPanel();
        painelBotoes.add(botao1);
        painelBotoes.add(botao2);

        // Adiciona o painel de botões na parte de baixo (Sul) da janela
        frame.add(painelBotoes, BorderLayout.SOUTH);

        // 6. Finaliza e Mostra a Janela
        frame.pack(); // Ajusta o tamanho da janela ao conteúdo
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}