package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.modelo.Canal;
import com.proyecto.formsbackend.modelo.Cuenta;
import com.proyecto.formsbackend.modelo.Direccion;
import com.proyecto.formsbackend.modelo.GerenteIc;
import com.proyecto.formsbackend.modelo.Pais;
import com.proyecto.formsbackend.modelo.Plataforma;
import com.proyecto.formsbackend.modelo.Requerimiento;
import com.proyecto.formsbackend.modelo.Rol;
import com.proyecto.formsbackend.modelo.RolNombre;
import com.proyecto.formsbackend.modelo.TipoRequerimiento;
import com.proyecto.formsbackend.modelo.Usuario;
import com.proyecto.formsbackend.seguridad.UsuarioAutenticado;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDateTime;

/** Objetos de prueba para los tests unitarios (sin base de datos). */
final class Fixtures {

    private Fixtures() {
    }

    static Usuario usuario(long id, RolNombre rol) {
        Usuario u = new Usuario("Nombre" + id, "Apellido", "u" + id + "@luckyrq.test", "hash", new Rol(rol));
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    static UsuarioAutenticado actor(Usuario u) {
        return UsuarioAutenticado.desde(u);
    }

    static Requerimiento requerimiento(long id, Usuario solicitante) {
        Requerimiento r = new Requerimiento("RQ-" + id, TipoRequerimiento.RQ, Plataforma.WEB, "Descripción",
                new Pais("Perú"), new Direccion("Comercial"), new GerenteIc("Gerencia"), new Cuenta("Cuenta"),
                new Canal("AASS"), solicitante, false);
        ReflectionTestUtils.setField(r, "id", id);
        ReflectionTestUtils.setField(r, "fechaRegistro", LocalDateTime.of(2026, 12, 1, 9, 0).plusHours(id));
        return r;
    }
}
