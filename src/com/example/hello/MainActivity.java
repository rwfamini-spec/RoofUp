package com.example.hello;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.MotionEvent;
import android.content.Context;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );

        setContentView(new RoofGame(this));
    }

    class RoofGame extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random random = new Random();

        ArrayList<RectF> roofs = new ArrayList<>();

        final String FACEBOOK_URL =
            "https://www.facebook.com/profile.php?id=61597147020886&mibextid=ZbWKwL";

        int state = 0;
        // 0 = Menu, 1 = Playing, 2 = Game Over

        int score = 0;
        int best = 0;

        float w, h;
        float playerX, playerY;
        float playerSize = 42;
        float velocityY = 0;
        float gravity = 0.85f;
        float jumpPower = -17;
        float speed = 5;
        float roofHeight;

        boolean grounded = true;

        RectF facebookButton = new RectF();
        RectF startButton = new RectF();

        RoofGame(Context context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void setup() {
            w = getWidth();
            h = getHeight();

            if (w <= 0 || h <= 0) return;

            playerX = w * 0.22f;
            roofHeight = h * 0.76f;
            playerY = roofHeight - playerSize;

            roofs.clear();

            roofs.add(new RectF(
                0, roofHeight, w * 0.55f, h
            ));

            roofs.add(new RectF(
                w * 0.70f, roofHeight, w * 1.15f, h
            ));

            roofs.add(new RectF(
                w * 1.35f, roofHeight, w * 1.80f, h
            ));
        }

        void startGame() {
            score = 0;
            speed = 5;
            velocityY = jumpPower;
            grounded = false;
            state = 1;
            setup();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            if (w != getWidth() || h != getHeight()
                || roofs.isEmpty()) {
                setup();
            }

            if (w <= 0 || h <= 0) return;

            drawBackground(c);
            drawBuildings(c);

            if (state == 1) {
                updateGame();
            }

            drawPlayer(c);

            if (state == 0) {
                drawMenu(c);
            }

            if (state == 1) {
                drawScore(c);
                postInvalidateDelayed(16);
            }

            if (state == 2) {
                drawGameOver(c);
            }
        }

        void drawBackground(Canvas c) {
            c.drawColor(Color.rgb(17, 25, 52));

            p.setColor(Color.WHITE);

            for (int i = 0; i < 40; i++) {
                float x = (i * 97) % w;
                float y = (i * 53) % (h * 0.55f);
                c.drawCircle(x, y, 1.6f, p);
            }

            p.setColor(Color.rgb(255, 220, 145));
            c.drawCircle(w * 0.82f, h * 0.15f, 27, p);
        }

        void drawBuildings(Canvas c) {
            for (RectF r : roofs) {

                p.setColor(Color.rgb(55, 66, 94));
                c.drawRect(r, p);

                p.setColor(Color.rgb(255, 180, 55));
                c.drawRect(
                    r.left, r.top,
                    r.right, r.top + 7, p
                );

                p.setColor(Color.rgb(30, 39, 62));

                for (float x = r.left + 20;
                     x < r.right - 10; x += 45) {

                    c.drawRect(
                        x, r.top + 25,
                        x + 17, r.top + 52, p
                    );
                }
            }
        }

        void updateGame() {

            speed = Math.min(10, 5 + score * 0.08f);

            for (RectF r : roofs) {
                r.left -= speed;
                r.right -= speed;
            }

            if (!roofs.isEmpty() && roofs.get(0).right < 0) {
                roofs.remove(0);
            }

            if (!roofs.isEmpty()) {
                RectF last = roofs.get(roofs.size() - 1);

                if (last.right < w * 1.2f) {

                    float gap = 85 + random.nextInt(65);
                    float width = 140 + random.nextInt(100);

                    roofs.add(new RectF(
                        last.right + gap,
                        roofHeight,
                        last.right + gap + width,
                        h
                    ));
                }
            }

            float oldBottom = playerY + playerSize;

            velocityY += gravity;
            playerY += velocityY;

            boolean landed = false;

            for (RectF r : roofs) {

                boolean overlap =
                    playerX + playerSize > r.left &&
                    playerX < r.right;

                if (overlap &&
                    velocityY >= 0 &&
                    oldBottom <= r.top + 10 &&
                    playerY + playerSize >= r.top) {

                    playerY = r.top - playerSize;
                    velocityY = 0;
                    landed = true;
                    break;
                }
            }

            if (landed && !grounded) {
                score++;
                best = Math.max(best, score);
            }

            grounded = landed;

            if (playerY > h + 50) {
                state = 2;
            }
        }

        void drawPlayer(Canvas c) {

            // Body
            p.setColor(Color.rgb(255, 105, 75));

            c.drawRoundRect(
                playerX,
                playerY,
                playerX + playerSize,
                playerY + playerSize,
                10, 10, p
            );

            // Head
            p.setColor(Color.rgb(255, 210, 165));

            c.drawCircle(
                playerX + playerSize / 2,
                playerY - 8,
                13, p
            );

            // Eye
            p.setColor(Color.BLACK);

            c.drawCircle(
                playerX + 27,
                playerY - 10,
                2, p
            );
        }

        void drawScore(Canvas c) {
            p.setColor(Color.WHITE);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(25);
            c.drawText("ROOF UP", 24, 42, p);

            p.setTextSize(21);
            c.drawText("SCORE: " + score, 24, 76, p);
            c.drawText("BEST: " + best, 24, 106, p);
        }

        void drawMenu(Canvas c) {

            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);

            p.setColor(Color.WHITE);
            p.setTextSize(48);
            c.drawText("ROOF UP", w / 2, h * 0.29f, p);

            p.setTextSize(17);
            p.setColor(Color.rgb(190, 205, 235));
            c.drawText(
                "PARKOUR ADVENTURE",
                w / 2, h * 0.35f, p
            );

            startButton.set(
                w * 0.22f, h * 0.43f,
                w * 0.78f, h * 0.52f
            );

            p.setColor(Color.rgb(255, 145, 55));
            c.drawRoundRect(
                startButton, 18, 18, p
            );

            p.setColor(Color.WHITE);
            p.setTextSize(23);
            c.drawText(
                "PLAY GAME",
                w / 2, h * 0.485f, p
            );

            facebookButton.set(
                w * 0.15f, h * 0.62f,
                w * 0.85f, h * 0.76f
            );

            p.setColor(Color.rgb(24, 119, 242));
            c.drawRoundRect(
                facebookButton, 18, 18, p
            );

            p.setColor(Color.WHITE);
            p.setTextSize(21);
            c.drawText(
                "MY FACEBOOK",
                w / 2, h * 0.675f, p
            );

            p.setTextSize(15);
            c.drawText(
                "My Facebook Profile",
                w / 2, h * 0.715f, p
            );

            p.setTextAlign(Paint.Align.LEFT);
        }

        void drawGameOver(Canvas c) {

            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);

            p.setColor(Color.WHITE);
            p.setTextSize(38);

            c.drawText(
                "GAME OVER",
                w / 2, h * 0.38f, p
            );

            p.setTextSize(25);
            c.drawText(
                "SCORE: " + score,
                w / 2, h * 0.46f, p
            );

            c.drawText(
                "BEST: " + best,
                w / 2, h * 0.51f, p
            );

            p.setTextSize(20);
            c.drawText(
                "TAP TO RESTART",
                w / 2, h * 0.60f, p
            );

            p.setTextAlign(Paint.Align.LEFT);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {

            if (e.getAction() == MotionEvent.ACTION_DOWN) {

                float x = e.getX();
                float y = e.getY();

                if (state == 0) {

                    if (facebookButton.contains(x, y)) {

                        try {
                            Intent intent = new Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(FACEBOOK_URL)
                            );
                            getContext().startActivity(intent);
                        } catch (Exception ex) {
                            // Browser unavailable
                        }

                    } else {
                        startGame();
                    }

                } else if (state == 2) {

                    startGame();

                } else if (state == 1 && grounded) {

                    velocityY = jumpPower;
                    grounded = false;
                    invalidate();
                }

                return true;
            }

            return true;
        }
    }
}
