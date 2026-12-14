package com.imprentabrian.corelversiones;

import java.io.*;
import java.util.zip.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

/** Read-only inspection; deliberately never rewrites version markers. */
public final class CdrInspector {
    public static String inspect(File file) throws IOException {
        byte[] header = new byte[12];
        try (InputStream in = new FileInputStream(file)) {
            int n = in.read(header);
            if (n < 12) throw new IOException("El archivo está incompleto.");
        }
        if (header[0]=='P' && header[1]=='K') {
            try (ZipFile zip = new ZipFile(file)) {
                if (zip.getEntry("content/root.dat") == null)
                    throw new IOException("El ZIP no contiene la estructura CDR esperada.");
                ZipEntry meta = zip.getEntry("META-INF/metadata.xml");
                if (meta == null) return "Contenedor CDR ZIP; versión no identificada";
                try (InputStream in = zip.getInputStream(meta)) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096]; int n;
                    while ((n=in.read(buffer))!=-1) {
                        if(out.size()+n>1024*1024) throw new IOException("Metadatos demasiado grandes.");
                        out.write(buffer,0,n);
                    }
                    Matcher m=Pattern.compile("<(?:[A-Za-z0-9_]+:)?CoreVersion>\\s*(\\d+)\\s*</(?:[A-Za-z0-9_]+:)?CoreVersion>").matcher(new String(out.toByteArray(),StandardCharsets.UTF_8));
                    if(m.find()) {
                        try { return "CDR ZIP · versión declarada v"+(Integer.parseInt(m.group(1))/100); }
                        catch(NumberFormatException e) { throw new IOException("Versión fuera de rango."); }
                    }
                    return "Contenedor CDR ZIP; versión no identificada";
                }
            }
        }
        if (new String(header,0,4,StandardCharsets.US_ASCII).equals("RIFF") &&
            new String(header,8,3,StandardCharsets.US_ASCII).equals("CDR"))
            return "Contenedor CDR RIFF; versión no identificada";
        throw new IOException("No se reconoce un contenedor CDR. La extensión no basta para validarlo.");
    }
}
