import argparse
import json
import os

import numpy as np
import pandas as pd
import torch
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix, f1_score
from transformers import AutoModelForSequenceClassification, AutoTokenizer

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
DATA = os.path.join(ROOT, "data")
RESULTS = os.path.join(ROOT, "results")
MODEL_DIR = os.path.join(ROOT, "python", "model_out")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--maxlen", type=int, default=64)
    p.add_argument("--batch", type=int, default=64)
    a = p.parse_args()

    os.makedirs(RESULTS, exist_ok=True)
    with open(os.path.join(DATA, "labels.txt"), encoding="utf-8") as f:
        labels = [l.strip() for l in f if l.strip()]

    te = pd.read_csv(os.path.join(DATA, "test.csv"))
    tok = AutoTokenizer.from_pretrained(MODEL_DIR)
    model = AutoModelForSequenceClassification.from_pretrained(MODEL_DIR)
    model.eval()

    textos = te["text"].astype(str).tolist()
    preds = []
    scores = []
    with torch.no_grad():
        for i in range(0, len(textos), a.batch):
            enc = tok(textos[i:i + a.batch], truncation=True, max_length=a.maxlen,
                      padding=True, return_tensors="pt")
            probs = torch.softmax(model(**enc).logits, dim=-1)
            conf, idx = probs.max(dim=-1)
            preds.extend(idx.tolist())
            scores.extend(conf.tolist())

    y = te["label"].to_numpy()
    yp = np.array(preds)
    ids = list(range(len(labels)))

    metricas = {
        "accuracy": float(accuracy_score(y, yp)),
        "f1_macro": float(f1_score(y, yp, average="macro")),
        "reporte": classification_report(y, yp, labels=ids, target_names=labels,
                                         output_dict=True, zero_division=0),
    }
    with open(os.path.join(RESULTS, "metrics.json"), "w", encoding="utf-8") as f:
        json.dump(metricas, f, indent=2)

    cm = confusion_matrix(y, yp, labels=ids)
    pd.DataFrame(cm, index=labels, columns=labels).to_csv(
        os.path.join(RESULTS, "confusion_matrix.csv"), index_label="real")

    with open(os.path.join(DATA, "predictions.tsv"), "w", encoding="utf-8") as f:
        f.write("id\tlabel\tpred\tscore\ttext\n")
        for i in range(len(te)):
            f.write(str(int(te["id"][i])) + "\t" + str(int(y[i])) + "\t" + str(preds[i])
                    + "\t" + format(scores[i], ".6f") + "\t" + textos[i].replace("\t", " ") + "\n")

    print("accuracy: " + format(metricas["accuracy"], ".4f"))
    print("f1_macro: " + format(metricas["f1_macro"], ".4f"))


if __name__ == "__main__":
    main()