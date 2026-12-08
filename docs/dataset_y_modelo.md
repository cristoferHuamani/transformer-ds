# Dataset, splits y modelo
 
## Dataset
 
TweetEval, subtarea emotion (Track C).
Fuente: https://huggingface.co/datasets/cardiffnlp/tweet_eval (config "emotion").
Idioma: ingles. Clases: anger, joy, optimism, sadness.
 
## Splits
 
Se usan los splits oficiales de TweetEval, sin re-particionar:
 
| Split      | Filas                                                      | Uso                                  |
|------------|------------------------------------------------------------|--------------------------------------|
| train      | ver salida de prepare_dataset.py (aprox. 3.3 mil)          | ajustar los pesos del modelo         |
| validation | ver salida de prepare_dataset.py (aprox. 370)              | elegir la mejor epoca (F1 macro)     |
| test       | 1421                                                       | evaluacion final, sin tocar al entrenar |
 
Razones:
- Los splits oficiales permiten comparar con resultados publicados.
- validation sirve para seleccionar el mejor checkpoint; asi el test se usa una sola vez
  y no se filtra informacion del test al modelo.
- Cada fila recibe un id propio (0..n-1) por split, que es la clave que usa el sistema Java.
 
## Modelo base
 
cardiffnlp/twitter-roberta-base (RoBERTa preentrenado sobre tweets).
 
- El dominio de preentrenamiento (tweets) coincide con el de la tarea: jerga,
  hashtags, menciones y texto corto.
- Es un Transformer de tamano base: se puede ajustar en CPU o Colab con un
  dataset pequeno.
- Alternativa liviana: distilroberta-base (python train.py --model distilroberta-base),
  mas rapida de entrenar y con menos memoria, a costa de algo de precision.
 
## Configuracion de entrenamiento (valores por defecto de train.py)
 
| Parametro        | Valor |
|------------------|-------|
| epocas           | 3     |
| batch size       | 16    |
| learning rate    | 2e-5  |
| longitud maxima  | 64 tokens |
| semilla          | 42    |
| criterio de mejor modelo | F1 macro en validation |
 
Ajustar esta tabla si se entreno con otros valores.
 
## Resultados (conjunto de prueba, 1421 muestras)
 
- Accuracy: 0.8318
- F1 macro: ver results/metrics.json
 
Observaciones de la matriz de confusion:
- anger es la clase mejor reconocida (504 de 558).
- optimism es la mas debil (76 de 123): es la clase con menos ejemplos.
- anger y sadness se confunden entre si (36 anger predichos como sadness
  y 43 sadness predichos como anger).
 