package com.proyecto.formsbackend.api;

import com.proyecto.formsbackend.api.dto.ErrorResponse;
import com.proyecto.formsbackend.excepcion.AccesoDenegadoException;
import com.proyecto.formsbackend.excepcion.ArchivoDemasiadoGrandeException;
import com.proyecto.formsbackend.excepcion.ArchivoInvalidoException;
import com.proyecto.formsbackend.excepcion.CredencialesInvalidasException;
import com.proyecto.formsbackend.excepcion.DatosInvalidosException;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Convierte cualquier error en un {@link ErrorResponse} con el código HTTP correcto.
 * Extiende ResponseEntityExceptionHandler para que los errores propios de Spring MVC
 * (405, 415, 413, 400 de parámetros, 404 de ruta...) conserven su código en vez de acabar en 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ----------------------------------------------------------- excepciones del negocio

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Object> noEncontrado(RecursoNoEncontradoException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Object> reglaNegocio(ReglaNegocioException ex) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({DatosInvalidosException.class, ArchivoInvalidoException.class})
    public ResponseEntity<Object> datosInvalidos(RuntimeException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ArchivoDemasiadoGrandeException.class)
    public ResponseEntity<Object> archivoGrande(ArchivoDemasiadoGrandeException ex) {
        return respuesta(HttpStatus.CONTENT_TOO_LARGE, ex.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Object> credenciales(CredencialesInvalidasException ex) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Object> accesoDenegado(AccesoDenegadoException ex) {
        return respuesta(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // ----------------------------------------------------------- seguridad

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> noAutenticado(AuthenticationException ex) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Debe iniciar sesión o su sesión expiró.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> sinPermiso(AccessDeniedException ex) {
        return respuesta(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta operación.");
    }

    // ----------------------------------------------------------- datos

    /** Respaldo ante carreras: p. ej. dos altas simultáneas con el mismo correo o nombre único. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integridad(DataIntegrityViolationException ex) {
        log.warn("Violación de integridad: {}", ex.getMostSpecificCause().getMessage());
        return respuesta(HttpStatus.CONFLICT, "La operación entra en conflicto con datos ya registrados.");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Object> ordenInvalido(PropertyReferenceException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "No se puede ordenar por '" + ex.getPropertyName() + "'.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> tipoIncorrecto(MethodArgumentTypeMismatchException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "El parámetro '" + ex.getName() + "' tiene un valor no válido.");
    }

    /** Último recurso: se registra completo en el log y al cliente no se le exponen detalles internos. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> errorGeneral(Exception ex) {
        log.error("Error no controlado", ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno al procesar la solicitud.");
    }

    // ----------------------------------------------------------- errores de Spring MVC

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (mensaje.isBlank()) {
            mensaje = "Los datos enviados no son válidos.";
        }
        return respuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        String mensaje = ex.getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return respuesta(HttpStatus.BAD_REQUEST, mensaje.isBlank() ? "Los datos enviados no son válidos." : mensaje);
    }

    /** Punto común de los demás errores de Spring MVC: conserva el código HTTP y traduce el mensaje. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        HttpStatus estado = HttpStatus.resolve(statusCode.value());
        if (estado == null) {
            estado = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return respuesta(estado, mensajeSpring(ex, estado));
    }

    private static String mensajeSpring(Exception ex, HttpStatus estado) {
        if (ex instanceof MaxUploadSizeExceededException) {
            return "El archivo supera el tamaño máximo permitido.";
        }
        if (ex instanceof HttpMessageNotReadableException) {
            return "El cuerpo JSON de la solicitud es inválido o está incompleto.";
        }
        if (ex instanceof MissingServletRequestParameterException m) {
            return "Falta el parámetro obligatorio '" + m.getParameterName() + "'.";
        }
        if (ex instanceof HttpRequestMethodNotSupportedException m) {
            return "El método " + m.getMethod() + " no está permitido en esta ruta.";
        }
        if (ex instanceof HttpMediaTypeNotSupportedException) {
            return "El tipo de contenido de la solicitud no está soportado.";
        }
        if (ex instanceof NoResourceFoundException n) {
            return "No existe la ruta /" + n.getResourcePath() + ".";
        }
        return estado.getReasonPhrase();
    }

    private static ResponseEntity<Object> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorResponse(
                LocalDateTime.now(), estado.value(), estado.getReasonPhrase(), mensaje));
    }
}
