package com.example.sieze

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sieze.ui.theme.SiezeTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiezeTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    var userRole by remember { mutableStateOf<String?>(null) }
    val feedbackList = remember { mutableStateListOf<String>() }

    if (userRole == null) {
        LoginScreen(onLogin = { username, password ->
            if (username == "admin" && password == "123") {
                userRole = "admin"
            } else if (username == "user" && password == "123") {
                userRole = "user"
            }
        })
    } else {
        LoggedInNavigator(
            userRole = userRole!!,
            feedbackList = feedbackList,
            onAddFeedback = { feedbackList.add(it) },
            onLogout = { userRole = null }
        )
    }
}

@Composable
fun LoggedInNavigator(
    userRole: String,
    feedbackList: List<String>,
    onAddFeedback: (String) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "starter") {
        composable("starter") {
            StarterScreen(navController, userRole, onLogout)
        }
        composable("magic8ball") { Magic8BallApp() }
        composable("suggestion") { SuggestionApp() }
        composable("compass") { CompassApp() }
        composable("feedback") { FeedbackScreen(navController, onAddFeedback) }
        composable("feedback_list") { FeedbackListScreen(feedbackList) }
    }
}

@Composable
fun LoginScreen(onLogin: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Login", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { onLogin(username, password) }) {
                Text("Login")
            }
        }
    }
}

@Composable
fun StarterScreen(navController: NavController, userRole: String, onLogout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Choose your feature", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { navController.navigate("magic8ball") }) { Text("Magic 8-Ball") }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("suggestion") }) { Text("Suggestion App") }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("compass") }) { Text("Compass") }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("feedback") }) { Text("Give Feedback") }
            if (userRole == "admin") {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.navigate("feedback_list") }) { Text("View Feedback") }
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onLogout) { Text("Logout") }
        }
    }
}

@Composable
fun FeedbackScreen(navController: NavController, onAddFeedback: (String) -> Unit) {
    var feedback by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Give us your feedback!", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Your feedback") }, modifier = Modifier.height(150.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                onAddFeedback(feedback)
                navController.popBackStack()
            }) {
                Text("Submit")
            }
        }
    }
}

@Composable
fun FeedbackListScreen(feedbackList: List<String>) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Submitted Feedback", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn {
                items(feedbackList) {
                    Text(it, modifier = Modifier.padding(vertical = 8.dp))
                    Divider()
                }
            }
        }
    }
}

@Composable
fun Magic8BallApp(modifier: Modifier = Modifier) {
    val responses = listOf(
        "mungkin", "ya pasti", "tanpa keraguan ", "yang aku lihat pasti iya", "tergantung", "ya",
        "tidak bisa memberi tahu sekarang", "kelihatanya bagus", "pertanda iya", "aku bingung coba lagi",
        "tanya lagi nanti", "tidak bisa memprediksi sekarang", "berkonsentrasi dan bertanya lagi",
        "jawaban ku tidak", "sangat tidak meyakinkan", "tidak", "pembuatku berkata tidak"
    )
    var currentResponse by remember { mutableStateOf("Shake your phone to get a response!") }
    var backgroundColor by remember { mutableStateOf(Color(0xFFE0F7FA)) }
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    DisposableEffect(Unit) {
        val shakeListener = object : SensorEventListener {
            private var lastShakeTime: Long = 0
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
                    val gForce = sqrt((event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]).toDouble()) / SensorManager.GRAVITY_EARTH
                    val currentTime = System.currentTimeMillis()
                    if (gForce > 2.7f && currentTime - lastShakeTime > 1000) {
                        lastShakeTime = currentTime
                        var newResponse: String
                        do { newResponse = responses.random() } while (newResponse == currentResponse)
                        currentResponse = newResponse
                        backgroundColor = Color(Random.nextFloat(), Random.nextFloat(), Random.nextFloat(), 1f)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(shakeListener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(shakeListener) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Surface(modifier = Modifier.fillMaxSize(), color = backgroundColor.copy(alpha = 0.7f)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(targetState = currentResponse, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "") {
                    Text(it, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun SuggestionApp(modifier: Modifier = Modifier) {
    val suggestions = listOf(
        "Learn a new skill.", "Read a book.", "Go for a walk.", "Start a new project.", "Call a friend.",
        "Try a new recipe.", "Declutter a room.", "Write a journal entry.", "Watch a documentary.", "Meditate for 10 minutes."
    )
    var currentSuggestion by remember { mutableStateOf(suggestions.first()) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(targetState = currentSuggestion, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "") { suggestion ->
                Text(suggestion, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                var newSuggestion: String
                do { newSuggestion = suggestions.random() } while (newSuggestion == currentSuggestion)
                currentSuggestion = newSuggestion
            }) { Text("Get a New Suggestion") }
        }
    }
}

@Composable
fun CompassApp(modifier: Modifier = Modifier) {
    var rotation by remember { mutableStateOf(0f) }
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val rotationSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    val textMeasurer = rememberTextMeasurer()
    val onBackgroundColor = MaterialTheme.colorScheme.onBackground

    DisposableEffect(Unit) {
        val compassListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val rotationMatrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    val orientationAngles = FloatArray(3)
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)
                    rotation = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(compassListener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(compassListener) }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2 * 0.8f
                drawCircle(color = Color.LightGray, radius = radius, style = Stroke(width = 2.dp.toPx()))
                listOf("N", "E", "S", "W").forEachIndexed { i, label ->
                    val textLayoutResult = textMeasurer.measure(AnnotatedString(label), style = TextStyle(color = onBackgroundColor))
                    val angle = Math.toRadians(i * 90.0 - 90.0)
                    val textX = center.x + (radius * 1.1f * cos(angle)).toFloat() - textLayoutResult.size.width / 2
                    val textY = center.y + (radius * 1.1f * sin(angle)).toFloat() - textLayoutResult.size.height / 2
                    drawText(textLayoutResult, topLeft = Offset(textX, textY))
                }
                val angle = Math.toRadians(rotation.toDouble() - 90)
                drawLine(
                    color = Color.Red, start = center,
                    end = Offset(x = center.x + (radius * cos(angle)).toFloat(), y = center.y + (radius * sin(angle)).toFloat()),
                    strokeWidth = 4.dp.toPx()
                )
            }
            Text("${rotation.toInt()}°", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    SiezeTheme { LoginScreen(onLogin = { _, _ -> }) }
}
