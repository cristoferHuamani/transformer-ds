# TransformerDS
 
Proyecto Final - Algoritmos y Estructuras de Datos (UTP).
Track C - TweetEval (emotion): clasificacion de emociones en tweets.
 
Un Transformer (fine-tuning) produce la prediccion; las estructuras de datos
propias (TAD, lista enlazada, cola, pila, AVL, arreglos, matriz) administran el sistema.
 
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
    java -cp out test.Tests
    java -cp out app.Main ../data
 
El repositorio incluye data/predictions.tsv y data/labels.txt, asi que la ejecucion
normal funciona sin entrenar.
 
Inferencia en vivo (la cola llama al modelo a traves de python/infer_server.py;
requiere el entorno virtual activado y el modelo entrenado):
 
    java -cp out app.Main ../data --live 50
 
Para probar el flujo sin el modelo (respuestas de prueba, no reales):
 
    java -cp out app.Main ../data --live 50 --stub
 
## Estructura
 
    docs/     TAD informal/formal, arquitectura, complejidad, dataset y modelo
    data/     datasets y predicciones
    java/     estructuras de datos propias + tests
    python/   preparacion, entrenamiento, evaluacion y servidor de inferencia
    results/  metricas y matriz de confusion
 
## Modelo base
 
cardiffnlp/twitter-roberta-base. Detalle en docs/dataset_y_modelo.md.
 