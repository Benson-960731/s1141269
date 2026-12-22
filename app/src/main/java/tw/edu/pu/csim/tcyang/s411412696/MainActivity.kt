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

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    val animalList = remember {
        listOf(
            AnimalInfo("fish", R.drawable.fish, "幸福魚", "請畫出 幸福魚 (fish)"),
            AnimalInfo("sheep", R.drawable.sheep, "喜樂羊", "請畫出 喜樂羊 (sheep)"),
            AnimalInfo("dove", R.drawable.dove, "平安鴿", "請畫出 平安鴿 (dove)")
        )
    }

    var selectedAnimalKey by remember { mutableStateOf("fish") }

    val currentInstruction = remember(selectedAnimalKey) {
        animalList.find { it.key == selectedAnimalKey }?.instructionText ?: "請畫出 幸福魚 (fish)"
    }

    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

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
                text = "動物塗鴉 (林宥澄)",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "上下捲動，點選動物",
                fontSize = 13.sp,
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
                        Toast.makeText(
                            context,
                            "第五題將加入辨識功能",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF66508D)
                    )
                ) {
                    Text("辨識", fontSize = 18.sp)
                }

                Button(
                    onClick = {
                        strokes.clear()
                        currentStroke = emptyList()
                    },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF66508D)
                    )
                ) {
                    Text("清除", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = currentInstruction,
                    fontSize = 17.sp
                )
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
                                    currentStroke = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    strokes.forEach { stroke ->
                        drawStroke(stroke)
                    }
                    drawStroke(currentStroke)
                }

                if (strokes.isEmpty() && currentStroke.isEmpty()) {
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
