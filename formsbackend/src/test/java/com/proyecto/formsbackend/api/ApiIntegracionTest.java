package com.proyecto.formsbackend.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegracionTest {

    private static final String CLAVE = "Lucky2026!";
    private static final String COORDINADOR = "coordinador@luckyrq.test";
    private static final String ANALISTA1 = "analista1@luckyrq.test";
    private static final String ANALISTA2 = "analista2@luckyrq.test";
    private static final String DEV1 = "dev1@luckyrq.test";
    private static final String DEV2 = "dev2@luckyrq.test";

    @Autowired
    private MockMvc mvc;

    private String token(String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + CLAVE + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private <B extends AbstractMockHttpServletRequestBuilder<B>> B como(String email, B peticion) throws Exception {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token(email));
    }

    private MockMultipartHttpServletRequestBuilder formularioRq(MockMultipartFile... archivos) {
        MockMultipartHttpServletRequestBuilder builder = multipart("/api/requerimientos");
        for (MockMultipartFile archivo : archivos) {
            builder.file(archivo);
        }
        builder.param("tipo", "RQ")
                .param("plataforma", "WEB")
                .param("descripcion", "Agregar filtro por canal")
                .param("paisId", "1")
                .param("direccionId", "1")
                .param("gerenteIcId", "1")
                .param("cuentaId", "1")
                .param("canalId", "1")
                .param("copiaCorreo", "true");
        return builder;
    }

    @Test
    void cp01LoginValidoDevuelveTokenYRol() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + COORDINADOR + "\",\"password\":\"" + CLAVE + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.rol").value("COORDINADOR"));
    }

    @Test
    void cp02LoginConContrasenaIncorrectaDevuelve401SinToken() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + COORDINADOR + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos."))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void usuarioDesactivadoNoPuedeIniciarSesion() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"inactivo@luckyrq.test\",\"password\":\"" + CLAVE + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsString("desactivado")));
    }

    @Test
    void sinTokenDevuelve401ConFormatoUniforme() throws Exception {
        mvc.perform(get("/api/requerimientos/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.estado").value(401));
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meDevuelveElUsuarioAutenticado() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/auth/me")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ANALISTA1));
    }

    @Test
    void metodoNoPermitidoDevuelve405YNo500() throws Exception {
        mvc.perform(como(COORDINADOR, delete("/api/requerimientos/1")))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.estado").value(405));
    }

    @Test
    void cp03CrearUsuarioConCorreoDuplicadoDevuelve409() throws Exception {
        mvc.perform(como(COORDINADOR, post("/api/usuarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"Ana","apellidos":"Copia","email":"ANALISTA1@luckyrq.test",
                                 "password":"Clave12345","rol":"ANALISTA"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("analista1@luckyrq.test")));
    }

    @Test
    void coordinadorCreaUsuarioYEsePuedeIniciarSesion() throws Exception {
        mvc.perform(como(COORDINADOR, post("/api/usuarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombres":"Nuevo","apellidos":"Dev","email":"nuevo.dev@luckyrq.test",
                                 "password":"Lucky2026!","rol":"DESARROLLADOR"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/usuarios/")));

        mvc.perform(como("nuevo.dev@luckyrq.test", get("/api/auth/me")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("DESARROLLADOR"));
    }

    @Test
    void analistaNoPuedeGestionarUsuarios() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/usuarios")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarDesarrolladores() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/usuarios").param("rol", "DESARROLLADOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].rol", everyItem(is("DESARROLLADOR"))));
    }

    @Test
    void cp04RegistrarRqConAdjuntoCreaCodigoCorrelativoEnPendiente() throws Exception {
        var pdf = new MockMultipartFile("archivos", "detalle.pdf", "application/pdf", "contenido".getBytes());

        mvc.perform(como(ANALISTA1, formularioRq(pdf)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("RQ-0003"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.posicionCola").isNumber())
                .andExpect(jsonPath("$.adjuntos", hasSize(1)))
                .andExpect(jsonPath("$.adjuntos[0].nombreArchivo").value("detalle.pdf"))
                .andExpect(jsonPath("$.historial", hasSize(1)))
                .andExpect(jsonPath("$.historial[0].estadoNuevo").value("PENDIENTE"));
    }

    @Test
    void registrarRqSinCamposObligatoriosDevuelve400() throws Exception {
        mvc.perform(como(ANALISTA1, multipart("/api/requerimientos").param("tipo", "RQ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("descripcion")));
    }

    @Test
    void cp06AdjuntoMayorA10MbDevuelve413() throws Exception {
        var grande = new MockMultipartFile("archivos", "grande.pdf", "application/pdf",
                new byte[10 * 1024 * 1024 + 1]);

        mvc.perform(como(ANALISTA1, formularioRq(grande)))
                .andExpect(status().isContentTooLarge());
    }

    @Test
    void adjuntoConExtensionNoPermitidaDevuelve400() throws Exception {
        var exe = new MockMultipartFile("archivos", "virus.exe", "application/octet-stream", new byte[5]);

        mvc.perform(como(ANALISTA1, formularioRq(exe)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("extensión no permitida")));
    }

    @Test
    void coordinadorNoRegistraRequerimientos() throws Exception {
        mvc.perform(como(COORDINADOR, formularioRq()))
                .andExpect(status().isForbidden());
    }

    @Test
    void descargarAdjuntoDelRqPropio() throws Exception {
        var pdf = new MockMultipartFile("archivos", "detalle.pdf", "application/pdf", "PDF!".getBytes());
        String respuesta = mvc.perform(como(ANALISTA1, formularioRq(pdf)))
                .andReturn().getResponse().getContentAsString();
        String url = JsonPath.read(respuesta, "$.adjuntos[0].urlDescarga");

        mvc.perform(como(ANALISTA1, get(url)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("detalle.pdf")));
        mvc.perform(como(ANALISTA2, get(url)))
                .andExpect(status().isForbidden());
    }

    @Test
    void cp07AnalistaVeSoloSusRequerimientos() throws Exception {
        mvc.perform(como(ANALISTA2, get("/api/requerimientos/mis-rq")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requerimientos", hasSize(1)))
                .andExpect(jsonPath("$.requerimientos[0].codigo").value("INC-0001"))
                .andExpect(jsonPath("$.resumen.PENDIENTE").value(1))
                .andExpect(jsonPath("$.requerimientos[0].posicionCola").isNumber())
                .andExpect(jsonPath("$.requerimientos[0].totalCola").value(2));
    }

    @Test
    void misRqFiltraPorEstado() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/requerimientos/mis-rq").param("estado", "EN_PROCESO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requerimientos", hasSize(1)))
                .andExpect(jsonPath("$.requerimientos[0].codigo").value("RQ-0002"))
                .andExpect(jsonPath("$.resumen.PENDIENTE").value(1));
    }

    @Test
    void analistaNoPuedeVerDetalleDeOtroAnalista() throws Exception {
        mvc.perform(como(ANALISTA2, get("/api/requerimientos/1")))
                .andExpect(status().isForbidden());
    }

    @Test
    void detalleIncluyeLineaDeTiempo() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/requerimientos/2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("RQ-0002"))
                .andExpect(jsonPath("$.historial", hasSize(2)))
                .andExpect(jsonPath("$.responsable.nombre").value("Dario Desarrollador"));
    }

    @Test
    void detalleInexistenteDevuelve404() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/requerimientos/999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", containsString("999")));
    }

    @Test
    void exportarHistoricoDevuelveExcel() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/requerimientos/mis-rq/exportar")))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("spreadsheetml")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("historico-rq.xlsx")));
    }

    @Test
    void cp09AnalistaNoAccedeALaBandeja() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/requerimientos")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.estado").value(403));
    }

    @Test
    void bandejaPaginadaYFiltrada() throws Exception {
        mvc.perform(como(DEV1, get("/api/requerimientos")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.contenido", hasSize(3)));

        mvc.perform(como(COORDINADOR, get("/api/requerimientos")
                        .param("estado", "PENDIENTE").param("plataforma", "ERP")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].codigo").value("INC-0001"));

        mvc.perform(como(COORDINADOR, get("/api/requerimientos").param("responsableId", "4")))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].codigo").value("RQ-0002"));
    }

    @Test
    void bandejaFiltraRequerimientosSinAsignar() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/requerimientos").param("sinAsignar", "true")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(2))
                .andExpect(jsonPath("$.contenido[0].responsable").doesNotExist())
                .andExpect(jsonPath("$.contenido[1].responsable").doesNotExist());

        mvc.perform(como(COORDINADOR, get("/api/requerimientos")
                        .param("sinAsignar", "true").param("responsableId", "4")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No se puede filtrar por responsable y sin asignar a la vez."));
    }

    @Test
    void resumenDeLaBandejaCuentaPorEstadoYSinAsignar() throws Exception {
        mvc.perform(como(DEV1, get("/api/requerimientos/resumen")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.sinAsignar").value(2))
                .andExpect(jsonPath("$.porEstado.PENDIENTE").value(2))
                .andExpect(jsonPath("$.porEstado.EN_PROCESO").value(1))
                .andExpect(jsonPath("$.porEstado.VALIDACION").value(0))
                .andExpect(jsonPath("$.porEstado.TERMINADO").value(0))
                .andExpect(jsonPath("$.porEstado.CANCELADO").value(0));

        mvc.perform(como(COORDINADOR, get("/api/requerimientos/resumen")
                        .param("responsableId", "4").param("tipo", "RQ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.porEstado.EN_PROCESO").value(1))
                .andExpect(jsonPath("$.sinAsignar").value(1));

        mvc.perform(como(ANALISTA1, get("/api/requerimientos/resumen")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ordenarPorCampoInexistenteDevuelve400() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/requerimientos").param("sort", "noExiste")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cp10AsignarConFechaFinMenorAInicioDevuelve400() throws Exception {
        LocalDate hoy = LocalDate.now();
        mvc.perform(como(COORDINADOR, put("/api/requerimientos/1/asignacion"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"responsableId\":4,\"prioridad\":\"ALTA\",\"diasDesarrollo\":2,"
                                + "\"fechaInicio\":\"" + hoy + "\",\"fechaFin\":\"" + hoy.minusDays(1) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("fecha de fin")));
    }

    @Test
    void asignarRqPendienteGuardaPlanificacion() throws Exception {
        LocalDate hoy = LocalDate.now();
        mvc.perform(como(COORDINADOR, put("/api/requerimientos/1/asignacion"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"responsableId\":5,\"prioridad\":\"MEDIA\",\"diasDesarrollo\":3,"
                                + "\"fechaInicio\":\"" + hoy + "\",\"fechaFin\":\"" + hoy.plusDays(3) + "\","
                                + "\"estado\":\"EN_PROCESO\",\"observacion\":\"Se atenderá esta semana\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responsable.nombre").value("Elena Desarrolladora"))
                .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                .andExpect(jsonPath("$.historial", hasSize(2)));

        mvc.perform(como(ANALISTA1, get("/api/notificaciones/no-leidas/contador")))
                .andExpect(jsonPath("$.noLeidas").value(1));
    }

    @Test
    void cp11TransicionDesdeTerminadoEsRechazada() throws Exception {
        String dev1 = token(DEV1);
        for (String estado : new String[]{"VALIDACION", "TERMINADO"}) {
            mvc.perform(patch("/api/requerimientos/2/estado").header(HttpHeaders.AUTHORIZATION, "Bearer " + dev1)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"estado\":\"" + estado + "\"}"))
                    .andExpect(status().isOk());
        }
        mvc.perform(patch("/api/requerimientos/2/estado").header(HttpHeaders.AUTHORIZATION, "Bearer " + dev1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_PROCESO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("TERMINADO")));
    }

    @Test
    void cp12CambioDeEstadoRegistraHistorialYNotifica() throws Exception {
        mvc.perform(como(DEV1, patch("/api/requerimientos/2/estado"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VALIDACION\",\"observacion\":\"Listo para validar\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VALIDACION"))
                .andExpect(jsonPath("$.historial", hasSize(3)))
                .andExpect(jsonPath("$.historial[2].estadoAnterior").value("EN_PROCESO"))
                .andExpect(jsonPath("$.historial[2].observacion").value("Listo para validar"));

        mvc.perform(como(ANALISTA1, get("/api/notificaciones")))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigoRequerimiento").value("RQ-0002"));
    }

    @Test
    void desarrolladorNoCambiaEstadoDeRqAjeno() throws Exception {
        mvc.perform(como(DEV2, patch("/api/requerimientos/2/estado"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VALIDACION\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void estadoConValorInvalidoDevuelve400() throws Exception {
        mvc.perform(como(COORDINADOR, patch("/api/requerimientos/2/estado"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"INVENTADO\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void comentarioNotificaAlResponsableYSeMarcaLeida() throws Exception {
        mvc.perform(como(ANALISTA1, post("/api/requerimientos/2/comentarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"¿Aplica también al reporte semanal?\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autor.nombre").value("Ana Analista"));

        mvc.perform(como(ANALISTA1, get("/api/requerimientos/2/comentarios")))
                .andExpect(jsonPath("$", hasSize(1)));

        String dev1 = token(DEV1);
        String lista = mvc.perform(get("/api/notificaciones").header(HttpHeaders.AUTHORIZATION, "Bearer " + dev1))
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(lista, "$[0].id");

        mvc.perform(patch("/api/notificaciones/" + id + "/leida").header(HttpHeaders.AUTHORIZATION, "Bearer " + dev1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true));
        mvc.perform(get("/api/notificaciones/no-leidas/contador").header(HttpHeaders.AUTHORIZATION, "Bearer " + dev1))
                .andExpect(jsonPath("$.noLeidas").value(0));
    }

    @Test
    void comentarioVacioDevuelve400() throws Exception {
        mvc.perform(como(ANALISTA1, post("/api/requerimientos/2/comentarios"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void indicadoresDelCoordinador() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/reportes/indicadores")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequerimientos").value(3))
                .andExpect(jsonPath("$.porEstado.PENDIENTE").value(2))
                .andExpect(jsonPath("$.cargaPorDesarrollador", hasSize(1)))
                .andExpect(jsonPath("$.cargaPorDesarrollador[0].activos").value(1));

        mvc.perform(como(DEV1, get("/api/reportes/indicadores")))
                .andExpect(status().isForbidden());
    }

    @Test
    void catalogosParaElFormulario() throws Exception {
        mvc.perform(como(ANALISTA1, get("/api/catalogos/paises").param("soloActivos", "true")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mvc.perform(como(ANALISTA1, get("/api/catalogos/inexistente")))
                .andExpect(status().isNotFound());
    }

    @Test
    void catalogoDesactivadoNoSeOfreceNiSePuedeUsar() throws Exception {
        mvc.perform(como(COORDINADOR, put("/api/catalogos/paises/1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Perú\",\"activo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        mvc.perform(como(ANALISTA1, get("/api/catalogos/paises").param("soloActivos", "true")))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(como(ANALISTA1, formularioRq()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("desactivado")));
        mvc.perform(como(ANALISTA1, get("/api/requerimientos/1")))
                .andExpect(jsonPath("$.pais.nombre").value("Perú"));
    }

    @Test
    void crearElementoDeCatalogoDuplicadoDevuelve409() throws Exception {
        mvc.perform(como(COORDINADOR, post("/api/catalogos/canales"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"aass\"}"))
                .andExpect(status().isConflict());

        mvc.perform(como(COORDINADOR, post("/api/catalogos/canales"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Farmacias\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void jsonMalformadoDevuelve400() throws Exception {
        mvc.perform(como(COORDINADOR, put("/api/requerimientos/1/asignacion"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("JSON")));
    }

    @Test
    void idConFormatoIncorrectoDevuelve400() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/requerimientos/abc")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("id")));
    }

    @Test
    void tipoDeContenidoNoSoportadoDevuelve415() throws Exception {
        mvc.perform(como(COORDINADOR, post("/api/usuarios"))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hola"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        mvc.perform(como(COORDINADOR, get("/api/no-existe")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", containsString("api/no-existe")));
    }

    @Test
    void bandejaFiltraPorCodigoYFechas() throws Exception {
        LocalDate hoy = LocalDate.now();
        mvc.perform(como(COORDINADOR, get("/api/requerimientos")
                        .param("codigo", "inc").param("desde", hoy.toString()).param("hasta", hoy.toString())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].codigo").value("INC-0001"));

        mvc.perform(como(COORDINADOR, get("/api/requerimientos").param("hasta", hoy.minusDays(1).toString())))
                .andExpect(jsonPath("$.totalElementos").value(0));
    }

    @Test
    void agregarAdjuntoAUnRqExistente() throws Exception {
        var png = new MockMultipartFile("archivos", "captura.png", "image/png", new byte[]{1, 2, 3});

        mvc.perform(como(ANALISTA1, multipart("/api/requerimientos/1/adjuntos").file(png)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreArchivo").value("captura.png"));
    }

    @Test
    void marcarTodasLasNotificacionesComoLeidas() throws Exception {
        mvc.perform(como(DEV1, patch("/api/requerimientos/2/estado"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"VALIDACION\"}"))
                .andExpect(status().isOk());

        mvc.perform(como(ANALISTA1, patch("/api/notificaciones/leidas")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marcadas").value(1));
        mvc.perform(como(ANALISTA1, get("/api/notificaciones").param("soloNoLeidas", "true")))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void swaggerEsPublico() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }
}
