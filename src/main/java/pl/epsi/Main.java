package pl.epsi;

import imgui.ImGui;
import pl.epsi.glWrapper.buffers.BufferBuilder;
import pl.epsi.glWrapper.utils.*;

import java.util.ArrayList;

public class Main {

    private static final Window window = new Window();

    public static void main(String[] args) throws InterruptedException {
        Thread.sleep(5000);
        window.init();
    }

    public static Window getWindow() { return Main.window; }




}
