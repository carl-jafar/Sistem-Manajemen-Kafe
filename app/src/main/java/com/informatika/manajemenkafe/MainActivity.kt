package com.informatika.manajemenkafe

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.informatika.manajemenkafe.adapter.MenuAdapter
import com.informatika.manajemenkafe.api.ApiConfig
import com.informatika.manajemenkafe.databinding.ActivityMainBinding
import com.informatika.manajemenkafe.model.Menu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MenuAdapter

    // Dipakai bersama oleh Tambah (POST) dan Edit (PUT) untuk auto-refresh list
    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val currentKeyword = binding.etSearch.text.toString().trim()
            loadData(currentKeyword.ifEmpty { null })
        }
    }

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
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = MenuAdapter { menu ->
            val idMenu = menu.id
            if (!idMenu.isNullOrEmpty()) {
                showDetail(idMenu)
            }
        }
        binding.rvMenu.layoutManager = LinearLayoutManager(this)
        binding.rvMenu.adapter = adapter
    }

    private fun setupActions() {
        binding.btnTambah.setOnClickListener {
            formLauncher.launch(
                Intent(this, `TambahMenuActivity.kt`::class.java)
            )
        }

        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            loadData(keyword.ifEmpty { null })
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }
    }

    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarMenu()
                    } else {
                        ApiConfig.getApiService().searchMenu(keyword)
                    }
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    binding.tvHeader.text = "Daftar Menu Kafe (${list.size})"

                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Belum ada data menu"
                            else "Tidak ditemukan untuk \"$keyword\""
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                    }
                } else {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Gagal memuat (HTTP ${response.code()})"
                }
            } catch (e: SocketTimeoutException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Timeout — periksa IP & port server."
            } catch (e: IOException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Gagal terhubung (${e.localizedMessage})"
            } catch (e: HttpException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Kesalahan HTTP (${e.code()})"
            } catch (e: Exception) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Terjadi kesalahan (${e.localizedMessage})"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showDetail(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDetailMenu(id)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    val m = response.body()?.data
                    if (m != null) {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(m.namaProduk ?: "Detail Menu")
                            .setMessage(
                                "ID Menu: ${m.id ?: "-"}\n" +
                                        "Harga: Rp ${m.harga ?: "0"}\n" +
                                        "Kategori: ${m.namaKategori ?: "-"} (ID: ${m.kategoriId ?: "-"})\n" +
                                        "Gambar: ${m.gambar ?: "-"}"
                            )
                            .setNeutralButton("Edit") { _, _ ->
                                openEditForm(m)
                            }
                            .setNegativeButton("Hapus") { _, _ ->
                                confirmDelete(m)
                            }
                            .setPositiveButton("Tutup", null)
                            .show()
                    } else {
                        Toast.makeText(this@MainActivity, "Menu tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Detail gagal (HTTP ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Gagal memuat detail (${e.localizedMessage})", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openEditForm(menu: Menu) {
        val intent = Intent(this, `TambahMenuActivity.kt`::class.java).apply {
            putExtra(`TambahMenuActivity.kt`.EXTRA_ID, menu.id)
            putExtra(`TambahMenuActivity.kt`.EXTRA_NAMA, menu.namaProduk)
            putExtra(`TambahMenuActivity.kt`.EXTRA_HARGA, menu.harga)
            putExtra(`TambahMenuActivity.kt`.EXTRA_KATEGORI_ID, menu.kategoriId)
        }
        formLauncher.launch(intent)
    }

    private fun confirmDelete(menu: Menu) {
        val idMenu = menu.id ?: return
        AlertDialog.Builder(this)
            .setTitle("Hapus Menu")
            .setMessage("Yakin ingin menghapus \"${menu.namaProduk ?: "menu ini"}\"?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Hapus") { _, _ ->
                deleteMenu(idMenu)
            }
            .show()
    }

    private fun deleteMenu(id: String) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().deleteMenu(id)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@MainActivity, "Menu berhasil dihapus", Toast.LENGTH_SHORT).show()
                    val currentKeyword = binding.etSearch.text.toString().trim()
                    loadData(currentKeyword.ifEmpty { null })
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }
                    Toast.makeText(this@MainActivity, "Gagal hapus ($code): $msg", Toast.LENGTH_LONG).show()
                }
            } catch (e: IOException) {
                Toast.makeText(this@MainActivity, "Gagal terhubung (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Terjadi kesalahan (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}