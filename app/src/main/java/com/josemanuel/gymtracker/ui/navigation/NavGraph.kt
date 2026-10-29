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
import com.josemanuel.gymtracker.data.local.entity.WorkoutExerciseEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import androidx.compose.runtime.rememberCoroutineScope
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
            workoutSetDao = database.workoutSetDao(),
            workoutExerciseDao = database.workoutExerciseDao()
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
        historyWorkouts = savedWorkouts
            .filter { it.isCompleted }
            .mapNotNull { savedWorkout ->
                workoutRepository.getWorkoutWithExercises(
                    workoutId = savedWorkout.id,
                    exerciseRepository = exerciseRepository
                )
            }
    }


    var workoutStartTime by remember { mutableStateOf(0L) }
    var workoutStartTimestamp by remember { mutableStateOf(0L) }
    var activeWorkoutId by remember { mutableStateOf<Int?>(null) }
    var recoveryHandled by remember { mutableStateOf(false) }
    val workoutSyncMutex = remember { Mutex() }
    var workoutSyncJob by remember {
        mutableStateOf<Job?>(null)
    }

    var workoutSyncFailed by remember {
        mutableStateOf(false)
    }
    var isFinishingWorkout by remember {
        mutableStateOf(false)
    }

    val coroutineScope = rememberCoroutineScope()

    suspend fun discardActiveWorkout() {
        val workoutId = activeWorkoutId ?: return

        val workout = workoutRepository.getWorkoutById(workoutId)

        if (workout != null) {
            workoutRepository.deleteWorkout(workout)
        }

        activeWorkoutId = null
        workoutStartTimestamp = 0L
    }

    var workoutDurationSeconds by remember { mutableStateOf(0L) }
    var workoutExercises by remember { mutableStateOf(emptyList<WorkoutExercise>()) }


    LaunchedEffect(workoutRepository, exerciseRepository) {
        if (recoveryHandled) return@LaunchedEffect

        val initialWorkouts = workoutRepository
            .getAllWorkouts()
            .first()

        val pendingWorkout = initialWorkouts
            .filter { !it.isCompleted }
            .maxByOrNull { it.startTime }

        if (pendingWorkout != null && activeWorkoutId == null) {
            val recoveredWorkout = workoutRepository.getWorkoutWithExercises(
                workoutId = pendingWorkout.id,
                exerciseRepository = exerciseRepository
            )

            if (recoveredWorkout != null) {
                activeWorkoutId = pendingWorkout.id
                workoutStartTimestamp = pendingWorkout.startTime
                workoutStartTime = SystemClock.elapsedRealtime()
                workoutExercises = recoveredWorkout.exercises

                navController.navigate(Routes.WORKOUT) {
                    popUpTo(Routes.HOME) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }
        }

        recoveryHandled = true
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
    //val coroutineScope = rememberCoroutineScope()

    fun syncCurrentWorkout(updatedExercises: List<WorkoutExercise>) {
        val workoutId = activeWorkoutId ?: return

        if (workoutSyncFailed) return

        val workoutExercisesToSave = updatedExercises.mapIndexedNotNull { index, exercise ->
            val exerciseId = exercise.exerciseId ?: return@mapIndexedNotNull null

            WorkoutExerciseEntity(
                workoutId = workoutId,
                exerciseId = exerciseId,
                position = index
            )
        }

        val workoutSets = updatedExercises.flatMap { exercise ->
            val exerciseId = exercise.exerciseId ?: return@flatMap emptyList()

            exercise.sets.map { set ->
                WorkoutSetEntity(
                    workoutId = workoutId,
                    exerciseId = exerciseId,
                    setNumber = set.setNumber,
                    weight = set.weight.toFloat(),
                    repetitions = set.repetitions
                )
            }
        }

        val previousSyncJob = workoutSyncJob

        workoutSyncJob = coroutineScope.launch {
            previousSyncJob?.join()

            try {
                workoutSyncMutex.withLock {
                    workoutRepository.syncWorkout(
                        workoutId = workoutId,
                        exercises = workoutExercisesToSave,
                        sets = workoutSets
                    )
                }
                workoutSyncFailed = false
            } catch (e: Exception) {
                e.printStackTrace()
                workoutSyncFailed = true
            }
        }

    }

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
                    val initialExercises = routine.exercises.mapIndexed { index, exercise ->
                        WorkoutExercise(
                            id = index + 1,
                            name = exercise.name,
                            sets = emptyList(),
                            exerciseId = exercise.exerciseId
                        )
                    }

                    workoutExercises = initialExercises
                    workoutStartTime = SystemClock.elapsedRealtime()
                    workoutStartTimestamp = System.currentTimeMillis()

                    coroutineScope.launch {
                        val workoutEntity = WorkoutEntity(
                            routineId = routine.id,
                            startTime = workoutStartTimestamp,
                            endTime = 0L,
                            isCompleted = false
                        )

                        val workoutId = workoutRepository.saveWorkout(
                            workout = workoutEntity,
                            sets = emptyList()
                        )

                        workoutRepository.saveWorkoutExercises(
                            workoutId = workoutId,
                            exercises = initialExercises.mapIndexedNotNull { index, exercise ->
                                val exerciseId = exercise.exerciseId
                                    ?: return@mapIndexedNotNull null

                                WorkoutExerciseEntity(
                                    workoutId = workoutId,
                                    exerciseId = exerciseId,
                                    position = index
                                )
                            }
                        )

                        activeWorkoutId = workoutId
                        navController.navigate(Routes.WORKOUT)
                    }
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
                },onDiscardWorkout = {
                    coroutineScope.launch {
                        discardActiveWorkout()
                        navController.popBackStack()
                    }
                },

                onFinishWorkout = { duration ->
                    if (!isFinishingWorkout) {
                        isFinishingWorkout = true
                        workoutDurationSeconds = duration

                        val completedAt = System.currentTimeMillis()

                        val completedWorkout = Workout(
                            id = (completedWorkouts.maxOfOrNull { it.id } ?: 0) + 1,
                            completedAt = completedAt,
                            durationSeconds = duration,
                            exercises = workoutExercises
                        )


                        coroutineScope.launch {
                            val workoutId = activeWorkoutId ?: return@launch

                            val syncJob = workoutSyncJob

                            syncJob?.join()

                            if (workoutSyncFailed) {
                                return@launch
                            }

                            try {
                                val existingWorkout = workoutRepository
                                    .getWorkoutById(workoutId)
                                    ?: return@launch

                                val workoutSets = workoutExercises.flatMap { exercise ->
                                    val exerciseId = exercise.exerciseId

                                    if (exerciseId == null) {
                                        emptyList()
                                    } else {
                                        exercise.sets.map { set ->
                                            WorkoutSetEntity(
                                                workoutId = workoutId,
                                                exerciseId = exerciseId,
                                                setNumber = set.setNumber,
                                                weight = set.weight.toFloat(),
                                                repetitions = set.repetitions
                                            )
                                        }
                                    }
                                }

                                val saved = workoutSyncMutex.withLock {
                                    workoutRepository.finishWorkout(
                                        workoutId = workoutId,
                                        sets = workoutSets,
                                        completedAt = completedAt
                                    )
                                }

                                if (!saved) {
                                    isFinishingWorkout = false
                                    return@launch
                                }

                                // Limpiar la sesión activa solo después de guardar.
                                activeWorkoutId = null

                                // Actualizar el historial y abrir el resumen.
                                completedWorkouts = completedWorkouts + completedWorkout
                                navController.navigate("workout_summary/current")

                            } catch (e: Exception) {
                                e.printStackTrace()
                                isFinishingWorkout = false
                            }
                        }
                    }
                },
                workoutStartTime = workoutStartTime,
                workoutStartTimestamp = workoutStartTimestamp,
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
                    syncCurrentWorkout(updatedExercises)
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
                        val initialExercises = routine.exercises.mapIndexed { index, exercise ->
                            WorkoutExercise(
                                id = index + 1,
                                name = exercise.name,
                                sets = emptyList(),
                                exerciseId = exercise.exerciseId
                            )
                        }

                        workoutExercises = initialExercises
                        workoutStartTime = SystemClock.elapsedRealtime()
                        workoutStartTimestamp = System.currentTimeMillis()

                        coroutineScope.launch {
                            val workoutEntity = WorkoutEntity(
                                routineId = routine.id,
                                startTime = workoutStartTimestamp,
                                endTime = 0L,
                                isCompleted = false
                            )

                            val workoutId = workoutRepository.saveWorkout(
                                workout = workoutEntity,
                                sets = emptyList()
                            )

                            workoutRepository.saveWorkoutExercises(
                                workoutId = workoutId,
                                exercises = initialExercises.mapIndexedNotNull { index, exercise ->
                                    val exerciseId = exercise.exerciseId
                                        ?: return@mapIndexedNotNull null

                                    WorkoutExerciseEntity(
                                        workoutId = workoutId,
                                        exerciseId = exerciseId,
                                        position = index
                                    )
                                }
                            )

                            activeWorkoutId = workoutId
                            navController.navigate(Routes.WORKOUT)
                        }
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