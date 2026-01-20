package pl.epsi;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class Camera {

    private Vector3f target = new Vector3f(0, 0, 0);
    private float zoom = 25f;
    private float rotY = 225f;
    private float rotXZ = 45f;
    private Vector3f cameraPos = new Vector3f(5, 5, 5);
    private final Vector3f up = new Vector3f(0, 1, 0);

    public Matrix4f getViewMatrix() {
        //rotY += 1;
        Matrix4f view = new Matrix4f().lookAt(
                getCameraPos(),
                target,
                new Vector3f(0, 1, 0)
        );
        return view;
    }

    public Vector3f getCameraPos() {
        float radYaw = (float) Math.toRadians(rotY);   // horizontal rotation
        float radPitch = (float) Math.toRadians(rotXZ); // vertical rotation

        float x = target.x + zoom * (float)(Math.cos(radPitch) * Math.sin(radYaw));
        float y = target.y + zoom * (float)(Math.sin(radPitch));
        float z = target.z + zoom * (float)(Math.cos(radPitch) * Math.cos(radYaw));

        this.cameraPos.set(x, y, z);
        return this.cameraPos;
    }

    public void onMouseMove(double dx, double dy) {
        rotY -= (float) (dx * 0.1f);
        rotXZ += (float) (dy * 0.1f);
    }

    public void onScroll(double dx) {
        this.zoom -= (float) (dx * (GLFW.glfwGetKey(Main.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS ? 8.0f : 1.0f));
    }

    public void pan(double dx, double dy) {
        float sensitivity = 0.01f;

        // Right vector = cross(viewDir, up)
        Vector3f viewDir = new Vector3f();
        target.sub(cameraPos, viewDir).normalize(); // direction from camera to target

        Vector3f right = new Vector3f();
        viewDir.cross(up, right).normalize();

        Vector3f cameraUp = new Vector3f(up).normalize();

        // Move target along right/up
        right.mul((float) (-dx * sensitivity));     // negative to match screen movement
        cameraUp.mul((float) (dy * sensitivity));

        target.add(right).add(cameraUp);
        cameraPos.add(right).add(cameraUp); // move camera as well
    }

}
