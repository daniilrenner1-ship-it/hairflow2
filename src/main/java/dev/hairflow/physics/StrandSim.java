package dev.hairflow.physics;

/**
 * Одна прядь волос: цепочка узлов (Verlet) с жёсткой длиной сегмента.
 * Не зависит от Minecraft, поэтому легко проверяется отдельно.
 * Все координаты в системе тела игрока (не мировой), чтобы бег и наклоны не раскачивали волосы.
 */
public final class StrandSim {
    public static final double STEP = 1.0 / 120.0;   // фиксированный шаг физики
    private static final double MAX_FRAME = 0.1;      // защита от больших скачков времени

    public final int n;
    public final double seg;
    public double gravity = 9.0;      // вниз
    public double stiffness = 0.15;   // 0..1 как сильно прядь держит форму
    public double damping = 0.92;     // 0..1 затухание
    public double maxMove = 0.35;     // максимальный сдвиг узла за шаг (в длинах сегмента)

    private final double[] x, y, z, px, py, pz;
    private final double[] rest = new double[3];      // направление покоя (в системе якоря)
    private double acc;
    private boolean inited;

    public StrandSim(int nodes, double length) {
        this.n = Math.max(2, nodes);
        this.seg = length / (this.n - 1);
        x = new double[n]; y = new double[n]; z = new double[n];
        px = new double[n]; py = new double[n]; pz = new double[n];
        setRest(0, -1, 0);
    }

    public void setRest(double dx, double dy, double dz) {
        double l = Math.sqrt(dx*dx + dy*dy + dz*dz);
        if (l < 1e-9) { dx = 0; dy = -1; dz = 0; l = 1; }
        rest[0] = dx / l; rest[1] = dy / l; rest[2] = dz / l;
    }

    /** Поставить прядь в позу покоя у якоря (после телепорта, смены измерения, первого кадра). */
    public void reset(double ax, double ay, double az) {
        for (int i = 0; i < n; i++) {
            x[i] = px[i] = ax + rest[0] * seg * i;
            y[i] = py[i] = ay + rest[1] * seg * i;
            z[i] = pz[i] = az + rest[2] * seg * i;
        }
        acc = 0; inited = true;
    }

    /**
     * Продвинуть симуляцию. Якорь = место, где прядь растёт, в системе тела.
     * restDir — куда прядь «хочет» смотреть, уже повёрнутое вместе с телом.
     */
    public void advance(double frameDt, double ax, double ay, double az,
                        double rdx, double rdy, double rdz) {
        if (!inited) { setRest(rdx, rdy, rdz); reset(ax, ay, az); return; }
        setRest(rdx, rdy, rdz);
        // Якорь убежал слишком далеко (телепорт) — не догоняем, а ставим заново.
        double dx = ax - x[0], dy = ay - y[0], dz = az - z[0];
        if (dx*dx + dy*dy + dz*dz > (seg * n) * (seg * n) * 4) { reset(ax, ay, az); return; }

        acc += Math.min(Math.max(frameDt, 0), MAX_FRAME);
        while (acc >= STEP) {
            acc -= STEP;
            step(ax, ay, az);
        }
    }

    private void step(double ax, double ay, double az) {
        // 1) корень прикреплён к якорю
        px[0] = x[0] = ax; py[0] = y[0] = ay; pz[0] = z[0] = az;
        // 2) инерция + гравитация
        double g = gravity * STEP * STEP, lim = seg * maxMove;
        for (int i = 1; i < n; i++) {
            double vx = (x[i] - px[i]) * damping, vy = (y[i] - py[i]) * damping, vz = (z[i] - pz[i]) * damping;
            double vl = Math.sqrt(vx*vx + vy*vy + vz*vz);
            if (vl > lim) { double k = lim / vl; vx *= k; vy *= k; vz *= k; }
            px[i] = x[i]; py[i] = y[i]; pz[i] = z[i];
            x[i] += vx; y[i] += vy - g; z[i] += vz;
        }
        // 3) мягкое возвращение к форме покоя
        for (int i = 1; i < n; i++) {
            x[i] += (ax + rest[0] * seg * i - x[i]) * stiffness * STEP * 60;
            y[i] += (ay + rest[1] * seg * i - y[i]) * stiffness * STEP * 60;
            z[i] += (az + rest[2] * seg * i - z[i]) * stiffness * STEP * 60;
        }
        // 4) жёсткая длина сегментов: прядь не может растянуться
        for (int it = 0; it < 6; it++) {
            for (int i = 1; i < n; i++) {
                double dx = x[i] - x[i-1], dy = y[i] - y[i-1], dz = z[i] - z[i-1];
                double l = Math.sqrt(dx*dx + dy*dy + dz*dz);
                if (l < 1e-9) continue;
                double k = seg / l;
                double nx = x[i-1] + dx * k, ny = y[i-1] + dy * k, nz = z[i-1] + dz * k;
                x[i] = nx; y[i] = ny; z[i] = nz;
            }
        }
    }

    public double x(int i) { return x[i]; }
    public double y(int i) { return y[i]; }
    public double z(int i) { return z[i]; }
}
