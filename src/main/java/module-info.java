module cl.duoc.pcmarketfx {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.pcmarketfx to javafx.fxml;
    exports cl.duoc.pcmarketfx;
}