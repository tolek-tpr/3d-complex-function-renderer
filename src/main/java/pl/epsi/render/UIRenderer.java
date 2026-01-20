package pl.epsi.render;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiInputTextFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.type.ImBoolean;
import imgui.type.ImDouble;
import imgui.type.ImString;
import pl.epsi.Main;
import pl.epsi.State;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class UIRenderer {

    private static UIRenderer instance;

    public static UIRenderer getInstance() {
        if (instance == null) instance = new UIRenderer();
        return instance;
    }

    public final ImGuiImplGlfw imGuiGlfw = new ImGuiImplGlfw();
    private final ImGuiImplGl3 imGuiGl3 = new ImGuiImplGl3();

    private final ImString func = new ImString(1000);

    private final ImBoolean variablesWindowOpen = new ImBoolean(false);
    public final ImBoolean renderFunctionToggle = new ImBoolean(true);
    private boolean isEnteringVariableName = false;
    private final ImString nameBuffer = new ImString(1000);

    private final LinkedHashMap<String, ImDouble> variables = new LinkedHashMap<>();

    public boolean showControlPanel = false;

    public void init() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.setIniFilename(null);

        imGuiGlfw.init(Main.getWindow().getWindow(), true);
        imGuiGl3.init("#version 330 core");
        func.set(State.getFunc());
    }

    public void onRender() {
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();

        if (this.showControlPanel) {
            ImGui.setNextWindowSize(370, 260, ImGuiCond.Once);
            ImGui.begin("Control Panel");
            ImGui.text("Renderer Settings:");

            UIUtils.sliderInt("Resolution", State::getResolution, State::setResolution, 1, 500);
            UIUtils.sliderInt("World Size", State::getWorldSize, State::setWorldSize, 1, 1000);
            UIUtils.inputInt("Grid Step", State::getGridStep, State::setGridStep);
            UIUtils.inputDouble("Start", State::getStart, State::setStart);
            UIUtils.inputDouble("End", State::getEnd, State::setEnd);

            UIUtils.inputString("Function", func, State::setFunc);
            UIUtils.button("Reload Function", () -> FunctionRenderer.getInstance().regenDynamicFunction());

            UIUtils.button("Change Variables", () -> variablesWindowOpen.set(true));
            UIUtils.button("LGBT Mode", () -> State.setLGBTMode(!State.getLGBTMode()));

            ImGui.checkbox("Render Function", renderFunctionToggle);

            if (variablesWindowOpen.get()) {
                ImGui.setNextWindowSize(300, 300, ImGuiCond.Once);
                ImGui.setNextWindowPos(400, 200, ImGuiCond.Once);
                ImGui.begin("Variables Window", variablesWindowOpen);

                UIUtils.button("Add Variable", () -> {
                    if (!isEnteringVariableName) {
                        isEnteringVariableName = true;
                        nameBuffer.clear();
                    }
                });

                if (isEnteringVariableName) {
                    if (ImGui.inputText("Name", nameBuffer, ImGuiInputTextFlags.EnterReturnsTrue)) {
                        variables.put(nameBuffer.get(), new ImDouble(0));
                        isEnteringVariableName = false;
                    }
                }

                variables.forEach((k, v) -> {
                    UIUtils.inputDouble(k, v::get, v::set, 1, 10);
                });

                ImGui.end();
            }

            ImGui.end();
        }

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }

    public LinkedHashMap<String, ImDouble> getVariables() { return this.variables; }

}
