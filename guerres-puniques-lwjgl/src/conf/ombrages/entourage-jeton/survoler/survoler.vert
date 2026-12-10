#version 330

layout (location = 0) in vec3 position;

uniform mat4 projection;
uniform mat4 vision;
uniform mat4 transformation;
uniform mat4 deplacement;

void main() {
    gl_Position = projection * vision * transformation * deplacement * vec4(position, 1.0);
}
