import os

from datasets import load_dataset

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
DATA = os.path.join(ROOT, "data")

def main():
    os.makedirs(DATA, exist_ok=True)
    ds = load_dataset("cardiffnlp/tweet_eval", "emotion")
    names = ds["train"].features["label"].names
    with open(os.path.join(DATA, "labels.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(names) + "\n")
    for split in ["train", "validation", "test"]:
        df = ds[split].to_pandas()
        df["text"] = df["text"].str.replace(r"[\t\r\n]+", " ", regex=True)
        df.insert(0, "id", range(len(df)))
        df.to_csv(os.path.join(DATA, split + ".csv"), index=False, encoding="utf-8")
        print(split + ": " + str(len(df)) + " filas")
    print("labels: " + ", ".join(names))


if __name__ == "__main__":
    main()