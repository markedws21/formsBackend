package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.excepcion.AccesoDenegadoException;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Component;

/** Reglas de acceso a un RQ concreto que dependen del usuario, no solo de su rol. */
@Component
public class PermisoRequerimiento {

    /** Un analista solo puede ver sus propios RQ (HU08 CA3). Coordinador y desarrolladores ven todos. */
    public void verificarLectura(Requerimiento rq, UsuarioAutenticado actor) {
        if (actor.esAnalista() && !rq.esSolicitante(actor.id())) {
            throw new AccesoDenegadoException("Solo puede consultar sus propios requerimientos.");
        }
    }

    /** Un desarrollador solo puede cambiar el estado de los RQ asignados a él (HU11 CA3). */
    public void verificarCambioEstado(Requerimiento rq, UsuarioAutenticado actor) {
        if (actor.esDesarrollador() && !rq.esResponsable(actor.id())) {
            throw new AccesoDenegadoException("Solo puede cambiar el estado de los requerimientos asignados a usted.");
        }
        if (actor.esAnalista()) {
            throw new AccesoDenegadoException("Los analistas no pueden cambiar el estado de un requerimiento.");
        }
    }
}
