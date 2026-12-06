package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.api.dto.CatalogoRequest;
import com.proyecto.formsbackend.api.dto.CatalogoResponse;
import com.proyecto.formsbackend.excepcion.RecursoNoEncontradoException;
import com.proyecto.formsbackend.excepcion.ReglaNegocioException;
import com.proyecto.formsbackend.modelo.Catalogo;
import com.proyecto.formsbackend.modelo.TipoCatalogo;
import com.proyecto.formsbackend.repositorio.CanalRepository;
import com.proyecto.formsbackend.repositorio.CatalogoRepository;
import com.proyecto.formsbackend.repositorio.CuentaRepository;
import com.proyecto.formsbackend.repositorio.DireccionRepository;
import com.proyecto.formsbackend.repositorio.GerenteIcRepository;
import com.proyecto.formsbackend.repositorio.PaisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** CRUD genérico de los catálogos del formulario (HU15). */
@Service
public class CatalogoService {

    private final Map<TipoCatalogo, CatalogoRepository<? extends Catalogo>> repositorios =
            new EnumMap<>(TipoCatalogo.class);

    public CatalogoService(PaisRepository paises, DireccionRepository direcciones, GerenteIcRepository gerentes,
                           CuentaRepository cuentas, CanalRepository canales) {
        repositorios.put(TipoCatalogo.PAISES, paises);
        repositorios.put(TipoCatalogo.DIRECCIONES, direcciones);
        repositorios.put(TipoCatalogo.GERENTES, gerentes);
        repositorios.put(TipoCatalogo.CUENTAS, cuentas);
        repositorios.put(TipoCatalogo.CANALES, canales);
    }

    /** Convierte el segmento de la URL en un tipo de catálogo, o responde 404. */
    public TipoCatalogo resolverTipo(String ruta) {
        return TipoCatalogo.desdeRuta(ruta).orElseThrow(() -> new RecursoNoEncontradoException(
                "No existe el catálogo '" + ruta + "'. Valores válidos: paises, direcciones, gerentes, cuentas, canales."));
    }

    @Transactional(readOnly = true)
    public List<CatalogoResponse> listar(TipoCatalogo tipo, boolean soloActivos) {
        CatalogoRepository<Catalogo> repo = repo(tipo);
        List<Catalogo> elementos = soloActivos ? repo.findByActivoTrueOrderByNombreAsc() : repo.findAllByOrderByNombreAsc();
        return elementos.stream().map(CatalogoResponse::desdeEntidad).toList();
    }

    @Transactional
    public CatalogoResponse crear(TipoCatalogo tipo, CatalogoRequest request) {
        CatalogoRepository<Catalogo> repo = repo(tipo);
        String nombre = request.nombre().trim();
        if (repo.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un elemento de " + tipo.getEtiqueta() + " con ese nombre.");
        }
        Catalogo nuevo = tipo.nuevo(nombre);
        if (request.activo() != null) {
            nuevo.setActivo(request.activo());
        }
        return CatalogoResponse.desdeEntidad(repo.save(nuevo));
    }

    @Transactional
    public CatalogoResponse actualizar(TipoCatalogo tipo, Integer id, CatalogoRequest request) {
        CatalogoRepository<Catalogo> repo = repo(tipo);
        Catalogo elemento = buscar(tipo, id);
        String nombre = request.nombre().trim();
        if (repo.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException("Otro elemento de " + tipo.getEtiqueta() + " ya utiliza ese nombre.");
        }
        elemento.setNombre(nombre);
        if (request.activo() != null) {
            elemento.setActivo(request.activo());
        }
        return CatalogoResponse.desdeEntidad(repo.save(elemento));
    }

    /**
     * Devuelve un elemento activo para usarlo en el formulario de registro.
     * Los elementos desactivados se conservan en los RQ antiguos, pero no se pueden elegir en uno nuevo.
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public <T extends Catalogo> T obtenerActivo(TipoCatalogo tipo, Integer id) {
        Catalogo elemento = buscar(tipo, id);
        if (!elemento.isActivo()) {
            throw new ReglaNegocioException("El elemento de " + tipo.getEtiqueta() + " '"
                    + elemento.getNombre() + "' está desactivado.");
        }
        return (T) elemento;
    }

    private Catalogo buscar(TipoCatalogo tipo, Integer id) {
        return repo(tipo).findById(id).orElseThrow(() -> new RecursoNoEncontradoException(
                "No existe un elemento de " + tipo.getEtiqueta() + " con el ID " + id + "."));
    }

    @SuppressWarnings("unchecked")
    private CatalogoRepository<Catalogo> repo(TipoCatalogo tipo) {
        return (CatalogoRepository<Catalogo>) repositorios.get(tipo);
    }
}
