package pl.epsi;

import pl.epsi.render.FunctionRenderer;

public class State {

    private static int resolution = 200;
    private static int worldSize = 20;
    private static double start = -5.0f;
    private static double end = 5.0f;

    private static double totalSize = Math.abs(end - start);
    private static double halfWorld = (double) worldSize / 2;
    private static double funcStep = totalSize / (resolution - 1);
    private static double worldStep = (double) worldSize / (resolution - 1);

    private static boolean LGBTMode = false;

    private static int gridStep = 1;

    private static String func = "Math.pow(Math.E, tx) * Math.cos(tz), Math.pow(Math.E, tx) * Math.sin(tz)";

    public static void recalculateAndRedraw() {
        totalSize = Math.abs(end - start);
        halfWorld = (double) worldSize / 2;
        funcStep = totalSize / (resolution - 1);
        worldStep = (double) worldSize / (resolution - 1);
        FunctionRenderer.getInstance().generateHeightMap();
    }

    //region Getters
    public static int getResolution() {
        return resolution;
    }

    public static int getWorldSize() {
        return worldSize;
    }

    public static float getStart() {
        return (float) start;
    }

    public static float getEnd() {
        return (float) end;
    }

    public static float getTotalSize() {
        return (float) totalSize;
    }

    public static float getHalfWorld() {
        return (float) halfWorld;
    }

    public static float getFuncStep() {
        return (float) funcStep;
    }

    public static float getWorldStep() {
        return (float) worldStep;
    }

    public static int getGridStep() { return gridStep; }

    public static String getFunc() { return func; }

    public static boolean getLGBTMode() { return LGBTMode; }
    // endregion

    //region Setters
    public static void setResolution(int resolution) {
        State.resolution = resolution;
        recalculateAndRedraw();
    }

    public static void setWorldSize(int worldSize) {
        State.worldSize = worldSize;
        recalculateAndRedraw();
    }

    public static void setStart(double start) {
        State.start = start;
        recalculateAndRedraw();
    }

    public static void setEnd(double end) {
        State.end = end;
        recalculateAndRedraw();
    }

    public static void setGridStep(int gridStep) {
        State.gridStep = gridStep;
        recalculateAndRedraw();
    }

    public static void setFunc(String func) {
        State.func = func;
    }

    public static void setLGBTMode(boolean lgbtMode) {
        State.LGBTMode = lgbtMode;
    }
    // endregion

}
