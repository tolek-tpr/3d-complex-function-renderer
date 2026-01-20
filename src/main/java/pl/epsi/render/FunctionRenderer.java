package pl.epsi.render;

import bsh.BshMethod;
import bsh.EvalError;
import bsh.Interpreter;
import bsh.NameSpace;
import org.joml.Matrix4f;
import pl.epsi.ComplexMath;
import pl.epsi.ComplexNumber;
import pl.epsi.State;
import pl.epsi.Utils;
import pl.epsi.glWrapper.buffers.BufferBuilder;
import pl.epsi.glWrapper.buffers.DrawMode;
import pl.epsi.glWrapper.shader.ShaderProgram;
import pl.epsi.glWrapper.utils.Identifier;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.concurrent.Callable;


public class FunctionRenderer {
    
    private static FunctionRenderer instance;
    
    public static FunctionRenderer getInstance() {
        if (instance == null) instance = new FunctionRenderer();
        return instance;
    }
    
    private BufferBuilder gridBuilder, functionBuilder;
    
    private final ArrayList<ArrayList<ComplexNumber>> heightMap = new ArrayList<>();
    private final Interpreter interpreter = new Interpreter();

    private BshMethod method;
    
    public void init() {
        gridBuilder = new BufferBuilder(DrawMode.LINES, DrawMode.VertexFormat.POSITION_COLOR);
        gridBuilder.withShader(new ShaderProgram(new Identifier("shaders/core/test_shader.vsh"),
                new Identifier("shaders/core/test_shader.fsh")));
        functionBuilder = new BufferBuilder(DrawMode.TRIANGLES, DrawMode.VertexFormat.POSITION_COLOR);
        functionBuilder.withShader(new ShaderProgram(new Identifier("shaders/core/test_shader.vsh"),
                new Identifier("shaders/core/test_shader.fsh")));

        try {
            interpreter.eval("import pl.epsi.ComplexNumber");
            interpreter.eval("import pl.epsi.ComplexMath");
            interpreter.eval("import pl.epsi.State");

            this.regenDynamicFunction();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void regenDynamicFunction() {
        try {
            String f = State.getFunc();

            for (Method m : ComplexMath.class.getDeclaredMethods()) {
                f = Utils.replaceWithoutDotBefore(f, m.getName(), "ComplexMath." + m.getName());
            }

            for (var e : UIRenderer.getInstance().getVariables().entrySet()) {
                interpreter.set(e.getKey(), e.getValue().doubleValue());
            }

            State.setFunc(Utils.replaceZWithoutLetterNeighbors(f, "new ComplexNumber"));

            FunctionRenderer.getInstance().getInterpreter().eval("ComplexNumber eval(double tx, double tz) {\n return new ComplexNumber(%s);\n}".formatted(State.getFunc()));
            NameSpace ns = FunctionRenderer.getInstance().getInterpreter().getNameSpace();
            this.method =
                    ns.getMethod("eval", new Class[]{ double.class, double.class });

            this.generateHeightMap();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void drawFunction() {
        if (!UIRenderer.getInstance().renderFunctionToggle.get()) return;
        if (heightMap.isEmpty()) return;

        int rows = heightMap.size();
        int cols = heightMap.get(0).size();

        for (int z = 0; z < rows - 1; z++) {
            float z0 = -State.getHalfWorld() + z * State.getWorldStep();
            float z1 = -State.getHalfWorld() + (z + 1) * State.getWorldStep();

            for (int x = 0; x < cols - 1; x++) {
                float x0 = -State.getHalfWorld() + x * State.getWorldStep();
                float x1 = -State.getHalfWorld() + (x + 1) * State.getWorldStep();

                float y00 = (float) heightMap.get(z).get(x).a();
                float y01 = (float) heightMap.get(z).get(x + 1).a();
                float y10 = (float) heightMap.get(z + 1).get(x).a();
                float y11 = (float) heightMap.get(z + 1).get(x + 1).a();

                float[] c00 = State.getLGBTMode() ? Utils.chromaColor(x, z) : heightMap.get(z).get(x).getColor();
                float[] c01 = State.getLGBTMode() ? Utils.chromaColor(x, z) : heightMap.get(z).get(x + 1).getColor();
                float[] c10 = State.getLGBTMode() ? Utils.chromaColor(x, z) : heightMap.get(z + 1).get(x).getColor();
                float[] c11 = State.getLGBTMode() ? Utils.chromaColor(x, z) : heightMap.get(z + 1).get(x + 1).getColor();

                // First triangle
                functionBuilder.vertex(x0, y00, z0).color(c00[0], c00[1], c00[2], c00[3]);
                functionBuilder.vertex(x0, y10, z1).color(c10[0], c10[1], c10[2], c10[3]);
                functionBuilder.vertex(x1, y01, z0).color(c01[0], c01[1], c01[2], c01[3]);

                // Second triangle
                functionBuilder.vertex(x1, y01, z0).color(c01[0], c01[1], c01[2], c01[3]);
                functionBuilder.vertex(x0, y10, z1).color(c10[0], c10[1], c10[2], c10[3]);
                functionBuilder.vertex(x1, y11, z1).color(c11[0], c11[1], c11[2], c11[3]);
            }
        }

        functionBuilder.addToQueue();
    }

    public void drawGrid() {
        float hStep = 1;
        float vStep = 1;

        float halfWidth = State.getWorldSize() / 2f;
        float halfDepth = State.getWorldSize() / 2f;

        if (State.getGridStep() <= 0 || State.getGridStep() > 1000) return;

        for (int i = 0; i <= State.getWorldSize(); i += State.getGridStep()) {
            float x = i * hStep - halfWidth;
            if (i == 0) {
                gridBuilder.vertex(x, 0, -halfDepth).color(1, 0, 1, 0);
                gridBuilder.vertex(x, 0, halfDepth).color(1, 0, 1, 0);
            } else {
                gridBuilder.vertex(x, 0, -halfDepth).color(1, 1, 1, 1);
                gridBuilder.vertex(x, 0, halfDepth).color(1, 1, 1, 1);
            }
        }

        for (int i = 0; i <= State.getWorldSize(); i += State.getGridStep()) {
            float z = i * vStep - halfDepth;
            if (i == 0) {
                gridBuilder.vertex(-halfWidth, 0, z).color(1,1,0,0);
                gridBuilder.vertex(halfWidth, 0, z).color(1,1,0,0);
            } else {
                gridBuilder.vertex(-halfWidth, 0, z).color(1, 1, 1, 1);
                gridBuilder.vertex(halfWidth, 0, z).color(1, 1, 1, 1);
            }
        }

        gridBuilder.addToQueue();
    }

    public void generateHeightMap() {
        heightMap.clear();
        try {
            for (int z = 0; z < State.getResolution(); z++) {
                ArrayList<ComplexNumber> row = new ArrayList<>();

                float tz = State.getStart() + z * State.getFuncStep();

                for (int x = 0; x < State.getResolution(); x++) {
                    float tx = State.getStart() + x * State.getFuncStep();

                    //row.add(new ComplexNumber((float) Math.cos(Math.toRadians(tx)), (float) Math.sin(Math.toRadians(tx))));
                    //row.add(new ComplexNumber(tx*tx - tz*tz, 2*tx*tz));
                    //row.add(ComplexMath.pow(new ComplexNumber(tx, tz), State.getExp()));
                    //row.add(ComplexMath.sin(new ComplexNumber(tx, tz)));
                    //array.add((ComplexNumber) interpreter.eval("array.add(new ComplexNumber(" + State.getFunc() + "))"));
                    //row.add((ComplexNumber) interpreter.eval("eval(tx, tz)"));
                    row.add((ComplexNumber) this.method.invoke(new Object[]{ (double) tx, (double) tz }, interpreter));
                    //row.add(ComplexMath.arctan(new ComplexNumber(tx, tz)));
                }

                heightMap.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void setViewMatrix(Matrix4f viewMatrix) {
        gridBuilder.withUniform((s) -> s.uniformMat4f("viewMatrix", viewMatrix));
        functionBuilder.withUniform((s) -> s.uniformMat4f("viewMatrix", viewMatrix));
    }

    public Interpreter getInterpreter() { return this.interpreter; }

    public ArrayList<ArrayList<ComplexNumber>> getHeightMap() { return this.heightMap; }

}
