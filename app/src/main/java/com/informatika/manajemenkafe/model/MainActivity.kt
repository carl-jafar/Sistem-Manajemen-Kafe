package com.informatika.manajemenkafe

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.informatika.manajemenkafe.api.ApiConfig
import com.informatika.manajemenkafe.databinding.ActivityTambahMenuBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TambahMenuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_HARGA = "extra_harga"
        const val EXTRA_KATEGORI_ID = "extra_kategori_id"
    }

    private lateinit var binding: ActivityTambahMenuBinding
    private var menuId: String? = null

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        menuId = intent.getStringExtra(EXTRA_ID)
        val isEditMode = !menuId.isNullOrEmpty()

        supportActionBar?.title = if (isEditMode) "Edit Menu" else "Tambah Menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (isEditMode) {
            binding.etNamaProduk.setText(intent.getStringExtra(EXTRA_NAMA).orEmpty())
            binding.etHarga.setText(intent.getStringExtra(EXTRA_HARGA).orEmpty())
            binding.etKategoriId.setText(intent.getStringExtra(EXTRA_KATEGORI_ID).orEmpty())
            binding.btnSimpan.text = "UPDATE"
        }

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {
        val namaProduk = binding.etNamaProduk.text.toString().trim()
        val harga = binding.etHarga.text.toString().trim()
        val kategoriId = binding.etKategoriId.text.toString().trim()

        if (namaProduk.isEmpty() || harga.isEmpty() || kategoriId.isEmpty()) {
            Toast.makeText(this, "Lengkapi nama produk, harga, dan Kategori ID", Toast.LENGTH_SHORT).show()
            return
        }
        val hargaInt = harga.toIntOrNull()
        if (hargaInt == null || hargaInt < 0) {
            binding.etHarga.error = "Harga harus berupa angka valid"
            return
        }
        val kategoriInt = kategoriId.toIntOrNull()
        if (kategoriInt == null || kategoriInt < 1) {
            binding.etKategoriId.error = "Kategori ID harus angka (1-7)"
            return
        }

        val isEditMode = !menuId.isNullOrEmpty()

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = if (isEditMode) "Memperbarui..." else "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "nama_produk" to namaProduk,
                    "harga" to harga,
                    "kategori_id" to kategoriId
                )

                val response = withContext(Dispatchers.IO) {
                    if (isEditMode) {
                        ApiConfig.getApiService().updateMenu(menuId!!, body)
                    } else {
                        ApiConfig.getApiService().addMenu(body)
                    }
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    val pesanSukses = if (isEditMode) "Menu berhasil diperbarui" else "Menu berhasil disimpan"
                    Toast.makeText(this@`TambahMenuActivity.kt`, pesanSukses, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }
                    Toast.makeText(
                        this@`TambahMenuActivity.kt`,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(this@`TambahMenuActivity.kt`, "Timeout — periksa IP & port server", Toast.LENGTH_LONG).show()
            } catch (e: IOException) {
                Toast.makeText(this@`TambahMenuActivity.kt`, "Gagal terhubung (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                Toast.makeText(this@`TambahMenuActivity.kt`, "Kesalahan HTTP (${e.code()})", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@`TambahMenuActivity.kt`, "Terjadi kesalahan (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = if (isEditMode) "UPDATE" else "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}