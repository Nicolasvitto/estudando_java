
// SupermercadoApp.java
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

import java.io.IOException;

public class SupermercadoApp {

    private static Compra compra = new Compra();

    public static void main(String[] args) throws IOException {
        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory();
        Screen screen = terminalFactory.createScreen();
        screen.startScreen();

        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("🛒 Supermercado Terminal");

        Panel panel = new Panel();
        panel.setLayoutManager(new GridLayout(1));

        Label titulo = new Label("Use as setas ↑ ↓ para navegar e Enter para selecionar.");
        panel.addComponent(titulo);

        ActionListBox menu = new ActionListBox(new TerminalSize(40, 5));
        menu.addItem("Adicionar Produto", () -> abrirTelaAdicionar(gui));
        menu.addItem("Listar Produtos", () -> abrirTelaListar(gui));
        menu.addItem("Mostrar Total", () -> abrirTelaTotal(gui));
        menu.addItem("Sair", window::close);

        panel.addComponent(menu);
        window.setComponent(panel);

        gui.addWindowAndWait(window);
        screen.stopScreen();
    }

    private static void abrirTelaAdicionar(MultiWindowTextGUI gui) {
        final BasicWindow addWindow = new BasicWindow("Adicionar Produto");
        Panel panel = new Panel(new GridLayout(2));

        panel.addComponent(new Label("Nome:"));
        TextBox nomeBox = new TextBox();
        panel.addComponent(nomeBox);

        panel.addComponent(new Label("Preço:"));
        TextBox precoBox = new TextBox();
        panel.addComponent(precoBox);

        Button salvar = new Button("Salvar", () -> {
            try {
                String nome = nomeBox.getText();
                double preco = Double.parseDouble(precoBox.getText());
                compra.adicionarProduto(new Produto(nome, preco));
                MessageDialog.showMessageDialog(gui, "Sucesso", "Produto adicionado!");
                addWindow.close();
            } catch (NumberFormatException e) {
                MessageDialog.showMessageDialog(gui, "Erro", "Preço inválido!");
            }
        });

        Button cancelar = new Button("Cancelar", addWindow::close);

        panel.addComponent(new EmptySpace());
        panel.addComponent(new EmptySpace());
        panel.addComponent(salvar);
        panel.addComponent(cancelar);

        addWindow.setComponent(panel);
        gui.addWindowAndWait(addWindow);
    }

    private static void abrirTelaListar(MultiWindowTextGUI gui) {
        final BasicWindow listWindow = new BasicWindow("Lista de Produtos");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        if (compra.isVazia()) {
            panel.addComponent(new Label("Nenhum produto adicionado."));
        } else {
            for (Produto p : compra.getProdutos()) {
                panel.addComponent(new Label(p.toString()));
            }
        }

        panel.addComponent(new EmptySpace());
        Button voltar = new Button("Voltar", listWindow::close);
        panel.addComponent(voltar);

        listWindow.setComponent(panel);
        gui.addWindowAndWait(listWindow);
    }

    private static void abrirTelaTotal(MultiWindowTextGUI gui) {
        final BasicWindow totalWindow = new BasicWindow("Total da Compra");
        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));

        double total = compra.calcularTotal();
        panel.addComponent(new Label("Total: R$ " + String.format("%.2f", total)));
        panel.addComponent(new EmptySpace());
        Button voltar = new Button("Voltar", totalWindow::close);
        panel.addComponent(voltar);

        totalWindow.setComponent(panel);
        gui.addWindowAndWait(totalWindow);
    }
}

