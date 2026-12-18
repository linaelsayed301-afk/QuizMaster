package com.example.quizmaster.navigation

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizmaster.quizInstructor.*
import com.example.quizmaster.viewmodel.QuizViewModel
import androidx.activity.compose.BackHandler

@Composable
fun AppNavigation(onBackClick: () -> Unit = {}) {


    val vm: QuizViewModel = viewModel()

    val quizzes by vm.quizzes.collectAsState()
    val questions by vm.questions.collectAsState()
    val error by vm.error.collectAsState()

    var currentScreen by remember { mutableStateOf("quizzes") }
    var selectedQuizId by remember { mutableStateOf<Int?>(null) }

    var editingQuiz by remember {
        mutableStateOf<com.example.quizmaster.model.Quiz?>(null)
    }

    var editingQuestion by remember {
        mutableStateOf<com.example.quizmaster.model.Question?>(null)
    }

    LaunchedEffect(Unit) {
        vm.loadQuizzes()
    }

    LaunchedEffect(selectedQuizId) {
        selectedQuizId?.let {
            vm.loadQuestions(it)
        }
    }
    BackHandler {
        when (currentScreen) {
            "quizzes" -> onBackClick()
            "createQuiz" -> currentScreen = "quizzes"
            "questions" -> currentScreen = "quizzes"
            "addQuestion" -> currentScreen = "questions"
        }
    }

    val selectedQuiz = quizzes.find { it.id == selectedQuizId }

    when (currentScreen) {

        "quizzes" -> {
            QuizListScreen(
                quizzes = quizzes,

                onCreateQuizClick = {
                    editingQuiz = null
                    currentScreen = "createQuiz"
                },

                onDeleteQuiz = { quiz ->
                    vm.deleteQuiz(quiz.id)
                },

                onEditQuiz = { quiz ->
                    editingQuiz = quiz
                    currentScreen = "createQuiz"
                },

                onQuizClick = { quiz ->
                    selectedQuizId = quiz.id
                    currentScreen = "questions"
                }
            )
        }

        "createQuiz" -> {
            CreateQuizScreen(
                quiz = editingQuiz,

                onSaveQuiz = { title, description, duration, totalQuestions ->

                    if (editingQuiz == null) {
                        vm.addQuiz(
                            title,
                            description,
                            duration,
                            totalQuestions
                        )
                    } else {
                        vm.updateQuiz(
                            editingQuiz!!.id,
                            title,
                            description,
                            duration,
                            totalQuestions
                        )
                    }

                    editingQuiz = null
                    currentScreen = "quizzes"
                },

                onBackClick = {
                    editingQuiz = null
                    currentScreen = "quizzes"
                }
            )
        }

        "questions" -> {
            if (selectedQuiz != null) {
                QuestionListScreen(
                    quiz = selectedQuiz,
                    questions = questions,

                    onBackClick = {
                        currentScreen = "quizzes"
                    },

                    onAddQuestionClick = {
                        editingQuestion = null
                        currentScreen = "addQuestion"
                    },

                    onEditQuestion = { question ->
                        editingQuestion = question
                        currentScreen = "addQuestion"
                    },

                    onDeleteQuestion = { question ->
                        vm.deleteQuestion(selectedQuiz.id, question.id)
                    }
                )
            }
        }

        "addQuestion" -> {
            if (selectedQuiz != null) {
                AddQuestionScreen(
                    question = editingQuestion,

                    onSaveQuestion = { questionText, options, correctAnswer ->

                        if (editingQuestion == null) {
                            vm.addQuestion(
                                selectedQuiz.id,
                                questionText,
                                options,
                                correctAnswer
                            )
                        } else {
                            vm.updateQuestion(
                                selectedQuiz.id,
                                editingQuestion!!.id,
                                questionText,
                                options,
                                correctAnswer
                            )
                        }

                        editingQuestion = null
                        currentScreen = "questions"
                    },

                    onBackClick = {
                        editingQuestion = null
                        currentScreen = "questions"
                    }
                )
            }
        }
    }

    if (error != null) {
        Text(
            text = error ?: "",
            color = MaterialTheme.colorScheme.error
        )
    }
}