import dev.convergence.mealtime.Shape;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Shows the bodies without the game, for choosing forms: java -cp classes Preview.java OUT.png YAW PITCH LIST. LIST has lines "picture.png FORM thickness eaten". Pictures belong to their authors: keep them and the result out of the repository. */
public final class Preview {
    static final int S = Integer.getInteger("size", 74), COLS = 1924 / S, K = Math.max(4, S / 16);
    public static void main(String[] a) throws Exception {
        double yaw = Math.toRadians(Double.parseDouble(a[1])), pitch = Math.toRadians(Double.parseDouble(a[2]));
        List<String> l = Files.readAllLines(Path.of(a[3])); int rows = (l.size() + COLS - 1) / COLS; long faces = 0; int most = 0;
        BufferedImage w = new BufferedImage(COLS * S, rows * S, BufferedImage.TYPE_INT_RGB); var g = w.createGraphics(); g.setColor(new java.awt.Color(90, 95, 105)); g.fillRect(0, 0, w.getWidth(), w.getHeight());
        for (int i = 0; i < l.size(); i++) {
            String[] p = l.get(i).split(" "); BufferedImage t = ImageIO.read(new File(p[0])); int n = t.getWidth(); int[][] on = new int[n][n];
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) on[y][x] = t.getRGB(x, y) >>> 24 > 25 ? 0 : -1;
            boolean[][] gone = null; float eaten = p.length > 3 ? Float.parseFloat(p[3]) : 0;
            if (eaten > 0) { gone = new boolean[n][n]; for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) { float cx = (x + .5F) / n, cy = (y + .5F) / n, ac = cx - cy; gone[y][x] = (cx + cy) / 2 + .05F * Math.cos(ac * 17) - .18F * ac * ac <= .1F + eaten * .75F; } }
            int[][] rgb = new int[n][n]; for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) rgb[y][x] = t.getRGB(x, y) & 0xFFFFFF;
            Shape.Form form = Shape.Form.valueOf(p[1]);
            var f = form.boxes() ? dev.convergence.mealtime.Boxes.of(on, rgb, form, eaten) : Shape.of(on, gone, form, Float.parseFloat(p[2])); faces += f.size(); most = Math.max(most, f.size());
            float[] zb = new float[S * S]; Arrays.fill(zb, -1e9F); int ox = i % COLS * S, oy = i / COLS * S;
            for (var q : f) draw(w, zb, ox, oy, q, t, n, yaw, pitch);
            g.setColor(java.awt.Color.YELLOW); g.setFont(g.getFont().deriveFont(9F)); g.drawString(i + (a.length > 4 ? " " + f.size() : ""), ox + 1, oy + S - 1);
        }
        ImageIO.write(w, "png", new File(a[0])); System.out.println(l.size() + " bodies, " + faces / l.size() + " faces on average, " + most + " at most");
    }
    static void draw(BufferedImage w, float[] zb, int ox, int oy, Shape.Face f, BufferedImage t, int n, double yaw, double pitch) {
        float[] shade = {.6F, .6F, .5F, 1, .8F, .8F}; int na = Math.max(2, (int) (Math.abs(f.a1() - f.a0()) * K * 2)), nb = Math.max(2, (int) (Math.abs(f.b1() - f.b0()) * K * 2)); double c = n / 2.0, k = (S - 10.0) / n / 1.12;
        double cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch);
        double nx = f.dir() == 0 ? -1 : f.dir() == 1 ? 1 : 0, ny = f.dir() == 2 ? -1 : f.dir() == 3 ? 1 : 0, nz = f.dir() == 4 ? -1 : f.dir() == 5 ? 1 : 0;
        if (sp * ny + cp * (-sy * nx + cy * nz) <= 0) return;
        for (int i = 0; i < na; i++) for (int j = 0; j < nb; j++) {
            double s = (i + .5) / na, r = (j + .5) / nb, A = f.a0() + s * (f.a1() - f.a0()), B = f.b0() + r * (f.b1() - f.b0()), x, y, z;
            if (f.dir() < 2) { x = f.at(); z = A; y = B; } else if (f.dir() < 4) { x = A; z = B; y = f.at(); } else { x = A; y = B; z = f.at(); }
            x -= c; y -= c; double X = cy * x + sy * z, Z = -sy * x + cy * z, Y = cp * y - sp * Z; Z = sp * y + cp * Z;
            int px = (int) (S / 2 + X * k), py = (int) (S / 2 - 4 - Y * k); if (px < 0 || py < 0 || px >= S || py >= S || zb[py * S + px] >= Z) continue;
            int rgb = t.getRGB(Math.min(n - 1, Math.max(0, (int) (f.u0() + s * (f.u1() - f.u0())))), Math.min(n - 1, Math.max(0, (int) (f.v0() + r * (f.v1() - f.v0()) - (f.v1() < f.v0() ? 1e-4 : 0)))));
            if (rgb >>> 24 < 25) rgb = 0xFFFF00FF; zb[py * S + px] = (float) Z; float h = shade[f.dir()];
            w.setRGB(ox + px, oy + py, (int) ((rgb >> 16 & 255) * h) << 16 | (int) ((rgb >> 8 & 255) * h) << 8 | (int) ((rgb & 255) * h));
        }
    }
}
