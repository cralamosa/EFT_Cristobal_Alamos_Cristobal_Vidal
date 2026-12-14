package cl.motorsur.service;

public final class Validador {
    private Validador() { }

    public static String texto(String valor, String regex, String mensaje) {
        String v = valor.trim();
        if (!v.matches(regex)) throw new IllegalArgumentException(mensaje);
        return v;
    }

    public static int entero(String valor, int min, int max, String campo) {
        return (int) numero(texto(valor, "\\d{1,9}", campo + " debe ser un número entero."), min, max, campo);
    }

    public static double numero(String valor, double min, double max, String campo) {
        double n;
        try {
            n = Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un número.");
        }
        if (!(n >= min && n <= max))
            throw new IllegalArgumentException(campo + " debe estar entre " + formato(min) + " y " + formato(max) + ".");
        return n;
    }

    private static String formato(double n) {
        return java.math.BigDecimal.valueOf(n).stripTrailingZeros().toPlainString();
    }
}
