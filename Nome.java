import java.util.Scanner;

public class Nome {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);

        System.out.print("Digite seu nome: ");
        String nome = leitor.nextLine();

        leitor.close();

        System.out.println("Bem vindo: " + nome);
    }
}