# CorelVersiones Android

Proyecto de desarrollo continuo, iniciado el 30 de octubre de 2026.

## Objetivo acordado

APK Android para recibir un CDR desde WhatsApp, convertirlo a una versión anterior dentro del celular y compartir el CDR resultante por WhatsApp. Sin computadora, servidor ni conversión a PDF. Conservar el original y no simular una conversión cambiando marcadores de versión.

## Punto de partida — 0.1 Laboratorio

Código en `app/src/main/java/com/imprentabrian/corelversiones`.

- [x] Proyecto Android separado del programa Windows y de VideoPlus.
- [x] Interfaz inicial azul/blanco con desplazamiento.
- [x] Selección de documentos y recepción de un archivo compartido.
- [x] Inspección local básica del contenedor ZIP/RIFF.
- [x] Lectura de versión declarada cuando está disponible.
- [x] Compilación de depuración y pruebas del inspector.
- [ ] Prueba en teléfono Android real y recepción desde WhatsApp.
- [ ] Motor de conversión CDR local. **Todavía no implementado ni demostrado.**
- [ ] Compartir un resultado realmente convertido.

## Etapas siguientes

### 0.2 — Viabilidad del motor

Prioridad principal. Reunir muestras de prueba con versiones conocidas y resultados de referencia. Evaluar bibliotecas, especificaciones y licencias; distinguir lectura de CDR de escritura de CDR. Documentar resultados reproducibles y limitaciones. Elegir el primer par de versiones solo después de demostrar que puede transformarse de verdad.

Criterio de avance: generar un CDR de versión anterior que se abra y permita editar los objetos del ejemplo en el programa destino. Si no se logra, registrar el impedimento y continuar la investigación sin anunciar conversión funcional.

### 0.3 — Prototipo de conversión

Integrar únicamente el par de versiones demostrado. Trabajo en segundo plano, mensajes de errores, progreso por etapas, salida separada y nombres sin sobrescritura. Verificar que el original conserve exactamente sus bytes.

### 0.4 — Flujo WhatsApp

Recibir, convertir, guardar y abrir el selector de compartir con permisos temporales de lectura del resultado. El usuario selecciona WhatsApp, contacto o grupo y confirma el envío. Probar también WhatsApp Business si se dispone de él.

### 0.5 — Estabilidad

Conservar sesión al girar pantalla, recuperación tras cerrar la aplicación, archivos grandes, varias versiones Android y documentos complejos. Registrar fidelidad y editabilidad por tipo de objeto y versión; no prometer resultados fuera de la matriz comprobada.

## Forma de continuar

Mantener aquí el código fuente y actualizar este archivo al finalizar cada mejora, junto con las pruebas realizadas. Mantener los APK de prueba identificados como Laboratorio. No publicar una versión como convertidor hasta demostrar y validar el motor.

La compilación y las limitaciones actuales están en `README.md`. No es necesario rehacer el proyecto para cada mejora.
