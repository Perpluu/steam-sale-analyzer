import pandas as pd

df = pd.read_csv('steam_sales.csv', sep=',', encoding='utf-8')
print(df.head())