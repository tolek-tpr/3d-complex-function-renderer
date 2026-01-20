package pl.epsi;

public class ComplexMath {

    public static double ln(double input) {
        return Math.log(input);
    }

    public static ComplexNumber imagLog(ComplexNumber input) {
        return new ComplexNumber(ComplexMath.ln(ComplexMath.abs(input).a()), input.getAngle());
    }

    public static ComplexNumber powBaseE(ComplexNumber exponent) {
        var temp = Math.pow(Math.E, exponent.a());
        return new ComplexNumber(temp * Math.cos(Math.toRadians(exponent.bi())),
                temp * Math.sin(Math.toRadians(exponent.bi())));
    }

    public static ComplexNumber principalPow(ComplexNumber base, ComplexNumber exponent) {
        if (base.a() == 0 && base.bi() == 0) return new ComplexNumber(0, 0);
        return powBaseE(mul(exponent, imagLog(base)));
    }

    public static ComplexNumber pow(ComplexNumber base, double exponent) {
        double r = base.getMagnitude();
        double theta = base.getAngle();
        if (r == 0) return new ComplexNumber(0, 0);

        double newR = Math.pow(r, exponent);
        double newTheta = theta * exponent;

        double real = newR * Math.cos(newTheta);
        double imag = newR * Math.sin(newTheta);

        return new ComplexNumber(real, imag);
    }

    public static ComplexNumber mul(ComplexNumber a, ComplexNumber b) {
        return new ComplexNumber(a.a() * b.a() - a.bi() * b.bi(), a.a() * b.bi() + a.bi() * b.a());
    }

    public static ComplexNumber divide(ComplexNumber a, ComplexNumber b) {
        if (b.a() == 0 && b.bi() == 0) return new ComplexNumber(0, 0);
        double v = Math.pow(b.a(), 2) + Math.pow(b.bi(), 2);
        return new ComplexNumber((a.a() * b.a() + a.bi() * b.bi()) / v,
                (a.bi() * b.a() - a.a() * b.bi()) / v);
    }

    public static ComplexNumber sin(ComplexNumber input) {
        double realRadians = input.a();
        double imagRadians = input.bi();
        return new ComplexNumber(Math.sin(realRadians) * Math.cosh(imagRadians), Math.cos(realRadians) * Math.sinh(imagRadians));
    }

    public static ComplexNumber abs(ComplexNumber z) {
        return new ComplexNumber(Math.sqrt(z.a() * z.a() + z.bi() * z.bi()), 0);
    }

    public static ComplexNumber arctan(ComplexNumber z) {
        // i * z = -imag + i*real
        ComplexNumber iZ = new ComplexNumber(-z.bi(), z.a());

        // numerator = 1 + i*z
        ComplexNumber numerator = new ComplexNumber(1 + iZ.a(), 0 + iZ.bi());

        // denominator = 1 - i*z
        ComplexNumber denominator = new ComplexNumber(1 - iZ.a(), 0 - iZ.bi());

        // fraction = numerator / denominator
        ComplexNumber fraction = divide(numerator, denominator);

        // log(fraction)
        ComplexNumber logFraction = imagLog(fraction);

        // Multiply by 1/(2i) = -i/2
        double realPart = 0.5 * logFraction.bi();    // imaginary part of log
        double imagPart = -0.5 * logFraction.a();   // negative half of real part of log

        return new ComplexNumber(realPart, imagPart);
    }

}
