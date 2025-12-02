package br.com.seuapp.crud_sistema_academico.controller;

import br.com.seuapp.crud_sistema_academico.dao.CursoDAO;
import br.com.seuapp.crud_sistema_academico.model.Curso;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.cell.PropertyValueFactory;

public class CursoController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtCargaHoraria;

    @FXML
    private TableView<Curso> tabelaCursos;

    @FXML
    private TableColumn<Curso, String> colNome;

    @FXML
    private TableColumn<Curso, Integer> colCarga;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ObservableList<Curso> listaCursos = FXCollections.observableArrayList();

    // Curso atualmente sendo editado (null quando for cadastro novo)
    private Curso cursoSelecionado;

    @FXML
    public void initialize() {
        // Liga colunas aos atributos da entidade
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCarga.setCellValueFactory(new PropertyValueFactory<>("cargaHoraria"));

        tabelaCursos.setItems(listaCursos);

        // Quando clicar numa linha, guarda a seleção
        tabelaCursos.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, novaSelecao) -> {
                    if (novaSelecao != null) {
                        cursoSelecionado = novaSelecao;
                    }
                }
        );

        // Inicializa a tabela com os dados
        carregarTabela();
    }

    // Preenche os campos com os dados do curso selecionado
    private void preencherCamposComCursoSelecionado() {
        if (cursoSelecionado != null) {
            txtNome.setText(cursoSelecionado.getNome());
            txtCargaHoraria.setText(String.valueOf(cursoSelecionado.getCargaHoraria()));
        }
    }

    // Método para carregar a lista de cursos na tabela
    private void carregarTabela() {
        listaCursos.setAll(cursoDAO.findAll());
    }

    @FXML
    private void editarCurso(ActionEvent event) {
        Curso cursoSelecionado = tabelaCursos.getSelectionModel().getSelectedItem();
        if (cursoSelecionado != null) {
            // Preencher os campos do formulário com os dados do curso selecionado
            txtNome.setText(cursoSelecionado.getNome());
            txtCargaHoraria.setText(String.valueOf(cursoSelecionado.getCargaHoraria()));
            this.cursoSelecionado = cursoSelecionado; // Define o cursoSelecionado para edição
        } else {
            // Exibir alerta caso nenhum curso seja selecionado
            Alert alert = new Alert(Alert.AlertType.WARNING, "É preciso que selecione um curso para editar.", ButtonType.OK);
            alert.show();
        }
    }

    @FXML
    private void salvarCurso(ActionEvent event) {
        // Validar se os campos estão preenchidos
        if (txtNome.getText().isEmpty() || txtCargaHoraria.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Por favor, preencha todos os campos.", ButtonType.OK);
            alert.show();
            return;
        }

        // Cria ou atualiza o curso
        if (cursoSelecionado == null) { // Novo curso
            // Cria um novo curso e salva no banco de dados
            cursoSelecionado = new Curso(txtNome.getText(), Integer.parseInt(txtCargaHoraria.getText()));
            cursoDAO.create(cursoSelecionado);

            // Adiciona o novo curso à tabela imediatamente
            listaCursos.add(cursoSelecionado); // Atualiza a tabela com o novo curso

        } else { // Atualiza o curso existente
            cursoSelecionado.setNome(txtNome.getText());
            cursoSelecionado.setCargaHoraria(Integer.parseInt(txtCargaHoraria.getText()));
            cursoDAO.update(cursoSelecionado);

            // Não atualiza a tabela imediatamente, isso será feito com o botão Atualizar
        }

        // Limpa os campos, mas não atualiza a tabela imediatamente
        limparCampos();
    }

    @FXML
    private void atualizarListaCursos(ActionEvent event) {
        // Recarrega a tabela com os cursos mais recentes do banco
        carregarTabela();
    }

    @FXML
    private void excluirCurso(ActionEvent event) {
        Curso cursoSelecionado = tabelaCursos.getSelectionModel().getSelectedItem();
        if (cursoSelecionado != null) {
            cursoDAO.delete(cursoSelecionado);
            carregarTabela(); // Atualiza a tabela após exclusão
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Por favor, selecione um curso para excluir.", ButtonType.OK);
            alert.show();
        }
    }

    // Limpar os campos de entrada
    private void limparCampos() {
        txtNome.clear();
        txtCargaHoraria.clear();
        cursoSelecionado = null; // Reseta a seleção do curso
    }

    // NAVEGAÇÃO ENTRE TELAS

    @FXML
    private void abrirTelaCursos(ActionEvent event) throws IOException {
        abrirTela("/view/curso.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirTelaDisciplinas(ActionEvent event) throws IOException {
        abrirTela("/view/disciplina.fxml", "Cadastro de Disciplinas");
    }

    @FXML
    private void abrirTelaProfessores(ActionEvent event) throws IOException {
        abrirTela("/view/professor.fxml", "Cadastro de Professores");
    }

    @FXML
    private void abrirTelaTurmas(ActionEvent event) throws IOException {
        abrirTela("/view/turma.fxml", "Cadastro de Turmas");
    }

    private void abrirTela(String caminhoFxml, String titulo) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFxml));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(titulo);
        stage.setScene(new Scene(root));
        stage.show();
    }
}
