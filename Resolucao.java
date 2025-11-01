import java.awt.Dimension;
import java.awt.Toolkit;

public class Resolucao {
    public static void main(String[] args) {

        Toolkit toolkit = Toolkit.getDefaultToolkit();

        Dimension resolucao = toolkit.getScreenSize();

        int largura = resolucao.width;

        int altura = resolucao.height;

        System.out.println("--- Resolução da Tela Principal ---");
        System.out.println("Largura (Width): " + largura + " pixels");
        System.out.println("Altura (Height): " + altura + " pixels");
        System.out.println("Resolução: " + largura + "x" + altura);
    }
}
