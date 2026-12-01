import sys
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
plt.rcParams["font.family"] = "DejaVu Sans"
act = [  # (actividad, inicio, fin (semanas inclusive), responsable, color)
 ("Análisis, casos de uso y diagrama de clases", 1, 2, "Todo el grupo", "#7A7A7A"),
 ("Modelo: herencia, interfaz y excepciones", 2, 4, "Integrante 1", "#C98A1B"),
 ("Diseño entidad-relación y script SQL", 4, 5, "Integrante 2", "#3C8D5A"),
 ("Conexión, DAO y transacciones", 5, 7, "Integrante 2", "#3C8D5A"),
 ("Ventana MDI y CRUD de catálogos", 5, 8, "Integrante 3", "#2F6DB0"),
 ("Tickets, reglas de negocio y filtros", 7, 9, "Integrantes 1 y 3", "#C98A1B"),
 ("Integración REST", 9, 11, "Integrante 4", "#7B4FA6"),
 ("Pruebas JUnit", 3, 12, "Integrante 1", "#B04A4A"),
 ("Informe, presentación y video", 10, 12, "Integrante 4 y grupo", "#7A7A7A"),
 ("Entrega y defensa", 13, 13, "Todo el grupo", "#222222"),
]
hitos = [(4, "1.ª revisión\n(modelo)"), (8, "2.ª revisión\n(persistencia e interfaz)"), (12, "3.ª revisión\n(integración final)")]
fig, ax = plt.subplots(figsize=(13, 6.2), dpi=170)
n = len(act)
for i, (nom, a, b, resp, col) in enumerate(act):
    y = n - 1 - i
    ax.barh(y, b - a + 1, left=a - 0.5, height=0.55, color=col, alpha=0.85, edgecolor="black", lw=0.6)
    ax.text(b + 0.6, y, resp, va="center", fontsize=8.5, color="#333333")
ax.set_yticks(range(n)); ax.set_yticklabels([a[0] for a in act][::-1], fontsize=9.5)
ax.set_xticks(range(1, 14)); ax.set_xticklabels([f"S{k}" for k in range(1, 14)], fontsize=9)
ax.set_xlim(0.4, 15.6); ax.set_ylim(-1.0, n + 0.6)
ax.grid(axis="x", color="#DDDDDD", lw=0.8); ax.set_axisbelow(True)
for s, t in hitos:
    ax.vlines(s + 0.5, -1.0, n - 0.1, color="#B04A4A", ls="--", lw=1)
    ax.plot(s + 0.5, n - 0.1, marker="D", color="#B04A4A", ms=7)
    ax.text(s + 0.5, n + 0.15, t, ha="center", va="bottom", fontsize=8, color="#B04A4A")
for sp in ["top", "right"]: ax.spines[sp].set_visible(False)
ax.set_xlabel("Semana del período académico", fontsize=10)
ax.set_title("Diagrama de Gantt - Proyecto MantenPro", fontsize=14, pad=34)
plt.tight_layout(); plt.savefig(sys.argv[1], facecolor="white")
