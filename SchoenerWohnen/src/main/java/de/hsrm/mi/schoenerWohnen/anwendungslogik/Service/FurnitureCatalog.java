package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;


import java.util.Map;
import java.util.Optional;

public final class FurnitureCatalog {

    /* --- reine Metadaten, plan-Pfad wird später berechnet --- */
    public static record Meta(double scale,
                              int widthCm,
                              int lengthCm,
                              boolean stackable) { }

    /* ⬇️  Schlüssel = Ordner (mit abschließendem Slash!)  */
    private static final Map<String, Meta> META = Map.of(
        "/img/FurnitureObjektsPane/Stuhl/",       new Meta(0.01, 45, 45, false),
        "/img/FurnitureObjektsPane/Sofa_Sessel/", new Meta(0.03, 180, 90, false),
        "/img/FurnitureObjektsPane/Bett/",        new Meta(0.03, 160, 200, false)
    );

    /* interner Helfer – berechnet aus Icon-Pfad den Plan-Pfad */
    private static String toPlanPath(String iconPath) {
        return iconPath.replace("/FurnitureObjektsPane/", "/PlanObjektsImg/");
    }

    /* öffentlich: alles fertig aufgelöst zurückgeben */
    public static Optional<Resolved> fromIcon(String iconPath) {

        /* 1. Ordnerteil extrahieren */
        int lastSlash = iconPath.lastIndexOf('/') + 1;      // behält Slash
        if (lastSlash <= 0) return Optional.empty();
        String dirKey = iconPath.substring(0, lastSlash);   // z.B. .../Stuhl/

        /* 2. Metadaten finden */
        Meta m = META.get(dirKey);
        if (m == null) return Optional.empty();

        /* 3. fertig zusammensetzen */
        return Optional.of(new Resolved(
                toPlanPath(iconPath),
                m.scale(),
                m.widthCm(),
                m.lengthCm(),
                m.stackable()
        ));
    }

    /* fertig aufgelöste Struktur, die der CanvasController braucht */
    public static record Resolved(String planPath,
                                  double scale,
                                  int widthCm,
                                  int lengthCm,
                                  boolean stackable) { }

    private FurnitureCatalog() {}
}
