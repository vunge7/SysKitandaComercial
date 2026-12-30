package comercial.restaurante;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Unidades das receitas e conversão para a unidade em que o ingrediente está
 * no stock (receita em gramas, stock em kg). Entre grandezas diferentes (stock
 * em pacotes, receita em gramas) não há conversão automática: quem faz a ficha
 * diz quanto traz 1 unidade de stock.
 */
public enum UnidadeMedida {

    UNIDADE("Unidade", "un", "UN", 1),
    KG("Kilograma", "kg", "PESO", 1000),
    GRAMA("Grama", "g", "PESO", 1),
    LITRO("Litro", "L", "VOLUME", 1000),
    CENTILITRO("Centilitro", "cl", "VOLUME", 10),
    MILILITRO("Mililitro", "ml", "VOLUME", 1),
    METRO("Metro", "m", "COMPRIMENTO", 100),
    CENTIMETRO("Centímetro", "cm", "COMPRIMENTO", 1);

    public final String nome, abreviatura;
    private final String grandeza;
    private final double base;

    UnidadeMedida(String nome, String abreviatura, String grandeza, double base) {
        this.nome = nome;
        this.abreviatura = abreviatura;
        this.grandeza = grandeza;
        this.base = base;
    }

    /** Aceita os nomes da tabela unidade, com os erros que lá estão ("Militros"). O que não conhece é unidade. */
    public static UnidadeMedida de(String texto) {
        String t = texto == null ? "" : Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT).replace(".", "");
        if (t.equals("kg") || t.equals("kgs") || t.startsWith("kilo") || t.startsWith("quilo")) {
            return KG;
        }
        if (t.equals("g") || t.equals("gr") || t.equals("grs") || t.startsWith("grama")) {
            return GRAMA;
        }
        if (t.equals("ml") || t.startsWith("milil") || t.startsWith("militr")) {
            return MILILITRO;
        }
        if (t.equals("cl") || t.startsWith("centil")) {
            return CENTILITRO;
        }
        if (t.equals("l") || t.equals("lt") || t.equals("lts") || t.startsWith("litro")) {
            return LITRO;
        }
        if (t.equals("cm") || t.startsWith("centim")) {
            return CENTIMETRO;
        }
        if (t.equals("m") || t.equals("mt") || t.equals("mts") || t.startsWith("metro")) {
            return METRO;
        }
        return UNIDADE;
    }

    public boolean mesmaGrandeza(UnidadeMedida outra) {
        return grandeza.equals(outra.grandeza);
    }

    /** Quanto vale 1 desta unidade na unidade de stock (g → kg = 0,001). */
    public double factorPara(UnidadeMedida stock) {
        if (!mesmaGrandeza(stock)) {
            throw new IllegalArgumentException(nome + " não se converte em " + stock.nome);
        }
        return base / stock.base;
    }

    @Override
    public String toString() {
        return nome + " (" + abreviatura + ")";
    }
}
