package com.onebitmonochrome.blacksbbox.view.spoof

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.onebitmonochrome.blacksbbox.R
import top.niunaijun.blackbox.fake.device.AccountActivitySimulator
import top.niunaijun.blackbox.fake.device.AppBehaviorTestKit
import top.niunaijun.blackbox.fake.device.TestIdentityProfile
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/** Test fixtures are local data and are never injected into Android or unrelated apps. */
class AppBehaviorLabActivity : AppCompatActivity() {
    private lateinit var packageInput: TextInputEditText
    private lateinit var profileInput: TextInputEditText
    private lateinit var identityOutput: TextView
    private lateinit var scenarioSpinner: Spinner
    private lateinit var statusOutput: TextView
    private var currentProfile: TestIdentityProfile? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "AR Behaviour QA Lab"
        setContentView(buildContent())
    }

    private fun buildContent(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.background)) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
        }
        scroll.addView(column)

        column.addView(TextView(this).apply {
            text = "AR Behaviour QA Lab"
            textSize = 25f
            setTextColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.primary_text))
            setTypeface(typeface, Typeface.BOLD)
        })
        column.addView(TextView(this).apply {
            text = "Create persistent synthetic fixtures and run controlled QA scenarios against your own app's test code."
            textSize = 14f
            setTextColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.secondary_text))
            setPadding(0, dp(8), 0, dp(18))
        })

        column.addView(card {
            addView(sectionTitle("TEST TARGET"))
            addView(textField("Your app package", "com.example.myapp") { packageInput = it })
            addView(textField("Test profile name", "qa-profile-01") { profileInput = it })
            addView(actionButton("Generate / load persistent test identity") { generateProfile() })
            addView(actionButton("Regenerate all test identifiers") { regenerateProfile() })
            identityOutput = bodyText("No test identity loaded yet.")
            addView(identityOutput)
        })

        column.addView(card {
            addView(sectionTitle("NETWORK BEHAVIOUR"))
            addView(bodyText("Use these hooks in your own app's request layer. They do not change device IP, VPN, DNS or other apps' traffic."))
            scenarioSpinner = Spinner(this@AppBehaviorLabActivity).apply {
                adapter = ArrayAdapter(
                    this@AppBehaviorLabActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    listOf("Normal", "Offline simulation", "Latency · 2 seconds", "Timeout simulation")
                )
            }
            addView(scenarioSpinner)
            addView(actionButton("Run network scenario") { runNetworkScenario() })
            statusOutput = bodyText("Ready. Select a scenario to run.")
            addView(statusOutput)
        })

        column.addView(card {
            addView(sectionTitle("MULTI-ACCOUNT ACTIVITY"))
            addView(bodyText("Generates local synthetic event timelines for backend risk-rule QA. It does not register accounts, sign in, or send requests."))
            addView(actionButton("Generate 3-account activity report") { createActivityReport() })
        })

        column.addView(card {
            addView(sectionTitle("PLAY INTEGRITY · REAL VERDICT"))
            addView(bodyText("NOT CONFIGURED. A genuine verdict must be requested by the app under test with Google's official Play Integrity API and verified by that app owner's backend. AR Hide Me will not fabricate a verdict."))
            addView(bodyText("Required setup: Google Cloud project number, Play Integrity enabled for the target app, and a staging HTTPS token-verification endpoint."))
        })

        column.addView(card {
            addView(sectionTitle("BACKEND RISK & DEVICE ASSOCIATION"))
            addView(bodyText("Local QA JSON reports are ready to export. Real device association and risk decisions must be computed by your staging backend after it receives test events and verified integrity tokens. No backend endpoint is configured in this build."))
        })

        column.addView(TextView(this).apply {
            text = "IMPORTANT: Android ID, Advertising ID, IMEI, serial, installation ID and fingerprint shown here are synthetic app-level fixtures. They are not system identifiers and are not visible to other apps. Use them through AppBehaviorTestKit in your own debug/test build."
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.secondary_text))
            setPadding(dp(4), dp(16), dp(4), 0)
        })
        return scroll
    }

    private fun card(content: LinearLayout.() -> Unit): MaterialCardView {
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            content()
        }
        return MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.surface))
            strokeWidth = dp(1)
            strokeColor = ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.surface_variant)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
            addView(inner)
        }
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 13f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.primary))
        setPadding(0, 0, 0, dp(10))
    }

    private fun bodyText(value: String) = TextView(this).apply {
        text = value
        textSize = 13f
        setTextColor(ContextCompat.getColor(this@AppBehaviorLabActivity, R.color.secondary_text))
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun textField(label: String, initial: String, ready: (TextInputEditText) -> Unit): TextInputLayout {
        val wrapper = TextInputLayout(this).apply {
            hint = label
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        val input = TextInputEditText(this).apply {
            setText(initial)
            isSingleLine = true
        }
        ready(input)
        wrapper.addView(input)
        return wrapper
    }

    private fun actionButton(label: String, action: () -> Unit) = MaterialButton(this).apply {
        text = label
        isAllCaps = false
        minHeight = dp(50)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10) }
        setOnClickListener { action() }
    }

    private fun generateProfile() {
        val target = packageInput.text?.toString()?.trim().orEmpty()
        val profileId = profileInput.text?.toString()?.trim().orEmpty()
        if (target.isBlank() || profileId.isBlank()) {
            statusOutput.text = "Enter both an app package and a profile name."
            return
        }
        currentProfile = AppBehaviorTestKit(this).getOrCreateProfile(profileId, target)
        val p = currentProfile!!
        identityOutput.text = buildString {
            appendLine("PROFILE  ${p.profileId}")
            appendLine("TARGET   ${p.targetPackage}")
            appendLine()
            appendLine("Synthetic Android ID")
            appendLine(p.androidId)
            appendLine("Synthetic Advertising ID")
            appendLine(p.advertisingId)
            appendLine("Synthetic IMEI fixture")
            appendLine(p.imei)
            appendLine("Synthetic serial fixture")
            appendLine(p.serial)
            appendLine("Installation ID")
            appendLine(p.installationId)
            appendLine("Test fingerprint")
            appendLine(p.fingerprint)
            appendLine()
            append("Saved locally · ${p.createdAtMillis}")
        }
        statusOutput.text = "Persistent test identity loaded. Values remain stable for this profile."
    }

    private fun regenerateProfile() {
        val target = packageInput.text?.toString()?.trim().orEmpty()
        val profileId = profileInput.text?.toString()?.trim().orEmpty()
        if (target.isBlank() || profileId.isBlank()) {
            statusOutput.text = "Enter both an app package and a profile name."
            return
        }
        currentProfile = AppBehaviorTestKit(this).regenerateProfile(profileId, target)
        val p = currentProfile!!
        identityOutput.text = "New synthetic identity generated for ${p.profileId} · ${p.targetPackage}\n\nAndroid ID: ${p.androidId}\nAdvertising ID: ${p.advertisingId}\nIMEI fixture: ${p.imei}\nSerial fixture: ${p.serial}\nInstallation ID: ${p.installationId}\nFingerprint: ${p.fingerprint}"
        statusOutput.text = "All synthetic values regenerated for this profile only."
    }

    private fun runNetworkScenario() {
        val selection = scenarioSpinner.selectedItemPosition
        val mode = when (selection) {
            1 -> AppBehaviorTestKit.NetworkScenario.Mode.OFFLINE
            2 -> AppBehaviorTestKit.NetworkScenario.Mode.LATENCY
            3 -> AppBehaviorTestKit.NetworkScenario.Mode.TIMEOUT
            else -> AppBehaviorTestKit.NetworkScenario.Mode.NORMAL
        }
        val scenario = AppBehaviorTestKit.NetworkScenario(mode, if (selection == 2) 2000L else 0L)
        statusOutput.text = "Running controlled test hook…"
        Thread {
            val result = try {
                scenario.beforeRequest()
                "PASS · test hook returned normally (${mode.name.lowercase(Locale.US)})"
            } catch (error: Exception) {
                "EXPECTED SIMULATION RESULT · ${error.message}"
            }
            runOnUiThread { statusOutput.text = result }
        }.start()
    }

    private fun createActivityReport() {
        val report = AccountActivitySimulator.createReport(3, 7)
        val directory = File(filesDir, "qa-reports")
        if (!directory.exists()) directory.mkdirs()
        val output = File(directory, "account-activity-${System.currentTimeMillis()}.json")
        FileOutputStream(output).use { it.write(report.toString(2).toByteArray(Charsets.UTF_8)) }
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_TEXT, report.toString(2))
        }
        startActivity(Intent.createChooser(share, "Share local QA report"))
        statusOutput.text = "Report saved: ${output.name}"
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
