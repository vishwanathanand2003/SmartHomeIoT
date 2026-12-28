
package com.example.smarthomeiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class RoomState(
    val name: String,
    val lightOn: Boolean = false,
    val fanOn: Boolean = false,
    val acOn: Boolean = false,
    val applianceOn: Boolean = false,
    val personPresent: Boolean = false,
    val waitingForAutoOff: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                SmartHomeDashboard()
            }
        }
    }
}

@Composable
fun SmartHomeDashboard() {

    val cream = Color(0xFFF5EBDD)
    val brown = Color(0xFF765638)

    var selectedRoomIndex by remember {
        mutableIntStateOf(-1)
    }

    var temperature by remember {
        mutableIntStateOf(28)
    }

    var doorLocked by remember {
        mutableStateOf(true)
    }

    val rooms = remember {
        mutableStateListOf(
            RoomState("Living Room"),
            RoomState("Dining Room"),
            RoomState("Kitchen"),
            RoomState("Bedroom"),
            RoomState("Bathroom"),
            RoomState("Study Room")
        )
    }

    fun updateRoom(index: Int, newRoom: RoomState) {
        rooms[index] = newRoom
    }



    fun controlWholeHouse(turnOn: Boolean) {
        for (i in rooms.indices) {
            rooms[i] = rooms[i].copy(
                lightOn = turnOn,
                fanOn = turnOn,
                acOn = turnOn,
                applianceOn = turnOn
            )
        }
    }



    LaunchedEffect(
        selectedRoomIndex,
        rooms.getOrNull(selectedRoomIndex)?.waitingForAutoOff
    ) {
        val index = selectedRoomIndex

        if (
            index >= 0 &&
            index < rooms.size &&
            rooms[index].waitingForAutoOff
        ) {
            delay(30000)

            if (
                rooms[index].waitingForAutoOff &&
                !rooms[index].personPresent
            ) {
                rooms[index] = rooms[index].copy(
                    lightOn = false,
                    fanOn = false,
                    waitingForAutoOff = false
                )
            }
        }
    }



    if (selectedRoomIndex == -1) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cream)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "🏠 Smart Home",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = brown
            )

            Text(
                "Your home, your control",
                color = Color.DarkGray
            )



            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Whole House Control",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                controlWholeHouse(true)
                            }
                        ) {
                            Text("All ON")
                        }

                        Button(
                            onClick = {
                                controlWholeHouse(false)
                            }
                        ) {
                            Text("All OFF")
                        }
                    }
                }
            }



            Text(
                "My Rooms",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = brown
            )

            for (i in rooms.indices step 2) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    RoomCard(
                        room = rooms[i],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedRoomIndex = i
                        }
                    )

                    if (i + 1 < rooms.size) {
                        RoomCard(
                            room = rooms[i + 1],
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedRoomIndex = i + 1
                            }
                        )
                    }
                }
            }

            // HOME TEMPERATURE

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "🌡️ Home Temperature",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "$temperature°C",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                temperature--
                            }
                        ) {
                            Text("-")
                        }

                        Button(
                            onClick = {
                                temperature++
                            }
                        ) {
                            Text("+")
                        }
                    }
                }
            }



            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 5.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "🔐 Smart Door Lock",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = brown
                    )

                    HorizontalDivider()

                    Text(
                        text = if (doorLocked)
                            "🔒 Door is LOCKED"
                        else
                            "🔓 Door is UNLOCKED",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (doorLocked)
                            Color(0xFF258348)
                        else
                            Color(0xFFD97706)
                    )

                    Text(
                        text = if (doorLocked)
                            "Your virtual home door is currently locked."
                        else
                            "Your virtual home door is currently unlocked.",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )

                    Button(
                        onClick = {
                            doorLocked = !doorLocked
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (doorLocked)
                                Color(0xFF258348)
                            else
                                Color(0xFF765638)
                        )
                    ) {
                        Text(
                            text = if (doorLocked)
                                "🔓 Unlock Door"
                            else
                                "🔒 Lock Door",
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

    } else {



        val room = rooms[selectedRoomIndex]

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            Image(
                painter = painterResource(
                    id = roomImage(room.name)
                ),
                contentDescription = room.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.48f)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement =
                    Arrangement.spacedBy(18.dp)
            ) {

                Button(
                    onClick = {
                        selectedRoomIndex = -1
                    }
                ) {
                    Text("← Back to Home")
                }

                Text(
                    room.name,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    "Control your ${room.name.lowercase()}",
                    color = Color.White,
                    fontSize = 16.sp
                )

                // LIGHT CONTROL

                DeviceControl(
                    title = "💡 Lights",
                    isOn = room.lightOn,
                    onChange = {
                        updateRoom(
                            selectedRoomIndex,
                            room.copy(lightOn = it)
                        )
                    }
                )

                // FAN CONTROL

                DeviceControl(
                    title = "🌀 Fan",
                    isOn = room.fanOn,
                    onChange = {
                        updateRoom(
                            selectedRoomIndex,
                            room.copy(fanOn = it)
                        )
                    }
                )

                // AC CONTROL

                DeviceControl(
                    title = "❄️ Air Conditioner",
                    isOn = room.acOn,
                    onChange = {
                        updateRoom(
                            selectedRoomIndex,
                            room.copy(acOn = it)
                        )
                    }
                )

                // OTHER APPLIANCE CONTROL

                DeviceControl(
                    title = applianceName(room.name),
                    isOn = room.applianceOn,
                    onChange = {
                        updateRoom(
                            selectedRoomIndex,
                            room.copy(applianceOn = it)
                        )
                    }
                )

                // HUMAN PRESENCE DETECTION

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFDF4E8)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            "🚶 Human Presence Detection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )

                        Text(
                            text = if (room.personPresent) {
                                "Person detected"
                            } else if (room.waitingForAutoOff) {
                                "Waiting for 30-second delay..."
                            } else {
                                "No person detected"
                            },
                            color = Color.DarkGray
                        )

                        Button(
                            onClick = {

                                if (!room.personPresent) {

                                    updateRoom(
                                        selectedRoomIndex,
                                        room.copy(
                                            personPresent = true,
                                            waitingForAutoOff = false,
                                            lightOn = true,
                                            fanOn = true
                                        )
                                    )

                                } else {

                                    updateRoom(
                                        selectedRoomIndex,
                                        room.copy(
                                            personPresent = false,
                                            waitingForAutoOff = true
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (room.personPresent)
                                    "Simulate Person Leaving"
                                else
                                    "Simulate Person Entering"
                            )
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun RoomCard(
    room: RoomState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Box(
        modifier = modifier
            .height(155.dp)
            .clickable {
                onClick()
            }
    ) {

        Image(
            painter = painterResource(
                id = roomImage(room.name)
            ),
            contentDescription = room.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = 0.38f)
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.Bottom
        ) {

            Text(
                room.name,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                if (
                    room.lightOn ||
                    room.fanOn ||
                    room.acOn ||
                    room.applianceOn
                )
                    "Devices ON"
                else
                    "Devices OFF",
                color = Color.White,
                fontSize = 13.sp
            )

            Text(
                "Tap to control →",
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}



@Composable
fun DeviceControl(
    title: String,
    isOn: Boolean,
    onChange: (Boolean) -> Unit
) {

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFDF4E8)
        ),
        shape = RoundedCornerShape(18.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {

                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    if (isOn) "ON" else "OFF",
                    color = if (isOn)
                        Color(0xFF258348)
                    else
                        Color.Gray
                )
            }

            Switch(
                checked = isOn,
                onCheckedChange = onChange
            )
        }
    }
}



fun roomImage(name: String): Int {

    return when (name) {
        "Living Room" -> R.drawable.living_room
        "Dining Room" -> R.drawable.dining_room
        "Kitchen" -> R.drawable.kitchen
        "Bedroom" -> R.drawable.bedroom
        "Bathroom" -> R.drawable.bathroom
        "Study Room" -> R.drawable.study_room
        else -> R.drawable.living_room
    }
}



fun applianceName(name: String): String {

    return when (name) {
        "Living Room" -> "📺 Television"
        "Dining Room" -> "💡 Dining Chandelier"
        "Kitchen" -> "🍳 Kitchen Appliance"
        "Bedroom" -> "💡 Bedside Lamp"
        "Bathroom" -> "🔥 Water Heater"
        "Study Room" -> "💻 Computer"
        else -> "Appliance"
    }
}
