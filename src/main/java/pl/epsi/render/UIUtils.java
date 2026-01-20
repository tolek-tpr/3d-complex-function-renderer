package pl.epsi.render;

import imgui.ImGui;
import imgui.type.ImDouble;
import imgui.type.ImInt;
import imgui.type.ImString;
import pl.epsi.StringConsumer;
import pl.epsi.StringSupplier;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class UIUtils {

    public static void button(String label, Runnable func) {
        if (ImGui.button(label)) func.run();
    }

    public static void sliderFloat(
            String label,
            DoubleSupplier getter,
            DoubleConsumer setter,
            float min,
            float max
    ) {
        float[] v = {(float) getter.getAsDouble()};
        if (ImGui.sliderFloat(label, v, min, max)) {
            setter.accept(v[0]);
        }
    }

    public static void sliderInt(
            String label,
            IntSupplier getter,
            IntConsumer setter,
            int min,
            int max
    ) {
        int[] v = {getter.getAsInt()};
        if (ImGui.sliderInt(label, v, min, max)) {
            setter.accept(v[0]);
        }
    }

    public static void inputString(String label, ImString buffer, StringConsumer setter) {
        if (ImGui.inputText(label, buffer)) {
            setter.accept(buffer.get());
        }
    }

    public static void inputInt(String label, IntSupplier getter, IntConsumer setter) {
        ImInt v = new ImInt(getter.getAsInt());
        if (ImGui.inputInt(label, v)) {
            setter.accept(v.get());
        }
    }

    public static void inputDouble(
            String label,
            DoubleSupplier getter,
            DoubleConsumer setter
    ) {
        ImDouble v = new ImDouble(getter.getAsDouble());
        if (ImGui.inputDouble(label, v)) {
            setter.accept(v.get());
        }
    }

    public static void inputDouble(
            String label,
            DoubleSupplier getter,
            DoubleConsumer setter,
            double step,
            double stepFast
    ) {
        ImDouble v = new ImDouble(getter.getAsDouble());
        if (ImGui.inputDouble(label, v, step, stepFast)) {
            setter.accept(v.get());
        }
    }

    public static void inputDoubleClamped(
            String label,
            DoubleSupplier getter,
            DoubleConsumer setter,
            double min,
            double max
    ) {
        ImDouble v = new ImDouble(getter.getAsDouble());
        if (ImGui.inputDouble(label, v)) {
            double value = v.get();
            if (value < min) value = min;
            if (value > max) value = max;
            setter.accept(value);
        }
    }

}
