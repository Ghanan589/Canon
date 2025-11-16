package com.example.animation2sprites;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class BoardGame extends View {

    Handler handler;
    ThreadGame threadGame;
    Gun gun;
    ArrayList<Sprite>arl2;
    int counter = 0;
    private boolean isRun = true;



    public BoardGame(Context context) {
        super(context);

        arl2 = new ArrayList<>();
        Bitmap bitmap2 = BitmapFactory.decodeResource(getResources(),R.drawable.images);
        bitmap2 = Bitmap.createScaledBitmap(bitmap2, (int)300, (int)300, true);

        gun = new Gun(640,2000,bitmap2);
        arl2.add(gun);


        threadGame = new ThreadGame();
        threadGame.start(); // runs as thread the run() method

        handler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(@NonNull Message message) {
                counter++;
                if(counter%25 == 0)
                {
                    //Sprite s2 = new Sprite(300,100,40, Color.BLUE);
                    FastBall fb = new FastBall(gun.getBitX(),2000,0,-70,30);
                    arl2.add(fb);

                }

                for (int i = 0; i < arl2.size(); i++) {
                    arl2.get(i).move();
                    if(i!= 0 && arl2.get(i).getX()+30>250 && arl2.get(i).getX()-30<350 && arl2.get(i).getY()+30<650){
                        arl2.remove(i);
                    }
                }

                invalidate(); // clear the canvas and calls to onDraw()
                return false;
            }
        });
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        Paint p = new Paint();
        canvas.drawCircle(300,600,50,p);

        for (int i=0; i<arl2.size();i++)
        {
            arl2.get(i).draw(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if(event.getAction() == MotionEvent.ACTION_DOWN)
        {
            isRun = false;
        }

        if(event.getAction() == MotionEvent.ACTION_MOVE)
        {
            if(event.getX() > gun.getBitX()-150 && event.getX() < gun.getBitX()+150 && event.getY() > gun.getBitY()-150 && event.getY() < gun.getBitY()+150){
                ((Gun)arl2.get(0)).setNewLocation(event.getX());
            }

        }
        if (event.getAction() == MotionEvent.ACTION_UP)
            isRun = true;

        invalidate(); // clears the canvas and call to onDraw()
        return true;
    }

    private class ThreadGame extends Thread{
        @Override
        public void run() {
            super.run();
            while (true)
            {
                try {
                    sleep(40);
                    if(isRun)
                        handler.sendEmptyMessage(0);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
