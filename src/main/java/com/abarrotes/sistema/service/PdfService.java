package com.abarrotes.sistema.service;

import com.abarrotes.sistema.model.DetalleVenta;
import com.abarrotes.sistema.model.Producto;
import com.abarrotes.sistema.model.Venta;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class PdfService {
    private static final float PAGE_WIDTH = 842;
    private static final float PAGE_HEIGHT = 595;
    private static final float MARGIN = 34;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONTO;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        MONTO = new DecimalFormat("#,##0.00", symbols);
        MONTO.setRoundingMode(RoundingMode.HALF_UP);
    }

    public byte[] generarReporte(List<Producto> productos, List<Venta> ventas, BigDecimal valorInventario, BigDecimal totalVentas) {
        List<Page> paginas = new ArrayList<>();
        Page pagina = nuevaPagina(paginas, "REPORTE DE INVENTARIO Y VENTAS", periodo(ventas));
        pagina = agregarResumen(paginas, pagina, productos, ventas, valorInventario, totalVentas);
        pagina = agregarInventario(paginas, pagina, productos);
        pagina = agregarVentas(paginas, pagina, ventas);
        return construirPdf(paginas);
    }

    byte[] crearPdf(List<String> lineas) {
        List<Page> paginas = new ArrayList<>();
        Page pagina = nuevaPagina(paginas, "REPORTE DEL SISTEMA", "Documento de verificación");
        pagina.section("CONTENIDO");
        for (String linea : lineas) {
            if (pagina.y < 68) {
                pagina = nuevaPagina(paginas, "REPORTE DEL SISTEMA", "Continuación");
                pagina.section("CONTENIDO");
            }
            pagina.text(linea == null ? "" : linea, MARGIN + 8, pagina.y, 10, false, Color.DARK);
            pagina.y -= 18;
        }
        return construirPdf(paginas);
    }

    private Page agregarResumen(List<Page> paginas, Page pagina, List<Producto> productos, List<Venta> ventas,
                                BigDecimal valorInventario, BigDecimal totalVentas) {
        float top = 105;
        float gap = 12;
        float cardWidth = (CONTENT_WIDTH - gap * 3) / 4;
        int criticos = (int) productos.stream().filter(Producto::isStockCritico).count();
        pagina.card(MARGIN, top, cardWidth, "VALOR DEL INVENTARIO", moneda(valorInventario), Color.BLUE);
        pagina.card(MARGIN + cardWidth + gap, top, cardWidth, "VENTAS DEL PERIODO", moneda(totalVentas), Color.GREEN);
        pagina.card(MARGIN + (cardWidth + gap) * 2, top, cardWidth, "PRODUCTOS ACTIVOS", String.valueOf(productos.size()), Color.ORANGE);
        pagina.card(MARGIN + (cardWidth + gap) * 3, top, cardWidth, "STOCK CRÍTICO", String.valueOf(criticos), Color.RED);
        pagina.y = PAGE_HEIGHT - top - 82;
        return pagina;
    }

    private Page agregarInventario(List<Page> paginas, Page pagina, List<Producto> productos) {
        pagina.section("INVENTARIO ACTUAL");
        float[] widths = {30, 230, 105, 75, 55, 55, 80, 105};
        String[] headers = {"N°", "PRODUCTO", "CATEGORÍA", "PRECIO", "STOCK", "MÍN.", "ESTADO", "VALORIZACIÓN"};
        pagina.tableHeader(widths, headers);
        List<Producto> ordenados = new ArrayList<>(productos);
        ordenados.sort(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER));
        int index = 1;
        for (Producto producto : ordenados) {
            if (pagina.y < 64) {
                pagina = nuevaPagina(paginas, "REPORTE DE INVENTARIO Y VENTAS", "Continuación del inventario");
                pagina.section("INVENTARIO ACTUAL");
                pagina.tableHeader(widths, headers);
            }
            boolean critico = producto.isStockCritico();
            String categoria = producto.getCategoria() == null ? "Sin categoría" : producto.getCategoria().getNombre();
            String[] values = {
                    String.valueOf(index++),
                    producto.getNombre(),
                    categoria,
                    moneda(producto.getPrecioVenta()),
                    String.valueOf(producto.getStockActual()),
                    String.valueOf(producto.getStockMinimo()),
                    critico ? "CRÍTICO" : "NORMAL",
                    moneda(producto.getValorizacion())
            };
            pagina.inventoryRow(widths, values, index % 2 == 0, critico);
        }
        pagina.y -= 10;
        return pagina;
    }

    private Page agregarVentas(List<Page> paginas, Page pagina, List<Venta> ventas) {
        if (pagina.y < 150) {
            pagina = nuevaPagina(paginas, "REPORTE DE INVENTARIO Y VENTAS", "Detalle de ventas");
        }
        pagina.section("VENTAS DEL PERIODO");
        if (ventas.isEmpty()) {
            pagina.emptyMessage("No existen ventas para el periodo seleccionado.");
            return pagina;
        }
        float[] widths = {60, 125, 115, 275, 70, 100};
        String[] headers = {"VENTA", "FECHA", "USUARIO", "PRODUCTOS", "CANT.", "TOTAL"};
        pagina.tableHeader(widths, headers);
        int row = 0;
        for (Venta venta : ventas) {
            List<DetalleVenta> detalles = venta.getDetalles() == null ? List.of() : venta.getDetalles();
            int altura = Math.max(30, 18 + detalles.size() * 14);
            if (pagina.y - altura < 58) {
                pagina = nuevaPagina(paginas, "REPORTE DE INVENTARIO Y VENTAS", "Continuación de ventas");
                pagina.section("VENTAS DEL PERIODO");
                pagina.tableHeader(widths, headers);
            }
            String usuario = venta.getUsuario() == null ? "Sin usuario" : venta.getUsuario().getUsername();
            int cantidad = detalles.stream().map(DetalleVenta::getCantidad).filter(v -> v != null).mapToInt(Integer::intValue).sum();
            List<String> productos = new ArrayList<>();
            for (DetalleVenta detalle : detalles) {
                String nombre = detalle.getProducto() == null ? "Producto" : detalle.getProducto().getNombre();
                productos.add(nombre + " x" + detalle.getCantidad() + "  " + moneda(detalle.getSubtotal()));
            }
            if (productos.isEmpty()) {
                productos.add("Sin detalle");
            }
            String[] values = {
                    "#" + venta.getIdVenta(),
                    venta.getFecha() == null ? "-" : FECHA.format(venta.getFecha()),
                    usuario,
                    String.join("\n", productos),
                    String.valueOf(cantidad),
                    moneda(venta.getTotalVenta())
            };
            pagina.salesRow(widths, values, row++ % 2 == 1, altura);
        }
        return pagina;
    }

    private Page nuevaPagina(List<Page> paginas, String titulo, String subtitulo) {
        Page pagina = new Page();
        paginas.add(pagina);
        pagina.fillRect(0, 0, PAGE_WIDTH, 78, Color.NAVY);
        pagina.fillRect(MARGIN, 20, 42, 42, Color.ORANGE);
        pagina.text("AE", MARGIN + 11, PAGE_HEIGHT - 48, 15, true, Color.WHITE);
        pagina.text("ABARROTES EL AHORRO", MARGIN + 55, PAGE_HEIGHT - 34, 17, true, Color.WHITE);
        pagina.text(titulo, MARGIN + 55, PAGE_HEIGHT - 54, 10, false, Color.LIGHT_TEXT);
        pagina.text("Generado: " + FECHA.format(LocalDateTime.now()), PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 34, 8.5f, false, Color.WHITE, Align.RIGHT);
        pagina.text(subtitulo, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 54, 8.5f, false, Color.LIGHT_TEXT, Align.RIGHT);
        pagina.y = PAGE_HEIGHT - 96;
        return pagina;
    }

    private byte[] construirPdf(List<Page> paginas) {
        int pageCount = paginas.size();
        int regularFontObject = 3 + pageCount * 2;
        int boldFontObject = regularFontObject + 1;
        List<byte[]> objetos = new ArrayList<>();
        objetos.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            kids.append(3 + i * 2).append(" 0 R ");
        }
        objetos.add(bytes("<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>"));
        for (int i = 0; i < pageCount; i++) {
            Page pagina = paginas.get(i);
            pagina.footer(i + 1, pageCount);
            int pageObject = 3 + i * 2;
            int contentObject = pageObject + 1;
            objetos.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT + "] " +
                    "/Resources << /Font << /F1 " + regularFontObject + " 0 R /F2 " + boldFontObject + " 0 R >> >> " +
                    "/Contents " + contentObject + " 0 R >>"));
            byte[] contenido = pagina.content.toString().getBytes(StandardCharsets.ISO_8859_1);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            write(stream, bytes("<< /Length " + contenido.length + " >>\nstream\n"));
            write(stream, contenido);
            write(stream, bytes("\nendstream"));
            objetos.add(stream.toByteArray());
        }
        objetos.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objetos.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        write(pdf, bytes("%PDF-1.4\n%âãÏÓ\n"));
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < objetos.size(); i++) {
            offsets.add(pdf.size());
            write(pdf, bytes((i + 1) + " 0 obj\n"));
            write(pdf, objetos.get(i));
            write(pdf, bytes("\nendobj\n"));
        }
        int xref = pdf.size();
        write(pdf, bytes("xref\n0 " + (objetos.size() + 1) + "\n"));
        write(pdf, bytes("0000000000 65535 f \n"));
        for (Integer offset : offsets) {
            write(pdf, bytes(String.format("%010d 00000 n \n", offset)));
        }
        write(pdf, bytes("trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF"));
        return pdf.toByteArray();
    }

    private String periodo(List<Venta> ventas) {
        if (ventas == null || ventas.isEmpty()) {
            return "Sin ventas en el periodo";
        }
        LocalDateTime menor = ventas.stream().map(Venta::getFecha).filter(v -> v != null).min(LocalDateTime::compareTo).orElse(null);
        LocalDateTime mayor = ventas.stream().map(Venta::getFecha).filter(v -> v != null).max(LocalDateTime::compareTo).orElse(null);
        if (menor == null || mayor == null) {
            return "Todos los registros";
        }
        return "Periodo: " + FECHA_CORTA.format(menor) + " al " + FECHA_CORTA.format(mayor);
    }

    private String moneda(BigDecimal valor) {
        return "S/ " + MONTO.format(valor == null ? BigDecimal.ZERO : valor);
    }

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static String cortar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, Math.max(0, maximo - 1)).trim() + "…";
    }

    private static float anchoAproximado(String texto, float size) {
        return (texto == null ? 0 : texto.length()) * size * 0.49f;
    }

    private byte[] bytes(String texto) {
        return texto.getBytes(StandardCharsets.ISO_8859_1);
    }

    private void write(ByteArrayOutputStream salida, byte[] datos) {
        try {
            salida.write(datos);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
    }

    private enum Align {
        LEFT,
        CENTER,
        RIGHT
    }

    private record Color(float r, float g, float b) {
        private static final Color NAVY = new Color(0.09f, 0.16f, 0.24f);
        private static final Color BLUE = new Color(0.12f, 0.38f, 0.65f);
        private static final Color GREEN = new Color(0.10f, 0.52f, 0.34f);
        private static final Color ORANGE = new Color(0.94f, 0.49f, 0.14f);
        private static final Color RED = new Color(0.80f, 0.20f, 0.20f);
        private static final Color DARK = new Color(0.12f, 0.15f, 0.19f);
        private static final Color MUTED = new Color(0.40f, 0.44f, 0.49f);
        private static final Color WHITE = new Color(1f, 1f, 1f);
        private static final Color LIGHT_TEXT = new Color(0.82f, 0.87f, 0.92f);
        private static final Color LIGHT = new Color(0.96f, 0.97f, 0.98f);
        private static final Color BORDER = new Color(0.82f, 0.85f, 0.88f);
        private static final Color LIGHT_RED = new Color(1f, 0.92f, 0.92f);
        private static final Color LIGHT_GREEN = new Color(0.90f, 0.97f, 0.93f);
    }

    private static class Page {
        private final StringBuilder content = new StringBuilder();
        private float y;

        private void section(String title) {
            fillRect(MARGIN, PAGE_HEIGHT - y, CONTENT_WIDTH, 28, Color.NAVY);
            text(title, MARGIN + 11, y - 19, 10, true, Color.WHITE);
            y -= 38;
        }

        private void card(float x, float top, float width, String label, String value, Color accent) {
            fillRect(x, top, width, 64, Color.WHITE);
            strokeRect(x, top, width, 64, Color.BORDER, 0.7f);
            fillRect(x, top, 5, 64, accent);
            text(label, x + 15, PAGE_HEIGHT - top - 22, 7.5f, true, Color.MUTED);
            text(value, x + 15, PAGE_HEIGHT - top - 46, 16, true, Color.DARK);
        }

        private void tableHeader(float[] widths, String[] headers) {
            float top = PAGE_HEIGHT - y;
            float x = MARGIN;
            for (int i = 0; i < headers.length; i++) {
                fillRect(x, top, widths[i], 24, Color.BLUE);
                text(headers[i], x + 5, y - 16, 7.5f, true, Color.WHITE);
                x += widths[i];
            }
            y -= 24;
        }

        private void inventoryRow(float[] widths, String[] values, boolean alternate, boolean critical) {
            float top = PAGE_HEIGHT - y;
            Color background = critical ? Color.LIGHT_RED : alternate ? Color.LIGHT : Color.WHITE;
            float x = MARGIN;
            for (float width : widths) {
                fillRect(x, top, width, 21, background);
                strokeRect(x, top, width, 21, Color.BORDER, 0.35f);
                x += width;
            }
            x = MARGIN;
            for (int i = 0; i < values.length; i++) {
                Align align = i == 0 || i >= 3 ? Align.RIGHT : Align.LEFT;
                String value = values[i];
                if (i == 1) {
                    value = cortar(value, 42);
                } else if (i == 2) {
                    value = cortar(value, 18);
                }
                Color color = i == 6 ? (critical ? Color.RED : Color.GREEN) : Color.DARK;
                boolean bold = i == 1 || i == 6 || i == 7;
                float textX = align == Align.RIGHT ? x + widths[i] - 5 : x + 5;
                text(value, textX, y - 14, 7.5f, bold, color, align);
                x += widths[i];
            }
            y -= 21;
        }

        private void salesRow(float[] widths, String[] values, boolean alternate, int height) {
            float top = PAGE_HEIGHT - y;
            Color background = alternate ? Color.LIGHT : Color.WHITE;
            float x = MARGIN;
            for (float width : widths) {
                fillRect(x, top, width, height, background);
                strokeRect(x, top, width, height, Color.BORDER, 0.35f);
                x += width;
            }
            x = MARGIN;
            for (int i = 0; i < values.length; i++) {
                if (i == 3) {
                    String[] lines = values[i].split("\\n");
                    float lineY = y - 13;
                    for (String line : lines) {
                        text(cortar(line, 55), x + 5, lineY, 7.3f, false, Color.DARK);
                        lineY -= 13;
                    }
                } else {
                    Align align = i == 4 || i == 5 ? Align.RIGHT : Align.LEFT;
                    float textX = align == Align.RIGHT ? x + widths[i] - 5 : x + 5;
                    text(cortar(values[i], i == 2 ? 18 : 22), textX, y - 15, 7.6f, i == 0 || i == 5, Color.DARK, align);
                }
                x += widths[i];
            }
            y -= height;
        }

        private void emptyMessage(String value) {
            float top = PAGE_HEIGHT - y;
            fillRect(MARGIN, top, CONTENT_WIDTH, 48, Color.LIGHT);
            strokeRect(MARGIN, top, CONTENT_WIDTH, 48, Color.BORDER, 0.7f);
            text(value, PAGE_WIDTH / 2, y - 29, 10, false, Color.MUTED, Align.CENTER);
            y -= 58;
        }

        private void footer(int page, int total) {
            float lineY = 34;
            line(MARGIN, lineY, PAGE_WIDTH - MARGIN, lineY, Color.BORDER, 0.6f);
            text("Abarrotes El Ahorro  ·  Sistema de Inventario y Ventas", MARGIN, 18, 7.5f, false, Color.MUTED);
            text("Página " + page + " de " + total, PAGE_WIDTH - MARGIN, 18, 7.5f, true, Color.MUTED, Align.RIGHT);
        }

        private void fillRect(float x, float top, float width, float height, Color color) {
            float yPdf = PAGE_HEIGHT - top - height;
            content.append(color.r()).append(' ').append(color.g()).append(' ').append(color.b()).append(" rg\n")
                    .append(x).append(' ').append(yPdf).append(' ').append(width).append(' ').append(height).append(" re f\n");
        }

        private void strokeRect(float x, float top, float width, float height, Color color, float lineWidth) {
            float yPdf = PAGE_HEIGHT - top - height;
            content.append(color.r()).append(' ').append(color.g()).append(' ').append(color.b()).append(" RG\n")
                    .append(lineWidth).append(" w\n")
                    .append(x).append(' ').append(yPdf).append(' ').append(width).append(' ').append(height).append(" re S\n");
        }

        private void line(float x1, float y1, float x2, float y2, Color color, float lineWidth) {
            content.append(color.r()).append(' ').append(color.g()).append(' ').append(color.b()).append(" RG\n")
                    .append(lineWidth).append(" w\n")
                    .append(x1).append(' ').append(y1).append(" m ")
                    .append(x2).append(' ').append(y2).append(" l S\n");
        }

        private void text(String value, float x, float y, float size, boolean bold, Color color) {
            text(value, x, y, size, bold, color, Align.LEFT);
        }

        private void text(String value, float x, float y, float size, boolean bold, Color color, Align align) {
            String safe = value == null ? "" : value;
            float adjustedX = x;
            if (align == Align.CENTER) {
                adjustedX -= anchoAproximado(safe, size) / 2;
            } else if (align == Align.RIGHT) {
                adjustedX -= anchoAproximado(safe, size);
            }
            content.append("BT\n")
                    .append('/').append(bold ? "F2" : "F1").append(' ').append(size).append(" Tf\n")
                    .append(color.r()).append(' ').append(color.g()).append(' ').append(color.b()).append(" rg\n")
                    .append("1 0 0 1 ").append(adjustedX).append(' ').append(y).append(" Tm\n")
                    .append('(').append(escapar(safe)).append(") Tj\nET\n");
        }
    }
}
