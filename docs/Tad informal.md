# TAD RepositorioMuestras (informal)
 
## Proposito
 
Almacenar y administrar de forma dinamica las muestras (tweets) que alimentan
el pipeline: cargarlas, consultarlas por identificador, eliminarlas y recorrerlas.
 
## Datos
 
Coleccion dinamica de elementos Muestra. Cada Muestra tiene:
 
- id: entero unico
- texto: contenido del tweet
- label: clase real (0..3)
 
## Operaciones
 
- insertar(m): agrega una muestra nueva.
- eliminar(id): quita la muestra con ese id; indica si existia.
- buscar(id): devuelve la muestra o null si no existe.
- cantidad(): numero de muestras almacenadas.
- estaVacio(): indica si no hay muestras.
- recorrer(accion): aplica una accion a cada muestra en orden de insercion.
 
## Implementacion
 
ListaEnlazada con nodos manuales (java/src/list/ListaEnlazada.java).
 