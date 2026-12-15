package cl.duoc.gestordepasteleria;

import cl.duoc.gestordepasteleria.controller.MainController;
import cl.duoc.gestordepasteleria.dao.ProductoPedidoDAOmysql;
import cl.duoc.gestordepasteleria.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.setRepository(new PedidoRepository(new ProductoPedidoDAOmysql()));
        stage.setTitle("Gestor de Pasteleria");
        stage.setScene(scene);
        stage.show();
    }
}