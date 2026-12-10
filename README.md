# LOCAL CHESS — OpenGL ES 2.0 3D engine component

This package adds a dependency-free real-time 3D renderer component (not a Canvas perspective trick):

- `app/src/main/java/com/example/localchess/engine/Chess3DEngine.java`
- `app/src/main/java/com/example/localchess/engine/Chess3DView.java`

It renders a raised board, alternating tiles and piece-shaped low-poly meshes with depth testing in OpenGL ES 2.0. It accepts an 8x8 `char[][]` position (uppercase = white, lowercase = black, `.` = empty), supports camera yaw and zoom setters, and can be embedded in an Activity.

## Embed
```java
Chess3DView view = new Chess3DView(this);
view.engine().setPosition(board8x8);
setContentView(view);
```

Call `view.engine().setPosition(position)` after every legal move. `rotate(float radians)` and `setZoom(float)` control camera angle/zoom. The component is pure Java and Android GLES; no external renderer library or Kotlin is required.

The current project retains the existing 2D game/activity as its stable playable UI and ships this reusable 3D engine component separately, ready to wire into the chess move controller. It is not claimed that the current launcher activity already uses the 3D renderer; doing so requires replacing its Canvas board and connecting its selection/touch coordinate mapping to the GL camera.
