import java.util.Scanner;

public class Exercicio_04 {
    public static void main(String[] args) {

        Scanner leitor = new Scanner(System.in);

        System.out.print("Digite o numero da tabuada: ");
        int tabuada = leitor.nextInt();
        leitor.close();

        int fooFor;

        for (fooFor = 0; fooFor < 11; fooFor++) {
            System.out.println(tabuada + " x " + fooFor + " = " + tabuada * fooFor);
        }
    }
}
