package org.example.closest;

import org.example.daa.metrics.Metrics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Classic divide-and-conquer closest pair in 2D — O(n log n).
 */
public final class ClosestPair {
    private ClosestPair() {}

    public static double closest(Point[] pts, Metrics m) {
        if (pts == null || pts.length < 2) return Double.POSITIVE_INFINITY;
        Point[] byX = pts.clone();
        Arrays.sort(byX, Comparator.comparingDouble(p -> p.x()));
        Point[] byY = pts.clone();
        Arrays.sort(byY, Comparator.comparingDouble(p -> p.y()));
        return closestRec(byX, byY, 0, pts.length - 1, m);
    }

    private static double closestRec(Point[] byX, Point[] byY, int l, int r, Metrics m) {
        int n = r - l + 1;
        if (n <= 3) {
            double best = Double.POSITIVE_INFINITY;
            for (int i = l; i <= r; ++i) {
                for (int j = i + 1; j <= r; ++j) {
                    best = Math.min(best, Point.dist(byX[i], byX[j]));
                }
            }
            return best;
        }
        int mid = (l + r) >>> 1;
        double midx = byX[mid].x();

        List<Point> leftY = new ArrayList<>();
        List<Point> rightY = new ArrayList<>();
        for (Point p : byY) {
            if (p.x() <= midx) leftY.add(p);
            else rightY.add(p);
        }

        Point[] leftYArr = leftY.toArray(new Point[0]);
        Point[] rightYArr = rightY.toArray(new Point[0]);

        double dl = closestRec(byX, leftYArr, l, mid, m);
        double dr = closestRec(byX, rightYArr, mid + 1, r, m);
        double d = Math.min(dl, dr);

        List<Point> strip = new ArrayList<>();
        for (Point p : byY) if (Math.abs(p.x() - midx) < d) strip.add(p);

        for (int i = 0; i < strip.size(); ++i) {
            for (int j = i + 1; j < strip.size() && (strip.get(j).y() - strip.get(i).y()) < d; ++j) {
                double dist = Point.dist(strip.get(i), strip.get(j));
                if (dist < d) d = dist;
            }
        }
        return d;
    }
}
