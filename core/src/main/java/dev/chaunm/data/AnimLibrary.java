package dev.chaunm.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import dev.chaunm.render.AnimDef;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AnimLibrary {
    private final Map<String, AnimDef> anims = new HashMap<>();

    private static AnimLibrary instance;

    private AnimLibrary() {
        loadData();
    }

    public static AnimLibrary getInstance() {
        if (instance == null) {
            instance = new AnimLibrary();
        }
        return instance;
    }

    private void loadData() {
        JsonValue root = new JsonReader().parse(Gdx.files.internal("data/animations.json"));
        for (JsonValue entry: root) {
            int frames = entry.getInt("frames");
            int fps = entry.getInt("fps");
            boolean loop = entry.getBoolean("loop");

            anims.put(entry.name, new AnimDef(frames, fps, loop));
        }
    }

    public AnimDef get(String name) {
        return Optional.ofNullable(anims.get(name))
            .orElseThrow(() -> new IllegalArgumentException("Animation " + name + " is not exist"));
    }
}
