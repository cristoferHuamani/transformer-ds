# Complejidad

n = numero de elementos de la estructura.

## ListaEnlazada (con puntero al fin)

| Operacion         | Tiempo | Nota                              |
|-------------------|--------|-----------------------------------|
| insertar          | O(n)   | verifica id unico recorriendo     |
| insertarInicio    | O(n)   | verifica id unico recorriendo     |
| buscar            | O(n)   | recorrido lineal                  |
| eliminar          | O(n)   | busqueda + reenlace O(1)          |
| obtener(i)        | O(i)   |                                   |
| recorrer          | O(n)   |                                   |
| cantidad/estaVacio| O(1)   |                                   |

Espacio: O(n).

## ColaInferencia y PilaHistorial

| Operacion                          | Tiempo |
|------------------------------------|--------|
| encolar / desencolar / frente      | O(1)   |
| apilar / desapilar / tope          | O(1)   |
| tamano / estaVacia                 | O(1)   |

## AVLResultados

| Operacion  | Tiempo   | Nota                          |
|------------|----------|-------------------------------|
| insertar   | O(log n) | rotaciones O(1) por nivel     |
| buscar     | O(log n) | altura <= 1.44 log2(n+2)      |
| eliminar   | O(log n) | sucesor inorden + rebalanceo  |
| inorden    | O(n)     |                               |

Espacio: O(n).

## MatrizConfusion (k clases)

| Operacion                  | Tiempo |
|----------------------------|--------|
| agregar                    | O(1)   |
| accuracy                   | O(k)   |
| recall / precision         | O(k)   |
| toString                   | O(k^2) |

Espacio: O(k^2).

## Carga completa

Cargar N muestras en la lista cuesta O(N^2) por la verificacion de id unico.
Con el indice AVL por id el costo baja a O(N log N) si se desea optimizar.