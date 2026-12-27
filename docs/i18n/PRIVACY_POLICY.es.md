# Política de Privacidad — CrackGauge (`com.northfield.crackgauge`)

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** `maanindersinghsidhu@gmail.com`

## 1. Arquitectura sin conexión (Offline-First)
CrackGauge funciona 100% sin conexión para la comparación del ancho de grietas, la clasificación de vectores de corte, el triaje estructural, el registro de defectos por habitación y las exportaciones en CSV/texto. No se requiere cuenta ni inicio de sesión para utilizar las herramientas principales de inspección.

## 2. Cámara y Almacenamiento Local de Fotos
El permiso opcional `CAMERA` alimenta la superposición de retícula macro con linterna y le permite adjuntar placas fotográficas de defectos a su registro local de inspección por habitación. Las fotos se almacenan en el almacenamiento privado de la aplicación (`files/photos/`) y nunca se cargan automáticamente.

## 3. Funciones Pro Opcionales (Triaje de IA, Facturación y Sincronización en la Nube)
- **Facturación de Google Play:** Las suscripciones y desbloqueos de por vida son procesados directamente por Google Play Billing (`billing-ktx`). CrackGauge no recopila ni almacena detalles de tarjetas de pago.
- **Triaje de IA Gemini 2.5 Flash (Pro, Opt-In):** Cuando pulsa explícitamente **Triaje Fotográfico con IA** mientras está en línea, la placa de foto de grieta seleccionada y las mediciones de geometría calibradas se envían a través de Firebase AI Logic para generar orientación estructurada de triaje.
- **Sincronización en la Nube Multidispositivo (Pro, Opt-In):** Si opcionalmente inicia sesión con Google a través de Credential Manager, sus registros de propiedades, defectos, preferencias e historial de triaje de IA se sincronizan con su ruta privada bloqueada por inquilino en Cloud Firestore (`/users/{uid}/...` en la base de datos `crack-gauge` bajo el proyecto `fleet-02-maani`). Puede cerrar sesión en cualquier momento.

## 4. Retención y Eliminación de Datos
Todos los registros de inspección local se pueden eliminar dentro de la aplicación o desinstalando CrackGauge. Para solicitar la eliminación de los registros opcionales de sincronización en Cloud Firestore, envíe un correo electrónico a `maanindersinghsidhu@gmail.com`.

## 5. Descargo de Responsabilidad Informativa
CrackGauge proporciona triaje visual informativo alineado con las directrices de ASHI/ACI 224R y no sustituye una inspección estructural de un Ingeniero Profesional (PE) autorizado.
