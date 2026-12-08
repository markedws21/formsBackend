package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.excepcion.AccesoDenegadoException;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Component;

@Component
public class PermisoRequerimiento {

    public void verificarLectura(Requerimiento rq, UsuarioAutenticado actor) {
        if (actor.esAnalista() && !rq.esSolicitante(actor.id())) {
            throw new AccesoDenegadoException("Solo puede consultar sus propios requerimientos.");
        }
    }

    public void verificarCambioEstado(Requerimiento rq, UsuarioAutenticado actor) {
        if (actor.esDesarrollador() && !rq.esResponsable(actor.id())) {
            throw new AccesoDenegadoException("Solo puede cambiar el estado de los requerimientos asignados a usted.");
        }
        if (actor.esAnalista()) {
            throw new AccesoDenegadoException("Los analistas no pueden cambiar el estado de un requerimiento.");
        }
    }
}
