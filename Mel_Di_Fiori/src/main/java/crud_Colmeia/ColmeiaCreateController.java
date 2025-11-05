package crud_Colmeia;

import dao.DAO;
import model.Colmeia;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class ColmeiaCreateController {
    
    @FXML
    private TextField txtNumero;
    
    @FXML
    private DatePicker dateInstalacao;
    
    @FXML
    private TextField txtLocalizacao;
    
    @FXML
    private ComboBox<String> comboSituacao;
    
    @FXML
    private ComboBox<String> comboTipo;
    
    @FXML
    private Spinner<Integer> spinnerNumeroQuadros;
    
    @FXML
    private TextArea txtObservacoes;

    @FXML
    public void initialize() {
        System.out.println("✅ ColmeiaCreateController inicializado");
        
        // Configurar ComboBox
        comboSituacao.getItems().addAll("Ativa", "Inativa", "Em manutenção", "Desativada");
        comboTipo.getItems().addAll("Caixote", "Caixa de papelão", "Caixa de isopor", "Outros");

        // Configurar Spinner
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 10);
        spinnerNumeroQuadros.setValueFactory(valueFactory);
        
        // Definir valores padrão para teste
        comboSituacao.setValue("Ativa");
        comboTipo.setValue("Caixote");
        dateInstalacao.setValue(LocalDate.now());
        
        System.out.println("✅ Campos inicializados com valores padrão");
    }

    @FXML
    private void salvarEnergetico() {
        try {
            System.out.println("🔄 Tentando salvar nova Carga de Energeticos...");
            
            // Validar campos
            if (!validarCampos()) {
                System.out.println("❌ Validação falhou");
                return;
            }

            // Coletar dados dos campos
            String numero = txtNumero.getText().trim();
            LocalDate data = dateInstalacao.getValue();
            String local = txtLocalizacao.getText().trim();
            String situacao = comboSituacao.getValue();
            String tipo = comboTipo.getValue();
            int numeroQuadros = spinnerNumeroQuadros.getValue();
            String obs = txtObservacoes.getText().trim();

            System.out.println("📊 Dados coletados:");
            System.out.println("   Número: " + numero);
            System.out.println("   Data: " + data);
            System.out.println("   Local: " + local);
            System.out.println("   Situação: " + situacao);
            System.out.println("   Tipo: " + tipo);
            System.out.println("   Quadros: " + numeroQuadros);
            System.out.println("   Obs: " + obs);

            // Criar nova colmeia
            System.out.println("🔄 Criando objeto Energetico...");
            Colmeia nova = new Colmeia();
            nova.setIdentificacao(numero);
            nova.setLocalizacao(local);
            nova.setTipo(tipo);
            nova.setStatus(situacao);
            nova.setDataInstalacao(data);
            nova.setNumeroQuadros(numeroQuadros);
            nova.setObservacoes(obs);
            
            System.out.println("✅ Objeto Energetico criado: " + nova);

            // Salvar no banco
            System.out.println("🔄 Salvando no banco...");
            DAO<Colmeia> dao = new DAO<>(Colmeia.class);
            dao.incluirTransacional(nova);
            
            System.out.println("✅ Energetico salva no banco com sucesso!");

            // Mensagem de sucesso
            mostrarAlertaSucesso("Energetico cadastrada com sucesso!");

            // Limpar campos para novo cadastro
            limparCampos();

        } catch (Exception e) {
            System.err.println("❌ ERRO ao salvar Energetico:");
            e.printStackTrace();
            mostrarAlertaErro("Erro ao cadastrar Energetico: " + e.getMessage());
        }
    }

    private boolean validarCampos() {
        System.out.println("🔄 Validando campos...");
        limparEstiloErro();
        boolean valido = true;

        // Validar número
        if (txtNumero.getText() == null || txtNumero.getText().trim().isEmpty()) {
            System.out.println("❌ Campo número está vazio");
            colocarBordaVermelha(txtNumero);
            valido = false;
        } else {
            System.out.println("✅ Número: " + txtNumero.getText().trim());
        }

        // Validar localização
        if (txtLocalizacao.getText() == null || txtLocalizacao.getText().trim().isEmpty()) {
            System.out.println("❌ Campo localização está vazio");
            colocarBordaVermelha(txtLocalizacao);
            valido = false;
        } else {
            System.out.println("✅ Localização: " + txtLocalizacao.getText().trim());
        }

        // Validar tipo
        if (comboTipo.getValue() == null) {
            System.out.println("❌ Campo tipo não selecionado");
            colocarBordaVermelha(comboTipo);
            valido = false;
        } else {
            System.out.println("✅ Tipo: " + comboTipo.getValue());
        }

        // Validar situação
        if (comboSituacao.getValue() == null) {
            System.out.println("❌ Campo situação não selecionado");
            colocarBordaVermelha(comboSituacao);
            valido = false;
        } else {
            System.out.println("✅ Situação: " + comboSituacao.getValue());
        }

        // Validar data
        if (dateInstalacao.getValue() == null) {
            System.out.println("❌ Campo data não selecionado");
            colocarBordaVermelha(dateInstalacao);
            valido = false;
        } else {
            System.out.println("✅ Data: " + dateInstalacao.getValue());
        }

        System.out.println("📋 Validação dos campos: " + (valido ? "VÁLIDO" : "INVÁLIDO"));
        return valido;
    }

    private void limparEstiloErro() {
        txtNumero.setStyle("");
        txtLocalizacao.setStyle("");
        comboTipo.setStyle("");
        comboSituacao.setStyle("");
        dateInstalacao.setStyle("");
    }

    private void colocarBordaVermelha(Control campo) {
        campo.setStyle("-fx-border-color: red; -fx-border-width: 2;");
    }

    @FXML
    private void limparCampos() {
        System.out.println("🔄 Limpando campos...");
        txtNumero.clear();
        dateInstalacao.setValue(LocalDate.now()); // Define data atual
        txtLocalizacao.clear();
        comboSituacao.setValue("Ativa"); // Define valor padrão
        comboTipo.setValue("Caixote"); // Define valor padrão
        spinnerNumeroQuadros.getValueFactory().setValue(10);
        txtObservacoes.clear();
        limparEstiloErro();
        System.out.println("✅ Campos limpos com sucesso");
    }

    // Método para teste rápido - preencher com dados de exemplo
    @FXML
    private void preencherComDadosExemplo() {
        System.out.println("🔄 Preenchendo com dados de exemplo...");
        txtNumero.setText("Energetico " + (System.currentTimeMillis() % 1000));
        txtLocalizacao.setText("Localização Exemplo");
        comboSituacao.setValue("Ativa");
        comboTipo.setValue("Caixote");
        dateInstalacao.setValue(LocalDate.now());
        spinnerNumeroQuadros.getValueFactory().setValue(15);
        txtObservacoes.setText("Observações de exemplo");
        System.out.println("✅ Dados de exemplo preenchidos");
    }

    private void mostrarAlertaErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro no Cadastro");
        alerta.setHeaderText("Não foi possível cadastrar");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void mostrarAlertaSucesso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Cadastro Realizado");
        alerta.setHeaderText("Sucesso!");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}