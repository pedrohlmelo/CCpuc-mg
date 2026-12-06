import sys
import numpy as np
from scipy.optimize import milp, LinearConstraint, Bounds
from scipy.sparse import csr_matrix


def distancias(caminho):
    t = open(caminho).read().split()
    n, m, k = map(int, t[:3])
    INF = 10**9
    d = np.full((n, n), INF, dtype=np.int64)
    np.fill_diagonal(d, 0)
    for e in range(m):
        a, b, c = map(int, t[3 + 3 * e:6 + 3 * e])
        if a != b:
            d[a - 1, b - 1] = c
            d[b - 1, a - 1] = c
    for x in range(n):
        d = np.minimum(d, d[:, x:x + 1] + d[x:x + 1, :])
    return n, k, d


def minimo_centros(d, r):
    n = d.shape[0]
    A = csr_matrix((d <= r).astype(float))
    res = milp(c=np.ones(n), constraints=LinearConstraint(A, lb=1, ub=np.inf),
               integrality=np.ones(n), bounds=Bounds(0, 1), options={"time_limit": 600})
    return round(res.fun) if res.status == 0 else None, res.status


for arq in sys.argv[1:]:
    n, k, d = distancias(arq)
    vals = np.unique(d)
    lo, hi = 0, len(vals) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        q, st = minimo_centros(d, vals[mid])
        if q is not None and q <= k:
            hi = mid
        else:
            lo = mid + 1
    q, _ = minimo_centros(d, vals[lo])
    qm, _ = minimo_centros(d, vals[lo - 1])
    print(arq.split("/")[-1], "n", n, "k", k, "raio otimo", vals[lo], "centros minimos em r*", q, "em r*-1:", qm, flush=True)
