import argparse
import os
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
MODEL_DIR = os.path.join(ROOT, "python", "model_out")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--stub", action="store_true")
    p.add_argument("--maxlen", type=int, default=64)
    a = p.parse_args()

    sys.stdin.reconfigure(encoding="utf-8")
    sys.stdout.reconfigure(encoding="utf-8")

    tok = None
    model = None
    torch = None
    if not a.stub:
        import torch as _torch
        from transformers import AutoModelForSequenceClassification, AutoTokenizer
        torch = _torch
        tok = AutoTokenizer.from_pretrained(MODEL_DIR)
        model = AutoModelForSequenceClassification.from_pretrained(MODEL_DIR)
        model.eval()

    print("READY", flush=True)

    for linea in sys.stdin:
        linea = linea.rstrip("\r\n")
        if not linea:
            continue
        ident, _, texto = linea.partition("\t")
        if a.stub:
            pred = len(texto) % 4
            score = 0.5 + (len(texto) % 50) / 100.0
        else:
            enc = tok(texto, truncation=True, max_length=a.maxlen, return_tensors="pt")
            with torch.no_grad():
                probs = torch.softmax(model(**enc).logits, dim=-1)[0]
            conf, idx = probs.max(dim=0)
            pred = int(idx)
            score = float(conf)
        print(ident + "\t" + str(pred) + "\t" + format(score, ".6f"), flush=True)


if __name__ == "__main__":
    main()