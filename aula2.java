import java.util.Scanner;

public class aula2 {
    public static void main(String[] args) {

        Scanner leitor = new Scanner(System.in);

        // Pedir e ler uma String (Nome)
        System.out.print("Digite seu nome completo: ");
        String nomeCompleto = leitor.nextLine(); // nextLine() lê toda a linha de texto

        // Pedir e ler um int (Idade)
        System.out.print("Digite sua idade: ");
        int idade = leitor.nextInt(); // nextInt() lê um número inteiro

        // Pedir e ler um double (Altura)
        System.out.print("Digite sua altura (ex: 1.75): ");
        double altura = leitor.nextDouble(); // nextDouble() lê um número decimal

        // Imprimir as informações coletadas
        System.out.println("\n--- Dados Coletados ---");
        System.out.println("Nome: " + nomeCompleto);
        System.out.println("Idade: " + idade + " anos");
        System.out.println("Altura: " + altura + " metros");

        // FECHAR o Scanner após o uso é uma boa prática para liberar recursos.
        leitor.close();

    }
}
