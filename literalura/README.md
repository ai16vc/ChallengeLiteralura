LiterAlura - Catalogo de Libros

Este proyecto es una aplicacion de consola desarrollada en Java como parte del Challenge Literalura del programa Oracle Next Education (ONE) en conjunto con Alura Latam. El objetivo principal es gestionar un catalogo de libros consumiendo datos de una API externa y persistiendo la informacion en una base de datos relacional.
Funcionalidades

    Buscar libro por titulo: Realiza una peticion a la API Gutendex, procesa el JSON y guarda el libro y su autor en la base de datos si no existen previamente.

    Listar libros registrados: Muestra todos los libros almacenados en la base de datos local con sus detalles.

    Listar autores registrados: Muestra la lista de todos los autores que han sido guardados a traves de las busquedas de libros.

    Listar autores vivos en un determinado año: Filtra los autores de la base de datos que se encontraban con vida en el año ingresado por el usuario.

    Listar libros por idioma: Permite filtrar y visualizar los libros registrados segun su codigo de idioma (es, en, fr, pt).

    Estadisticas de libros por idioma: Proporciona un conteo total de libros registrados para un idioma especifico utilizando consultas derivadas.

Tecnologias Utilizadas

    Java 17 o superior.

    Spring Boot: Framework principal para la gestion de la aplicacion.

    Spring Data JPA: Para la persistencia de datos y mapeo objeto-relacional.

    PostgreSQL: Sistema de gestion de base de datos relacional.

    Jackson: Libreria para la conversion de datos JSON a objetos Java.

    Maven: Herramienta de gestion de dependencias y construccion del proyecto.

Requisitos para la Ejecucion

    Configurar una base de datos en PostgreSQL.

    Actualizar el archivo src/main/resources/application.properties con las credenciales correspondientes:

        spring.datasource.url=jdbc:postgresql://localhost:5432/nombre_de_tu_bd

        spring.datasource.username=tu_usuario

        spring.datasource.password=tu_contraseña

    Ejecutar la aplicacion desde la clase LiteraluraApplication o mediante el comando mvn spring-boot:run.

Desarrollo y Aprendizaje

Durante el desarrollo de este proyecto se aplicaron conceptos avanzados de programacion orientada a objetos, consumo de APIs mediante HttpClient, manejo de excepciones para evitar el cierre inesperado del programa y el uso de Derived Queries en Spring Data JPA para realizar consultas optimizadas directamente en la base de datos.