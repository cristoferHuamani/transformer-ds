# TransformerDS
 
Proyecto Final - Algoritmos y Estructuras de Datos (UTP).
Track C - TweetEval (emotion): clasificacion de emociones en tweets.
 
Un Transformer (fine-tuning) produce la prediccion; las estructuras de datos
propias (TAD, lista enlazada, cola, pila, AVL, matriz) administran el sistema.
 
## Integrantes
 
- Cristofer Adrian Huamani Mejia - U23304748
 
## Requisitos
 
- Python 3.10+
- JDK 17+
 
## Python
 
    python -m venv .venv
    .venv\Scripts\activate
    pip install -r python/requirements.txt
    python python/prepare_dataset.py
    python python/train.py
    python python/evaluate.py
 
Salidas: results/metrics.json, results/confusion_matrix.csv, data/predictions.tsv.
 
## Java
 
    cd java
    javac -d out -sourcepath src src/app/Main.java test/Tests.java
    java -cp out Tests
    java -cp out app.Main ../data
 
## Estructura
 
    docs/     TAD informal/formal, arquitectura, complejidad
    data/     datasets y predicciones
    java/     estructuras de datos propias + tests
    python/   preparacion, entrenamiento y evaluacion
    results/  metricas y matriz de confusion
 
## Modelo base
 
cardiffnlp/twitter-roberta-base (RoBERTa preentrenado sobre tweets).
Alternativa liviana: distilroberta-base (python train.py --model distilroberta-base).
 