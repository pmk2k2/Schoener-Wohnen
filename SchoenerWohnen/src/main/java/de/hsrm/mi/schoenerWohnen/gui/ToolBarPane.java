package de.hsrm.mi.schoenerWohnen.gui;


import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class ToolBarPane extends Pane {
    private Runnable furniturePaneToggleHandler;
    
    public ToolBarPane() {

        Image iconZeiger = new Image(getClass().getResourceAsStream("/img/icons/select.png"));
        ImageView iconZeigerView = new ImageView(iconZeiger);

        iconZeigerView.setFitWidth(24);
        iconZeigerView.setFitHeight(24);

        Button selectButton = new Button();
        selectButton.setGraphic(iconZeigerView);
        selectButton.setPrefSize(80, 60); 



        Image iconDrag = new Image(getClass().getResourceAsStream("/img/icons/drag.png"));
        ImageView iconDragView = new ImageView(iconDrag);

        iconDragView.setFitWidth(24);
        iconDragView.setFitHeight(24);

        Button handButton = new Button();
        handButton.setGraphic(iconDragView);
        handButton.setPrefSize(80, 60); 
        
        
        



        Button grundissDropButton = new Button(" ▦ >");
        grundissDropButton.setPrefSize(80, 60); 


        MenuItem etageButton = new MenuItem(" ⌂ Etage");
        MenuItem raumButton = new MenuItem(" ▭ Raum");
        MenuItem wallButton = new MenuItem(" ┃ Wand");
        etageButton.setStyle("-fx-font-size: 16px;");
        raumButton.setStyle("-fx-font-size: 16px;");
        wallButton.setStyle("-fx-font-size: 16px;");


        ContextMenu grundissContextMenu = new ContextMenu(etageButton, raumButton, wallButton);
        grundissDropButton.setOnAction(e -> {
            grundissContextMenu.show(grundissDropButton, Side.BOTTOM, 0, 0);
        });

        etageButton.setOnAction(e -> grundissDropButton.setText("⌂ >"));
        raumButton.setOnAction(e -> grundissDropButton.setText("▭ >"));
        wallButton.setOnAction(e -> grundissDropButton.setText("┃ >"));
        grundissDropButton.setStyle("-fx-font-size: 20px;");







        Button wallDropdownButton = new Button("📏 >");
        wallDropdownButton.setPrefSize(80, 60);

        MenuItem doorButton = new MenuItem(" 🚪 Tür");
        MenuItem windowButton = new MenuItem(" ⊞ Fenster");
        MenuItem socketButton = new MenuItem(" 🔌 Steckdose");

        doorButton.setStyle("-fx-font-size: 16px;");
        windowButton.setStyle("-fx-font-size: 16px;");
        socketButton.setStyle("-fx-font-size: 16px;");

        ContextMenu wallContextMenu = new ContextMenu(doorButton, windowButton, socketButton);

        wallDropdownButton.setOnAction(e -> {
            wallContextMenu.show(wallDropdownButton, Side.BOTTOM, 0, 0);
        });

        doorButton.setOnAction(e -> wallDropdownButton.setText("🚪 >"));
        windowButton.setOnAction(e -> wallDropdownButton.setText("⊞ >"));
        socketButton.setOnAction(e -> wallDropdownButton.setText("🔌 >"));
        wallDropdownButton.setStyle("-fx-font-size: 18px;");




        Button furnitureButton = new Button("🛋");
        furnitureButton.setStyle("-fx-font-size: 24px;");
        furnitureButton.setPrefSize(80, 60); 

        furnitureButton.setOnAction(e -> {
            if (furniturePaneToggleHandler != null) {
                furniturePaneToggleHandler.run();
            } else {
                System.out.println("No handler set!");
            }
        });


        VBox buttons = new VBox(); 
        buttons.getChildren().addAll(
            selectButton,
            handButton,
            grundissDropButton, 
            wallDropdownButton,
            furnitureButton
        );


        getChildren().add(buttons);

        

    }

     public void setFurniturePaneToggleHandler(Runnable handler) {
        this.furniturePaneToggleHandler = handler;
    }

}
