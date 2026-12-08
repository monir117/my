package com.viainsta.browser

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.viainsta.browser.databinding.BottomSheetCookiesBinding
import org.json.JSONArray
import org.json.JSONObject

data class CookieEntry(
    val name: String,
    val value: String,
    val isInstagramCore: Boolean
)

class CookieViewerSheet(
    private val currentUrl: String,
    private val onCookiesCleared: () -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetCookiesBinding? = null
    private val binding get() = _binding!!
    private val coreKeys = setOf("sessionid", "csrftoken", "ds_user_id", "ig_did", "mid", "datr", "rur")
    private var allCookies: List<CookieEntry> = emptyList()
    private lateinit var adapter: CookieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetCookiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CookieAdapter { cookie ->
            copyToClipboard(cookie.name, "${cookie.name}=${cookie.value}")
            Toast.makeText(requireContext(), "Copied ${cookie.name}", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerCookies.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCookies.adapter = adapter

        loadCookies()

        binding.inputSearchCookie.doAfterTextChanged { text ->
            val q = text?.toString()?.trim()?.lowercase().orEmpty()
            val filtered = if (q.isEmpty()) allCookies else allCookies.filter {
                it.name.lowercase().contains(q) || it.value.lowercase().contains(q)
            }
            adapter.submitList(filtered)
        }

        binding.btnCopyHeader.setOnClickListener {
            val raw = CookieManager.getInstance().getCookie(currentUrl).orEmpty()
            if (raw.isBlank()) {
                Toast.makeText(requireContext(), "No cookies to copy", Toast.LENGTH_SHORT).show()
            } else {
                copyToClipboard("Cookie Header", raw)
                Toast.makeText(requireContext(), "Copied Cookie header", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCopyJson.setOnClickListener {
            val arr = JSONArray()
            allCookies.forEach { c ->
                arr.put(JSONObject().apply {
                    put("name", c.name)
                    put("value", c.value)
                    put("url", currentUrl)
                })
            }
            copyToClipboard("Cookies JSON", arr.toString(2))
            Toast.makeText(requireContext(), "Copied ${allCookies.size} cookies as JSON", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearCookies.setOnClickListener {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies {
                cm.flush()
                WebStorage.getInstance().deleteAllData()
                requireActivity().runOnUiThread {
                    loadCookies()
                    onCookiesCleared()
                    Toast.makeText(requireContext(), "All cookies & storage cleared", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadCookies() {
        val rawCookieString = CookieManager.getInstance().getCookie(currentUrl).orEmpty()
        allCookies = rawCookieString
            .split(";")
            .mapNotNull { segment ->
                val idx = segment.indexOf('=')
                if (idx <= 0) return@mapNotNull null
                val name = segment.substring(0, idx).trim()
                val value = segment.substring(idx + 1).trim()
                CookieEntry(name, value, coreKeys.contains(name.lowercase()))
            }
            .sortedByDescending { it.isInstagramCore }

        binding.textCookieTitle.text = "Cookies (${allCookies.size})"
        binding.textCookieUrl.text = currentUrl
        binding.textEmptyState.visibility = if (allCookies.isEmpty()) View.VISIBLE else View.GONE
        adapter.submitList(allCookies)
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class CookieAdapter(
        private val onCopyClick: (CookieEntry) -> Unit
    ) : RecyclerView.Adapter<CookieAdapter.VH>() {

        private var items: List<CookieEntry> = emptyList()

        fun submitList(list: List<CookieEntry>) {
            items = list
            notifyDataSetChanged()
        }

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.cookieName)
            val value: TextView = view.findViewById(R.id.cookieValue)
            val tag: TextView = view.findViewById(R.id.cookieTag)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_cookie, parent, false)
            return VH(v)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.name.text = item.name
            holder.value.text = item.value
            holder.tag.visibility = if (item.isInstagramCore) View.VISIBLE else View.GONE
            holder.itemView.setOnClickListener { onCopyClick(item) }
        }
    }
}
