package com.informatika.manajemenkafe

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.informatika.manajemenkafe.api.ApiConfig
import com.informatika.manajemenkafe.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnTestConnection.setOnClickListener {
            testApiConnection()
        }
    }

    private fun testApiConnection() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnTestConnection.isEnabled = false
        binding.tvConnectionStatus.apply {
            text = "Connecting to server..."
            setTextColor(Color.parseColor("#757575"))
        }

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarMenu()
                }

                val body = response.body()
                if (response.isSuccessful && body?.status == true) {
                    val menuList = body.data.orEmpty()

                    val successMessage = buildString {
                        append("Koneksi Berhasil! (HTTP ${response.code()})\n")
                        append("Pesan: ${body.message.orEmpty()}\n")
                        append("Jumlah Menu: ${menuList.size}")
                    }

                    binding.tvConnectionStatus.apply {
                        text = successMessage
                        setTextColor(Color.parseColor("#2E7D32"))
                    }
                } else {
                    binding.tvConnectionStatus.apply {
                        val errorMessage = body?.message ?: response.message()
                        text = "Koneksi Gagal! HTTP ${response.code()} - $errorMessage"
                        setTextColor(Color.parseColor("#C62828"))
                    }
                }

            } catch (e: SocketTimeoutException) {
                binding.tvConnectionStatus.apply {
                    text = "Error: Timeout! Server tidak merespons tepat waktu.\n(${e.localizedMessage})"
                    setTextColor(Color.parseColor("#C62828"))
                }
            } catch (e: IOException) {
                binding.tvConnectionStatus.apply {
                    text = "Error: Masalah Jaringan / Server tidak dapat dijangkau.\n(${e.localizedMessage})"
                    setTextColor(Color.parseColor("#C62828"))
                }
            } catch (e: HttpException) {
                binding.tvConnectionStatus.apply {
                    text = "Error HTTP: ${e.code()} - ${e.message()}"
                    setTextColor(Color.parseColor("#C62828"))
                }
            } catch (e: Exception) {
                binding.tvConnectionStatus.apply {
                    text = "Error Tidak Terduga: ${e.localizedMessage}"
                    setTextColor(Color.parseColor("#C62828"))
                }
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnTestConnection.isEnabled = true
            }
        }
    }
}
