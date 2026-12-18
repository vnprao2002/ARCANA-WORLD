package com.arcanaworld.combat;

/** Immutable horizontal release-space box shared by slash and other box-shaped executors. */
public record OrientedBox(double rearX, double rearY, double rearZ, double forwardX, double forwardZ,
                          double width, double height, double length) {
    public record Bounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        public Bounds {
            if (!finite(minX, minY, minZ, maxX, maxY, maxZ) || minX > maxX || minY > maxY || minZ > maxZ)
                throw new IllegalArgumentException("Invalid world bounds");
        }
    }
    public OrientedBox {
        if (!finite(rearX, rearY, rearZ, forwardX, forwardZ, width, height, length)
                || width <= 0 || height <= 0 || length <= 0) throw new IllegalArgumentException("Invalid oriented box");
        double norm = Math.hypot(forwardX, forwardZ);
        if (norm == 0 || !Double.isFinite(norm)) throw new IllegalArgumentException("Missing horizontal facing");
        forwardX /= norm; forwardZ /= norm;
    }
    private static boolean finite(double... values) {
        for (double value : values) if (!Double.isFinite(value)) return false;
        return true;
    }
    public double centerX() { return rearX + forwardX * length / 2; }
    public double centerZ() { return rearZ + forwardZ * length / 2; }
    public Bounds bounds() {
        double ex = Math.abs(forwardX) * length / 2 + Math.abs(forwardZ) * width / 2;
        double ez = Math.abs(forwardZ) * length / 2 + Math.abs(forwardX) * width / 2;
        return new Bounds(centerX() - ex, rearY - height / 2, centerZ() - ez,
                centerX() + ex, rearY + height / 2, centerZ() + ez);
    }
    /** Separating-axis test: broadphase world AABB alone must not grant diagonal corner hits. */
    public boolean intersects(Bounds target) {
        double tx = (target.minX + target.maxX) / 2, tz = (target.minZ + target.maxZ) / 2;
        double hx = (target.maxX - target.minX) / 2, hz = (target.maxZ - target.minZ) / 2;
        double dx = tx - centerX(), dz = tz - centerZ();
        if (target.maxY < rearY - height / 2 || target.minY > rearY + height / 2) return false;
        if (Math.abs(dx) > hx + Math.abs(forwardX) * length / 2 + Math.abs(forwardZ) * width / 2) return false;
        if (Math.abs(dz) > hz + Math.abs(forwardZ) * length / 2 + Math.abs(forwardX) * width / 2) return false;
        if (Math.abs(dx * forwardX + dz * forwardZ) > length / 2 + hx * Math.abs(forwardX) + hz * Math.abs(forwardZ)) return false;
        return Math.abs(dx * forwardZ - dz * forwardX) <= width / 2 + hx * Math.abs(forwardZ) + hz * Math.abs(forwardX);
    }
}
