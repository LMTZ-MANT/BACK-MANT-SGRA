package com.CLMTZ.Backend.util;

import com.CLMTZ.Backend.dto.academic.StudentLoadDTO;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExcelHelperReengineeringTest {

    private ByteArrayInputStream crearExcel(
            boolean xls, String telefono2) throws IOException {

        try (Workbook libro = xls
                ? new HSSFWorkbook()
                : new XSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            Sheet hoja = libro.createSheet("Estudiantes");

            hoja.createRow(0).createCell(0).setCellValue("Prueba SGRA");
            hoja.createRow(1).createCell(0).setCellValue("Estudiantes");

            Row encabezado = hoja.createRow(2);
            encabezado.createCell(0).setCellValue("ESTUDIANTE");
            encabezado.createCell(1).setCellValue("IDENTIFICACION");
            encabezado.createCell(2).setCellValue("EMAIL");
            encabezado.createCell(3).setCellValue("TELEFONO");
            encabezado.createCell(4).setCellValue("TELEFONO 2");

            Row fila = hoja.createRow(3);
            fila.createCell(0).setCellValue("ANA MARIA PEREZ LOPEZ");
            fila.createCell(1).setCellValue("PRUEBA001");
            fila.createCell(2).setCellValue("ana.prueba@example.com");
            fila.createCell(3).setCellValue("0000000001");
            fila.createCell(4).setCellValue(telefono2);

            libro.write(salida);

            return new ByteArrayInputStream(salida.toByteArray());
        }
    }

    private void verificarDatos(List<StudentLoadDTO> estudiantes,
                                String telefonoEsperado) {

        assertEquals(1, estudiantes.size());

        StudentLoadDTO estudiante = estudiantes.get(0);

        assertEquals("PRUEBA001", estudiante.getIdentificacion());
        assertEquals("ANA MARIA", estudiante.getNombres());
        assertEquals("PEREZ LOPEZ", estudiante.getApellidos());
        assertEquals("ana.prueba@example.com", estudiante.getCorreo());
        assertEquals(telefonoEsperado, estudiante.getTelefono());
        assertEquals("Software", estudiante.getCarreraTexto());
        assertEquals("Presencial", estudiante.getModalidadTexto());
    }

    @Test
    void lecturaXlsx() throws IOException {
        verificarDatos(
                ExcelHelper.readStudentsWithApachePoi(
                        crearExcel(false, "0000000002"),
                        "Software", "Presencial"),
                "0000000001 / 0000000002");
    }

    @Test
    void lecturaXls() throws IOException {
        verificarDatos(
                ExcelHelper.readStudentsWithEasyExcel(
                        crearExcel(true, "0000000002"),
                        "Software", "Presencial"),
                "0000000001 / 0000000002");
    }

    @Test
    void conservarTelefonoUnicoXlsx() throws IOException {
        verificarDatos(
                ExcelHelper.readStudentsWithApachePoi(
                        crearExcel(false, ""),
                        "Software", "Presencial"),
                "0000000001");
    }

    @Test
    void conservarTelefonoUnicoXls() throws IOException {
        verificarDatos(
                ExcelHelper.readStudentsWithEasyExcel(
                        crearExcel(true, ""),
                        "Software", "Presencial"),
                "0000000001");
    }
}