package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.Map;
import java.util.Optional;

import javafx.scene.image.Image;


/**
 * Der FurnitureCatalog ist eine Hilfsklasse zur Verwaltung von
 * Metadaten über Möbelobjekte auf Basis ihrer Icon-Pfade.
 * 
 * Sie übersetzt Icon-Pfade in skalierte Planobjekte und stellt Informationen
 * über Stapelbarkeit und Größe bereit.
 */
public final class FurnitureCatalog {

    /**
     * Metadaten für Möbelobjekte.
     *
     * @param stackable Gibt an, ob das Objekt stapelbar ist
     * @param scale     Skalierungsfaktor für das Icon → Planbild
     */
    public static record Meta(boolean stackable, double scale) { }

    // Zuordnung von Icon-Verzeichnissen zu Möbelmetadaten
    private static final Map<String, Meta> META = Map.of(
        "/img/FurnitureObjektsPane/Stuhl/",        new Meta(false, 0.01), // 3 %
        "/img/FurnitureObjektsPane/Sofa_Sessel/",  new Meta(false, 0.03),// 2.5 %
        "/img/FurnitureObjektsPane/Bett/",         new Meta(false, 0.03),  // 2 %
        "/img/FurnitureObjektsPane/Tisch/",         new Meta(true, 0.02)  // 2 %
    );
  

    /**
     * Wandelt einen Icon-Pfad in den entsprechenden Pfad für das Plan-Rendering um.
     *
     * @param iconPath Pfad des Icons
     * @return Planpfad für die Anzeige im Grundriss
     */
    private static String toPlanPath(String iconPath) {
        return iconPath.replace("/FurnitureObjektsPane/", "/PlanObjektsImg/");
    }


    /**
     * Ermittelt ein {@link Resolved}-Objekt anhand eines Icon-Pfades.
     * Berechnet automatisch Skalierung und Größe auf Basis vordefinierter Metadaten.
     *
     * @param iconPath Pfad zum Iconbild
     * @return Optional mit {@link Resolved}, wenn gültig; sonst {@code Optional.empty()}
     */
    public static Optional<Resolved> fromIcon(String iconPath) {
        int lastSlash = iconPath.lastIndexOf('/') + 1;
        if (lastSlash <= 0) return Optional.empty();
        String dirKey = iconPath.substring(0, lastSlash);

        Meta m = META.get(dirKey);
        if (m == null) return Optional.empty();

        Image img = new Image(FurnitureCatalog.class.getResourceAsStream(
                                  toPlanPath(iconPath)));

        int w = (int) Math.round(img.getWidth()  * m.scale());
        int h = (int) Math.round(img.getHeight() * m.scale());

        return Optional.of(new Resolved(
            toPlanPath(iconPath), w, h, m.stackable()));
    }


    /**
     * Repräsentiert die vollständig aufgelöste Information eines Möbelobjekts
     * inklusive Plan-Pfad, Größe in Pixeln und Stapelbarkeit.
     *
     * @param planPath   Pfad zur Bilddatei im Grundriss
     * @param widthPx    Breite in Pixeln
     * @param heightPx   Höhe in Pixeln
     * @param stackable  Ob das Möbelobjekt stapelbar ist
     */
    public static record Resolved(String planPath,
                                  int widthPx,
                                  int heightPx,
                                  boolean stackable) { }

}
