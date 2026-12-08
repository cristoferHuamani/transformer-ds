import argparse
import os

import numpy as np
import pandas as pd
from datasets import Dataset
from sklearn.metrics import accuracy_score, f1_score
from transformers import (
    AutoModelForSequenceClassification,
    AutoTokenizer,
    DataCollatorWithPadding,
    Trainer,
    TrainingArguments,
    set_seed,
)

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
DATA = os.path.join(ROOT, "data")
MODEL_DIR = os.path.join(ROOT, "python", "model_out")


def metricas(eval_pred):
    logits, labels = eval_pred
    preds = np.argmax(logits, axis=-1)
    return {
        "accuracy": accuracy_score(labels, preds),
        "f1_macro": f1_score(labels, preds, average="macro"),
    }


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--model", default="cardiffnlp/twitter-roberta-base")
    p.add_argument("--epochs", type=float, default=3)
    p.add_argument("--batch", type=int, default=16)
    p.add_argument("--lr", type=float, default=2e-5)
    p.add_argument("--maxlen", type=int, default=64)
    p.add_argument("--seed", type=int, default=42)
    a = p.parse_args()

    set_seed(a.seed)
    with open(os.path.join(DATA, "labels.txt"), encoding="utf-8") as f:
        labels = [l.strip() for l in f if l.strip()]

    tr = pd.read_csv(os.path.join(DATA, "train.csv"))
    va = pd.read_csv(os.path.join(DATA, "validation.csv"))

    tok = AutoTokenizer.from_pretrained(a.model)

    def codificar(df):
        ds = Dataset.from_pandas(df[["text", "label"]])
        return ds.map(
            lambda b: tok(b["text"], truncation=True, max_length=a.maxlen),
            batched=True,
            remove_columns=["text"],
        )

    model = AutoModelForSequenceClassification.from_pretrained(
        a.model,
        num_labels=len(labels),
        id2label={i: l for i, l in enumerate(labels)},
        label2id={l: i for i, l in enumerate(labels)},
    )

    args = TrainingArguments(
        output_dir=os.path.join(ROOT, "python", "checkpoints"),
        num_train_epochs=a.epochs,
        per_device_train_batch_size=a.batch,
        per_device_eval_batch_size=32,
        learning_rate=a.lr,
        eval_strategy="epoch",
        save_strategy="epoch",
        load_best_model_at_end=True,
        metric_for_best_model="f1_macro",
        save_total_limit=1,
        report_to="none",
        seed=a.seed,
    )

    trainer = Trainer(
        model=model,
        args=args,
        train_dataset=codificar(tr),
        eval_dataset=codificar(va),
        data_collator=DataCollatorWithPadding(tok),
        compute_metrics=metricas,
    )
    trainer.train()
    trainer.save_model(MODEL_DIR)
    tok.save_pretrained(MODEL_DIR)
    print("modelo guardado en " + MODEL_DIR)


if __name__ == "__main__":
    main()