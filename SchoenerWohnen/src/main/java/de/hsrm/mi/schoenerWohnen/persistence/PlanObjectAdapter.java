package de.hsrm.mi.schoenerWohnen.persistence;
import java.lang.reflect.Type;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;

public class PlanObjectAdapter implements JsonSerializer<PlanObject>, JsonDeserializer<PlanObject> {

    @Override
    public JsonElement serialize(PlanObject src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject obj = context.serialize(src).getAsJsonObject();

        if (src instanceof FurnitureObject) {
            obj.addProperty("type", "furniture");
        } else if (src instanceof WallObject) {
            obj.addProperty("type", "wall");
        }

        return obj;
    }

    @Override
    public PlanObject deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        JsonObject obj = json.getAsJsonObject();
        String type = obj.get("type").getAsString();

        return switch (type) {
            case "furniture" -> context.deserialize(json, FurnitureObject.class);
            case "wall"      -> context.deserialize(json, WallObject.class);
            default -> throw new JsonParseException("Unknown PlanObject type: " + type);
        };
    }
}
