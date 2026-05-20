package gestionstock;

final class DbConfig {
    static final String URL = valeurEnv(
            "GESTION_STOCK_DB_URL",
            "jdbc:mysql://localhost:3306/gestion_stock?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC"
    );
    static final String USER = valeurEnv("GESTION_STOCK_DB_USER", "root");
    static final String PASSWORD = valeurEnv("GESTION_STOCK_DB_PASSWORD", "root");

    private DbConfig() {
    }

    private static String valeurEnv(String nom, String valeurDefaut) {
        String valeur = System.getenv(nom);
        if (valeur == null || valeur.isBlank()) {
            return valeurDefaut;
        }
        return valeur;
    }
}
