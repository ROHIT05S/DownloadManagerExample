package com.example.downloadmanagerdemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp



@Composable
fun DownloadScreen(viewModel: DownloadViewModel, modifier: Modifier = Modifier, onDownloadComplete: (Long) -> Unit) {
     val progress by viewModel.downloadProgress.observeAsState(initial = 0)
     val downloadID by viewModel.downloadId.observeAsState(initial = 0L) // Ensure downloadID is Long

     Column(
          modifier = modifier
               .fillMaxSize()
               .padding(16.dp), // Add some padding
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
     ) {
          Button(
               onClick = { viewModel.startDownload() },
               // Disable button if a download is in progress (progress > 0 and < 100)
               // or if a download has already completed successfully (progress == 100)
               // and you don't want to allow re-downloading without a reset mechanism.
               // Adjust this logic based on your desired app behavior.
               enabled = progress == 0 || progress == 100 // Example: allow starting if no progress or completed
          ) {
               Text(text = if (progress == 0 || progress == 100) "Start Download" else "Downloading...")
          }
          Spacer(
               modifier = Modifier.height(
                    16.dp
               )
          )

          when {
               progress in 1..99 -> { // Download in progress
                    // You can use LinearProgressIndicator or CircularProgressIndicator
                    LinearProgressIndicator(progress = { progress / 100f }) // progress needs to be a float between 0.0 and 1.0
                    Spacer(
                         modifier = Modifier.height(
                              8.dp
                         )
                    )
                    Text(
                         text = "Download Progress: $progress%",
                         fontSize = 16.sp
                    )
               } progress == 100 -> { // Download completed
               Text(text = "Download Complete!", fontSize = 18.sp)
               Text(
                    text = "Download ID: $downloadID",
                    fontSize = 14.sp
               )
               // Use LaunchedEffect to call onDownloadComplete when the download finishes
               // and the downloadID is valid. This ensures it's called once per completion.
               LaunchedEffect(downloadID) {
                    if (downloadID != 0L) { // Ensure it's a valid ID and not the initial value
                         onDownloadComplete(downloadID)
                    }
               }
          }
               progress < 0 -> { // Handle download error state if your ViewModel supports it
                    Text(
                         text = "Download Failed. Please try again.",
                         fontSize = 16.sp,
                         color = Color.Red
                    )
               }// else (progress == 0) -> display nothing or an initial message (implicitly handled)
          }
     }
}