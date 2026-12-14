# CorelVersiones Android — investigación 0.1

Plan de desarrollo y estado de las etapas: [PROYECTO.md](PROYECTO.md).

Código abierto bajo [licencia MIT](LICENSE): puedes descargarlo, modificarlo y redistribuirlo conservando el aviso de licencia. Para colaborar, consulta [CONTRIBUTING.md](CONTRIBUTING.md).

En GitHub, utiliza **Code → Download ZIP** para descargar el proyecto, o **Fork** para mantener tu propia versión. Los APK de prueba se publicarán por separado cuando estén disponibles; descargar el código no instala la aplicación.

Proyecto independiente del convertidor Windows y de VideoPlus. Objetivo: recibir un CDR compartido desde WhatsApp, bajar su versión dentro de Android y compartir el resultado, sin PC, servidor ni PDF.

## Estado real

Prototipo con interfaz azul/blanco desplazable, selector de archivos y recepción ACTION_SEND. Copia temporal privada de solo lectura, límite de 200 MB, inspección ZIP/RIFF y lectura acotada de CoreVersion. No solicita permiso de internet ni acceso general al almacenamiento. El original no se modifica. La copia temporal se elimina después de inspeccionar.

**No convierte CDR.** El botón de consulta informa que no existe motor validado. Compartir convertido permanece deshabilitado: no se cambia la versión declarada ni se entrega una copia del original como resultado. La inspección reconoce estructuras, no certifica validez ni fidelidad.

## Próxima investigación

1. Obtener muestras no confidenciales de varias versiones con resultados de referencia guardados por CorelDRAW: vectores, texto, páginas, imágenes y efectos.
2. Evaluar parsers y especificaciones disponibles, sus licencias y capacidad real de ESCRIBIR CDR antiguos. Poder leer CDR o exportar SVG no demuestra poder guardar CDR editable.
3. Probar un único par de versiones con objetos sencillos, verificando estructura, apertura y edición en CorelDRAW destino. No tocar marcadores de versión para simular conversión.
4. Solo tras demostrar el motor, integrar conversión en segundo plano, progreso, archivos de salida y compartir por URI temporal segura mediante FileProvider y el selector Android. El usuario elegirá WhatsApp y confirmará el envío.

Si no se encuentra un escritor CDR viable, documentar el bloqueo; no sustituirlo silenciosamente por PDF o conversión en servidor.

## Compilación

Abrir esta carpeta en Android Studio. AGP 8.7.3, Gradle 8.9, JDK 17, Android SDK 35; min Android 8.0 (API 26). Ejecutar `gradle :app:assembleDebug` si Gradle está disponible. El APK de depuración no es una publicación final.

No se ha comprobado en un teléfono físico ni en WhatsApp. La disponibilidad en Compartir depende del MIME que envíe la aplicación; el selector de documentos es la alternativa. Se recibe un archivo por vez. Durante una rotación, se puede volver a seleccionar el documento; la sesión todavía no persiste.

Validación local: `assembleDebug` compiló correctamente. Las pruebas Java del inspector pasan: metadatos ZIP, conservación exacta de bytes y rechazo de CDR falso/ZIP ajeno. Esto no valida conversión ni comportamiento en un celular. APK firmado con clave de depuración para pruebas, Android 8.0 o posterior.

Fuentes Android oficiales:
- https://developer.android.com/develop/ui/compose/sharing/receive
- https://developer.android.com/training/secure-file-sharing
