```markdown
# 🐱‍💻 SNIFFER-Snitch

**SNIFFER-Snitch** es una aplicación de escritorio para el análisis y monitoreo de tráfico de red, construida con **Java**, **JavaFX** y **Pcap4J**. Permite capturar paquetes en tiempo real desde la interfaz de red, desglosar cabeceras de protocolos clave, exportar capturas en formato estándar `.pcap` y abrir archivos guardados para su inspección offline.

---

## ✨ Características principales

* **Captura en tiempo real:** Selecciona tu interfaz de red activa (Wi-Fi o Ethernet) e intercepta paquetes al instante.
* **Soporte multiprotocolo:**
  * **IPv4:** Filtrado, inspección de cabeceras de Capa 3 y ventana de detalles para tráfico **TCP**.
  * **IPv6:** Lectura dinámica de tramas Unicast/Multicast y direcciones MAC físicas.
  * **ARP:** Análisis a nivel de Capa 2 con resúmenes de operación (Request/Reply), direcciones MAC/IP y mapeo binario.
* **Visor Hexadecimal:** Inspección cruda (*hex dump*) de los bytes de cada paquete capturado.
* **Exportación a `.pcap`:** Guarda paquetes individuales como archivos de evidencia compatibles con herramientas como Wireshark.
* **Análisis Offline:** Abre archivos `.pcap` guardados desde el explorador de archivos; la aplicación detecta automáticamente el protocolo y redirige a la vista de análisis correspondiente (`IPv4`, `IPv6` o `ARP`).

---

## 🛠️ Tecnologías utilizadas

* **Lenguaje:** Java 17+
* **Interfaz gráfica:** JavaFX (FXML + CSS)
* **Captura y parsing de paquetes:** [Pcap4J](https://github.com/kaitoy/pcap4j)
* **Gestor de dependencias:** Maven

---

## 📋 Requisitos previos

1. **Java (JDK/JRE) 17 o superior** instalado en el sistema.
2. **Driver de captura de red** *(solo necesario para captura en tiempo real; el modo de análisis offline funciona únicamente con Java)*:
   * **Windows:** [Npcap](https://npcap.com/) (recomendado instalar en modo de compatibilidad con WinPcap).
   * **Linux / macOS:** `libpcap` (generalmente preinstalado o disponible mediante el gestor de paquetes).

---

## 🚀 Instalación y uso

### Opción 1: Ejecutar desde el `.jar`
Si tienes el archivo compilado `.jar`:
```bash
java -jar SNIFFER-Snitch.jar

```

*(En Windows también puedes abrirlo con doble clic si tienes asociados los archivos `.jar` a Java).*

### Opción 2: Clonar y ejecutar desde código fuente

1. Clona el repositorio:
```bash
git clone [https://github.com/TU_USUARIO/SNIFFER-Snitch.git](https://github.com/TU_USUARIO/SNIFFER-Snitch.git)
cd SNIFFER-Snitch

```


2. Abre el proyecto en **IntelliJ IDEA** (u otro IDE compatible con Maven).
3. Asegúrate de que las dependencias de Maven se hayan descargado correctamente.
4. Ejecuta la clase principal del proyecto.

---

## 📂 Estructura general del proyecto

```text
src/main/
├── java/com/javafx/sniffersnitch/
│   ├── controllers/      # Controladores de JavaFX (MainOptions, filtros IPv4/IPv6/ARP, etc.)
│   ├── models/network/   # Modelos de paquetes (NetworkPacket, IPv4, IPv6, ARP)
│   ├── services/         # CaptureService (motor de captura y procesamiento con Pcap4J)
│   └── utils/            # SceneManager y utilidades de navegación
└── resources/com/javafx/
    ├── views/            # Archivos FXML de la interfaz gráfica
    ├── css/              # Hojas de estilo
    └── images/           # Recursos visuales e íconos

```

---

## ⚠️ Aviso Legal y Exención de Responsabilidad

**SNIFFER-Snitch** ha sido desarrollado exclusivamente con fines **educativos, académicos, de diagnóstico y aprendizaje en ciberseguridad y redes**.

* **Uso autorizado:** El usuario debe utilizar esta herramienta únicamente en redes propias o en entornos donde cuente con autorización expresa y por escrito del propietario o administrador de la red.
* **Prohibición de uso indebido:** La interceptación, captura o análisis de tráfico de red sin consentimiento puede constituir una violación de la privacidad y un delito informático conforme a las leyes locales e internacionales.
* **Sin garantías:** El software se proporciona *"tal cual"*, sin garantías de ningún tipo, expresas o implícitas.
* **Responsabilidad:** El autor y los colaboradores de este proyecto no se hacen responsables por el mal uso, daños directos o indirectos, pérdidas de datos o consecuencias legales derivadas del uso de esta herramienta.

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo `LICENSE` para más detalles.

```

```
