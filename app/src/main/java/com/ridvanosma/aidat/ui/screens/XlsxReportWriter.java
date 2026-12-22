package com.ridvanosma.aidat.ui.screens;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Writes a standards-based Office Open XML workbook without Android-specific dependencies. */
public final class XlsxReportWriter {
    private static final String XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";
    private static final String MAIN = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String OFFICE_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
    private static final String PACKAGE_REL = "http://schemas.openxmlformats.org/package/2006/relationships";
    private static final String TYPES = "http://schemas.openxmlformats.org/package/2006/content-types";
    private static final String MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.";
    private static final Pattern ESCAPE_TOKEN = Pattern.compile("(?i)_(?=x[0-9a-f]{4}_)");
    private final List<Sheet> sheets = new ArrayList<>();

    private static final class Sheet {
        final String name;
        final List<? extends List<?>> rows;

        Sheet(String name, List<? extends List<?>> rows) {
            this.name = name;
            this.rows = rows;
        }
    }

    public void worksheet(String name, List<? extends List<?>> rows) {
        if (name.isEmpty() || name.length() > 31 || name.matches(".*[\\\\/:?*\\[\\]].*")
                || name.startsWith("'") || name.endsWith("'")) {
            throw new IllegalArgumentException("Geçersiz çalışma sayfası adı: " + name);
        }
        for (Sheet sheet : sheets) {
            if (sheet.name.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Yinelenen çalışma sayfası: " + name);
            }
        }
        sheets.add(new Sheet(name, rows));
    }

    public void write(OutputStream output) throws IOException {
        if (sheets.isEmpty()) throw new IllegalStateException("Rapor boş");
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            add(zip, "[Content_Types].xml", contentTypes());
            add(zip, "_rels/.rels", XML + "<Relationships xmlns=\"" + PACKAGE_REL + "\">"
                    + relationship("rId1", "officeDocument", "xl/workbook.xml") + "</Relationships>");
            add(zip, "xl/workbook.xml", workbook());
            add(zip, "xl/_rels/workbook.xml.rels", workbookRelationships());
            add(zip, "xl/styles.xml", styles());
            for (int i = 0; i < sheets.size(); i++) {
                add(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", worksheetXml(sheets.get(i)));
            }
        }
    }

    private String contentTypes() {
        StringBuilder xml = new StringBuilder(XML)
                .append("<Types xmlns=\"").append(TYPES).append("\">")
                .append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
                .append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
                .append(override("/xl/workbook.xml", "sheet.main+xml"))
                .append(override("/xl/styles.xml", "styles+xml"));
        for (int i = 1; i <= sheets.size(); i++) {
            xml.append(override("/xl/worksheets/sheet" + i + ".xml", "worksheet+xml"));
        }
        return xml.append("</Types>").toString();
    }

    private static String override(String name, String type) {
        return "<Override PartName=\"" + name + "\" ContentType=\"" + MIME + type + "\"/>";
    }

    private String workbook() {
        StringBuilder xml = new StringBuilder(XML).append("<workbook xmlns=\"")
                .append(MAIN).append("\" xmlns:r=\"").append(OFFICE_REL)
                .append("\"><sheets>");
        for (int i = 0; i < sheets.size(); i++) {
            int id = i + 1;
            xml.append("<sheet name=\"").append(escape(sheets.get(i).name))
                    .append("\" sheetId=\"").append(id).append("\" r:id=\"rId")
                    .append(id).append("\"/>");
        }
        return xml.append("</sheets></workbook>").toString();
    }

    private String workbookRelationships() {
        StringBuilder xml = new StringBuilder(XML)
                .append("<Relationships xmlns=\"").append(PACKAGE_REL).append("\">");
        for (int i = 1; i <= sheets.size(); i++) {
            xml.append(relationship("rId" + i, "worksheet", "worksheets/sheet" + i + ".xml"));
        }
        xml.append(relationship("rId" + (sheets.size() + 1), "styles", "styles.xml"));
        return xml.append("</Relationships>").toString();
    }

    private static String relationship(String id, String type, String target) {
        return "<Relationship Id=\"" + id + "\" Type=\"" + OFFICE_REL + "/" + type
                + "\" Target=\"" + target + "\"/>";
    }

    private static String styles() {
        return XML + "<styleSheet xmlns=\"" + MAIN + "\">"
                + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"#,##0.00 &quot;TL&quot;\"/></numFmts>"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFD9EAD3\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/></cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>";
    }

    private static String worksheetXml(Sheet sheet) {
        StringBuilder xml = new StringBuilder(XML).append("<worksheet xmlns=\"").append(MAIN)
                .append("\"><sheetData>");
        for (int r = 0; r < sheet.rows.size(); r++) {
            List<?> row = sheet.rows.get(r);
            xml.append("<row r=\"").append(r + 1).append("\">");
            for (int c = 0; c < row.size(); c++) {
                Object value = row.get(c);
                String ref = columnName(c) + (r + 1);
                if (value instanceof BigDecimal) {
                    xml.append("<c r=\"").append(ref).append("\" s=\"2\"><v>")
                            .append(((BigDecimal) value).toPlainString()).append("</v></c>");
                } else if (value instanceof Number) {
                    xml.append("<c r=\"").append(ref).append("\"><v>")
                            .append(value).append("</v></c>");
                } else {
                    xml.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"");
                    if (r == 0) xml.append(" s=\"1\"");
                    xml.append("><is><t xml:space=\"preserve\">")
                            .append(escape(value == null ? "" : value.toString()))
                            .append("</t></is></c>");
                }
            }
            xml.append("</row>");
        }
        return xml.append("</sheetData></worksheet>").toString();
    }

    private static String columnName(int zeroBased) {
        StringBuilder name = new StringBuilder();
        int n = zeroBased + 1;
        while (n > 0) {
            n--;
            name.append((char) ('A' + n % 26));
            n /= 26;
        }
        return name.reverse().toString();
    }

    private static void add(ZipOutputStream zip, String path, String xml) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(xml.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String escape(String value) {
        // Preserve literal OOXML escape sequences instead of letting Excel interpret them.
        String text = ESCAPE_TOKEN.matcher(value).replaceAll("_x005F_");
        StringBuilder escaped = new StringBuilder(text.length());
        for (int i = 0; i < text.length();) {
            int ch = text.codePointAt(i);
            i += Character.charCount(ch);
            switch (ch) {
                case '&': escaped.append("&amp;"); break;
                case '<': escaped.append("&lt;"); break;
                case '>': escaped.append("&gt;"); break;
                case '"': escaped.append("&quot;"); break;
                case '\'': escaped.append("&apos;"); break;
                case '\r': escaped.append("&#13;"); break;
                default:
                    if (ch == 9 || ch == 10 || ch >= 32 && ch <= 0xD7FF
                            || ch >= 0xE000 && ch <= 0xFFFD || ch >= 0x10000 && ch <= 0x10FFFF) {
                        escaped.appendCodePoint(ch);
                    } else {
                        escaped.append('\uFFFD');
                    }
            }
        }
        return escaped.toString();
    }
}
