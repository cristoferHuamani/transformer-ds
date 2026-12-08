# Complejidad

n = numero de elementos de la estructura, k = numero de clases, m = elementos devueltos.

## Arreglos 1D (preds[], scores[], etiquetas[])

Se indexan por id de muestra (preds, scores) o por clase (etiquetas).

| Operacion                       | Tiempo | Nota                                   |
|---------------------------------|--------|----------------------------------------|
| acceso / escritura por indice   | O(1)   | acceso directo                         |
| recorrido completo              | O(n)   |                                        |
| redimensionar (duplicar tamano) | O(n)   | amortizado O(1) por insercion          |
| busqueda lineal de un valor     | O(n)   | solo si no se conoce el indice         |

Espacio: O(n). Se usan porque los ids son enteros densos y permiten acceso O(1)
a la prediccion precalculada de cada muestra.

## ListaEnlazada (con puntero al fin)

| Operacion          | Tiempo | Nota                              |
|--------------------|--------|-----------------------------------|
| insertar           | O(n)   | verifica id unico recorriendo     |
| insertarInicio     | O(n)   | verifica id unico recorriendo     |
| buscar             | O(n)   | recorrido lineal                  |
| eliminar           | O(n)   | busqueda + reenlace O(1)          |
| obtener(i)         | O(i)   |                                   |
| recorrer           | O(n)   |                                   |
| cantidad/estaVacio | O(1)   |                                   |

Espacio: O(n).

## ColaInferencia y PilaHistorial

| Operacion                          | Tiempo |
|------------------------------------|--------|
| encolar / desencolar / frente      | O(1)   |
| apilar / desapilar / tope          | O(1)   |
| tamano / estaVacia                 | O(1)   |

## AVLResultados (ordenado por score de confianza, desempate por id)

| Operacion         | Tiempo        | Nota                                     |
|-------------------|---------------|------------------------------------------|
| insertar          | O(log n)      | rotaciones O(1) por nivel                |
| contiene          | O(log n)      | altura <= 1.44 log2(n+2)                 |
| eliminar          | O(log n)      | sucesor inorden + rebalanceo             |
| minimo / maximo   | O(log n)      | extremo izquierdo / derecho              |
| mayores(k)        | O(log n + k)  | recorrido inorden inverso con poda       |
| enRango(min,max)  | O(log n + m)  | poda de subarboles fuera del rango       |
| inorden           | O(n)          |                                          |

Espacio: O(n).

Se ordena por score porque permite consultas que una lista o un arreglo no
resuelven bien: las predicciones mas confiables y las de baja confianza
(candidatas a revision manual).

## MatrizConfusion (k clases)

| Operacion                  | Tiempo |
|----------------------------|--------|
| agregar                    | O(1)   |
| accuracy                   | O(k)   |
| recall / precision         | O(k)   |
| toString                   | O(k^2) |

Espacio: O(k^2).

## ClienteTransformer

Cada prediccion en vivo es una peticion al proceso Python. El costo de la
inferencia depende del modelo (no de las estructuras) y se paga una vez por
muestra: N muestras en cola cuestan N inferencias.

## Carga completa

Cargar N muestras en la lista cuesta O(N^2) por la verificacion de id unico.
Procesar la cola cuesta O(N log N) por las inserciones en el AVL.