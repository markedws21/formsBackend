package com.proyecto.formsbackend.servicio;

import com.proyecto.formsbackend.modelo.Requerimiento;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta el histórico del analista a Excel con Apache POI (HU07 CA2). */
@Service
public class ExportacionService {

    private static final String[] COLUMNAS = {
            "Código", "Tipo", "Plataforma", "Estado", "Prioridad", "País", "Cuenta", "Canal",
            "Responsable", "Días", "Fecha inicio", "Fecha fin", "Fecha registro", "Descripción"
    };
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] exportarRequerimientos(List<Requerimiento> requerimientos) {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Histórico");
            CellStyle estiloCabecera = libro.createCellStyle();
            Font negrita = libro.createFont();
            negrita.setBold(true);
            estiloCabecera.setFont(negrita);

            Row cabecera = hoja.createRow(0);
            for (int i = 0; i < COLUMNAS.length; i++) {
                Cell celda = cabecera.createCell(i);
                celda.setCellValue(COLUMNAS[i]);
                celda.setCellStyle(estiloCabecera);
            }

            int fila = 1;
            for (Requerimiento r : requerimientos) {
                Row row = hoja.createRow(fila++);
                int c = 0;
                row.createCell(c++).setCellValue(r.getCodigo());
                row.createCell(c++).setCellValue(r.getTipo().name());
                row.createCell(c++).setCellValue(r.getPlataforma().name());
                row.createCell(c++).setCellValue(r.getEstado().name());
                row.createCell(c++).setCellValue(r.getPrioridad() == null ? "" : r.getPrioridad().name());
                row.createCell(c++).setCellValue(r.getPais().getNombre());
                row.createCell(c++).setCellValue(r.getCuenta().getNombre());
                row.createCell(c++).setCellValue(r.getCanal().getNombre());
                row.createCell(c++).setCellValue(r.getResponsable() == null ? "" : r.getResponsable().getNombreCompleto());
                Cell dias = row.createCell(c++);
                if (r.getDiasDesarrollo() != null) {
                    dias.setCellValue(r.getDiasDesarrollo());
                }
                row.createCell(c++).setCellValue(r.getFechaInicio() == null ? "" : r.getFechaInicio().format(FECHA));
                row.createCell(c++).setCellValue(r.getFechaFin() == null ? "" : r.getFechaFin().format(FECHA));
                row.createCell(c++).setCellValue(r.getFechaRegistro().format(FECHA_HORA));
                row.createCell(c).setCellValue(r.getDescripcion());
            }
            // Anchos fijos: autoSizeColumn requiere fuentes del sistema que no existen en contenedores mínimos.
            for (int i = 0; i < COLUMNAS.length - 1; i++) {
                hoja.setColumnWidth(i, 18 * 256);
            }
            hoja.setColumnWidth(COLUMNAS.length - 1, 80 * 256);
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo generar el archivo Excel.", ex);
        }
    }
}
