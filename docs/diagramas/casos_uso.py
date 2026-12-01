import sys
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Ellipse, Rectangle, FancyArrowPatch
plt.rcParams["font.family"] = "DejaVu Sans"
out = sys.argv[1]
fig, ax = plt.subplots(figsize=(13, 10.5), dpi=170)
ax.set_xlim(0, 13); ax.set_ylim(0.6, 10.8); ax.axis("off")
ax.text(6.5, 10.55, "Diagrama de casos de uso - MantenPro", ha="center", fontsize=16)
ax.add_patch(Rectangle((2.6, 1.0), 7.6, 9.2, fill=False, lw=1.4))
ax.text(6.4, 9.95, "Sistema MantenPro", ha="center", fontsize=12, weight="bold")

def actor(x, y, nombre, sistema=False):
    if sistema:
        ax.add_patch(Rectangle((x-1.0, y-0.35), 2.0, 0.8, fill=True, fc="#F2F2F2", ec="black", lw=1.1))
        ax.text(x, y+0.2, "«sistema externo»", ha="center", fontsize=8, style="italic")
        ax.text(x, y-0.12, nombre, ha="center", fontsize=10, weight="bold")
        return
    ax.add_patch(plt.Circle((x, y+0.55), 0.16, fill=False, lw=1.4))
    ax.plot([x, x], [y+0.39, y-0.1], color="black", lw=1.4)
    ax.plot([x-0.3, x+0.3], [y+0.22, y+0.22], color="black", lw=1.4)
    ax.plot([x, x-0.25], [y-0.1, y-0.5], color="black", lw=1.4)
    ax.plot([x, x+0.25], [y-0.1, y-0.5], color="black", lw=1.4)
    ax.text(x-0.25, y+0.95, nombre, ha="center", va="bottom", fontsize=11, weight="bold")

W, H = 3.0, 0.72
def uc(x, y, texto, color="#EAF2FB"):
    ax.add_patch(Ellipse((x, y), W, H, fc=color, ec="black", lw=1.1))
    ax.text(x, y, texto, ha="center", va="center", fontsize=9.5)
    return (x, y)

def linea(a, b):
    ax.plot([a[0], b[0]], [a[1], b[1]], color="#333333", lw=1)

def dep(a, b, etiqueta):
    ax.add_patch(FancyArrowPatch(a, b, arrowstyle="-|>", mutation_scale=14, ls="--", lw=1, color="#333333"))
    mx, my = (a[0]+b[0])/2, (a[1]+b[1])/2
    ax.text(mx+0.12, my, etiqueta, fontsize=8.5, style="italic", va="center")

L, R = 4.5, 8.3
c_tec = uc(L, 9.2, "Gestionar técnicos")
c_est = uc(L, 8.3, "Gestionar estaciones")
c_eq  = uc(L, 7.4, "Gestionar equipos")
c_con = uc(L, 6.5, "Consultar tickets,\nfiltros y costos")
c_rea = uc(L, 5.6, "Reasignar técnico")
c_cre = uc(L, 4.4, "Crear ticket")
c_ext = uc(L, 3.0, "Marcar equipo\nfuera de servicio", "#FFF8E7")
c_pub = uc(L, 1.6, "Publicar informe\nde cierre (POST/PUT/DELETE)")
t_ini = uc(R, 9.2, "Iniciar atención")
t_reg = uc(R, 8.1, "Registrar atención")
t_cer = uc(R, 6.9, "Cerrar ticket")
t_fin = uc(R, 5.5, "Registrar atención final\n(transacción)", "#FFF8E7")
t_cli = uc(R, 3.4, "Consultar clima\nde la estación")

actor(1.2, 5.6, "Coordinador de\nmantenimiento")
actor(11.8, 7.6, "Técnico")
actor(11.9, 3.4, "Open-Meteo", sistema=True)
actor(11.9, 1.6, "JSONPlaceholder", sistema=True)

co = (1.55, 5.85)
for c in [c_tec, c_est, c_eq, c_con, c_rea, c_cre, c_pub]:
    linea(co, (c[0]-W/2, c[1]))
te = (11.45, 7.85)
for c in [t_ini, t_reg, t_cer, t_cli]:
    linea(te, (c[0]+W/2, c[1]))
linea((10.9, 3.4), (t_cli[0]+W/2, t_cli[1]))
linea((10.9, 1.6), (c_pub[0]+W/2, c_pub[1]))
dep((t_cer[0], t_cer[1]-H/2), (t_fin[0], t_fin[1]+H/2), "«include»")
dep((c_ext[0], c_ext[1]+H/2), (c_cre[0], c_cre[1]-H/2), "«extend»\n[prioridad = ALTA]")
plt.savefig(out, bbox_inches="tight", facecolor="white")
