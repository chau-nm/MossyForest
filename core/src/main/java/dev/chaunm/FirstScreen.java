package dev.chaunm;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import dev.chaunm.data.AnimLibrary;
import dev.chaunm.render.Animator;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private SpriteBatch batch;
    private Texture skyTexture;
    private Viewport viewport;
    private ShapeRenderer shapes;

    private TextureAtlas heroAtlas;
    private Array<TextureAtlas.AtlasRegion> runRegions;

    private Animator heroAnimator;

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        viewport = new FitViewport(480, 270);

        skyTexture = new Texture("bg/bg_1_sky.png");
        skyTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        heroAtlas = new TextureAtlas("atlas/hero.atlas");
        runRegions = heroAtlas.findRegions("body/run");

        heroAnimator = new Animator();
        heroAnimator.play(AnimLibrary.getInstance().get("hero/run"));
    }

    @Override
    public void render(float delta) {
        update(delta);
        draw();
    }

    private void update(float delta) {
        heroAnimator.update(delta);
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.setAutoShapeType(true);

        batch.begin();
        batch.draw(skyTexture, 0, 0, 480, 270);
        drawHero();
        batch.end();

        shapes.begin();
        drawCross(240, 50);
        shapes.end();
    }

    private void drawHero() {
        drawPivot(runRegions.get(heroAnimator.getFrameIndex()), 240f, 50f, 48f, 8f, true);
    }

    private void drawPivot(TextureAtlas.AtlasRegion region, float x, float y, float pivotX, float pivotY, boolean faceLeft) {
        float w = region.getRegionWidth();
        float h = region.getRegionHeight();
        float offsetX = region.offsetX;

        if (faceLeft) {
            pivotX = region.originalWidth - pivotX;
            offsetX = region.originalWidth - region.offsetX - w;
        }

        float left = x - pivotX + offsetX;
        float bottom = y - pivotY + region.offsetY;

        if (faceLeft) {
            batch.draw(region, left + w, bottom, -w, h);
        } else {
            batch.draw(region, left, bottom, w, h);
        }
    }

    public void drawCross(float x, float y) {
        shapes.setColor(Color.RED);
        shapes.line(x - 5, y, x + 5, y);
        shapes.line(x, y - 5, x, y + 5);
    }

    @Override
    public void resize(int width, int height) {
        if(width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        batch.dispose();
        skyTexture.dispose();
        heroAtlas.dispose();
        shapes.dispose();
    }
}
