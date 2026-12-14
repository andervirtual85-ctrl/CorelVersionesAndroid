package com.imprentabrian.corelversiones;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
    private TextView details;
    private Button pick, convert, share;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private boolean ready;
    private String selectedName="";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24,32,24,24); box.setBackgroundColor(Color.rgb(245,248,255));
        scroll.addView(box); setContentView(scroll);
        TextView title=new TextView(this); title.setText("CorelVersiones"); title.setTextSize(28); title.setTextColor(Color.rgb(22,76,161)); box.addView(title);
        TextView intro=new TextView(this); intro.setText("Laboratorio Android · 0.1\nArchivos locales, sin computadora ni servidor.\n\nEsta primera versión inspecciona archivos. La conversión CDR todavía está en investigación."); intro.setTextSize(16); box.addView(intro);
        pick=new Button(this); pick.setText("Elegir archivo CDR"); box.addView(pick);
        pick.setOnClickListener(v->{ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,10); });
        details=new TextView(this); details.setText("También puedes usar Compartir desde WhatsApp y elegir CorelVersiones. Si no aparece, guarda el documento y selecciónalo aquí."); details.setTextIsSelectable(true); details.setPadding(0,24,0,24); box.addView(details);
        TextView label=new TextView(this); label.setText("Versión que deseas obtener"); box.addView(label);
        Spinner target=new Spinner(this); target.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"X7 · v17","X6 · v16","X5 · v15","X3 · v13"})); box.addView(target);
        convert=new Button(this); convert.setText("Consultar conversión local"); convert.setEnabled(false); box.addView(convert);
        convert.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Motor pendiente de investigación").setMessage("Archivo: "+selectedName+"\nDestino: "+target.getSelectedItem()+"\n\nTodavía no existe un motor de conversión CDR validado en esta app. No se ha creado un archivo convertido ni modificado el original.").setPositiveButton("Entendido",null).show());
        share=new Button(this); share.setText("Compartir CDR convertido"); share.setEnabled(false); box.addView(share);
        TextView note=new TextView(this); note.setText("El envío se habilitará cuando exista una conversión real validada. No se comparte el original como si estuviera convertido."); box.addView(note);
        receive(getIntent());
    }
    @Override protected void onActivityResult(int request,int result,Intent data) { super.onActivityResult(request,result,data); if(request==10 && result==RESULT_OK && data!=null) importFile(data.getData()); }
    private void receive(Intent intent) {
        if(Intent.ACTION_SEND.equals(intent.getAction())) {
            Uri uri=intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if(uri!=null) importFile(uri);
        }
    }
    private void importFile(Uri uri) {
        if(uri==null || !"content".equals(uri.getScheme())) { details.setText("Selecciona un documento mediante el selector de archivos."); return; }
        ready=false; convert.setEnabled(false); pick.setEnabled(false); details.setText("Inspeccionando copia local…");
        worker.execute(()->{
            File copy=null;
            try {
                String name="documento.cdr";
                try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)) { if(c!=null && c.moveToFirst() && !c.isNull(0)) name=c.getString(0); }
                if(!name.toLowerCase(java.util.Locale.ROOT).endsWith(".cdr")) throw new IOException("Selecciona un archivo con extensión .cdr.");
                copy=File.createTempFile("cdr_",".cdr",getCacheDir()); long total=0;
                try(InputStream in=getContentResolver().openInputStream(uri); OutputStream out=new FileOutputStream(copy)) {
                    if(in==null) throw new IOException("No se pudo leer el documento.");
                    byte[] buffer=new byte[65536]; int n;
                    while((n=in.read(buffer))!=-1) { total+=n; if(total>200L*1024*1024) throw new IOException("El prototipo admite hasta 200 MB."); out.write(buffer,0,n); }
                }
                String result=CdrInspector.inspect(copy); String display=name; long bytes=total;
                runOnUiThread(()->{ if(isDestroyed()) return; selectedName=display; ready=true; details.setText(display+"\n"+bytes+" bytes\n"+result+"\n\nInspección básica: no confirma integridad ni compatibilidad. Original sin cambios."); convert.setEnabled(true); pick.setEnabled(true); });
            } catch(Exception e) { String error=e.getMessage(); runOnUiThread(()->{ if(!isDestroyed()) { details.setText("No se pudo inspeccionar: "+error); pick.setEnabled(true); } }); }
            finally { if(copy!=null) copy.delete(); }
        });
    }
    @Override protected void onDestroy() { worker.shutdown(); super.onDestroy(); }
}
