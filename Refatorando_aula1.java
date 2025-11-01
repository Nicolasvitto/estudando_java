import java.util.Scanner;

public class Refatorando_aula1 {
    public static void main(String[] args) {

        Scanner leitor = new Scanner(System.in);

        System.out.print("Coloque a temperatura em celsius (30,0) para convertemos para fahrenheit: ");
        double celsius = leitor.nextDouble();

        leitor.close();

        double fahrenheit = (celsius * 9 / 5.0) + 32;

        System.out.println(celsius + " celsius convertido para fahrenheit é " + fahrenheit);

    }
}
