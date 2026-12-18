package com.arcanaworld.magic;

/** Exact separating-axis test between a forward oriented prism and an entity AABB. */
public final class DirectionalHitVolume {
    private final double[] center;
    private final double[][] basis;
    private final double[] half;

    public DirectionalHitVolume(double ox, double oy, double oz, double ax, double ay, double az,
                                double width, double height, double length) {
        double norm = Math.sqrt(ax*ax+ay*ay+az*az);
        if (!Double.isFinite(norm) || norm < 1e-8 || !Double.isFinite(ox+oy+oz+width+height+length)
                || Math.min(width, Math.min(height, length)) <= 0) throw new IllegalArgumentException("Invalid prism");
        double[] forward = {ax/norm, ay/norm, az/norm};
        double[] reference = Math.abs(forward[1]) > .99 ? new double[]{0,0,1} : new double[]{0,1,0};
        double[] right = cross(reference, forward);
        double scale = Math.sqrt(dot(right,right));
        for (int i=0;i<3;i++) right[i]/=scale;
        basis = new double[][]{right, cross(forward,right), forward};
        half = new double[]{width/2,height/2,length/2};
        center = new double[]{ox+forward[0]*length/2,oy+forward[1]*length/2,oz+forward[2]*length/2};
    }
    public boolean intersects(double minX,double minY,double minZ,double maxX,double maxY,double maxZ) {
        if (!Double.isFinite(minX+minY+minZ+maxX+maxY+maxZ) || minX>maxX || minY>maxY || minZ>maxZ)
            throw new IllegalArgumentException("Invalid bounds");
        double[] delta = {(minX+maxX)/2-center[0],(minY+maxY)/2-center[1],(minZ+maxZ)/2-center[2]};
        double[] extent = {(maxX-minX)/2,(maxY-minY)/2,(maxZ-minZ)/2};
        double[][] axes = {{1,0,0},{0,1,0},{0,0,1}};
        for (double[] axis:axes) if (separated(axis,delta,extent)) return false;
        for (double[] axis:basis) if (separated(axis,delta,extent)) return false;
        for (double[] a:axes) for (double[] b:basis) if (separated(cross(a,b),delta,extent)) return false;
        return true;
    }
    private boolean separated(double[] axis,double[] delta,double[] extent) {
        if (dot(axis,axis)<1e-14) return false;
        double radius=0;
        for (int i=0;i<3;i++) radius+=extent[i]*Math.abs(axis[i])+half[i]*Math.abs(dot(basis[i],axis));
        return Math.abs(dot(delta,axis))>radius+1e-9;
    }
    private static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
    private static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
}
