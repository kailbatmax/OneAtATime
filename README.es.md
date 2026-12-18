# 🔘 One at a time

**Un gestor minimalista de hábitos diarios y ciclos periódicos para Android.**  
*Sin cuentas. Sin suscripciones. 100 % offline y privado.*

🌎 **[Read in English (README.md)](README.md)**  

![Android](https://shields.io)
![Kotlin](https://shields.io)
![Material You](https://shields.io)
![Offline](https://shields.io)

---

## ✨ Filosofía del proyecto

**One at a time** nace con una idea simple: llevar el registro de tu constancia diaria y tus tareas periódicas no debería requerir vivir dentro de una aplicación compleja ni pagar suscripciones mensuales por funciones básicas. 

Todo está diseñado bajo el principio de **cero fricción**: entras en un segundo (o lo haces directo desde tu pantalla de inicio), das un toque y la aplicación se encarga de tus estadísticas y recordatorios.

---

## 🚀 Características principales

### ✅ Hábitos diarios con cero fricción
* **Marcado inmediato:** Tus actividades del día aparecen primero para registrarlas en un solo toque (o mantener pulsado para deshacer).
* **Dos modos de medición:** Hábitos simples (*una vez al día*) o con contador rápido `+ / -` (*varias veces al día*, como vasos de agua o páginas leídas).
* **Tres vistas visuales:** Alterna entre vista semanal, calendario mensual individual o cuadrícula de constancia extendida.
* **Notas del día (Mini Journaling):** Añade reflexiones breves a cualquier día de tu calendario.

### ⏳ Ciclos (Tareas periódicas tipo reloj de arena)
* **Anillos de estado:** Visualiza cuánto falta para vencer o cuántos días de retraso lleva una tarea recurrente (ej. *cambiar sábanas, respaldar el teléfono, mantenimiento*).
* **Reinicio automático:** Al marcar un ciclo como completado, su contador vuelve a empezar (con opción rápida de deshacer).
* **Notificaciones estilo alarma:** Configura hora exacta, repetición por intervalo o días fijos de la semana, tiempo de posponer y botones interactivos (*Marcar hecho / Posponer*) directo en la notificación.

### 📊 Progreso y Rewind Anual
* **Cuadrícula de Constancia:** Visualiza tu actividad por semanas y meses con navegación histórica por años.
* **Tarjeta compartible:** Exporta imágenes limpias de tu constancia o de tu **Rewind anual** en formato vertical listo para compartir.

### 🎨 Personalización y Diseño Nativo
* **Material 3 Expressive:** Soporte para colores dinámicos (*Material You*), tema monocromático y colores de acento personalizados.
* **Modo Negro Puro (AMOLED):** Fondo `#000000` absoluto con contornos opcionales, transparencias desenfocadas y patrones geométricos de fondo con control de grosor.
* **Integración total con Android:**
  * Widgets independientes para **Hábitos** y **Ciclos** con botón de deshacer.
  * Íconos adaptativos intercambiables compatibles con paleta dinámica.
  * Accesos directos desde el ícono (*App Shortcuts*).
  * Respuesta háptica nítida.

---

## 🔒 Privacidad y respaldos

* **Sin servidores ni rastreo:** Todos tus hábitos, ciclos y notas se almacenan localmente en tu dispositivo mediante **Room Database**.
* **Portabilidad total:** Exporta e importa copias de seguridad completas en formato `.json` cuando cambies de teléfono.
* **Modo Demo seguro:** Explora la app con datos de prueba temporales sin mezclar ni alterar tus registros reales.

---

## 📥 Instalación

1. Ve a la sección de [**Releases**](https://github.com/kailbatmax/OneAtATime/releases/tag/v1.0.0) de este repositorio.
2. Descarga el archivo `.apk` más reciente en tu teléfono Android.
3. Ábrelo desde tu gestor de archivos y permite la instalación desde fuentes desconocidas si el sistema lo solicita.

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Kotlin
* **Interfaz:** Jetpack Compose & Material 3
* **Persistencia:** Room Database & DataStore Preferences
* **Segundo plano:** WorkManager & AlarmManager
* **Widgets:** Jetpack Glance / AppWidget
* **CI/CD:** Compilación automatizada mediante GitHub Actions
