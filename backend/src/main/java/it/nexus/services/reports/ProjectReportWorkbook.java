package it.nexus.services.reports;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import it.nexus.services.reports.ReportSheet.Column;

/**
 * Il file Excel del report di un progetto (US-1411, US-1412): un foglio per argomento, ognuno con il titolo, il
 * progetto, le date, la tabella con le voci e i loro valori e come si conta. Niente celle unite, che i lettori di schermo
 * leggono male. Larghezze fisse: {@code autoSizeColumn} misura i caratteri con i font di sistema, che nell'immagine di
 * produzione non ci sono.
 */
public final class ProjectReportWorkbook {

    private static final int LABEL_WIDTH = 60 * 256;
    private static final int VALUE_WIDTH = 16 * 256;
    private static final short TITLE_POINTS = 14;
    /** Altezza della riga con la spiegazione: il testo va a capo e Excel non la calcola da solo. Righe stimate corte. */
    private static final float LINE_POINTS = 15;
    private static final int LINE_CHARACTERS = 55;

    private final String projectName;
    private final LocalDate date;
    private final LocalDate from;

    /** @param from primo giorno dei numeri di un periodo; nullo = dall'inizio */
    public ProjectReportWorkbook(String projectName, LocalDate date, LocalDate from) {
        this.projectName = projectName;
        this.date = date;
        this.from = from;
    }

    public byte[] write(List<ReportSheet> sheets) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            workbook.getProperties().getCoreProperties().setCreator("NEXUS");
            workbook.getProperties().getCoreProperties().setTitle("Report " + projectName);
            Styles styles = new Styles(workbook);
            sheets.forEach(sheet -> write(workbook.createSheet(sheet.name()), sheet, styles));
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("Report del progetto non scritto", ex);
        }
    }

    private void write(Sheet target, ReportSheet sheet, Styles styles) {
        target.setColumnWidth(0, LABEL_WIDTH);
        for (int c = 0; c < sheet.columns().size(); c++) {
            target.setColumnWidth(c + 1, VALUE_WIDTH);
        }
        // in stampa una pagina in larghezza, anche con un nome di progetto molto lungo
        target.setFitToPage(true);
        target.getPrintSetup().setFitWidth((short) 1);
        target.getPrintSetup().setFitHeight((short) 0);
        int r = 0;
        text(target.createRow(r++), 0, sheet.name(), styles.title);
        // il nome in una cella sola: se è lungo continua sulla colonna dei numeri, vuota in questa riga
        text(target.createRow(r++), 0, "Progetto: " + projectName, styles.normal);
        if (sheet.period()) {
            Row since = target.createRow(r++);
            text(since, 0, "Dal", styles.normal);
            if (from == null) {
                text(since, 1, "inizio", styles.right);
            } else {
                date(since, from, styles);
            }
        }
        Row day = target.createRow(r++);
        text(day, 0, sheet.period() ? "Al" : "Alla data", styles.normal);
        date(day, date, styles);

        r++;
        Row header = target.createRow(r++);
        text(header, 0, "Voce", styles.header);
        for (int c = 0; c < sheet.columns().size(); c++) {
            text(header, c + 1, sheet.columns().get(c).header(), styles.headerRight);
        }
        for (ReportSheet.Line line : sheet.lines()) {
            Row row = target.createRow(r++);
            text(row, 0, line.label(), line.main() ? styles.bold : styles.normal);
            for (int c = 0; c < sheet.columns().size(); c++) {
                Number value = line.values().get(c);
                if (value != null) {
                    Cell cell = row.createCell(c + 1);
                    cell.setCellValue(value.doubleValue());
                    cell.setCellStyle((line.main() ? styles.boldNumbers : styles.numbers).get(sheet.columns().get(c)));
                }
            }
        }

        r++;
        text(target.createRow(r++), 0, "Come si conta", styles.bold);
        Row counting = target.createRow(r);
        counting.setHeightInPoints(LINE_POINTS * (sheet.counting().length() / LINE_CHARACTERS + 1));
        text(counting, 0, sheet.counting(), styles.wrapped);
    }

    private static void text(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static void date(Row row, LocalDate value, Styles styles) {
        Cell cell = row.createCell(1);
        cell.setCellValue(value);
        cell.setCellStyle(styles.date);
    }

    /**
     * Gli stili sono del file, non del foglio: si creano una volta. Ognuno dichiara il carattere: senza, LibreOffice ne
     * sceglie uno suo e il testo normale non somiglia al grassetto.
     */
    private static final class Styles {

        private final CellStyle title;
        private final CellStyle header;
        private final CellStyle headerRight;
        private final CellStyle normal;
        private final CellStyle bold;
        private final Map<Column, CellStyle> numbers = new EnumMap<>(Column.class);
        private final Map<Column, CellStyle> boldNumbers = new EnumMap<>(Column.class);
        private final CellStyle date;
        private final CellStyle right;
        private final CellStyle wrapped;

        Styles(XSSFWorkbook workbook) {
            Font normalFont = workbook.createFont();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints(TITLE_POINTS);

            title = style(workbook, titleFont);
            header = header(workbook, boldFont);
            headerRight = header(workbook, boldFont);
            headerRight.setAlignment(HorizontalAlignment.RIGHT);
            normal = style(workbook, normalFont);
            bold = style(workbook, boldFont);
            for (Column column : Column.values()) {
                short format = workbook.createDataFormat().getFormat(column.format());
                numbers.put(column, style(workbook, normalFont));
                numbers.get(column).setDataFormat(format);
                boldNumbers.put(column, style(workbook, boldFont));
                boldNumbers.get(column).setDataFormat(format);
            }
            right = style(workbook, normalFont);
            right.setAlignment(HorizontalAlignment.RIGHT);
            date = style(workbook, normalFont);
            date.setDataFormat(workbook.createDataFormat().getFormat("dd/mm/yyyy"));
            date.setAlignment(HorizontalAlignment.RIGHT);
            wrapped = style(workbook, normalFont);
            wrapped.setWrapText(true);
            wrapped.setVerticalAlignment(VerticalAlignment.TOP);
        }

        private static CellStyle style(XSSFWorkbook workbook, Font font) {
            CellStyle style = workbook.createCellStyle();
            style.setFont(font);
            return style;
        }

        private static CellStyle header(XSSFWorkbook workbook, Font font) {
            CellStyle style = style(workbook, font);
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setBorderBottom(BorderStyle.THIN);
            return style;
        }
    }
}
