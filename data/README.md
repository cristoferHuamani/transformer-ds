# Datos
 
Dataset: TweetEval, subtarea `emotion` (Track C).
Fuente: https://huggingface.co/datasets/cardiffnlp/tweet_eval
 
Clases: anger, joy, optimism, sadness.
 
Se descarga y prepara con:
 
    python python/prepare_dataset.py
 
Genera en esta carpeta: train.csv, validation.csv, test.csv, labels.txt.
El test no se usa en el fine-tuning, solo en evaluate.py.
`predictions.tsv` lo genera evaluate.py y lo consume el programa Java.
 
Detalle de splits y modelo: docs/dataset_y_modelo.md
 