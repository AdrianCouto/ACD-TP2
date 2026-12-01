import os
import glob
import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.ticker as ticker
import seaborn as sns

# Configuração visual
sns.set_theme(style="whitegrid")

# Garante que o caminho relativo parta da pasta onde este script .py está salvo
dir_script = os.path.dirname(os.path.abspath(__file__))
dir_bruto = os.path.join(dir_script, "..", "logs", "bruto")
dir_saida_base = os.path.join(dir_script, "..", "graficos_boxplot_agrupados")

os.makedirs(dir_saida_base, exist_ok=True)

# Busca todos os logs brutos (10 repetições por configuração)
arquivos = glob.glob(os.path.join(dir_bruto, "log_*.csv"))

if not arquivos:
    print(f"Nenhum arquivo encontrado em '{os.path.abspath(dir_bruto)}'.")
    exit()

dados_totais = []

for arquivo in arquivos:
    try:
        df_temp = pd.read_csv(arquivo)
        dados_totais.append(df_temp)
    except Exception as e:
        print(f"Erro ao ler {os.path.basename(arquivo)}: {e}")

if not dados_totais:
    print("Nenhum dado válido carregado.")
    exit()

df = pd.concat(dados_totais, ignore_index=True)

# Arredonda densidade para agrupar corretamente (0.20, 0.40, 0.60, 0.80, 1.00)
df['Densidade_Arred'] = df['Densidade'].round(2)

MAPA_REP = {
    "LA": "Lista de Adjacência (LA)",
    "MA": "Matriz de Adjacência (MA)"
}
df['Rep_Nome'] = df['Representacao'].map(MAPA_REP).fillna(df['Representacao'])
ORDEM_REP = ["Lista de Adjacência (LA)", "Matriz de Adjacência (MA)"]

PALETAS_ALGO = {
    "Dijkstra": ["#66c2a5", "#fc8d62"],
    "BellmanFord": ["#8da0cb", "#e78ac3"]
}

algoritmos_unicos = sorted(df['Algoritmo'].unique())
vertices_unicos = sorted(df['Vertices'].unique())

for algo in algoritmos_unicos:
    df_algo = df[df['Algoritmo'] == algo].copy()
    if df_algo.empty:
        continue

    dir_algo = os.path.join(dir_saida_base, algo)
    os.makedirs(dir_algo, exist_ok=True)

    paleta = PALETAS_ALGO.get(algo, "Set2")
    print(f"\nGerando boxplots agrupados por vértices (tamanho da entrada no eixo X) para {algo}...")

    for v in vertices_unicos:
        df_filtro = df_algo[df_algo['Vertices'] == v].copy()

        if df_filtro.empty:
            continue

        # Ordena pelo tamanho da entrada (Arestas / Densidade)
        df_filtro = df_filtro.sort_values(by=['Arestas', 'Densidade_Arred'])

        # Cria rótulo claro com o tamanho da entrada (ex: "1980\n(Dens. 0.20)")
        df_filtro['Tamanho_Entrada'] = df_filtro.apply(
            lambda r: f"{int(r['Arestas'])}\n(Dens. {r['Densidade_Arred']:.2f})",
            axis=1
        )
        ordem_x = df_filtro['Tamanho_Entrada'].unique().tolist()

        # Limites do eixo Y adaptados dinamicamente para o conjunto deste |V|
        y_min_local = df_filtro['Tempo(ns)'].min() * 0.85
        y_max_local = df_filtro['Tempo(ns)'].max() * 1.25

        plt.figure(figsize=(10.5, 5.5))

        ax = sns.boxplot(
            data=df_filtro,
            x='Tamanho_Entrada',
            y='Tempo(ns)',
            hue='Rep_Nome',
            order=ordem_x,
            hue_order=ORDEM_REP,
            palette=paleta,
            width=0.55,
            fliersize=5,
            linewidth=1.3
        )

        # Escala logarítmica adaptada exatamente ao intervalo deste gráfico
        plt.yscale('log')
        ax.set_ylim(y_min_local, y_max_local)

        # Garante rótulos em notação científica (potência de 10)
        formatter = ticker.LogFormatterSciNotation(base=10.0, labelOnlyBase=False)
        ax.yaxis.set_major_formatter(formatter)
        ax.yaxis.set_minor_formatter(formatter)

        ax.grid(True, which='major', axis='y', linestyle='-', linewidth=0.8, alpha=0.8)
        ax.grid(True, which='minor', axis='y', linestyle=':', linewidth=0.6, alpha=0.55)

        plt.title(
            f"{algo} — {v} Vértices (Tempo por Tamanho da Entrada)",
            fontsize=13.5,
            weight='bold',
            pad=12
        )
        plt.xlabel("Tamanho da Entrada — Número de Arestas (Densidade)", fontsize=11.5)
        plt.ylabel("Tempo de Execução (ns) [Escala Log]", fontsize=11.5)

        plt.legend(title="Representação do Grafo", frameon=True, loc='upper left')
        plt.tight_layout()

        nome_arquivo = f"boxplot_{algo.lower()}_V{v}.png"
        caminho = os.path.join(dir_algo, nome_arquivo)
        plt.savefig(caminho, dpi=300, bbox_inches='tight')
        plt.close()

        print(f"-> Salvo: '{os.path.abspath(caminho)}'")

print(f"\nProcesso concluído! Verifique a pasta: {os.path.abspath(dir_saida_base)}")