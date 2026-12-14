import com.imprentabrian.corelversiones.CdrInspector;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class InspectorTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory(Paths.get("tests"),"fixtures-");
        File cdr=dir.resolve("sample.cdr").toFile();
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(cdr))) {
            zip.putNextEntry(new ZipEntry("content/root.dat")); zip.write(new byte[]{1,2,3}); zip.closeEntry();
            zip.putNextEntry(new ZipEntry("META-INF/metadata.xml")); zip.write("<cdr:CoreVersion>2200</cdr:CoreVersion>".getBytes("UTF-8")); zip.closeEntry();
        }
        byte[] before=Files.readAllBytes(cdr.toPath());
        check(CdrInspector.inspect(cdr).contains("v22"));
        check(Arrays.equals(before,Files.readAllBytes(cdr.toPath())));
        File fake=dir.resolve("fake.cdr").toFile(); Files.write(fake.toPath(),"not a real CDR document".getBytes("UTF-8"));
        try { CdrInspector.inspect(fake); throw new AssertionError("Fake CDR accepted"); } catch(IOException expected) {}
        File zipFile=dir.resolve("unrelated.cdr").toFile();
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(zipFile))) { zip.putNextEntry(new ZipEntry("other")); zip.write(1); zip.closeEntry(); }
        try { CdrInspector.inspect(zipFile); throw new AssertionError("Unrelated ZIP accepted"); } catch(IOException expected) {}
        System.out.println("PASS ZIP metadata, original unchanged, invalid CDR rejected, unrelated ZIP rejected");
    }
}
