
//Você precisa criar um programa focado apenas em verificar 
//se a pessoa pode ou não beber legalmente, 
//baseando-se no limite de idade de 18 anos.

import java.util.Scanner;

public class Exercicio_02 {
    public static void main(String[] args) {
        Scanner leior = new Scanner(System.in);

        System.out.print("digite a sua idade: ");
        int idade = leior.nextInt();
        leior.close();

        if (idade >= 18) {
            System.out.println("você e maior de idade, pode beber");
        } else {
            System.out.println("você e menor de idade, não pode beber");
        }

    }
}
