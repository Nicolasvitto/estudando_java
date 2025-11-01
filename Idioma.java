import java.util.Locale;

public class Idioma {
    public static void main(String[] args) {
        Locale localePadrao = Locale.getDefault();

        System.out.println("Nome do Idioma: " + localePadrao.getDisplayLanguage());

    }
}
