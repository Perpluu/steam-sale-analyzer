import pandas as pd

df = pd.read_csv('steam_sales.csv', sep=',', encoding='utf-8')
df["#Reviews"] = pd.to_numeric(
    df["#Reviews"].astype(str).str.replace(",", "", regex=False),
    errors="coerce"  # turns bad values into NaN
).astype("Int64")    # nullable integer type
df["Release Date"] = pd.to_datetime(df["Release Date"], errors="coerce", dayfirst=False)

df["Release Date"] = df["Release Date"].dt.strftime('%Y-%m-%d')

print(df)