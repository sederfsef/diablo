package diadlo.renderengine.providers;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class ShaderProgram {
    private final int programId;
    private final Map<String, Integer> uniformLocationCache = new HashMap<>();

    public ShaderProgram(String vertexSource, String fragmentSource) {
        int vs = compile(35633, vertexSource);
        int fs = compile(35632, fragmentSource);
        this.programId = GL20.glCreateProgram();
        GL20.glAttachShader(this.programId, vs);
        GL20.glAttachShader(this.programId, fs);
        GL20.glLinkProgram(this.programId);
        MemoryStack stack = MemoryStack.stackPush();

        try {
            IntBuffer status = stack.mallocInt(1);
            GL20.glGetProgramiv(this.programId, 35714, status);
            if (status.get(0) == 0) {
                String log = GL20.glGetProgramInfoLog(this.programId);
                GL20.glDeleteShader(vs);
                GL20.glDeleteShader(fs);
                GL20.glDeleteProgram(this.programId);
                throw new IllegalStateException("Program link failed: " + log);
            }
        } catch (Throwable var91) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable var81) {
                    var91.addSuppressed(var81);
                }
            }

            throw var91;
        }

        if (stack != null) {
            stack.close();
        }

        GL20.glDetachShader(this.programId, vs);
        GL20.glDetachShader(this.programId, fs);
        GL20.glDeleteShader(vs);
        GL20.glDeleteShader(fs);
    }

    public static ShaderProgram fromResources(String vertexPath, String fragmentPath) {
        String vs = ResourceUtils.readText(vertexPath);
        String fs = ResourceUtils.readText(fragmentPath);
        return new ShaderProgram(vs, fs);
    }

    private static int compile(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        MemoryStack stack = MemoryStack.stackPush();

        try {
            IntBuffer status = stack.mallocInt(1);
            GL20.glGetShaderiv(shader, 35713, status);
            if (status.get(0) == 0) {
                String log = GL20.glGetShaderInfoLog(shader);
                GL20.glDeleteShader(shader);
                throw new IllegalStateException("Shader compile failed: " + log);
            }
        } catch (Throwable var71) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable var61) {
                    var71.addSuppressed(var61);
                }
            }

            throw var71;
        }

        if (stack != null) {
            stack.close();
        }

        return shader;
    }

    public void use() {
        GL20.glUseProgram(this.programId);
    }

    public void delete() {
        GL20.glDeleteProgram(this.programId);
    }

    public int id() {
        return this.programId;
    }

    public int getUniformLocation(String name) {
        Integer cached = this.uniformLocationCache.get(name);
        if (cached != null) {
            return cached;
        } else {
            int location = GL20.glGetUniformLocation(this.programId, name);
            this.uniformLocationCache.put(name, location);
            return location;
        }
    }

    public void setUniform(String name, float value) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform1f(loc, value);
        }
    }

    public void setUniform(String name, int value) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform1i(loc, value);
        }
    }

    public void setUniform(String name, float x, float y) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform2f(loc, x, y);
        }
    }

    public void setUniform(String name, float x, float y, float z) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform3f(loc, x, y, z);
        }
    }

    public void setUniform(String name, float x, float y, float z, float w) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform4f(loc, x, y, z, w);
        }
    }

    public void setUniformMatrix4f(String name, Matrix4f matrix) {
        int loc = this.getUniformLocation(name);
        if (loc != -1) {
            MemoryStack stack = MemoryStack.stackPush();

            try {
                FloatBuffer buffer = stack.mallocFloat(16);
                matrix.get(buffer);
                GL20.glUniformMatrix4fv(loc, false, buffer);
            } finally {
                stack.close();
            }
        }
    }
}
