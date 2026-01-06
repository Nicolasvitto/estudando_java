import java.util.Scanner;

public class Exercicio_06 {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);

        System.out.print("digite um numero: ");
        int numero = leitor.nextInt();

        leitor.close();

        int dobro = numero * 2;
        int triplo = numero * 3;
        double raiz = Math.sqrt(numero);

        System.out.println("o dobro de " + numero + " é " + dobro);
        System.out.println("o tripolo de " + numero + " é " + triplo);
        System.out.println("a raiz de " + numero + " é " + raiz);
    }
}
