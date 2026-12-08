# TAD RepositorioMuestras (formal)
 
    TAD RepositorioMuestras
 
    Datos:
        coleccion dinamica de Muestra
 
    Operaciones:
        insertar(m: Muestra)
        eliminar(id: int): boolean
        buscar(id: int): Muestra
        cantidad(): int
        estaVacio(): boolean
        recorrer(accion: Consumer<Muestra>)
 
    Invariantes:
        cantidad >= 0
        IDs unicos
        si cantidad == 0 entonces inicio == null y fin == null
        si cantidad > 0 entonces fin.siguiente == null
        el numero de nodos alcanzables desde inicio == cantidad
 
## insertar(m)
 
    Pre:
        m != null
        no existe m.id en el repositorio
    Post:
        existe(m.id)
        cantidad' = cantidad + 1
        m queda al final del recorrido
 
## eliminar(id)
 
    Pre:
        true
    Post:
        no existe(id)
        si existia(id): cantidad' = cantidad - 1 y retorna true
        si no existia(id): cantidad' = cantidad y retorna false
 
## buscar(id)
 
    Pre:
        true
    Post:
        si existe(id) retorna la muestra con ese id
        si no, retorna null
        el repositorio no cambia
 
## cantidad()
 
    Pre:
        true
    Post:
        retorna el numero de muestras; el repositorio no cambia
 
## estaVacio()
 
    Pre:
        true
    Post:
        retorna (cantidad == 0)
 
## recorrer(accion)
 
    Pre:
        accion != null
    Post:
        accion se aplico una vez a cada muestra en orden de insercion
        el repositorio no cambia
 