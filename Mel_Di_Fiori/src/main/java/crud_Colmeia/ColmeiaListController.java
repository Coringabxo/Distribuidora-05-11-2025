package crud_Colmeia;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import model.Colmeia;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ColmeiaListController {

    @FXML private TableView<Colmeia> tableEnergetico;
    @FXML private TableColumn<Colmeia, Long> colId;
    @FXML private TableColumn<Colmeia, String> colIdentificacao;
    @FXML private TableColumn<Colmeia, String> colLocalizacao;
    @FXML private TableColumn<Colmeia, String> colTipo;
    @FXML private TableColumn<Colmeia, String> colStatus;
    @FXML private TableColumn<Colmeia, String> colData;
    @FXML private TableColumn<Colmeia, Integer> colQuadros;

    private final ObservableList<Colmeia> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configurar colunas
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colIdentificacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIdentificacao()));
        colLocalizacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLocalizacao()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));

        colData.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataInstalacao() != null
                    ? c.getValue().getDataInstalacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "Não definida"
            )
        );

        colQuadros.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getNumeroQuadros()));

        carregarColmeias();
    }

    private void carregarColmeias() {
        try {
            List<Colmeia> lista = new DAO<>(Colmeia.class).obterTodos(100, 0);
            dados.setAll(lista);
            tableEnergetico.setItems(dados);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaErro("Erro ao carregar Energeticos: " + e.getMessage());
        }
    }

    @FXML
    private void abrirCadastro() {
        try {
            System.out.println("Tentando abrir tela de cadastro...");
            
            // Verificar se o arquivo FXML existe
            java.net.URL url = getClass().getResource("/telas/view/TelaCadastroColmeia.fxml");
            if (url == null) {
                System.err.println("Arquivo FXML não encontrado: /telas/view/TelaCadastroColmeia.fxml");
                mostrarAlertaErro("Arquivo de tela não encontrado: TelaCadastroColmeia.fxml");
                return;
            }
            
            System.out.println("URL do FXML: " + url);
            
            FXMLLoader loader = new FXMLLoader(url);
            Node telaCadastro = loader.load();
            
            System.out.println("FXML carregado com sucesso!");
            
            StackPane painel = obterPainelConteudo();
            if (painel != null) {
                painel.getChildren().setAll(telaCadastro);
                System.out.println("Tela de cadastro aberta com sucesso!");
            } else {
                System.err.println("Painel de conteúdo não encontrado!");
                mostrarAlertaErro("Painel de conteúdo não encontrado!");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erro detalhado ao abrir cadastro: " + e.getMessage());
            mostrarAlertaErro("Erro ao abrir tela de cadastro: " + e.getMessage());
        }
    }

    @FXML
    private void editarColmeia() {
        Colmeia selecionada = tableEnergetico.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlertaAviso("Selecione um carga para editar.");
            return;
        }
    
        try {
            System.out.println("Abrindo edição para Energetico: " + selecionada.getIdentificacao());
            
            // Verificar se o arquivo FXML existe
            java.net.URL url = getClass().getResource("/telas/view/TelaEditColmeia.fxml");
            if (url == null) {
                System.err.println("Arquivo FXML não encontrado: /telas/view/TelaEditColmeia.fxml");
                mostrarAlertaErro("Arquivo de edição não encontrado: TelaEditColmeia.fxml");
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(url);
            Node telaEditar = loader.load();
    
            ColmeiaEditController controller = loader.getController();
            controller.setColmeia(selecionada);
    
            StackPane painel = obterPainelConteudo();
            if (painel != null) {
                painel.getChildren().setAll(telaEditar);
                System.out.println("Tela de edição aberta com sucesso!");
            }
    
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaErro("Erro ao abrir tela de edição: " + e.getMessage());
        }
    }
    
    @FXML
    private void excluirColmeia() {
        Colmeia selecionada = tableEnergetico.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlertaAviso("Selecione uma carga para excluir.");
            return;
        }
        
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmação de exclusão");
        confirmacao.setHeaderText("Excluir Energetico");
        confirmacao.setContentText("Tem certeza que deseja excluir a Carga dos Energeticos: " + selecionada.getIdentificacao() + "?");
        
        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                new DAO<>(Colmeia.class).removerPorIdTransacional(selecionada.getId());
                carregarColmeias();
                mostrarAlertaSucesso("Energetico excluída com sucesso!");
            } catch (Exception e) {
                e.printStackTrace();
                mostrarAlertaErro("Erro ao excluir Energeticos: " + e.getMessage());
            }
        }
    }

    // Método auxiliar para obter o painel de conteúdo
    private StackPane obterPainelConteudo() {
        if (tableEnergetico != null && tableEnergetico.getScene() != null) {
            Node node = tableEnergetico.getScene().lookup("#painelConteudo");
            if (node instanceof StackPane) {
                return (StackPane) node;
            } else {
                System.err.println("Elemento #painelConteudo não é um StackPane: " + node);
            }
        } else {
            System.err.println("TableView ou Scene é nulo");
        }
        return null;
    }

    // Métodos auxiliares para mostrar alertas
    private void mostrarAlertaErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void mostrarAlertaAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void mostrarAlertaSucesso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Sucesso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}