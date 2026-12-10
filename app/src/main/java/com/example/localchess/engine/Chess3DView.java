package com.example.localchess.engine;
import android.content.Context;import android.opengl.GLSurfaceView;import android.view.MotionEvent;
/** Ready-to-embed GLSurfaceView wrapper for Chess3DEngine (OpenGL ES 2.0). */
public final class Chess3DView extends GLSurfaceView {
 private final Chess3DEngine engine;
 private float lastX;
 public Chess3DView(Context context){super(context);setEGLContextClientVersion(2);engine=new Chess3DEngine();setRenderer(engine);setRenderMode(RENDERMODE_CONTINUOUSLY);}
 public Chess3DEngine engine(){return engine;}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){lastX=e.getX();return true;}if(e.getAction()==MotionEvent.ACTION_MOVE){float dx=e.getX()-lastX;lastX=e.getX();engine.rotate(dx*.008f);return true;}return true;}
}
