package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EnvConfig {
	
	private static final Properties properties = new Properties();

    static {
        cargarEnv();
    }

    private static void cargarEnv() {

        // 1. Una ruta puesta a mano con -Dapp.env manda sobre todo lo demas
        String rutaConfigurada = System.getProperty("app.env");
        if (rutaConfigurada != null && !rutaConfigurada.isBlank()) {
            cargarArchivo(new File(rutaConfigurada));
            return;
        }

        // 2. src/main/resources/.env: Eclipse lo copia a WEB-INF/classes, asi Tomcat lo encuentra
        //    en cualquier PC sin configurar nada (Tomcat no arranca en la carpeta del proyecto)
        try (InputStream enClasspath = EnvConfig.class.getClassLoader().getResourceAsStream(".env")) {
            if (enClasspath != null) {
                properties.load(enClasspath);
                return;
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar .env", e);
        }

        // 3. El .env antiguo en la carpeta del proyecto, para Run As > Java Application
        File archivoEnv = buscarEnv(new File(System.getProperty("user.dir")));
        if (archivoEnv == null) {
            throw new RuntimeException(
                "No se encontró el archivo .env. Copia src/main/resources/.env.example como "
                + "src/main/resources/.env, pon tu clave de MySQL y reinicia Tomcat."
            );
        }
        cargarArchivo(archivoEnv);
    }

    private static void cargarArchivo(File archivoEnv) {
        if (!archivoEnv.isFile()) {
            throw new RuntimeException("No existe el archivo .env indicado en -Dapp.env: " + archivoEnv);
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
