package pl.epsi;

import bsh.Interpreter;
import imgui.ImGui;
import imgui.glfw.ImGuiImplGlfw;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;
import pl.epsi.glWrapper.render.Renderer;
import pl.epsi.render.FunctionRenderer;
import pl.epsi.render.UIRenderer;

import java.nio.IntBuffer;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_DISABLED;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL;
import static org.lwjgl.glfw.GLFW.GLFW_FALSE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_T;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;
import static org.lwjgl.glfw.GLFW.GLFW_RESIZABLE;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.GLFW_VISIBLE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwGetPrimaryMonitor;
import static org.lwjgl.glfw.GLFW.glfwGetVideoMode;
import static org.lwjgl.glfw.GLFW.glfwGetWindowSize;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.glfw.GLFW.glfwSetInputMode;
import static org.lwjgl.glfw.GLFW.glfwSetKeyCallback;
import static org.lwjgl.glfw.GLFW.glfwSetWindowPos;
import static org.lwjgl.glfw.GLFW.glfwSetWindowShouldClose;
import static org.lwjgl.glfw.GLFW.glfwShowWindow;
import static org.lwjgl.glfw.GLFW.glfwSwapInterval;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Window {

    private long window;
    private boolean mouseLocked = true;

    public void init() {
        GLFWErrorCallback.createPrint(System.err).set();

        if (!glfwInit())
            throw new IllegalStateException("Unable to initialize GLFW");

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);

        window = glfwCreateWindow(800, 600, "Test Env", NULL, NULL);
        Renderer.updateProjMatrix(800, 600);
        if (window == NULL)
            throw new RuntimeException("Failed to create the GLFW window");

        glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
            if (!ImGui.getIO().getWantCaptureKeyboard()) {
                if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE)
                    glfwSetWindowShouldClose(window, true);
                if (key == GLFW_KEY_T && action == GLFW_RELEASE) {
                    if (mouseLocked) {
                        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
                        mouseLocked = false;
                    } else {
                        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
                        mouseLocked = true;
                    }

                    UIRenderer.getInstance().showControlPanel = !UIRenderer.getInstance().showControlPanel;
                }
                if (key == GLFW_KEY_W && action == GLFW_RELEASE) {
                    int[] mode = new int[1];
                    glGetIntegerv(GL_POLYGON_MODE, mode);

                    if (mode[0] == GL_FILL) {
                        glPolygonMode(GL_FRONT_AND_BACK, GL_LINE);
                    } else {
                        glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
                    }

                }
            }
        });

        glfwSetFramebufferSizeCallback(window, (window, width, height) -> {
            glViewport(0, 0, width, height);
            Renderer.projMatrix = new Matrix4f().perspective((float)Math.toRadians(45), width / height, 0.001f, 100000f);
        });


        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);

        try (MemoryStack stack = stackPush()) {
            IntBuffer pWidth = stack.mallocInt(1);
            IntBuffer pHeight = stack.mallocInt(1);

            glfwGetWindowSize(window, pWidth, pHeight);

            GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());

            glfwSetWindowPos(
                    window,
                    (vidmode.width() - pWidth.get(0)) / 2,
                    (vidmode.height() - pHeight.get(0)) / 2
            );
        }

        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);

        this.loop();
        this.cleanup();
    }

    private Camera camera;

    private double lastX, lastY;

    private void loop() {
        GL.createCapabilities();

        glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        camera = new Camera();

        glfwSetCursorPosCallback(window, (window, xPos, yPos) -> {
            double dx = xPos - lastX;
            double dy = yPos - lastY;
            lastX = xPos;
            lastY = yPos;
            if (glfwGetMouseButton(window, GLFW_MOUSE_BUTTON_RIGHT) == GLFW_PRESS) {
                camera.onMouseMove(dx, dy);
            }
            if (glfwGetMouseButton(window, GLFW_MOUSE_BUTTON_MIDDLE) == GLFW_PRESS) {
                camera.pan(dx, dy);
            }
        });

        glfwSetScrollCallback(window, (window, dx, dy) -> {
            camera.onScroll(dy);
        });

        final FunctionRenderer functionRenderer = FunctionRenderer.getInstance();
        final UIRenderer uiRenderer = UIRenderer.getInstance();

        uiRenderer.init();
        functionRenderer.init();

        glfwSetCharCallback(window, UIRenderer.getInstance().imGuiGlfw::charCallback);

        functionRenderer.generateHeightMap();

        Renderer.projMatrix = new Matrix4f().perspective((float)Math.toRadians(45), 800 / 600, 0.001f, 100000f);

        while (!glfwWindowShouldClose(window)) {
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            GL30.glEnable(GL_DEPTH_TEST);

            functionRenderer.setViewMatrix(camera.getViewMatrix());
            functionRenderer.drawGrid();
            functionRenderer.drawFunction();

            Renderer.render();
            Time.onEndFrame();

            UIRenderer.getInstance().onRender();

            glfwSwapBuffers(window);

            glfwPollEvents();
        }

        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);

        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    private void cleanup() {
        ImGui.destroyContext();

        glfwDestroyWindow(window);
        glfwTerminate();
    }

    public long getWindow() { return this.window; }

}
