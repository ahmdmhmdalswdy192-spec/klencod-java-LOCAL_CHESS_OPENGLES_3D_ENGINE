package com.example.localchess.engine;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.*;
import java.util.concurrent.atomic.AtomicReference;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Dependency-free OpenGL ES 2.0 chess-table renderer. Board coordinates: row 0 is black's back rank. */
public final class Chess3DEngine implements GLSurfaceView.Renderer {
    private static final String VS="attribute vec3 aPos; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPos,1.0);}";
    private static final String FS="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
    private final AtomicReference<char[][]> position=new AtomicReference<>(initial());
    private FloatBuffer vertices; private int program,posLoc,mvpLoc,colorLoc;
    private final float[] proj=new float[16],view=new float[16],vp=new float[16],model=new float[16],mvp=new float[16];
    private int width=1,height=1; private volatile float yaw=0.0f, zoom=9.5f;
    public void setPosition(char[][] board){if(board==null||board.length!=8)return;char[][] copy=new char[8][8];for(int r=0;r<8;r++){if(board[r]==null||board[r].length!=8)return;System.arraycopy(board[r],0,copy[r],0,8);}position.set(copy);}
    public void rotate(float radians){yaw=radians;} public void setZoom(float z){zoom=Math.max(7.0f,Math.min(14.0f,z));}
    public static char[][] initial(){String[] s={"rnbqkbnr","pppppppp","........","........","........","........","PPPPPPPP","RNBQKBNR"};char[][] b=new char[8][8];for(int r=0;r<8;r++)b[r]=s[r].toCharArray();return b;}
    @Override public void onSurfaceCreated(GL10 gl,EGLConfig cfg){GLES20.glClearColor(.055f,.075f,.09f,1);GLES20.glEnable(GLES20.GL_DEPTH_TEST);GLES20.glEnable(GLES20.GL_CULL_FACE);program=link(VS,FS);posLoc=GLES20.glGetAttribLocation(program,"aPos");mvpLoc=GLES20.glGetUniformLocation(program,"uMVP");colorLoc=GLES20.glGetUniformLocation(program,"uColor");}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){width=Math.max(1,w);height=Math.max(1,h);GLES20.glViewport(0,0,width,height);Matrix.perspectiveM(proj,0,42,(float)width/height,.1f,40f);}
    @Override public void onDrawFrame(GL10 gl){GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);Matrix.setLookAtM(view,0,(float)Math.sin(yaw)*zoom,7.4f,(float)Math.cos(yaw)*zoom,0,0,0,0,1,0);Matrix.multiplyMM(vp,0,proj,0,view,0);GLES20.glUseProgram(program);char[][] b=position.get();
      // raised wooden table slab
      box(-.0f,-.18f,0,8.5f,.32f,8.5f,new float[]{.28f,.16f,.075f,1});
      for(int r=0;r<8;r++)for(int c=0;c<8;c++){float x=c-3.5f,z=r-3.5f;box(x,0,z,.99f,.08f,.99f,((r+c)&1)==0?new float[]{.86f,.78f,.62f,1}:new float[]{.20f,.38f,.31f,1});char p=b[r][c];if(p!='.')piece(x,.08f,z,Character.isUpperCase(p));}
    }
    private void piece(float x,float y,float z,boolean white){float[] col=white?new float[]{.93f,.91f,.84f,1}:new float[]{.10f,.13f,.16f,1};cylinder(x,y,z,.25f,.10f,col);cylinder(x,y+.09f,z,.17f,.16f,col);cylinder(x,y+.22f,z,.115f,.20f,col);sphere(x,y+.40f,z,.12f,col);}
    private void sphere(float x,float y,float z,float rad,float[] col){ // low-poly sphere as stacked octagonal bands
      for(int k=0;k<5;k++){float yy=y-rad+(2*rad*k/5f),rr=(float)Math.sqrt(Math.max(.01,1-Math.pow((yy-y)/rad,2)))*rad;cylinder(x,yy,z,rr,.045f,col);}}
    private void cylinder(float x,float y,float z,float radius,float h,float[] col){int n=16;float[] v=new float[n*6*3];int q=0;for(int i=0;i<n;i++){double a=2*Math.PI*i/n,b=2*Math.PI*(i+1)/n;float x1=(float)Math.cos(a)*radius,z1=(float)Math.sin(a)*radius,x2=(float)Math.cos(b)*radius,z2=(float)Math.sin(b)*radius;float[] tri={x,y+h,z,x+x1,y,z+z1,x+x2,y,z+z2,x+x1,y,z+z1,x+x2,y,z+z2,x,y+h,z};for(float f:tri)v[q++]=f;}draw(v,col);}
    private void box(float x,float y,float z,float sx,float sy,float sz,float[] col){float a=x-sx/2,b=x+sx/2,c=y-sy/2,d=y+sy/2,e=z-sz/2,f=z+sz/2;float[] v={a,c,e,b,c,e,b,d,e,a,c,e,b,d,e,a,d,e,a,c,f,b,c,f,b,d,f,a,c,f,b,d,f,a,d,f,a,c,e,a,c,f,b,c,f,b,c,e,a,c,e,a,d,e,b,d,e,b,d,f,a,d,f,a,d,e,a,c,e,a,c,f,a,d,f,a,d,e,b,c,e,b,c,f,b,d,f,b,c,e,b,d,e,b,d,f};draw(v,col);}
    private void draw(float[] v,float[] col){ByteBuffer bb=ByteBuffer.allocateDirect(v.length*4).order(ByteOrder.nativeOrder());vertices=bb.asFloatBuffer();vertices.put(v).position(0);GLES20.glEnableVertexAttribArray(posLoc);GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,0,vertices);Matrix.setIdentityM(model,0);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES20.glUniform4fv(colorLoc,1,col,0);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,v.length/3);}
    private int link(String vs,String fs){int v=shader(GLES20.GL_VERTEX_SHADER,vs),f=shader(GLES20.GL_FRAGMENT_SHADER,fs),p=GLES20.glCreateProgram();GLES20.glAttachShader(p,v);GLES20.glAttachShader(p,f);GLES20.glLinkProgram(p);int[] ok={0};GLES20.glGetProgramiv(p,GLES20.GL_LINK_STATUS,ok,0);if(ok[0]==0)throw new IllegalStateException(GLES20.glGetProgramInfoLog(p));return p;}
    private int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);int[] ok={0};GLES20.glGetShaderiv(s,GLES20.GL_COMPILE_STATUS,ok,0);if(ok[0]==0)throw new IllegalStateException(GLES20.glGetShaderInfoLog(s));return s;}
}
