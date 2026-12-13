module cl.duoc.pcmarketfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.pcmarketfx to javafx.fxml;
    opens cl.duoc.pcmarketfx.controller to javafx.fxml;

    exports cl.duoc.pcmarketfx;
}