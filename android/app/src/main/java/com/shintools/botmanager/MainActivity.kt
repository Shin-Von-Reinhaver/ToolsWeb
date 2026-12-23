package com.shintools.botmanager

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Native shell; execution remains disabled until the embedded runtime is verified. */
class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var list: LinearLayout
    private lateinit var instanceStore: InstanceStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instanceStore = InstanceStore(this)
        render()
    }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF5F6FA.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Shin Tools • Bot Manager"
            textSize = 24f
            setTextColor(0xFF172033.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Pengelola instance bot Android — pratinjau teknis"
            textSize = 14f
            setPadding(0, 8, 0, 20)
        })
        root.addView(TextView(this).apply {
            text = "Runtime Node.js Android belum disertakan. Bot belum dapat dijalankan dari aplikasi ini. Bot lama di folder /bot tetap dipertahankan dan tetap dapat dijalankan dengan cara sebelumnya."
            textSize = 14f
            setTextColor(0xFF754B00.toInt())
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFFFFF0CC.toInt())
        })
        root.addView(Button(this).apply {
            text = "Tambah instance"
            setOnClickListener { addInstance() }
        })
        root.addView(TextView(this).apply {
            text = "Instance bot"
            textSize = 18f
            setTextColor(0xFF172033.toInt())
            setPadding(0, 22, 0, 8)
        })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(TextView(this).apply {
            text = "Milestone 2 • profil dan direktori data terisolasi"
            gravity = Gravity.CENTER
            textSize = 12f
            setPadding(0, 12, 0, 0)
        })
        setContentView(root)
        refreshInstances()
    }

    private fun addInstance() {
        instanceStore.create("Bot " + (instanceStore.list().size + 1))
        refreshInstances()
    }

    private fun refreshInstances() {
        list.removeAllViews()
        val instances = instanceStore.list()
        if (instances.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Belum ada instance. Tekan Tambah instance untuk membuat profil bot."
                textSize = 14f
            })
            return
        }
        instances.forEach { instance ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 14, 16, 14)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            card.addView(TextView(this).apply {
                text = instance.displayName
                textSize = 17f
                setTextColor(0xFF172033.toInt())
            })
            card.addView(TextView(this).apply {
                text = "Belum berjalan • data dan sesi tersimpan terpisah"
                textSize = 13f
                setPadding(0, 6, 0, 0)
            })
            card.addView(Button(this).apply {
                text = "Hapus profil dan datanya"
                setOnClickListener {
                    instanceStore.delete(instance.id)
                    refreshInstances()
                }
            })
            list.addView(card, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 })
        }
    }
}
