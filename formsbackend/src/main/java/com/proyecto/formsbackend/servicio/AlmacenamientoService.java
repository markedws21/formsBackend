package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.config.AppProperties;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class AlmacenamientoService {

    private final Path base;

    public AlmacenamientoService(AppProperties propiedades) {
        this.base = Path.of(propiedades.archivos().directorio()).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile archivo, String carpeta, String extension) {
        String relativa = carpeta + "/" + UUID.randomUUID() + "." + extension;
        Path destino = resolver(relativa);
        try (InputStream entrada = archivo.getInputStream()) {
            Files.createDirectories(destino.getParent());
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar el archivo adjunto.", ex);
        }
        return relativa;
    }

    public Resource cargar(String rutaRelativa) {
        Path archivo = resolver(rutaRelativa);
        if (!Files.isReadable(archivo)) {
            throw new RecursoNoEncontradoException("El archivo adjunto ya no está disponible en el almacén.");
        }
        return new FileSystemResource(archivo);
    }

    private Path resolver(String rutaRelativa) {
        Path ruta = base.resolve(rutaRelativa).normalize();
        if (!ruta.startsWith(base)) {
            throw new IllegalStateException("Ruta de archivo fuera del almacén: " + rutaRelativa);
        }
        return ruta;
    }
}
