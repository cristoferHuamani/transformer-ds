# Arquitectura
 
## Pipeline de entrenamiento
 
    Dataset TweetEval (emotion)
        |
        v
    prepare_dataset.py  -> train.csv / validation.csv / test.csv
        |
        v
    Tokenizer -> Transformer preentrenado -> fine-tuning (train.py)
        |
        v
    evaluate.py -> metrics.json + confusion_matrix.csv + predictions.tsv
 
## Pipeline de inferencia (Java)
 
    predictions.tsv
        |
        v
    ListaEnlazada<Muestra>   (TAD RepositorioMuestras)
        |
        v
    ColaInferencia           (solicitudes pendientes, FIFO)
        |
        v
    Transformer (prediccion precalculada por evaluate.py)
        |
        v
    Prediccion --> PilaHistorial     (ultimas predicciones, LIFO)
              \--> AVLResultados     (indice por id: busqueda / eliminacion)
              \--> MatrizConfusion   (int[][] real vs predicho)
 
## Donde entra cada estructura
 
| Estructura       | Uso                                         |
|------------------|---------------------------------------------|
| TAD              | contrato del repositorio de muestras        |
| Lista enlazada   | almacena las muestras cargadas              |
| Arreglo 1D       | preds[] y scores[] indexados por id         |
| Cola             | solicitudes pendientes de inferencia        |
| Pila             | historial de las ultimas predicciones       |
| AVL              | indice de resultados por id                 |
| Matriz 2D        | matriz de confusion                         |
 
## Frontera con el Transformer
 
Los tensores y pesos los maneja PyTorch/Hugging Face. Las estructuras de datos
se construyen alrededor del modelo y no lo reimplementan.
 