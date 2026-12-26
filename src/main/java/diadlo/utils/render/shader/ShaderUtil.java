package diadlo.utils.render.shader;

import org.lwjgl.opengl.GL20;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class ShaderUtil {
    private final int programID = GL20.glCreateProgram();
    public static ShaderUtil rounded_rectangle;
    public static ShaderUtil outline;
    public static ShaderUtil rounded_rectangle_gradient;
    public static ShaderUtil rounded_rectangle_gradient_glowed;
    public static ShaderUtil light_kawase_down;
    public static ShaderUtil light_kawase_up;
    public static ShaderUtil blurred_round_rectangle;
    public static ShaderUtil rounded_head_texture;
    public static ShaderUtil substring;
    public static ShaderUtil outline_glow_esp;
    public static ShaderUtil glow_esp;
    public static ShaderUtil outline_esp;
    public static ShaderUtil hands;
    public static ShaderUtil round;
    public static ShaderUtil rounded_outline;
    public static ShaderUtil rounded_texture;
    public static ShaderUtil saturation;
    public static ShaderUtil block_overlay_plasma;
    public static ShaderUtil block_overlay_balatro;
    public static ShaderUtil block_overlay_pretty;
    public static ShaderUtil block_overlay_energy;

    public static void init() {
        if (block_overlay_plasma == null) {
            block_overlay_plasma = new ShaderUtil("block_overlay_plasma", "block_overlay_vertex");
            block_overlay_balatro = new ShaderUtil("block_overlay_balatro", "block_overlay_vertex");
            block_overlay_pretty = new ShaderUtil("block_overlay_pretty", "block_overlay_vertex");
            block_overlay_energy = new ShaderUtil("block_overlay_energy", "block_overlay_vertex");
        }
    }

    public ShaderUtil(String fragmentShaderLoc) {
        this(fragmentShaderLoc, "vertex");
    }

    public ShaderUtil(String fragmentShaderLoc, String vertexShaderLoc) {
        try {
            int fragmentShaderID = this.createShaderFromFile(fragmentShaderLoc, 35632);
            GL20.glAttachShader(this.programID, fragmentShaderID);
            int vertexShaderID = this.createShaderFromFile(vertexShaderLoc, 35633);
            GL20.glAttachShader(this.programID, vertexShaderID);
            GL20.glLinkProgram(this.programID);
            if (GL20.glGetProgrami(this.programID, 35714) == 0) {
                throw new IllegalStateException(
                        "Shader program failed to link: "
                                + GL20.glGetProgramInfoLog(this.programID, 4096));
            }
        } catch (IOException var5) {
            var5.printStackTrace();
            System.out.println("Ошибка при загрузке шейдера: " + fragmentShaderLoc);
        }
    }

    public void attach() {
        GL20.glUseProgram(this.programID);
    }

    public void detach() {
        GL20.glUseProgram(0);
    }

    public void setUniform(String name, float... args) {
        int loc = GL20.glGetUniformLocation(this.programID, name);
        switch (args.length) {
            case 1:
                GL20.glUniform1f(loc, args[0]);
                break;
            case 2:
                GL20.glUniform2f(loc, args[0], args[1]);
                break;
            case 3:
                GL20.glUniform3f(loc, args[0], args[1], args[2]);
                break;
            case 4:
                GL20.glUniform4f(loc, args[0], args[1], args[2], args[3]);
                break;
            default:
                throw new IllegalArgumentException(
                        "Недопустимое количество аргументов для uniform '" + name + "'");
        }
    }

    public void setUniform(String name, int... args) {
        int loc = GL20.glGetUniformLocation(this.programID, name);
        switch (args.length) {
            case 1:
                GL20.glUniform1i(loc, args[0]);
                break;
            case 2:
                GL20.glUniform2i(loc, args[0], args[1]);
                break;
            case 3:
                GL20.glUniform3i(loc, args[0], args[1], args[2]);
                break;
            case 4:
                GL20.glUniform4i(loc, args[0], args[1], args[2], args[3]);
                break;
            default:
                throw new IllegalArgumentException(
                        "Недопустимое количество аргументов для uniform '" + name + "'");
        }
    }

    public void setUniformf(String name, float... args) {
        this.setUniform(name, args);
    }

    public void setUniformf(String var1, double... args) {
        int loc = GL20.glGetUniformLocation(this.programID, var1);
        switch (args.length) {
            case 1:
                GL20.glUniform1f(loc, (float) args[0]);
                break;
            case 2:
                GL20.glUniform2f(loc, (float) args[0], (float) args[1]);
                break;
            case 3:
                GL20.glUniform3f(loc, (float) args[0], (float) args[1], (float) args[2]);
                break;
            case 4:
                GL20.glUniform4f(
                        loc, (float) args[0], (float) args[1], (float) args[2], (float) args[3]);
        }
    }

    private int createShaderFromFile(String shaderName, int shaderType) throws IOException {
        int shader = GL20.glCreateShader(shaderType);
        String shaderSource = this.loadShaderFromFile(shaderName);
        GL20.glShaderSource(shader, shaderSource);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, 35713) == 0) {
            String errorLog = GL20.glGetShaderInfoLog(shader, 4096);
            throw new IllegalStateException(
                    "Shader (" + shaderName + ") failed to compile: " + errorLog);
        } else {
            return shader;
        }
    }

    private String loadShaderFromFile(String shaderName) throws IOException {
        String path = "assets/diadlo/shaders/" + shaderName + ".glsl";

        String var4;
        try (InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Shader file not found: " + path);
            }

            var4 =
                    new BufferedReader(new InputStreamReader(inputStream))
                            .lines()
                            .collect(Collectors.joining("\n"));
        }

        return var4;
    }

    public int getUniform(String name) {
        return GL20.glGetUniformLocation(this.programID, name);
    }
}
