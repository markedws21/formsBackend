package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.AdjuntoResponse;
import com.proyecto.formsbackend.config.AppProperties;
import com.proyecto.formsbackend.excepcion.ArchivoDemasiadoGrandeException;
import com.proyecto.formsbackend.excepcion.ArchivoInvalidoException;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.modelo.Adjunto;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.repositorio.AdjuntoRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adjuntos de los RQ: validación, guardado y descarga (HU04). */
@Service
public class AdjuntoService {

    private final AdjuntoRepository adjuntoRepository;
    private final AlmacenamientoService almacenamiento;
    private final long tamanoMaximo;
    private final List<String> extensiones;

    public AdjuntoService(AdjuntoRepository adjuntoRepository, AlmacenamientoService almacenamiento,
                          AppProperties propiedades) {
        this.adjuntoRepository = adjuntoRepository;
        this.almacenamiento = almacenamiento;
        this.tamanoMaximo = propiedades.archivos().tamanoMaximoBytes();
        this.extensiones = propiedades.archivos().extensiones().stream()
                .map(e -> e.toLowerCase(Locale.ROOT)).toList();
    }

    /** Valida todos los archivos antes de guardar nada (HU04 CA2). Las partes vacías se ignoran. */
    public void validar(List<MultipartFile> archivos) {
        for (MultipartFile archivo : noVacios(archivos)) {
            String nombre = nombreLimpio(archivo);
            if (archivo.getSize() > tamanoMaximo) {
                throw new ArchivoDemasiadoGrandeException("El archivo '" + nombre + "' supera el tamaño máximo de "
                        + (tamanoMaximo / (1024 * 1024)) + " MB.");
            }
            if (!extensiones.contains(extension(nombre))) {
                throw new ArchivoInvalidoException("El archivo '" + nombre + "' tiene una extensión no permitida. "
                        + "Extensiones permitidas: " + String.join(", ", extensiones) + ".");
            }
        }
    }

    @Transactional
    public List<AdjuntoResponse> guardar(Requerimiento rq, List<MultipartFile> archivos) {
        validar(archivos);
        List<AdjuntoResponse> guardados = new ArrayList<>();
        for (MultipartFile archivo : noVacios(archivos)) {
            String nombre = nombreLimpio(archivo);
            String ruta = almacenamiento.guardar(archivo, String.valueOf(rq.getId()), extension(nombre));
            Adjunto adjunto = adjuntoRepository.save(
                    new Adjunto(rq, nombre, ruta, archivo.getContentType(), archivo.getSize()));
            guardados.add(AdjuntoResponse.desdeEntidad(adjunto, rq.getId()));
        }
        return guardados;
    }

    @Transactional(readOnly = true)
    public List<AdjuntoResponse> listar(Long requerimientoId) {
        return adjuntoRepository.findByRequerimientoIdOrderByIdAsc(requerimientoId).stream()
                .map(a -> AdjuntoResponse.desdeEntidad(a, requerimientoId))
                .toList();
    }

    @Transactional(readOnly = true)
    public ArchivoDescarga descargar(Long requerimientoId, Long adjuntoId) {
        Adjunto adjunto = adjuntoRepository.findByIdAndRequerimientoId(adjuntoId, requerimientoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el adjunto " + adjuntoId + " en el requerimiento " + requerimientoId + "."));
        return new ArchivoDescarga(almacenamiento.cargar(adjunto.getRuta()), adjunto.getNombreArchivo(),
                adjunto.getTipoMime());
    }

    private static List<MultipartFile> noVacios(List<MultipartFile> archivos) {
        if (archivos == null) {
            return List.of();
        }
        return archivos.stream().filter(a -> a != null && !a.isEmpty()).toList();
    }

    private static String nombreLimpio(MultipartFile archivo) {
        String original = archivo.getOriginalFilename();
        String nombre = StringUtils.getFilename(StringUtils.cleanPath(original == null ? "" : original));
        if (nombre == null || nombre.isBlank()) {
            throw new ArchivoInvalidoException("El archivo adjunto no tiene nombre.");
        }
        return nombre;
    }

    private static String extension(String nombre) {
        String ext = StringUtils.getFilenameExtension(nombre);
        return ext == null ? "" : ext.toLowerCase(Locale.ROOT);
    }

    public record ArchivoDescarga(Resource recurso, String nombre, String tipoMime) {
    }
}
