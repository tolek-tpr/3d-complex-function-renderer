package pl.epsi;

public class Utils {

    public static String replaceWithoutDotBefore(String input, String filter, String replace) {
        // Escape filter to safely use in regex
        String escapedFilter = java.util.regex.Pattern.quote(filter);

        // Negative lookbehind: (?<!\.) matches if no '.' is before the filter
        String regex = "(?<!\\.)" + escapedFilter;

        return input.replaceAll(regex, replace);
    }

    public static String replaceZWithoutLetterNeighbors(String input, String replace) {
        String regex = "(?i)(?<=[ ,(])z(?=[ (])";

        return input.replaceAll(regex, replace);
    }

    public static String replaceAll(String input, String filter, String replace) {
        return input.replace(filter, replace);
    }

    public static float[] chromaColor(int a, int b) {
        // How much 'a' affects hue
        double hueScale = 0.01;      // 100 steps → full rotation

        // How much 'b' affects saturation
        double satScale = 0.01;      // b = 0..100 → sat = 0..1

        double hueSpeed = 0.15;      // chroma speed

        double hue = (a * hueScale + System.nanoTime() * 1e-9 * hueSpeed) % 1.0;
        double saturation = 1.0;
        double value = Math.clamp(b * 0.01, 0.0, 1.0);

        return hsvToRgb(hue, saturation, value);
    }

    private static float[] hsvToRgb(double h, double s, double v) {
        double c = v * s;
        double x = c * (1 - Math.abs((h * 6) % 2 - 1));
        double m = v - c;

        double r = 0, g = 0, b = 0;

        if (h < 1.0 / 6.0) {
            r = c; g = x;
        } else if (h < 2.0 / 6.0) {
            r = x; g = c;
        } else if (h < 3.0 / 6.0) {
            g = c; b = x;
        } else if (h < 4.0 / 6.0) {
            g = x; b = c;
        } else if (h < 5.0 / 6.0) {
            r = x; b = c;
        } else {
            r = c; b = x;
        }

        return new float[] {
                1,
                (float)(r + m),
                (float)(g + m),
                (float)(b + m)
        };
    }

}
