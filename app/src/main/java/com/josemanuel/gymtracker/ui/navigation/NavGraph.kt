package com.josemanuel.gymtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.josemanuel.gymtracker.ui.screens.home.HomeScreen
import com.josemanuel.gymtracker.ui.screens.routines.RoutinesScreen
import com.josemanuel.gymtracker.ui.screens.history.HistoryScreen
import com.josemanuel.gymtracker.ui.screens.progress.ProgressScreen
import com.josemanuel.gymtracker.ui.screens.workout.WorkoutStartScreen
import com.josemanuel.gymtracker.ui.screens.workout.RoutineSelectionScreen
import com.josemanuel.gymtracker.ui.screens.workout.WorkoutScreen
import com.josemanuel.gymtracker.ui.screens.exercises.ExerciseSelectionScreen
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.josemanuel.gymtracker.domain.model.WorkoutExercise
import com.josemanuel.gymtracker.ui.screens.workout.WorkoutSummaryScreen
import android.os.SystemClock
import com.josemanuel.gymtracker.domain.model.Workout
import com.josemanuel.gymtracker.ui.screens.workout.WorkoutDetailScreen
import com.josemanuel.gymtracker.domain.model.Routine
import com.josemanuel.gymtracker.ui.screens.routines.RoutineCreateScreen
import com.josemanuel.gymtracker.ui.screens.routines.RoutineDetailScreen
import com.josemanuel.gymtracker.ui.screens.routines.RoutineEditScreen
import com.josemanuel.gymtracker.domain.model.Exercise
import com.josemanuel.gymtracker.ui.screens.exercises.ExercisesScreen
import com.josemanuel.gymtracker.ui.screens.exercises.ExerciseCreateScreen
import com.josemanuel.gymtracker.ui.screens.exercises.ExerciseEditScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.josemanuel.gymtracker.data.local.DatabaseProvider
import com.josemanuel.gymtracker.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.josemanuel.gymtracker.data.repository.RoutineRepository
import com.josemanuel.gymtracker.data.repository.WorkoutRepository
import com.josemanuel.gymtracker.data.local.entity.WorkoutEntity
import com.josemanuel.gymtracker.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.first
import java.util.Date

@Composable
fun GymTrackerNavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues
) {

    val context = LocalContext.current

    val exerciseRepository = remember(context) {
        ExerciseRepository(
            DatabaseProvider.getDatabase(context).exerciseDao()
        )
    }

    val routineRepository = remember(context) {
        val database = DatabaseProvider.getDatabase(context)

        RoutineRepository(
            routineDao = database.routineDao(),
            routineExerciseDao = database.routineExerciseDao()
        )
    }

    val workoutRepository = remember(context) {
        val database = DatabaseProvider.getDatabase(context)

        WorkoutRepository(
            database = database,
            workoutDao = database.workoutDao(),
            workoutSetDao = database.workoutSetDao()
        )
    }

    val savedWorkouts by workoutRepository
        .getAllWorkouts()
        .collectAsState(initial = emptyList()
        )

    var historyWorkouts by remember {
        mutableStateOf(emptyList<Workout>())
    }

    LaunchedEffect(savedWorkouts, exerciseRepository) {
        historyWorkouts = savedWorkouts.mapNotNull { savedWorkout ->
            workoutRepository.getWorkoutWithExercises(
                workoutId = savedWorkout.id,
                exerciseRepository = exerciseRepository
            )
        }
    }

    var workoutStartTime by remember {
        mutableStateOf(0L)
    }

    var workoutStartTimestamp by remember {
        mutableStateOf(0L)
    }

    var workoutDurationSeconds by remember {
        mutableStateOf(0L)
    }

    var workoutExercises by remember {
        mutableStateOf(emptyList<WorkoutExercise>())
    }

    var completedWorkouts by remember {
        mutableStateOf(emptyList<Workout>())
    }

    var routines by remember {
        mutableStateOf(emptyList<Routine>())
    }

    var exercises by remember {
        mutableStateOf(emptyList<Exercise>())
    }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(exerciseRepository) {
        exerciseRepository.seedInitialExercisesIfNeeded()

        exerciseRepository.getActiveExercises().collectLatest { savedExercises ->
            exercises = savedExercises
        }
    }

    LaunchedEffect(routineRepository) {
        routineRepository.getRoutinesWithExercises().collectLatest { savedRoutines ->
            routines = savedRoutines
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = Modifier.padding(innerPadding)
    ) {

        composable(Routes.HOME) {
            // Pantalla de inicio
            HomeScreen(
                workouts = historyWorkouts,
                onStartWorkout = {
                    navController.navigate(Routes.ROUTINE_SELECTION)
                }
            )
        }


        /*composable(Routes.WORKOUT_START) {
            // Inicio de entrenamiento
            WorkoutStartScreen(
                onBack = {
                    navController.popBackStack()
                },
                onFreeWorkout = {
                    workoutExercises = emptyList()
                    workoutStartTime = SystemClock.elapsedRealtime()
                    navController.navigate(Routes.WORKOUT)
                },
                onSelectRoutine = {
                    navController.navigate(Routes.ROUTINE_SELECTION)
                }
            )
        }*/

        composable(Routes.ROUTINE_SELECTION) {
            RoutineSelectionScreen(
                routines = routines,
                onBack = {
                    navController.popBackStack()
                },
                onRoutineSelected = { routine ->

                    workoutExercises = routine.exercises.mapIndexed { index, exercise ->
                        WorkoutExercise(
                            id = index + 1,
                            name = exercise.name,
                            sets = emptyList(),
                            exerciseId = exercise.exerciseId
                        )
                    }

                    workoutStartTime = SystemClock.elapsedRealtime()
                    workoutStartTimestamp = System.currentTimeMillis()

                    navController.navigate(Routes.WORKOUT)
                }
            )
        }

        composable(Routes.WORKOUT) { backStackEntry ->
            // Entrenamiento
            val selectedExercise by backStackEntry.savedStateHandle
                .getStateFlow<String?>("selectedExercise", null)
                .collectAsState()

            val selectedExerciseId by backStackEntry.savedStateHandle
                .getStateFlow<Int?>("selectedExerciseId", null)
                .collectAsState()

            WorkoutScreen(
                onBack = {
                    navController.popBackStack()
                },
                onFinishWorkout = { duration ->
                    workoutDurationSeconds = duration

                    val completedAt = System.currentTimeMillis()

                    val completedWorkout = Workout(
                        id = (completedWorkouts.maxOfOrNull { it.id } ?: 0) + 1,
                        completedAt = completedAt,
                        durationSeconds = duration,
                        exercises = workoutExercises
                    )

                    completedWorkouts = completedWorkouts + completedWorkout

                    coroutineScope.launch {
                        val workoutEntity = WorkoutEntity(
                            routineId = null,
                            startTime = workoutStartTimestamp,
                            endTime = completedAt
                        )

                        val workoutSets = workoutExercises.flatMap { exercise ->
                            val exerciseId = exercise.exerciseId

                            if (exerciseId == null) {
                                emptyList()
                            } else {
                                exercise.sets.map { set ->
                                    WorkoutSetEntity(
                                        workoutId = 0,
                                        exerciseId = exerciseId,
                                        setNumber = set.setNumber,
                                        weight = set.weight.toFloat(),
                                        repetitions = set.repetitions
                                    )
                                }
                            }
                        }

                        workoutRepository.saveWorkout(
                            workout = workoutEntity,
                            sets = workoutSets
                        )
                    }

                    navController.navigate("workout_summary/current")
                },
                workoutStartTime = workoutStartTime,
                onAddExercise = {
                    navController.navigate(Routes.EXERCISE_SELECTION)
                },
                selectedExercise = selectedExercise,
                selectedExerciseId = selectedExerciseId,
                onExerciseConsumed = {
                    backStackEntry.savedStateHandle["selectedExercise"] = null
                    backStackEntry.savedStateHandle["selectedExerciseId"] = null
                },
                exercises = workoutExercises,
                onExercisesChange = { updatedExercises ->
                    workoutExercises = updatedExercises
                }
            )
        }

        composable(Routes.WORKOUT_SUMMARY) {
            WorkoutSummaryScreen(
                exercises = workoutExercises,
                durationSeconds = workoutDurationSeconds,
                onBackToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }


        composable(Routes.WORKOUT_DETAIL) { backStackEntry ->
            val workoutId = backStackEntry.arguments
                ?.getString("workoutId")
                ?.toIntOrNull()

            var workout by remember {
                mutableStateOf<Workout?>(null)
            }

            LaunchedEffect(workoutId) {
                if (workoutId != null) {
                    workout = workoutRepository.getWorkoutWithExercises(
                        workoutId = workoutId,
                        exerciseRepository = exerciseRepository
                    )
                }
            }

            if (workout != null) {
                WorkoutDetailScreen(
                    workout = workout!!,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                androidx.compose.material3.Text(
                    text = "Cargando entrenamiento..."
                )
            }
        }


        composable(Routes.ROUTINES) {
            // Rutinas
            RoutinesScreen(
                routines = routines,
                onCreateRoutine = {
                    navController.navigate(Routes.ROUTINE_CREATE)
                },
                onRoutineClick = { routineId ->
                    navController.navigate("routine/$routineId")
                }
            )
        }

        composable(Routes.ROUTINE_CREATE) {
            RoutineCreateScreen(
                onBack = {
                    navController.popBackStack()
                },
                onSave = { name ->
                    coroutineScope.launch {
                        routineRepository.addRoutine(name)
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Routes.ROUTINE_DETAIL) { backStackEntry ->
            // Detalle de rutina
            val routineId = backStackEntry.arguments?.getString("routineId")
            val routine = routines.find { it.id == routineId?.toIntOrNull() }

            if (routine != null) {
                RoutineDetailScreen(
                    routine = routine,
                    onStartWorkout = {
                        workoutExercises = routine.exercises.mapIndexed { index, exercise ->
                            WorkoutExercise(
                                id = index + 1,
                                name = exercise.name,
                                sets = emptyList(),
                                exerciseId = exercise.exerciseId
                            )
                        }

                        workoutStartTime = SystemClock.elapsedRealtime()
                        workoutStartTimestamp = System.currentTimeMillis()

                        navController.navigate(Routes.WORKOUT)
                    },
                    onBack = {
                        navController.popBackStack()
                    },
                    onEdit = {
                        navController.navigate("routine/${routine.id}/edit")
                    },
                    onDelete = {
                        coroutineScope.launch {
                            val routineEntity = routineRepository
                                .getAllRoutines()
                                .first()
                                .firstOrNull { it.id == routine.id }

                            if (routineEntity != null) {
                                routineRepository.deleteRoutine(routineEntity)
                            }

                            navController.popBackStack(
                                Routes.ROUTINES,
                                inclusive = false
                            )
                        }
                    },
                    onAddExercise = {
                        navController.navigate(
                            "routine/${routine.id}/add_exercise"
                        )
                    },
                    onMoveExercise = { exerciseId, direction ->
                        val currentExercises = routine.exercises.toMutableList()

                        val currentIndex = currentExercises.indexOfFirst {
                            it.id == exerciseId
                        }

                        val newIndex = currentIndex + direction

                        if (currentIndex >= 0 && newIndex in currentExercises.indices) {
                            val exercise = currentExercises.removeAt(currentIndex)
                            currentExercises.add(newIndex, exercise)

                            val databaseExerciseIds = currentExercises.mapNotNull {
                                it.exerciseId
                            }

                            if (databaseExerciseIds.size == currentExercises.size) {
                                coroutineScope.launch {
                                    routineRepository.updateRoutineExerciseOrder(
                                        routineId = routine.id,
                                        exerciseIds = databaseExerciseIds
                                    )
                                }
                            }
                        }
                    },
                    onRemoveExercise = { exerciseId ->
                        val selectedExercise = routine.exercises.find {
                            it.id == exerciseId
                        }

                        val databaseExerciseId = selectedExercise?.exerciseId

                        if (databaseExerciseId != null) {
                            coroutineScope.launch {
                                routineRepository.removeExerciseFromRoutine(
                                    routineId = routine.id,
                                    exerciseId = databaseExerciseId
                                )
                            }
                        }
                    }
                )
            } else {
                androidx.compose.material3.Text(
                    text = "No se ha encontrado la rutina."
                )
            }
        }


        composable(Routes.ROUTINE_EXERCISE_SELECTION) { backStackEntry ->

            val routineId = backStackEntry.arguments
                ?.getString("routineId")
                ?.toIntOrNull()

            if (routineId != null) {
                ExerciseSelectionScreen(
                    exercises = exercises,
                    onBack = {
                        navController.popBackStack()
                    },
                    onExerciseSelected = { exerciseId ->

                        coroutineScope.launch {
                            val routine = routines.find { it.id == routineId }

                            if (
                                routine != null &&
                                routine.exercises.none {
                                    it.exerciseId == exerciseId
                                }
                            ) {
                                routineRepository.addExerciseToRoutine(
                                    routineId = routineId,
                                    exerciseId = exerciseId,
                                    position = routine.exercises.size
                                )
                            }

                            navController.popBackStack()
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }


        composable(Routes.ROUTINE_EDIT) { backStackEntry ->
            // Editar rutina
            val routineId = backStackEntry.arguments?.getString("routineId")
            val routine = routines.find { it.id == routineId?.toIntOrNull() }

            if (routine != null) {
                RoutineEditScreen(
                    routine = routine,
                    onBack = {
                        navController.popBackStack()
                    },

                    onSave = { updatedRoutine ->
                        coroutineScope.launch {
                            // Guardar el nombre de la rutina en Room.
                            routineRepository.updateRoutine(
                                com.josemanuel.gymtracker.data.local.entity.RoutineEntity(
                                    id = updatedRoutine.id,
                                    name = updatedRoutine.name
                                )
                            )

                            // Sustituir los ejercicios asociados por los de la edición.
                            routineRepository.removeAllExercisesFromRoutine(
                                updatedRoutine.id
                            )

                            updatedRoutine.exercises.forEachIndexed { index, exercise ->
                                val exerciseId = exercise.exerciseId

                                if (exerciseId != null) {
                                    routineRepository.addExerciseToRoutine(
                                        routineId = updatedRoutine.id,
                                        exerciseId = exerciseId,
                                        position = index
                                    )
                                }
                            }

                            navController.popBackStack()
                        }
                    },

                    )
            } else {
                androidx.compose.material3.Text(
                    text = "No se ha encontrado la rutina."
                )
            }
        }


        composable(Routes.EXERCISE_SELECTION) {
            ExerciseSelectionScreen(
                exercises = exercises,
                onBack = {
                    navController.popBackStack()
                },
                onExerciseSelected = { exerciseId ->
                    val selectedExercise = exercises.find {
                        it.id == exerciseId
                    }

                    if (selectedExercise != null) {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("selectedExerciseId", selectedExercise.id)

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("selectedExercise", selectedExercise.name)

                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Routes.EXERCISE_CREATE) {
            // Crear ejercicio
            ExerciseCreateScreen(
                onBack = {
                    navController.popBackStack()
                },
                onSave = { name, muscleGroup ->
                    coroutineScope.launch {
                        exerciseRepository.addExercise(
                            Exercise(
                                name = name,
                                muscleGroup = muscleGroup
                            )
                        )

                        navController.popBackStack()
                    }
                }
            )
        }


        composable(Routes.EXERCISE_EDIT) { backStackEntry ->
            val exerciseId = backStackEntry.arguments
                ?.getString("exerciseId")

            val exercise = exercises.find {
                it.id == exerciseId?.toIntOrNull()
            }

            if (exercise != null) {
                ExerciseEditScreen(
                    exercise = exercise,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSave = { updatedExercise ->
                        coroutineScope.launch {
                            exerciseRepository.updateExercise(updatedExercise)
                            navController.popBackStack()
                        }
                    }
                )
            } else {
                androidx.compose.material3.Text(
                    text = "No se ha encontrado el ejercicio."
                )
            }
        }


        composable(Routes.EXERCISES) {
            ExercisesScreen(
                exercises = exercises,
                onCreateExercise = {
                    navController.navigate(Routes.EXERCISE_CREATE)
                },
                onExerciseClick = { exerciseId ->
                    navController.navigate(
                        "exercise/$exerciseId/edit"
                    )
                },
                onDeleteExercise = { exerciseId ->
                    coroutineScope.launch {
                        exerciseRepository.deactivateExercise(exerciseId)
                    }
                }
            )
        }


        composable(Routes.HISTORY) {
            HistoryScreen(
                workouts = historyWorkouts,
                onWorkoutClick = { workoutId ->
                    navController.navigate(
                        "workout_detail/$workoutId"
                    )
                },
                onDeleteWorkout = { workoutId ->
                    coroutineScope.launch {
                        val workout = workoutRepository.getWorkoutById(
                            workoutId
                        )

                        if (workout != null) {
                            workoutRepository.deleteWorkout(workout)
                        }
                    }
                }
            )
        }


        composable(Routes.PROGRESS) {
            // Progreso
            ProgressScreen(
                workouts = historyWorkouts
            )
        }

        composable(Routes.EXERCISE_PROGRESS) {
            // Progreso del ejercicio
        }
    }
}