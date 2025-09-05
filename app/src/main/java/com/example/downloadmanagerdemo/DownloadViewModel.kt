package com.example.downloadmanagerdemo

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class DownloadViewModel(private val context: Context) : ViewModel()  {

    private val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    private val _downloadId = MutableLiveData<Long>()
    val downloadId = _downloadId

    private val _downloadProgress = MutableLiveData<Int>()
    val downloadProgress:LiveData<Int> get() = _downloadProgress

    //private val url = "https://freetestdata.com/wp-content/uploads/2022/11/Free_Test_Data_10.5MB_PDF.pdf"
    private val url = "https://sample-files.com/downloads/documents/pdf/large-doc.pdf"
    //private val url = "https://sample-videos.com/video321/mp4/720/big_buck_bunny_720p_10mb.mp4"
   // private val url = "https://sample-videos.com/video321/mp4/720/big_buck_bunny_720p_30mb.mp4"



    // Extract the file name from the URL and capitalize the first letter
    private val fileName = url.substringAfterLast('/').replaceFirstChar { it.uppercase() }

    // Create the document file in the desired location
    private val file = createDocumentFile(fileName)

    fun startDownload(){
        val request = provideRequest()
        val downloadID = downloadManager.enqueue(request)
        _downloadId.postValue(downloadID)

        Log.d("Rohit----43-",""+downloadID)
        viewModelScope.launch(Dispatchers.IO){
            trackDownloadProgress(downloadID)
        }
    }

    private fun createDocumentFile(fileName: String): File{
        val downloadDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return File(downloadDirectory,fileName)
    }

    private fun provideRequest():DownloadManager.Request =
        DownloadManager.Request(Uri.parse(url)).apply {
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationUri(Uri.fromFile(file))
            setTitle(fileName)
            setDescription("Downloading")
            setRequiresCharging(false)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }

    @SuppressLint("Range")
    private fun trackDownloadProgress(downloadID: Long?){
        var finishDownload = false
        Log.d("Rohit----67-",""+downloadID)
        while(!finishDownload){
            val cursor:Cursor =
                downloadManager.query(downloadID?.let { DownloadManager.Query().setFilterById(it) })
            if(cursor.moveToFirst()) {
                val status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS))

                when (status) {
                    DownloadManager.STATUS_FAILED -> {
                        finishDownload = true
                        _downloadProgress.postValue(-1)
                    }

                    DownloadManager.STATUS_PAUSED,
                    DownloadManager.STATUS_PENDING -> {

                    }

                    DownloadManager.STATUS_RUNNING -> {
                        val total =
                            cursor.getLong(cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                        if (total >= 0) {
                            val downloaded =
                                cursor.getLong(cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                            val progress = ((downloaded * 100L) / total).toInt()
                            _downloadProgress.postValue(progress)
                        }
                    }

                    DownloadManager.STATUS_SUCCESSFUL -> {
                        finishDownload = true
                        _downloadProgress.postValue(100)
                    }
                }

            }
            cursor.close()
        }
    }

}