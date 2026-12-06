package dev.hairflow.data;

import java.util.ArrayList;
import java.util.List;

/** Пресет волос: набор прядей. Хранится как обычный JSON, его можно переносить между игроками. */
public final class HairPreset {
    public int format = 1;
    public String name = "hair";
    public List<Strand> strands = new ArrayList<>();

    public static final class Strand {
        public String id = "strand_1";
        public String bone = "head";        // head | body | left_arm | right_arm | left_leg | right_leg
        public double ox, oy, oz;           // сдвиг точки крепления на кости
        public int u, v, w = 8, h = 8;      // область на скине (пиксели 64x64)
        public String layer = "inner";      // inner | outer
        public String style = "ribbon";     // ribbon | box
        public double length = 0.6;         // в блоках
        public int nodes = 6;
        public double gravity = 9.0;
        public double stiffness = 0.15;
        public double damping = 0.92;
    }
}
