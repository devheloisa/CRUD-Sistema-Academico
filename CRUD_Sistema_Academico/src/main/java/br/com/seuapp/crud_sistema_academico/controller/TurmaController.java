package br.com.seuapp.crud_sistema_academico.controller;

import br.com.seuapp.crud_sistema_academico.dao.DisciplinaDAO;
import br.com.seuapp.crud_sistema_academico.dao.ProfessorDAO;
import br.com.seuapp.crud_sistema_academico.dao.TurmaDAO;
import br.com.seuapp.crud_sistema_academico.model.Disciplina;
import br.com.seuapp.crud_sistema_academico.model.Professor;
import br.com.seuapp.crud_sistema_academico.model.Turma;
import br.com.seuapp.crud_sistema_academico.utils.AlertaUtil;
import br.com.seuapp.crud_sistema_academico.utils.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class TurmaController {

    // Campos de formulário
    @FXML
    private TextField txtSemestre;

    @FXML
    private TextField txtHorario;

    @FXML
    private ComboBox<Disciplina> comboDisciplina;

    @FXML
    private ComboBox<Professor> comboProfessor;

    // Tabela
    @FXML
    private TableView<Turma> tabelaTurmas;

    @FXML
    private TableColumn<Turma, String> colSemestre;

    @FXML
    private TableColumn<Turma, String> colDisciplina;

    @FXML
    private TableColumn<Turma, String> colProfessor;

    @FXML
    private TableColumn<Turma, String> colHorario;

    // Botões
    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    // DAOs
    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    // Listas observáveis
    private final ObservableList<Turma> listaTurmas = FXCollections.observableArrayList();
    private final ObservableList<Disciplina> listaDisciplinas = FXCollections.observableArrayList();
    private final ObservableList<Professor> listaProfessores = FXCollections.observableArrayList();

    // Turma em edição (null quando for novo)
    private Turma turmaSelecionada;

    @FXML
    public void initialize() {
        // Configurar colunas da tabela
        colSemestre.setCellValueFactory(new PropertyValueFactory<>("semestre"));
        colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));

        colDisciplina.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getDisciplina() != null
                                ? cellData.getValue().getDisciplina().getNome()
                                : ""
                )
        );

        colProfessor.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getProfessor() != null
                                ? cellData.getValue().getProfessor().getNome()
                                : ""
                )
        );

        // Ligar lista à tabela
        tabelaTurmas.setItems(listaTurmas);

        // Listener para seleção na tabela
        tabelaTurmas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, novaSelecao) -> {
                    if (novaSelecao != null) {
                        turmaSelecionada = novaSelecao;
                    }
                }
        );

        // Carregar dados iniciais
        carregarDisciplinas();
        carregarProfessores();
        atualizarListaTurmas();
    }

    private void carregarDisciplinas() {
        listaDisciplinas.setAll(disciplinaDAO.findAll());
        comboDisciplina.setItems(listaDisciplinas);
    }

    private void carregarProfessores() {
        listaProfessores.setAll(professorDAO.findAll());
        comboProfessor.setItems(listaProfessores);
    }

    private void preencherCamposComTurmaSelecionada() {
        txtSemestre.setText(turmaSelecionada.getSemestre());
        txtHorario.setText(turmaSelecionada.getHorario());

        if (turmaSelecionada.getDisciplina() != null) {
            comboDisciplina.getSelectionModel().select(turmaSelecionada.getDisciplina());
        } else {
            comboDisciplina.getSelectionModel().clearSelection();
        }

        if (turmaSelecionada.getProfessor() != null) {
            comboProfessor.getSelectionModel().select(turmaSelecionada.getProfessor());
        } else {
            comboProfessor.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void salvarTurma() {
        String semestre = txtSemestre.getText();
        String horario = txtHorario.getText();
        Disciplina disciplina = comboDisciplina.getValue();
        Professor professor = comboProfessor.getValue();

        if (Validador.isVazio(semestre) || Validador.isVazio(horario) || disciplina == null || professor == null) {
            AlertaUtil.erro("Validação", "Preencha semestre, horário, disciplina e professor.");
            return;
        }

        if (turmaSelecionada == null) {  // Novo cadastro
            Turma t = Turma.builder()
                    .semestre(semestre)
                    .horario(horario)
                    .disciplina(disciplina)
                    .professor(professor)
                    .build();

            turmaDAO.create(t);
            AlertaUtil.info("Sucesso", "Turma cadastrada com sucesso!");

            // Adiciona a turma diretamente à tabela
            listaTurmas.add(t);
        } else {  // Edição
            turmaSelecionada.setSemestre(semestre);
            turmaSelecionada.setHorario(horario);
            turmaSelecionada.setDisciplina(disciplina);
            turmaSelecionada.setProfessor(professor);

            turmaDAO.update(turmaSelecionada);
            AlertaUtil.info("Sucesso", "Turma atualizada com sucesso!");
        }

        limparCampos();
    }

    @FXML
    private void editarTurma() {
        Turma selecionada = tabelaTurmas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            AlertaUtil.erro("Erro", "Selecione uma turma na tabela para editar.");
            return;
        }

        turmaSelecionada = selecionada;
        preencherCamposComTurmaSelecionada();
    }

    @FXML
    private void excluirTurma() {
        Turma selecionada = tabelaTurmas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            AlertaUtil.erro("Erro", "Selecione uma turma na tabela para excluir.");
            return;
        }

        if (AlertaUtil.confirmar("Confirmação", "Deseja realmente excluir esta turma?")) {
            turmaDAO.delete(selecionada);
            AlertaUtil.info("Sucesso", "Turma excluída com sucesso!");
            limparCampos();
            atualizarListaTurmas();
        }
    }

    @FXML
    private void atualizarListaTurmas() {
        listaTurmas.setAll(turmaDAO.findAll());
    }

    private void limparCampos() {
        txtSemestre.clear();
        txtHorario.clear();
        comboDisciplina.getSelectionModel().clearSelection();
        comboProfessor.getSelectionModel().clearSelection();
        turmaSelecionada = null;
        tabelaTurmas.getSelectionModel().clearSelection();
    }

    // NAVEGAÇÃO ENTRE TELAS

    @FXML
    private void abrirTelaCursos(ActionEvent event) throws IOException {
        abrirTela("/view/curso.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirTelaDisciplinas(ActionEvent event) throws IOException {
        abrirTela("/view/disciplicna.fxml", "Cadastro de Disciplinas");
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
