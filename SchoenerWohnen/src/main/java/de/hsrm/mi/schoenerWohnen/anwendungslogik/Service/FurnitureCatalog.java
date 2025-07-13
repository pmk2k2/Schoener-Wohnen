package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.Map;
import java.util.Optional;

import javafx.scene.image.Image;

public final class FurnitureCatalog {

    /** stackable + индивидуальный масштаб */
    public static record Meta(boolean stackable, double scale) { }

    /* ──────────────── СЮДА вносим желаемые коэффициенты ─────────────── */
    private static final Map<String, Meta> META = Map.of(
        //         ключ-папка                             stackable  scale
        "/img/FurnitureObjektsPane/Stuhl/",        new Meta(false, 0.01), // 3 %
        "/img/FurnitureObjektsPane/Sofa_Sessel/",  new Meta(false, 0.03),// 2.5 %
        "/img/FurnitureObjektsPane/Bett/",         new Meta(false, 0.03),  // 2 %
        "/img/FurnitureObjektsPane/Tisch/",         new Meta(false, 0.02)  // 2 %
    );
    /* ─────────────────────────────────────────────────────────────────── */

    /* иконка → картинка в плане */
    private static String toPlanPath(String iconPath) {
        return iconPath.replace("/FurnitureObjektsPane/", "/PlanObjektsImg/");
    }

    public static Optional<Resolved> fromIcon(String iconPath) {
        int lastSlash = iconPath.lastIndexOf('/') + 1;
        if (lastSlash <= 0) return Optional.empty();
        String dirKey = iconPath.substring(0, lastSlash);

        Meta m = META.get(dirKey);
        if (m == null) return Optional.empty();

        /* загружаем PNG один раз, считаем итоговый размер */
        Image img = new Image(FurnitureCatalog.class.getResourceAsStream(
                                  toPlanPath(iconPath)));

        int w = (int) Math.round(img.getWidth()  * m.scale());
        int h = (int) Math.round(img.getHeight() * m.scale());

        return Optional.of(new Resolved(
            toPlanPath(iconPath), w, h, m.stackable()));
    }

    public static record Resolved(String planPath,
                                  int widthPx,
                                  int heightPx,
                                  boolean stackable) { }

    private FurnitureCatalog() {}
}
