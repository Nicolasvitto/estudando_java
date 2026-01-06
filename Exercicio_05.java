import java.util.Scanner;
import java.lang.Math;

public class Exercicio_05 {
    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);

        System.out.print("digite o cateto oposto: ");
        double oposto = leitor.nextFloat();

        System.out.print("digite o cateto adjacente: ");
        double adjacente = leitor.nextFloat();

        leitor.close();

        double hipotenusa = Math.hypot(oposto, adjacente);

        String hipotenusaFormatada = String.format("%.1f", hipotenusa);

        System.out.println("o lado oposto é: " + oposto);

        System.out.println("O lado adjacente é: " + adjacente);

        System.out.println("e a hipotenusa é: " + hipotenusaFormatada);

    }
}
