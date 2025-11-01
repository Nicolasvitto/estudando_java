import java.util.Scanner;

public class Exercicio_03 {
    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);

        System.out.print("digite a primeira nota: ");
        float nota1 = leitor.nextFloat();

        System.out.print("segunda nota: ");
        float nota2 = leitor.nextFloat();

        leitor.close();

        float media = (nota1 + nota2) / 2;

        System.out.println("media = " + media);

        if (4.5 < media) {

            System.out.println("APROVADO!");
        } else {
            System.out.println("REPROVADO!");
        }

    }

}