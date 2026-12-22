package tw.edu.pu.csim.tcyang.s411412696

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import tw.edu.pu.csim.tcyang.s411412696.ui.theme.S411412696Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            S411412696Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

data class AnimalInfo(
    val key: String,
    val resId: Int,
    val description: String,
    val instructionText: String
)

data class StrokePoint(
    val x: Float,
    val y: Float,
    val timestamp: Long
)

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    val animalList = remember {
        listOf(
            AnimalInfo("fish", R.drawable.fish, "幸福魚", "請畫出 幸福魚（fish）"),
            AnimalInfo("sheep", R.drawable.sheep, "喜樂羊", "請畫出 喜樂羊（sheep）"),
            AnimalInfo("dove", R.drawable.dove, "平安鴿", "請畫出 平安鴿（dove）")
        )
    }

    var selectedAnimalKey by remember { mutableStateOf("fish") }

    val currentInstruction = remember(selectedAnimalKey) {
        animalList.find { it.key == selectedAnimalKey }?.instructionText ?: "請畫出 幸福魚（fish）"
    }

    // Visual strokes for drawing canvas
    val visualStrokes = remember { mutableStateListOf<List<Offset>>() }
    var currentVisualStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    // ML Kit Ink points with timestamps
    val inkStrokes = remember { mutableStateListOf<List<StrokePoint>>() }
    var currentInkStroke by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }

    // ML Kit Digital Ink Recognition states
    var isModelReady by remember { mutableStateOf(false) }
    var isRecognizing by remember { mutableStateOf(false) }
    var recognitionResultText by remember { mutableStateOf<String?>(null) }

    // Initialize ML Kit Recognizer with zxx-Zsym-x-autodraw model
    val modelIdentifier = remember {
        try {
            DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
        } catch (_: Exception) {
            null
        }
    }

    val model = remember(modelIdentifier) {
        modelIdentifier?.let {
            DigitalInkRecognitionModel.builder(it).build()
        }
    }

    val recognizer = remember(model, context) {
        model?.let {
            try {
                DigitalInkRecognition.getClient(
                    DigitalInkRecognizerOptions.builder(it).build()
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    DisposableEffect(recognizer) {
        onDispose {
            recognizer?.close()
        }
    }

    // Download/Check ML Kit Model
    val remoteModelManager = remember(context) {
        try {
            RemoteModelManager.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    LaunchedEffect(model, remoteModelManager) {
        if (remoteModelManager == null || model == null) {
            isModelReady = true
            return@LaunchedEffect
        }
        remoteModelManager.isModelDownloaded(model)
            .addOnSuccessListener { downloaded ->
                if (downloaded) {
                    isModelReady = true
                } else {
                    remoteModelManager.download(model, DownloadConditions.Builder().build())
                        .addOnSuccessListener {
                            isModelReady = true
                        }
                        .addOnFailureListener {
                            isModelReady = false
                        }
                }
            }
            .addOnFailureListener {
                isModelReady = false
            }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFAFF))
            .padding(12.dp)
    ) {

        // 左側：動物區域 (約 25% 寬度)
        Column(
            modifier = Modifier
                .weight(0.25f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = "動物塗鴉（林宥澄）",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = currentInstruction,
                fontSize = 14.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(animalList) { animal ->
                    Image(
                        painter = painterResource(animal.resId),
                        contentDescription = animal.description,
                        modifier = Modifier
                            .size(145.dp)
                            .clickable {
                                selectedAnimalKey = animal.key
                                recognitionResultText = null
                            },
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // 右側：按鈕及畫布 (約 75% 寬度)
        Column(
            modifier = Modifier
                .weight(0.75f)
                .fillMaxHeight()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    onClick = {
                        if (!isModelReady) {
                            Toast.makeText(context, "模型正在準備中，請稍後", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (inkStrokes.isEmpty() && currentInkStroke.isEmpty()) {
                            Toast.makeText(context, "請先在畫布上塗鴉", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (isRecognizing || recognizer == null) return@Button

                        isRecognizing = true

                        // Build ML Kit Ink object from collected strokes
                        val inkBuilder = Ink.builder()
                        for (strokePts in inkStrokes) {
                            if (strokePts.isEmpty()) continue
                            val strokeBuilder = Ink.Stroke.builder()
                            for (pt in strokePts) {
                                strokeBuilder.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestamp))
                            }
                            inkBuilder.addStroke(strokeBuilder.build())
                        }
                        val ink = inkBuilder.build()

                        recognizer.recognize(ink)
                            .addOnSuccessListener { result ->
                                isRecognizing = false
                                val candidates = result.candidates
                                if (candidates.isNotEmpty()) {
                                    val recognizedText = candidates[0].text.lowercase().trim()
                                    val expectedEnglish = when (selectedAnimalKey) {
                                        "fish" -> "fish"
                                        "sheep" -> "sheep"
                                        "dove" -> "dove"
                                        else -> "fish"
                                    }
                                    if (recognizedText == expectedEnglish) {
                                        recognitionResultText = "辨識結果: $recognizedText，答對了！"
                                    } else {
                                        recognitionResultText = "辨識結果: $recognizedText，與題目不符！"
                                    }
                                } else {
                                    recognitionResultText = "辨識失敗，未找到相符圖像"
                                }
                            }
                            .addOnFailureListener { e ->
                                isRecognizing = false
                                recognitionResultText = "辨識失敗: ${e.localizedMessage}"
                            }
                    },
                    enabled = isModelReady && !isRecognizing,
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF66508D)
                    )
                ) {
                    Text("辨識", fontSize = 18.sp)
                }

                Button(
                    onClick = {
                        visualStrokes.clear()
                        currentVisualStroke = emptyList()
                        inkStrokes.clear()
                        currentInkStroke = emptyList()
                        recognitionResultText = null
                    },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF66508D)
                    )
                ) {
                    Text("清除", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "請在畫布塗鴉，再按辨識",
                        fontSize = 15.sp
                    )
                    if (recognitionResultText != null) {
                        Text(
                            text = recognitionResultText!!,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Canvas 畫布區域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(
                        width = 3.dp,
                        color = Color.Blue
                    )
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val now = System.currentTimeMillis()
                                    currentVisualStroke = listOf(offset)
                                    currentInkStroke = listOf(StrokePoint(offset.x, offset.y, now))
                                },
                                onDrag = { change, _ ->
                                    val now = System.currentTimeMillis()
                                    currentVisualStroke = currentVisualStroke + change.position
                                    currentInkStroke = currentInkStroke + StrokePoint(change.position.x, change.position.y, now)
                                },
                                onDragEnd = {
                                    if (currentVisualStroke.isNotEmpty()) {
                                        visualStrokes.add(currentVisualStroke)
                                        inkStrokes.add(currentInkStroke)
                                        currentVisualStroke = emptyList()
                                        currentInkStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    if (currentVisualStroke.isNotEmpty()) {
                                        visualStrokes.add(currentVisualStroke)
                                        inkStrokes.add(currentInkStroke)
                                        currentVisualStroke = emptyList()
                                        currentInkStroke = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    visualStrokes.forEach { stroke ->
                        drawStroke(stroke)
                    }
                    drawStroke(currentVisualStroke)
                }

                if (visualStrokes.isEmpty() && currentVisualStroke.isEmpty()) {
                    Text(
                        text = "請在畫布塗鴉，再按「辨識」",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStroke(stroke: List<Offset>) {
    if (stroke.isEmpty()) return
    if (stroke.size == 1) {
        drawCircle(
            color = Color.Black,
            radius = 3.dp.toPx(),
            center = stroke[0]
        )
    } else {
        val path = Path().apply {
            moveTo(stroke[0].x, stroke[0].y)
            for (i in 1 until stroke.size) {
                lineTo(stroke[i].x, stroke[i].y)
            }
        }
        drawPath(
            path = path,
            color = Color.Black,
            style = Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 900,
    heightDp = 450
)
@Composable
fun ExamScreenPreview() {
    S411412696Theme {
        ExamScreen()
    }
}
