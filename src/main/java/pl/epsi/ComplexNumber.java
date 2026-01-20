package pl.epsi;

public record ComplexNumber(double a, double bi) {

    public ComplexNumber(ComplexNumber input) {
        this(input.a, input.bi);
    }

    public float[] getColor() {
        float t = (float)(bi / 10);
        t = Math.max(-1f, Math.min(1f, t));

        float r = Math.max(0f, t);
        float g = 1f - Math.abs(t);
        float b = Math.max(0f, -t);
        return new float[]{ 1, r, g, b };
    }

    public double getMagnitude() {
        return Math.hypot(a, bi);
    }

    public double getAngle() {
        return Math.atan2(bi, a);
    }

    public ComplexNumber pow(float exponent) {
        float r = (float) Math.hypot(a, bi);   // magnitude
        float theta = (float) Math.atan2(bi, a); // angle

        float newR = (float) Math.pow(r, exponent);
        float newTheta = theta * exponent;

        return new ComplexNumber(
                (float) (newR * Math.cos(newTheta)),
                (float) (newR * Math.sin(newTheta))
        );
    }

}
