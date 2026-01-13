# 📚 LiterAlura - Challenge Alura

Bienvenido a **LiterAlura**, una aplicación de consola desarrollada como parte del desafío de Alura Latam. Esta herramienta permite gestionar un catálogo de libros interactuando con la API de [Gutendex](https://gutendex.com/) y persistiendo los datos en una base de datos relacional.

## 🚀 Descripción

El objetivo de este proyecto es construir un catálogo de libros que ofrezca interacción textual (vía consola) para realizar búsquedas, listar resultados y generar estadísticas. La aplicación consume datos de una API externa, los procesa y los almacena en una base de datos PostgreSQL, permitiendo consultas posteriores sin necesidad de conexión a internet para los datos ya cacheados.

## ✨ Funcionalidades

La aplicación cuenta con un menú interactivo con las siguientes opciones:

1.  **Buscar libro por título:** Consulta la API de Gutendex y guarda el libro y su autor en la base de datos si no existen.
2.  **Listar libros registrados:** Muestra todos los libros almacenados localmente.
3.  **Listar autores registrados:** Muestra todos los autores almacenados localmente.
4.  **Listar autores vivos en un determinado año:** Filtra autores que estaban vivos en el año ingresado.
5.  **Listar libros por idioma:** Filtra libros almacenados por su código de idioma (ej. 'es', 'en').
6.  **Top 10 libros más descargados:** Muestra el ranking de los libros más populares en la base de datos.
7.  **Buscar autor por nombre:** Busca un autor específico en la base de datos.
8.  **Generar estadísticas de descargas:** Muestra promedio, máximo, mínimo y total de descargas.
9.  **Listar autores nacidos después de un año:** Filtra autores por año de nacimiento.

## 🛠️ Tecnologías Utilizadas

*   **Java 17:** Lenguaje de programación principal.
*   **Spring Boot 3.5.4:** Framework para el desarrollo de la aplicación.
*   **Spring Data JPA:** Para la persistencia y manejo de la base de datos.
*   **PostgreSQL:** Base de datos relacional.
*   **Maven:** Gestor de dependencias.
*   **Jackson:** Para la deserialización de datos JSON de la API.
*   **Gutendex API:** Fuente de datos de libros.

## ⚙️ Configuración y Ejecución

### Prerrequisitos

*   Tener instalado **Java 17** o superior.
*   Tener instalado **PostgreSQL**.
*   Maven (opcional si usas el wrapper `mvnw` incluido).

### Pasos de Instalación

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/tu-usuario/literalura.git
    cd literalura
    ```

2.  **Configurar Base de Datos:**
    *   Crea una base de datos en PostgreSQL llamada `literalura`.
    *   Verifica la configuración en `src/main/resources/application.properties`. Por defecto está configurado así:
        ```properties
        spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
        spring.datasource.username=postgres
        spring.datasource.password=juan1234
        ```
    *   **Importante:** Asegúrate de cambiar `spring.datasource.username` y `spring.datasource.password` por tus propias credenciales de PostgreSQL si son diferentes.

3.  **Ejecutar la aplicación:**
    Puedes ejecutar el proyecto desde tu IDE favorito (IntelliJ, Eclipse) ejecutando la clase `LiterAluraApplication` o usando la terminal:

    En Windows:
    ```cmd
    ./mvnw spring-boot:run
    ```

    En Linux/Mac:
    ```bash
    ./mvnw spring-boot:run
    ```

## 📝 Uso

Al iniciar la aplicación, verás un menú en la consola. Ingresa el número de la opción deseada y presiona `Enter`. Sigue las instrucciones en pantalla para realizar búsquedas o consultas.

Ejemplo de menú:
```text
---------------------------------------------------
Elija la opción a través de su número:
1 - Buscar libro por título
2 - Listar libros registrados
...
0 - Salir
---------------------------------------------------
```

## ✒️ Autor

Proyecto desarrollado por **Juan Saul** como parte del programa One Next Education de Alura Latam.
