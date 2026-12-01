package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class EnvConfig {
	
	private static final Properties properties = new Properties();

    static {
        cargarEnv();
    }

    private static void cargarEnv() {

        String rutaConfigurada = System.getProperty("app.env");

        File archivoEnv;

        if (rutaConfigurada != null && !rutaConfigurada.isBlank()) {
            archivoEnv = new File(rutaConfigurada);
        } else {
            archivoEnv = buscarEnv(new File(System.getProperty("user.dir")));
        }

        if (archivoEnv == null || !archivoEnv.isFile()) {
            throw new RuntimeException(
                "No se encontró el archivo .env. Directorio de trabajo: "
                + System.getProperty("user.dir")
            );
        }

        try (FileInputStream fis = new FileInputStream(archivoEnv)) {
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar .env", e);
        }
    }

    private static File buscarEnv(File directorio) {

        while (directorio != null) {

            File archivo = new File(directorio, ".env");

            if (archivo.isFile()) {
                return archivo;
            }

            directorio = directorio.getParentFile();
        }

        return null;
    }

    public static String get(String clave) {
        return properties.getProperty(clave);
    }
}
