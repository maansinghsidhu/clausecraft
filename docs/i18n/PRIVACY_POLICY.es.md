# Política de Privacidad — ClauseCraft

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  

## 1. Procesamiento local
ClauseCraft está diseñado para analizar contratos, NDA y declaraciones de trabajo directamente en tu dispositivo utilizando un motor de reglas offline y almacenamiento local Room/DataStore. El escaneo principal, el mapa de calor de riesgo de 8 pilares y el simulador de tarifas no requieren creación de cuentas ni conexión a Internet.

## 2. Funciones en la nube opcionales (Pro y Sincronización)
- **Análisis de revisión IA multimodal:** Solo cuando activas explícitamente el análisis Pro con Gemini 2.5 Flash AI, el extracto del contrato seleccionado, PDF o captura de pantalla se transmite de forma segura a través de HTTPS a Google Firebase AI Logic para generar la revisión.
- **Inicio de sesión opcional con Google y Sincronización:** Si decides iniciar sesión mediante Google Credential Manager, ClauseCraft se autentica frente a un inquilino dedicado de Identity Platform (`clausecraft-b1rp2`) y almacena los metadatos de tus contratos sincronizados estrictamente en tu ruta de usuario privada (`/users/{uid}/...`) en Cloud Firestore (`clausecraft`).
- **Google Play Billing:** Las suscripciones y compras vitalicias son procesadas por Google Play; Northfield Software LTD nunca recibe ni almacena números de tarjetas de pago.

## 3. Permisos y control de datos
ClauseCraft solicita cero permisos de ejecución sensibles (sin cámara, contactos o permisos de almacenamiento amplios). Las importaciones de documentos e imágenes utilizan el Framework de Acceso a Almacenamiento de Android (SAF) y el Selector de Fotos sin permisos. Puedes eliminar los acuerdos guardados dentro de la Bóveda o solicitar la eliminación de datos de la cuenta a través del [Portal de Privacidad de Northfield](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).
